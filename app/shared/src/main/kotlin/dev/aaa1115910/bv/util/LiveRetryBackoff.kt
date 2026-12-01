package dev.aaa1115910.bv.util

/**
 * 直播自动重连的退避间隔。
 *
 * 直播断流大多是瞬时抖动或 CDN 换节点，前两次仍用 2 秒，让「断开 → 接上」几乎无感；
 * 连续失败才逐级拉长到 30 秒，避免「接口一直给地址、播放器一 prepare 就失败」时
 * 每 2 秒打一次接口。**不设总次数上限**：直播断流不可预测，停下来就意味着用户必须手动点。
 *
 * 真正播起来之后由调用方 [reset]，下一次断流仍从最短间隔开始。
 */
class LiveRetryBackoff(
    private val delaysMs: List<Long> = listOf(2_000L, 2_000L, 4_000L, 8_000L, 15_000L, 30_000L),
) {
    private var attempts = 0

    init {
        require(delaysMs.isNotEmpty()) { "delaysMs must not be empty" }
    }

    /** 本次重连要等的间隔。只读，不会推进计数。 */
    val currentDelayMs: Long get() = delaysMs[attempts.coerceAtMost(delaysMs.lastIndex)]

    /** 记一次真正发出的重连请求，下次失败用到更长的间隔。 */
    fun onAttempt() {
        attempts++
    }

    /** 播放确认后归零。 */
    fun reset() {
        attempts = 0
    }
}
