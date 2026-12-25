package dev.aaa1115910.bv.player

import dev.aaa1115910.bv.player.cdn.CdnSpeedRecorder
import dev.aaa1115910.bv.player.entity.AudioBalanceLevel
import dev.aaa1115910.bv.player.entity.TimeStretchEngine

data class VideoPlayerOptions(
    val userAgent: String? = null,
    val referer: String? = null,
    val enableFfmpegAudioRenderer: Boolean = false,
    val enableAsyncQueueing: Boolean = true,
    val enableScreenRefreshRateMatching: Boolean = false,
    /** 跳过音频中的静音段，会压缩时间轴导致画面快进 */
    val enableSkipSilence: Boolean = false,
    /**
     * 点播中同一地址频繁缓冲时自动换下一个候选地址（起播与快进/快退引起的那次缓冲不计）。
     * 只在有多个候选地址时有效。
     */
    val enableSwitchCdnOnBuffering: Boolean = false,
    /** 倍速播放时使用的时间伸缩引擎，默认 Sonic（CPU 占用低） */
    val timeStretchEngine: TimeStretchEngine = TimeStretchEngine.Sonic,
    /** 音量均衡挡位，播放中可通过 AbstractVideoPlayer.setAudioBalanceLevel 动态调整 */
    val audioBalanceLevel: AudioBalanceLevel = AudioBalanceLevel.Off,
    /** CDN 吞吐样本上报入口，为空时不上报 */
    val cdnSpeedRecorder: CdnSpeedRecorder? = null
)