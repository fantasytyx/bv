package dev.aaa1115910.bv.player.cdn

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

private const val TAG = "RangeGuard"

/**
 * 把 [RangeGuard] 装到 OkHttp 上：请求带 `Range` 且响应是 206 时，校验响应起点。
 *
 * 起点不一致必须抛 [IOException]：只有 IO 错误才会让 media3 的 Loader 走重试，
 * [CdnFailoverDataSource] 也只在 IO 错误上累计失败次数并换候选。
 * HLS 分片、点播整段都走这里，不按后缀特判。
 */
internal class MediaResponseGuardInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val range = request.header("Range") ?: return chain.proceed(request)
        val response = chain.proceed(request)
        return when (val decision = RangeGuard.check(range, response.code, response.header("Content-Range"))) {
            RangeDecision.Pass -> response
            is RangeDecision.PassUnverified -> {
                Log.w(TAG, "range unverified (${decision.reason}): $range ${request.url}")
                response
            }
            is RangeDecision.Mismatch -> {
                Log.w(
                    TAG,
                    "range mismatch: requested=${decision.requestedStart}, " +
                            "got=${decision.actualStart}, $range ${request.url}"
                )
                response.close()
                throw IOException(
                    "range mismatch: requested=${decision.requestedStart}, got=${decision.actualStart}"
                )
            }
        }
    }
}
