package dev.aaa1115910.bv.player.audio

import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.exoplayer.audio.SilenceSkippingAudioProcessor
import dev.aaa1115910.bv.player.entity.AudioBalanceLevel
import dev.aaa1115910.bv.player.entity.TimeStretchEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.test.assertTrue

private val PCM16_FORMAT = AudioFormat(48_000, 2, C.ENCODING_PCM_16BIT)

class SignalsmithStretchAudioProcessorTest {

    @Test
    fun `is inactive at normal speed and active once speed changes`() {
        val processor = SignalsmithStretchAudioProcessor()

        assertEquals(AudioFormat.NOT_SET, processor.configure(PCM16_FORMAT))
        assertTrue(!processor.isActive)

        processor.speed = 2f
        assertEquals(PCM16_FORMAT, processor.configure(PCM16_FORMAT))
        assertTrue(processor.isActive)

        processor.speed = 1f
        assertEquals(AudioFormat.NOT_SET, processor.configure(PCM16_FORMAT))
        assertTrue(!processor.isActive)
    }

    @Test
    fun `pitch change alone also keeps the processor active`() {
        val processor = SignalsmithStretchAudioProcessor()
        processor.pitch = 1.5f

        assertEquals(PCM16_FORMAT, processor.configure(PCM16_FORMAT))
        assertTrue(processor.isActive)
    }

    @Test
    fun `only accepts 16 bit pcm`() {
        val processor = SignalsmithStretchAudioProcessor()

        assertFailsWith<AudioProcessor.UnhandledAudioFormatException> {
            processor.configure(AudioFormat(48_000, 2, C.ENCODING_PCM_FLOAT))
        }
    }

    @Test
    fun `rejects channel counts and sample rates the native engine cannot create`() {
        val processor = SignalsmithStretchAudioProcessor()

        assertFailsWith<AudioProcessor.UnhandledAudioFormatException> {
            processor.configure(AudioFormat(48_000, SignalsmithStretchEngine.MAX_CHANNELS + 1, C.ENCODING_PCM_16BIT))
        }
        assertFailsWith<AudioProcessor.UnhandledAudioFormatException> {
            processor.configure(AudioFormat(48_000, 0, C.ENCODING_PCM_16BIT))
        }
        assertFailsWith<AudioProcessor.UnhandledAudioFormatException> {
            processor.configure(AudioFormat(0, 2, C.ENCODING_PCM_16BIT))
        }
    }

    @Test
    fun `media duration scales with speed`() {
        val processor = SignalsmithStretchAudioProcessor()
        processor.speed = 2f

        assertEquals(2_000_000L, processor.getMediaDuration(1_000_000L))
        assertEquals(500_000L, processor.getDurationAfterProcessorApplied(1_000_000L))
    }
}

class StretchFrameRatioTest {

    @Test
    fun `keeps the average ratio over many small chunks`() {
        val ratio = StretchFrameRatio()
        var output = 0
        repeat(100) { output += ratio.outputFrames(1024, 1.25f) }

        assertEquals(81_920, output)
    }

    @Test
    fun `carries the fraction instead of rounding every chunk`() {
        val ratio = StretchFrameRatio()

        // 480 / 1.5 = 320，整除；改用 1.3：每块 369.23 → 前两块应为 369 + 369
        val a = ratio.outputFrames(480, 1.3f)
        val b = ratio.outputFrames(480, 1.3f)
        val c = ratio.outputFrames(480, 1.3f)

        assertEquals(369, a)
        assertEquals(369, b)
        assertEquals(369, c)
        assertEquals(0, ratio.outputFrames(0, 1.3f))
    }

    @Test
    fun `reset clears the carried fraction`() {
        val ratio = StretchFrameRatio()
        ratio.outputFrames(480, 1.3f)
        ratio.reset()

        assertEquals(369, ratio.outputFrames(480, 1.3f))
    }
}

class BvAudioProcessorChainTest {

