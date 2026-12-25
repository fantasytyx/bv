package dev.aaa1115910.bv.player.entity

import android.content.Context
import dev.aaa1115910.bv.player.shared.R

/**
 * 播放倍速时使用的时间伸缩（变速不变调）引擎与档位。
 *
 * 新增档位只能追加在末尾：`Prefs` 按 ordinal 持久化。
 */
enum class TimeStretchEngine(private val strRes: Int) {
    /** media3 自带，CPU 占用低，默认 */
    Sonic(R.string.time_stretch_engine_sonic),

    /** signalsmith-stretch `presetDefault`，音质更好、支持多声道，CPU 占用更高 */
    Signalsmith(R.string.time_stretch_engine_signalsmith),

    /** signalsmith-stretch `presetCheaper`：分析窗更短并拆分计算，CPU 占用比完整档低、音质略逊 */
    SignalsmithCheaper(R.string.time_stretch_engine_signalsmith_cheaper);

    fun getDisplayName(context: Context) = context.getString(strRes)
}
