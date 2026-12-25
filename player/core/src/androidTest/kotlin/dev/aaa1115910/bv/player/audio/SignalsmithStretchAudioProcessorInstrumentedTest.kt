package dev.aaa1115910.bv.player.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.AudioProcessor.StreamMetadata
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** 真机 / 模拟器上验证 signalsmith-stretch 的 JNI 与 AudioProcessor 链路。 */
@RunWith(AndroidJUnit4::class)
class SignalsmithStretchAudioProcessorInstrumentedTest {

    private val sampleRate = 48_000
    private val format = AudioFormat(sampleRate, 1, C.ENCODING_PCM_16BIT)

    private fun sineChunk(startFrame: Int, frames: Int, direct: Boolean = false): ByteBuffer {
        val size = frames * 2
        val buffer = (if (direct) ByteBuffer.allocateDirect(size) else ByteBuffer.allocate(size))
            .order(ByteOrder.nativeOrder())
        for (i in 0 until frames) {
            val s = sin(2 * PI * 440.0 * (startFrame + i) / sampleRate)
            buffer.putShort((s * 12000).toInt().toShort())
        }
        buffer.flip()
        return buffer
    }

    private fun drain(processor: AudioProcessor): ByteArray {
        val out = processor.output
        val bytes = ByteArray(out.remaining())
        out.get(bytes)
        return bytes
    }

    @Test
    fun stretchesAtSpeedAndKeepsPitch() {
        for (speed in listOf(1.25f, 1.5f, 2f, 3f)) {
            runSpeedCase(speed, cheaper = false)
        }
    }

    @Test
    fun cheaperPresetStretchesAtSpeedAndKeepsPitch() {
        for (speed in listOf(1.25f, 1.5f, 2f, 3f)) {
            runSpeedCase(speed, cheaper = true)
        }
    }

    /** 稳态输入走 direct ByteBuffer 的零拷贝路径（首块会跨过 seek 边界，验证偏移换算） */
    @Test
    fun directInputBufferStretchesAtSpeedAndKeepsPitch() {
        for (speed in listOf(1.5f, 2f)) {
            runSpeedCase(speed, cheaper = false, direct = true)
            runSpeedCase(speed, cheaper = true, direct = true)
        }
    }

    private fun runSpeedCase(speed: Float, cheaper: Boolean, direct: Boolean = false) {
        val processor = SignalsmithStretchAudioProcessor(cheaper)
        processor.speed = speed
        assertEquals(format, processor.configure(format))
        processor.flush(StreamMetadata.DEFAULT)

        val inputFrames = 48_000
        val output = java.io.ByteArrayOutputStream()
        var frame = 0
        while (frame < inputFrames) {
            val n = minOf(4096, inputFrames - frame)
            processor.queueInput(sineChunk(frame, n, direct))
            output.write(drain(processor))
            frame += n
        }
        processor.queueEndOfStream()
        output.write(drain(processor))

        val bytes = output.toByteArray()
        val samples = ShortArray(bytes.size / 2) { i ->
            ((bytes[i * 2].toInt() and 0xff) or (bytes[i * 2 + 1].toInt() shl 8)).toShort()
        }
        val expected = (inputFrames / speed).toInt()
        assertEquals(expected, samples.size, "speed=$speed cheaper=$cheaper 应输出 input/speed 帧")

        // 过零数 → 频率仍 440Hz（变速不变调）
        var crossings = 0
        for (i in 1 until samples.size) {
            if (samples[i - 1] < 0 && samples[i] >= 0) crossings++
        }
        val seconds = samples.size / sampleRate.toDouble()
        val measured = crossings / seconds
        assertTrue(measured in 430.0..450.0, "speed=$speed cheaper=$cheaper frequency drifted: $measured")
    }

    @Test
    fun pitchShiftChangesFrequencyButNotDuration() {
        val processor = SignalsmithStretchAudioProcessor()
        processor.pitch = 1.5f
        assertEquals(format, processor.configure(format))
        processor.flush(StreamMetadata.DEFAULT)

        val inputFrames = 48_000
        val output = java.io.ByteArrayOutputStream()
        var frame = 0
        while (frame < inputFrames) {
            val n = minOf(4096, inputFrames - frame)
            processor.queueInput(sineChunk(frame, n))
            output.write(drain(processor))
            frame += n
        }
        processor.queueEndOfStream()
        output.write(drain(processor))

        val bytes = output.toByteArray()
        val samples = ShortArray(bytes.size / 2) { i ->
            ((bytes[i * 2].toInt() and 0xff) or (bytes[i * 2 + 1].toInt() shl 8)).toShort()
        }
        assertEquals(inputFrames, samples.size, "pitch 不影响输出时长")
        var crossings = 0
        for (i in 1 until samples.size) {
            if (samples[i - 1] < 0 && samples[i] >= 0) crossings++
        }
        val measured = crossings / (samples.size / sampleRate.toDouble())
        assertTrue(measured in 645.0..675.0, "pitch 1.5 应约 660Hz: $measured")
    }

    @Test
    fun supports7Point1Point4Pcm() {
        val channels = 12
        val surroundFormat = AudioFormat(sampleRate, channels, C.ENCODING_PCM_16BIT)
        val processor = SignalsmithStretchAudioProcessor()
        processor.speed = 2f
        assertEquals(surroundFormat, processor.configure(surroundFormat))
        processor.flush(StreamMetadata.DEFAULT)

        val inputFrames = 48_000
        val output = java.io.ByteArrayOutputStream()
        var frame = 0
        while (frame < inputFrames) {
            val n = minOf(4096, inputFrames - frame)
            val buf = ByteBuffer.allocate(n * channels * 2).order(ByteOrder.nativeOrder())
            for (i in 0 until n) {
                val s = (sin(2 * PI * 440.0 * (frame + i) / sampleRate) * 8000).toInt().toShort()
                repeat(channels) { buf.putShort(s) }
            }
            buf.flip()
            processor.queueInput(buf)
            output.write(drain(processor))
            frame += n
        }
        processor.queueEndOfStream()
        output.write(drain(processor))

        val frameBytes = channels * 2
        val bytes = output.toByteArray()
        assertEquals(24_000, bytes.size / frameBytes, "7.1.4 12 声道应输出 input/speed 帧")
        assertTrue(bytes.any { it.toInt() != 0 }, "12 声道输出不应全是静音")
    }
}
