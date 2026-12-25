package dev.aaa1115910.bv.player.audio

import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessingPipeline
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.AudioProcessor.StreamMetadata
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.collect.ImmutableList
import dev.aaa1115910.bv.player.entity.AudioBalanceLevel
import dev.aaa1115910.bv.player.entity.TimeStretchEngine
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 用 media3 真实的 [AudioProcessingPipeline] 驱动 [BvAudioProcessorChain]，复现「变速时媒体管线排空」的交互。
 *
 * DefaultAudioSink 每次改倍速都会先 `queueEndOfStream()` 把整条管线排干，再 `applyPlaybackParameters`
 * 并 `flush`；而 [AudioProcessingPipeline] 在上游处理器已结束时，会在每一轮 processData 里
 * **反复**调用下游处理器的 `queueEndOfStream()`。处理器必须对这种重复调用幂等，否则尾部会被
 * 无限重复输出，管线永远 `isEnded() == false`，播放线程卡死在排空阶段（听感就是从此无声、换倍速也无效）。
 */
@RunWith(AndroidJUnit4::class)
class BvAudioProcessorChainPipelineInstrumentedTest {

    private val sampleRate = 48_000
    private val channels = 2
    private val frameBytes = channels * 2
    private val format = AudioFormat(sampleRate, channels, C.ENCODING_PCM_16BIT)

    private fun sineBuffer(startFrame: Int, frames: Int): ByteBuffer {
        val buffer = ByteBuffer.allocate(frames * frameBytes).order(ByteOrder.nativeOrder())
        for (i in 0 until frames) {
            val s = (sin(2 * PI * 440.0 * (startFrame + i) / sampleRate) * 10000).toInt().toShort()
            repeat(channels) { buffer.putShort(s) }
        }
        buffer.flip()
        return buffer
    }

    /** 模拟 DefaultAudioSink.processBuffers：把管线输出全部取走（写进 [sink]） */
    private fun pump(pipeline: AudioProcessingPipeline, sink: ByteArrayOutputStream): Int {
        var total = 0
        var buffers = 0
        while (buffers++ < 4096) {
            val out = pipeline.getOutput()
            if (!out.hasRemaining()) break
            val n = out.remaining()
            val bytes = ByteArray(n)
            out.get(bytes)
            sink.write(bytes)
            total += n
        }
        return total
    }

    /**
     * 模拟 DefaultAudioSink.drainToEndOfStream：`queueEndOfStream()` 后不断抽干，直到管线结束。
     * 返回（是否在超过 [budget] 次抽取之前结束，抽出的字节数）。
     */
    private fun drainToEndOfStream(
        pipeline: AudioProcessingPipeline,
        sink: ByteArrayOutputStream,
        budget: Int = 200,
    ): Pair<Boolean, Int> {
        pipeline.queueEndOfStream()
        var produced = 0
        var iterations = 0
        while (!pipeline.isEnded()) {
            if (iterations++ >= budget) return false to produced
            produced += pump(pipeline, sink)
        }
        return true to produced
    }

