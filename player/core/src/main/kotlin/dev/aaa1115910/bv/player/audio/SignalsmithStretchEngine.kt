package dev.aaa1115910.bv.player.audio

import java.nio.ByteBuffer

/**
 * signalsmith-stretch 的 JNI 封装（`libsignalsmith_stretch.so`）。
 *
 * 输入 / 输出都是交错（interleaved）的 16-bit PCM，且必须放在 direct [ByteBuffer] 里：
 * native 侧用 `GetDirectBufferAddress` 直接读写，不再经过 Java 堆上的字节数组拷贝。
 * 一个实例对应一段连续的播放流；`flush()` 之后需要 `reset()` 才能开始下一段。
 */
internal class SignalsmithStretchEngine(
    val channels: Int,
    val sampleRate: Int,
    val cheaper: Boolean = false,
) : AutoCloseable {

    private var handle: Long = nativeCreate(channels, sampleRate, cheaper)

    init {
        check(handle != 0L) { "nativeCreate failed: channels=$channels sampleRate=$sampleRate cheaper=$cheaper" }
    }

    /** 库建议在流开头用开头 inputLatency 帧做 seek，把处理时间对齐到输入起点 */
    val inputLatency: Int
        get() = nativeInputLatency(handle)

    /** seek 后开头 outputLatency 帧是预卷，应丢弃 */
    val outputLatency: Int
        get() = nativeOutputLatency(handle)

    fun seek(input: ByteBuffer, inputFrames: Int, speed: Float) =
        nativeSeek(handle, input, inputFrames, speed)

    /**
     * 从 [input] 的 [inputByteOffset]（字节）处读取 [inputFrames] 帧，拉伸后把第
     * [outputSkipFrames] 帧起的输出直接写进 [output] 的 [outputByteOffset]（字节）处。
     * [output] 为 null 时只推进内部状态、不写输出。
     */
    fun process(
        input: ByteBuffer,
        inputByteOffset: Int,
        inputFrames: Int,
        output: ByteBuffer?,
        outputByteOffset: Int,
        outputFrames: Int,
        outputSkipFrames: Int,
    ) = nativeProcess(
        handle, input, inputByteOffset, inputFrames,
        output, outputByteOffset, outputFrames, outputSkipFrames,
    )

    fun flush(output: ByteBuffer?, outputByteOffset: Int, outputFrames: Int, outputSkipFrames: Int) =
        nativeFlush(handle, output, outputByteOffset, outputFrames, outputSkipFrames)

    /** 音调倍率（`PlaybackParameters.pitch`）：1 = 不变调 */
    fun setTransposeFactor(factor: Float) = nativeSetTransposeFactor(handle, factor)

    fun reset() = nativeReset(handle)

    override fun close() {
        if (handle == 0L) return
        nativeDestroy(handle)
        handle = 0L
    }

    private external fun nativeCreate(channels: Int, sampleRate: Int, cheaper: Boolean): Long

    private external fun nativeDestroy(handle: Long)

    private external fun nativeInputLatency(handle: Long): Int

    private external fun nativeOutputLatency(handle: Long): Int

    private external fun nativeSeek(handle: Long, input: ByteBuffer, inputFrames: Int, speed: Float)

    private external fun nativeProcess(
        handle: Long,
        input: ByteBuffer,
        inputByteOffset: Int,
        inputFrames: Int,
        output: ByteBuffer?,
        outputByteOffset: Int,
        outputFrames: Int,
        outputSkipFrames: Int,
    )

    private external fun nativeFlush(
        handle: Long,
        output: ByteBuffer?,
        outputByteOffset: Int,
        outputFrames: Int,
        outputSkipFrames: Int,
    )

    private external fun nativeSetTransposeFactor(handle: Long, factor: Float)

    private external fun nativeReset(handle: Long)

    companion object {
        /** 与 JNI 侧 `kMaxChannels` 保持一致（覆盖 7.1.4 的 12 声道 / 9.1.6 的 16 声道） */
        const val MAX_CHANNELS = 32

        init {
            System.loadLibrary("signalsmith_stretch")
        }
    }
}
