package dev.aaa1115910.bv.player.audio

import androidx.media3.common.PlaybackParameters
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessorChain
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.SilenceSkippingAudioProcessor
import dev.aaa1115910.bv.player.entity.TimeStretchEngine

/**
 * 播放器的音频处理链：音量均衡 → 跳过静音 → 时间伸缩。
 *
 * 顺序与 media3 默认的 `DefaultAudioProcessorChain` 一致，时间伸缩按设置使用
 * media3 自带的 Sonic 或 signalsmith-stretch。
 */
@UnstableApi
internal class BvAudioProcessorChain(
    private val volumeBalanceProcessor: VolumeBalanceAudioProcessor,
    timeStretchEngine: TimeStretchEngine = TimeStretchEngine.Sonic,
) : AudioProcessorChain {

    private val silenceSkippingProcessor = SilenceSkippingAudioProcessor()

    private val stretchProcessor: AudioProcessor = when (timeStretchEngine) {
        TimeStretchEngine.Sonic -> SonicAudioProcessor()
        TimeStretchEngine.Signalsmith -> SignalsmithStretchAudioProcessor(cheaper = false)
        TimeStretchEngine.SignalsmithCheaper -> SignalsmithStretchAudioProcessor(cheaper = true)
    }

    private val audioProcessors: Array<AudioProcessor> = arrayOf(
        volumeBalanceProcessor,
        silenceSkippingProcessor,
        stretchProcessor,
    )

    override fun getAudioProcessors(): Array<AudioProcessor> = audioProcessors

    override fun applyPlaybackParameters(playbackParameters: PlaybackParameters): PlaybackParameters {
        when (val processor = stretchProcessor) {
            is SonicAudioProcessor -> {
                processor.setSpeed(playbackParameters.speed)
                processor.setPitch(playbackParameters.pitch)
            }
            is SignalsmithStretchAudioProcessor -> {
                processor.speed = playbackParameters.speed
                processor.pitch = playbackParameters.pitch
            }
        }
        return playbackParameters
    }

    override fun applySkipSilenceEnabled(skipSilenceEnabled: Boolean): Boolean {
        silenceSkippingProcessor.setEnabled(skipSilenceEnabled)
        return skipSilenceEnabled
    }

    override fun getMediaDuration(playoutDurationUs: Long): Long {
        if (!stretchProcessor.isActive) return playoutDurationUs
        return when (val processor = stretchProcessor) {
            is SonicAudioProcessor -> processor.getMediaDuration(playoutDurationUs)
            is SignalsmithStretchAudioProcessor -> processor.getMediaDuration(playoutDurationUs)
            else -> playoutDurationUs
        }
    }

    override fun getSkippedOutputFrameCount(): Long = silenceSkippingProcessor.skippedFrames
}