    @Test
    fun changingSpeedRepeatedlyDoesNotWedgeThePipeline() {
        val chain = BvAudioProcessorChain(
            volumeBalanceProcessor = VolumeBalanceAudioProcessor(AudioBalanceLevel.Off),
            timeStretchEngine = TimeStretchEngine.Signalsmith,
        )
        val pipeline = AudioProcessingPipeline(ImmutableList.copyOf(chain.getAudioProcessors().toList()))
        chain.applyPlaybackParameters(PlaybackParameters(1f))
        pipeline.configure(format)
        pipeline.flush(StreamMetadata.DEFAULT)

        // 1) 1x 正常出声
        val atOneX = ByteArrayOutputStream()
        var frame = 0
        repeat(4) {
            pipeline.queueInput(sineBuffer(frame, 1024).also { frame += 1024 })
            pump(pipeline, atOneX)
        }
        assertTrue(atOneX.size() > 0, "1x 应有输出")

        // 2) 1x -> 1.5x：先排干旧参数，再应用新参数并 flush（与 DefaultAudioSink 一致）
        val drain1 = ByteArrayOutputStream()
        val (ended1, _) = drainToEndOfStream(pipeline, drain1)
        assertTrue(ended1, "1x 管线排空应当结束")
        chain.applyPlaybackParameters(PlaybackParameters(1.5f))
        pipeline.flush(StreamMetadata.DEFAULT)

        val atOnePointFiveX = ByteArrayOutputStream()
        repeat(24) {
            pipeline.queueInput(sineBuffer(frame, 1024).also { frame += 1024 })
            pump(pipeline, atOnePointFiveX)
        }
        assertTrue(atOnePointFiveX.size() > 0, "1.5x 应有输出")
        assertTrue(atOnePointFiveX.toByteArray().any { it.toInt() != 0 }, "1.5x 输出不应全是静音")

        // 3) 1.5x -> 1x（用户把倍速降回去）：此时管线里有两个活跃处理器，
        //    上游 volumeBalance 已结束时 pipeline 会反复调用下游的 queueEndOfStream()
        val drain2 = ByteArrayOutputStream()
        val (ended2, produced2) = drainToEndOfStream(pipeline, drain2, budget = 400)
        assertTrue(ended2, "1.5x 管线排空应当结束")
        // 尾部 = inputLatency 补零（2880/1.5=1920 帧）+ outputLatency flush（2880 帧），不可能是无限流
        val maxTailBytes = (1920 + 2880 + 8) * frameBytes
        assertTrue(
            produced2 <= maxTailBytes,
            "排空输出异常偏多: $produced2 > $maxTailBytes 字节（queueEndOfStream 被重复触发）",
        )

        chain.applyPlaybackParameters(PlaybackParameters(1f))
        pipeline.flush(StreamMetadata.DEFAULT)

        // 4) 降回 1x 后应当恢复出声（处理器不激活，直通）
        val backToOneX = ByteArrayOutputStream()
        val input = sineBuffer(frame, 1024)
        val expected = ByteArray(input.remaining()).also { input.duplicate().get(it) }
        input.rewind()
        pipeline.queueInput(input)
        pump(pipeline, backToOneX)
        assertEquals(expected.size, backToOneX.size(), "降回 1x 应直通输出完整一帧缓冲")
        assertTrue(expected.contentEquals(backToOneX.toByteArray()), "降回 1x 输出应与输入一致")

        // 5) 1x 旁路期间引擎已释放，再次升到 1.5x 应能重新创建并正常出声
        chain.applyPlaybackParameters(PlaybackParameters(1.5f))
        pipeline.flush(StreamMetadata.DEFAULT)
        val againAtOnePointFiveX = ByteArrayOutputStream()
        repeat(24) {
            pipeline.queueInput(sineBuffer(frame, 1024).also { frame += 1024 })
            pump(pipeline, againAtOnePointFiveX)
        }
        assertTrue(againAtOnePointFiveX.size() > 0, "再次升到 1.5x 应重新建立引擎并有输出")
        assertTrue(againAtOnePointFiveX.toByteArray().any { it.toInt() != 0 }, "再次升到 1.5x 输出不应全是静音")
    }

    @Test
    fun repeatedQueueEndOfStreamIsIdempotent() {
        val processor = SignalsmithStretchAudioProcessor()
        processor.speed = 1.5f
        processor.configure(format)
        processor.flush(StreamMetadata.DEFAULT)

        var frame = 0
        val sink = ByteArrayOutputStream()
        repeat(24) {
            val input = sineBuffer(frame, 1024).also { frame += 1024 }
            processor.queueInput(input)
            pumpProcessor(processor, sink)
        }

        processor.queueEndOfStream()
        val firstTail = pumpProcessor(processor, ByteArrayOutputStream())
        assertTrue(firstTail > 0, "EOS 应输出尾部")
        assertTrue(processor.isEnded, "尾部取走后应处于 ended")

        // media3 的管线会重复调用 queueEndOfStream，第二次必须是 no-op
        processor.queueEndOfStream()
        val secondTail = pumpProcessor(processor, ByteArrayOutputStream())
        assertEquals(0, secondTail, "重复的 queueEndOfStream 不应再产生输出")
        assertTrue(processor.isEnded)
    }

    /** 模拟 AudioProcessingPipeline 对单个处理器的输出抽取 */
    private fun pumpProcessor(processor: AudioProcessor, sink: ByteArrayOutputStream): Int {
        var total = 0
        while (true) {
            val out = processor.output
            if (!out.hasRemaining()) break
            val n = out.remaining()
            val bytes = ByteArray(n)
            out.get(bytes)
            sink.write(bytes)
            total += n
        }
        return total
    }
}