    @Test
    fun `keeps volume balance and silence skipping around sonic by default`() {
        val volumeBalance = VolumeBalanceAudioProcessor(AudioBalanceLevel.Off)
        val chain = BvAudioProcessorChain(volumeBalance)
        val processors = chain.getAudioProcessors()

        assertEquals(3, processors.size)
        assertSame(volumeBalance, processors[0])
        assertTrue(processors[1] is SilenceSkippingAudioProcessor)
        assertTrue(processors[2] is SonicAudioProcessor)
    }

    @Test
    fun `uses signalsmith stretch when selected`() {
        val chain = BvAudioProcessorChain(
            volumeBalanceProcessor = VolumeBalanceAudioProcessor(AudioBalanceLevel.Off),
            timeStretchEngine = TimeStretchEngine.Signalsmith,
        )

        val processor = chain.getAudioProcessors()[2] as SignalsmithStretchAudioProcessor
        assertTrue(!processor.cheaper, "完整档应使用 presetDefault")
    }

    @Test
    fun `uses the cheaper signalsmith preset when selected`() {
        val chain = BvAudioProcessorChain(
            volumeBalanceProcessor = VolumeBalanceAudioProcessor(AudioBalanceLevel.Off),
            timeStretchEngine = TimeStretchEngine.SignalsmithCheaper,
        )

        val processor = chain.getAudioProcessors()[2] as SignalsmithStretchAudioProcessor
        assertTrue(processor.cheaper, "省电档应使用 presetCheaper")
    }

    @Test
    fun `applies playback speed and pitch to sonic`() {
        val chain = BvAudioProcessorChain(
            volumeBalanceProcessor = VolumeBalanceAudioProcessor(AudioBalanceLevel.Off),
            timeStretchEngine = TimeStretchEngine.Sonic,
        )
        val parameters = PlaybackParameters(1.5f, 1.2f)

        assertSame(parameters, chain.applyPlaybackParameters(parameters))

        val sonic = chain.getAudioProcessors()[2] as SonicAudioProcessor
        assertEquals(PCM16_FORMAT, sonic.configure(PCM16_FORMAT))
        assertTrue(sonic.isActive)
    }

    @Test
    fun `applies playback speed to signalsmith`() {
        val chain = BvAudioProcessorChain(
            volumeBalanceProcessor = VolumeBalanceAudioProcessor(AudioBalanceLevel.Off),
            timeStretchEngine = TimeStretchEngine.Signalsmith,
        )
        val parameters = PlaybackParameters(1.5f)

        assertSame(parameters, chain.applyPlaybackParameters(parameters))

        val stretch = chain.getAudioProcessors()[2] as SignalsmithStretchAudioProcessor
        assertEquals(1.5f, stretch.speed)
    }

    @Test
    fun `applies playback pitch to signalsmith too`() {
        val chain = BvAudioProcessorChain(
            volumeBalanceProcessor = VolumeBalanceAudioProcessor(AudioBalanceLevel.Off),
            timeStretchEngine = TimeStretchEngine.Signalsmith,
        )
        chain.applyPlaybackParameters(PlaybackParameters(1.5f, 1.2f))

        val stretch = chain.getAudioProcessors()[2] as SignalsmithStretchAudioProcessor
        assertEquals(1.2f, stretch.pitch)
    }

    @Test
    fun `media duration uses the stretch processor only when it is active`() {
        val chain = BvAudioProcessorChain(
            volumeBalanceProcessor = VolumeBalanceAudioProcessor(AudioBalanceLevel.Off),
            timeStretchEngine = TimeStretchEngine.Signalsmith,
        )
        val stretch = chain.getAudioProcessors()[2] as SignalsmithStretchAudioProcessor

        assertEquals(1_000_000L, chain.getMediaDuration(1_000_000L))

        stretch.speed = 2f
        stretch.configure(PCM16_FORMAT)
        assertEquals(2_000_000L, chain.getMediaDuration(1_000_000L))
    }

    @Test
    fun `skip silence is forwarded to the silence skipping processor`() {
        val chain = BvAudioProcessorChain(VolumeBalanceAudioProcessor(AudioBalanceLevel.Off))

        assertTrue(chain.applySkipSilenceEnabled(true))
        assertEquals(0L, chain.getSkippedOutputFrameCount())
    }
}
