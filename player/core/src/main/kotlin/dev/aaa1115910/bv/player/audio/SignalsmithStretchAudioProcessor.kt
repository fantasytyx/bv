package dev.aaa1115910.bv.player.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * 用 signalsmith-stretch 做变速不变调的时间伸缩，替代 media3 的 [androidx.media3.common.audio.SonicAudioProcessor]。
 *
 * 与 Sonic 不同，signalsmith-stretch 的延迟要自己对齐：直接 `process()` 时开头是
 * `inputLatency() + outputLatency()` 帧的预卷。这里按库的建议，在流开头把前
 * `inputLatency()` 帧交给 `seek()` 做预卷，再把开头 `outputLatency()` 帧的预卷丢掉，
 * 于是输出从 media 0 开始，`getMediaDuration()` 的换算与真实听到的声音一致（不产生音画偏移）。
 *
 * 输入只接受 16-bit PCM（DefaultAudioSink 在 float 输出关闭时，链路里的
 * `ToInt16PcmAudioProcessor` 已保证这一点）。
 */
@UnstableApi
internal class SignalsmithStretchAudioProcessor(
    /** true 时用 `presetCheaper`（更省 CPU、音质略逊），false 用 `presetDefault` */
    val cheaper: Boolean = false,
) : BaseAudioProcessor() {

    private var engine: SignalsmithStretchEngine? = null

    /** 目标播放倍速（>0），由 [BvAudioProcessorChain.applyPlaybackParameters] 设置 */
    var speed: Float = 1f

    /** 目标音调倍率（1 = 不变调），同由 [BvAudioProcessorChain.applyPlaybackParameters] 设置 */
    var pitch: Float = 1f

    /** 流开头还要交给 seek 的帧数 */
    private var seekFramesLeft = 0
    private var seekFramesFilled = 0

    /** 攒流开头 inputLatency 帧用的 direct 缓冲（每次 flush 后开头用一次） */
    private var seekBuffer: ByteBuffer? = null

    /** 流开头还要丢掉的输出帧数（seek 后的 outputLatency 预卷） */
    private var discardFramesLeft = 0

    /** 按 speed 折算输出帧数时剩下的不足一帧的部分 */
    private val frameRatio = StretchFrameRatio()

    /** 还没够一帧输出、留到下次的输入（小块输入时出现） */
    private var pendingInput = ByteArray(0)

    /**
     * 本次流是否已经把尾部输出过（[onQueueEndOfStream] 只能生效一次）。
     *
     * media3 的 `AudioProcessingPipeline` 在上游处理器已经 ended 时，会在每一轮 `processData`
     * 里**反复**调用下游处理器的 `queueEndOfStream()`（`BaseAudioProcessor.queueEndOfStream`
     * 是 final 的，拦不住）。DefaultAudioSink 每次改倍速都要先 `queueEndOfStream` 把管线排干，
     * 如果这里不幂等，每次调用都会再吐一遍尾部：管线永远 `isEnded() == false`，排空阶段就卡死
     * （表现：改倍速后无声，且再改回去也无法恢复）。
     */
    private var endOfStreamEmitted = false

    /** 输入不是 direct / 需要与 pendingInput 合并时的 direct 输入暂存区 */
    private var inputDirect: ByteBuffer? = null

    /** EOS 补零用的全零 direct 缓冲，复用同一块 */
    private var zeroInput: ByteBuffer? = null

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        // 同时兜住 JNI 的 kMaxChannels 限制：越界时 nativeCreate 会返回 0，必须在 configure 阶段拒绝而不是带 0 句柄崩溃
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT ||
            inputAudioFormat.channelCount !in 1..SignalsmithStretchEngine.MAX_CHANNELS ||
            inputAudioFormat.sampleRate <= 0
        ) {
            throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        return inputAudioFormat
    }

    override fun isActive(): Boolean = super.isActive() && (speed != 1f || pitch != 1f)

    override fun onFlush(streamMetadata: AudioProcessor.StreamMetadata) {
        val format = inputAudioFormat
        val current = engine
        if (isActive()) {
            val e = if (current != null &&
                current.channels == format.channelCount &&
                current.sampleRate == format.sampleRate
            ) {
                current.reset()
                current
            } else {
                current?.close()
                SignalsmithStretchEngine(format.channelCount, format.sampleRate, cheaper).also { engine = it }
            }
            e.setTransposeFactor(pitch)
            seekFramesLeft = e.inputLatency
            seekFramesFilled = 0
            val seekBytes = e.inputLatency * format.bytesPerFrame
            if ((seekBuffer?.capacity() ?: -1) < seekBytes) {
                seekBuffer = ByteBuffer.allocateDirect(seekBytes).order(ByteOrder.nativeOrder())
            }
            discardFramesLeft = e.outputLatency
            frameRatio.reset()
            pendingInput = ByteArray(0)
            endOfStreamEmitted = false
        } else {
            // 1x 且不变调时管线会把本处理器排除在外（旁路），顺手释放 native 引擎（FFT 缓冲等，
            // 多声道大格式时可达数 MB）与 direct 暂存区，旁路期间不占着内存；再次变速时在上一分支重建
            current?.close()
            engine = null
            seekFramesLeft = 0
            seekFramesFilled = 0
            seekBuffer = null
            discardFramesLeft = 0
            frameRatio.reset()
            pendingInput = ByteArray(0)
            inputDirect = null
            zeroInput = null
            endOfStreamEmitted = false
        }
    }

    override fun onReset() {
        engine?.close()
        engine = null
        seekFramesLeft = 0
        seekFramesFilled = 0
        seekBuffer = null
        discardFramesLeft = 0
        frameRatio.reset()
        pendingInput = ByteArray(0)
        inputDirect = null
        zeroInput = null
        endOfStreamEmitted = false
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        if (!inputBuffer.hasRemaining()) return

        val frameBytes = inputAudioFormat.bytesPerFrame
        var remainingFrames = inputBuffer.remaining() / frameBytes
        if (remainingFrames <= 0) {
            inputBuffer.position(inputBuffer.limit())
            return
        }

        if (seekFramesLeft > 0) {
            // 流开头的 inputLatency 帧先攒到 direct 的 seekBuffer 交给 seek（每次 flush 后只发生一次）
            val take = minOf(remainingFrames, seekFramesLeft)
            val seek = seekBuffer!!
            val part = inputBuffer.slice()
            part.limit(take * frameBytes)
            seek.position(seekFramesFilled * frameBytes)
            seek.put(part)
            inputBuffer.position(inputBuffer.position() + take * frameBytes)
            seekFramesFilled += take
            seekFramesLeft -= take
            remainingFrames -= take
            if (seekFramesLeft == 0) engine?.seek(seek, seekFramesFilled, speed)
            if (remainingFrames <= 0) {
                inputBuffer.position(inputBuffer.limit())
                return
            }
        }

        feed(inputBuffer, remainingFrames)
    }

    /**
     * 流结束后把余下的输出抽干：先补 inputLatency 帧的零输入（seek 用掉的那部分），
     * 再把内部的尾部 outputLatency 帧 flush 出来，两段合并写进同一个 outputBuffer。
     *
     * 只允许生效一次：pipeline 会重复调用 `queueEndOfStream()`（见 [endOfStreamEmitted]）。
     */
    override fun onQueueEndOfStream() {
        val e = engine ?: return
        if (endOfStreamEmitted) return
        endOfStreamEmitted = true
        val frameBytes = inputAudioFormat.bytesPerFrame

        val pendingFrames = pendingInput.size / frameBytes
        val paddingFrames = e.inputLatency
        val padInputFrames = pendingFrames + paddingFrames
        val padOutputFrames = if (padInputFrames > 0) takeOutputFrames(padInputFrames) else 0
        val tailFrames = e.outputLatency

        // 尾部输出也要先跨过还没丢弃完的预卷
        val padDrop = minOf(discardFramesLeft, padOutputFrames)
        discardFramesLeft -= padDrop
        val padKeep = padOutputFrames - padDrop
        val tailDrop = minOf(discardFramesLeft, tailFrames)
        discardFramesLeft -= tailDrop
        val tailKeep = tailFrames - tailDrop

        val keepFrames = padKeep + tailKeep
        if (keepFrames <= 0) return

        // BaseAudioProcessor 只有一个 outputBuffer：两段必须合并成一次输出
        val out = replaceOutputBuffer(keepFrames * frameBytes)
        if (padOutputFrames > 0) {
            val paddingInput = preparePaddingInput(pendingFrames, paddingFrames, frameBytes)
            e.process(
                paddingInput, 0, padInputFrames,
                if (padKeep > 0) out else null, 0, padOutputFrames, padDrop,
            )
        }
        if (tailFrames > 0) {
            e.flush(if (tailKeep > 0) out else null, padKeep * frameBytes, tailFrames, tailDrop)
        }
        out.position(keepFrames * frameBytes)
        out.flip()
    }

    /** pendingInput（若有）后接 [paddingFrames] 帧零输入的 direct 缓冲；纯零输入时复用同一块 */
    private fun preparePaddingInput(pendingFrames: Int, paddingFrames: Int, frameBytes: Int): ByteBuffer {
        val totalFrames = pendingFrames + paddingFrames
        if (pendingFrames == 0) {
            val bytes = totalFrames * frameBytes
            val cached = zeroInput
            if (cached != null && cached.capacity() >= bytes) return cached
            return ByteBuffer.allocateDirect(bytes).order(ByteOrder.nativeOrder()).also { zeroInput = it }
        }
        // 极罕见：有凑不出 1 帧输出的 pendingInput。allocateDirect 的 padding 部分天然是零
        val buffer = ByteBuffer.allocateDirect(totalFrames * frameBytes).order(ByteOrder.nativeOrder())
        buffer.put(pendingInput)
        pendingInput = ByteArray(0)
        return buffer
    }

    /**
     * 把这次的新输入交给 stretch 处理：输入 / 输出都走 direct [ByteBuffer]，
     * 输出直接写进 [BaseAudioProcessor.replaceOutputBuffer] 的内存，不在 Kotlin 侧再拷一遍。
     * 按 speed 还凑不出 1 帧输出的小块输入（极罕见）先攒到下次，不能直接丢掉。
     */
    private fun feed(inputBuffer: ByteBuffer, frames: Int) {
        val frameBytes = inputAudioFormat.bytesPerFrame
        val e = engine ?: run {
            inputBuffer.position(inputBuffer.limit())
            return
        }
        val pendingFrames = pendingInput.size / frameBytes
        val inputFrames = pendingFrames + frames
        val outputFrames = takeOutputFrames(inputFrames)

        if (outputFrames <= 0) {
            val combined = ByteArray(inputFrames * frameBytes)
            System.arraycopy(pendingInput, 0, combined, 0, pendingInput.size)
            val part = inputBuffer.slice()
            part.limit(frames * frameBytes)
            part.get(combined, pendingInput.size, frames * frameBytes)
            inputBuffer.position(inputBuffer.limit())
            pendingInput = combined
            return
        }

        val input: ByteBuffer
        val inputOffset: Int
        if (pendingFrames == 0 && inputBuffer.isDirect && inputBuffer.position() % frameBytes == 0) {
            // 稳态：输入本身就是 direct ByteBuffer，直接把地址交给 native，零拷贝
            input = inputBuffer
            inputOffset = inputBuffer.position()
            inputBuffer.position(inputBuffer.limit())
        } else {
            val bytes = inputFrames * frameBytes
            val d = inputDirect?.takeIf { it.capacity() >= bytes }
                ?: ByteBuffer.allocateDirect(bytes).order(ByteOrder.nativeOrder()).also { inputDirect = it }
            d.clear()
            if (pendingInput.isNotEmpty()) {
                d.put(pendingInput)
                pendingInput = ByteArray(0)
            }
            val part = inputBuffer.slice()
            part.limit(frames * frameBytes)
            d.put(part)
            inputBuffer.position(inputBuffer.limit())
            input = d
            inputOffset = 0
        }

        val dropFrames = minOf(discardFramesLeft, outputFrames)
        discardFramesLeft -= dropFrames
        val keepFrames = outputFrames - dropFrames
        if (keepFrames > 0) {
            val out = replaceOutputBuffer(keepFrames * frameBytes)
            e.process(input, inputOffset, inputFrames, out, 0, outputFrames, dropFrames)
            out.position(keepFrames * frameBytes)
            out.flip()
        } else {
            e.process(input, inputOffset, inputFrames, null, 0, outputFrames, outputFrames)
        }
    }

    private fun takeOutputFrames(inputFrames: Int): Int = frameRatio.outputFrames(inputFrames, speed)

    /** 把「播放时长（playout）→ 对应 media 时长」换算给 DefaultAudioSink 用 */
    fun getMediaDuration(playoutDurationUs: Long): Long =
        Util.getMediaDurationForPlayoutDuration(playoutDurationUs, speed)

    override fun getDurationAfterProcessorApplied(durationUs: Long): Long =
        Util.getPlayoutDurationForMediaDuration(durationUs, speed)
}

/**
 * 把输入帧数按 speed 折算成输出帧数（speed=2 → 每 2 帧输入出 1 帧）。
 * 逐块独立取整会在长片里累计出可见的错位，所以把小数余量攒到下一块。
 */
internal class StretchFrameRatio {
    private var remainder = 0.0

    fun outputFrames(inputFrames: Int, speed: Float): Int {
        remainder += inputFrames / speed.toDouble()
        // 浮点误差会让本该整除的结果落到 31999.999…，加个极小量再取整
        val frames = (remainder + 1e-9).toInt()
        remainder -= frames
        return frames
    }

    fun reset() {
        remainder = 0.0
    }
}
