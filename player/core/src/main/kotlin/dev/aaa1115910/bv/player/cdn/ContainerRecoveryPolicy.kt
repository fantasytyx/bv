package dev.aaa1115910.bv.player.cdn

/** 容器解析失败后的下一级恢复动作。 */
internal enum class RecoveryStep {
    /** 原地重载：清掉脏掉的 extractor，同一地址同一起点重来。 */
    RELOAD_SAME_CDN,

    /** 视频/音频各自轮换到下一个候选地址后再重载。 */
    NEXT_CDN,

    /** 放弃，交给上层显示错误。 */
    GIVE_UP,
}

/**
 * 一次播放（一次 `playUrl`）内的恢复阶梯：原地重载 → 换 CDN → 放弃。
 *
 * 错位最常见的原因是一次坏节点，原地重载就能救；救不回来再换节点。换节点也不行说明这批
 * 地址已经不能用了，交给上层显示错误——播放器自己再「重新取地址」只是复用同一批已缓存的
 * URL，不如让错误早一点显示、由用户或已有的 URL 自动刷新去处理。
 * 阶梯走完后一直返回 [RecoveryStep.GIVE_UP]，直到 [reset]。
 */
internal class ContainerRecoveryPolicy(private val maxSteps: Int = STEPS.size) {
    private var usedSteps = 0

    /** 已经用掉的恢复次数，用于日志与调试面板。 */
    val usedCount: Int get() = usedSteps

    fun next(): RecoveryStep {
        if (usedSteps >= maxSteps.coerceIn(0, STEPS.size)) return RecoveryStep.GIVE_UP
        return STEPS[usedSteps++]
    }

    fun reset() {
        usedSteps = 0
    }

    private companion object {
        val STEPS = arrayOf(RecoveryStep.RELOAD_SAME_CDN, RecoveryStep.NEXT_CDN)
    }
}
