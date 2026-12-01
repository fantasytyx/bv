package dev.aaa1115910.bv.player.cdn

/**
 * 带 `Range` 请求的响应起点校验结果。
 *
 * 背景：media3 续传时只用偏移量重新 `open()`，不校验 206 的 `Content-Range` 起点；
 * 同一 hostname 后面的节点若忽略了 `If-Range`，就会在同一偏移返回另一份字节，
 * 拼出来的 `moof/trun` 错位，表现为 `Invalid NAL length`。
 */
internal sealed interface RangeDecision {
    /** 无需校验，或已确认响应起点与请求起点一致。 */
    data object Pass : RangeDecision

    /** 无法确认（节点不支持 Range、缺 `Content-Range`、格式不认识）：放行，但要记录。 */
    data class PassUnverified(val reason: String) : RangeDecision

    /** 响应起点与请求起点不一致，续传必然错位。 */
    data class Mismatch(val requestedStart: Long, val actualStart: Long) : RangeDecision
}

internal object RangeGuard {
    /** `bytes=P-` 与 `bytes=P-E`；后缀 range、多段 range 不算。 */
    private val requestRangePattern =
        Regex("""^bytes\s*=\s*(\d+)\s*-\s*(\d*)$""", RegexOption.IGNORE_CASE)

    /** `bytes S-E/T`。 */
    private val contentRangePattern =
        Regex("""^bytes\s+(\d+)\s*-\s*(\d+)\s*/\s*(\d+|\*)$""", RegexOption.IGNORE_CASE)

    fun check(rangeHeader: String?, responseCode: Int, contentRange: String?): RangeDecision {
        val requestedStart = rangeHeader
            ?.trim()
            ?.let { requestRangePattern.matchEntire(it) }
            ?.groupValues
            ?.get(1)
            ?.toLongOrNull()
            ?: return RangeDecision.Pass
        if (responseCode == 200) {
            // 节点不支持 Range：media3 对 200 会用 bytesToSkip 自己跳过，行为正确
            return RangeDecision.PassUnverified("server ignored Range")
        }
        if (responseCode != 206) return RangeDecision.Pass
        val actualStart = contentRange
            ?.trim()
            ?.let { contentRangePattern.matchEntire(it) }
            ?.groupValues
            ?.get(1)
            ?.toLongOrNull()
            ?: return RangeDecision.PassUnverified("missing Content-Range")
        return if (actualStart == requestedStart) {
            RangeDecision.Pass
        } else {
            RangeDecision.Mismatch(requestedStart, actualStart)
        }
    }
}
