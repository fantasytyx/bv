package dev.aaa1115910.biliapi.util

import io.ktor.http.Url

object UrlUtil {
    fun isVideoUrl(url: String): Boolean {
        return url.startsWith("bilibili://video/")
                || url.startsWith("https://www.bilibili.com/video/")
    }

    fun parseAidFromUrl(url: String): Long {
        if (url.startsWith("bilibili://video/")) {
            return url.split("/").last().toLong()
        } else {
            val pathSegments = Url(url).rawSegments
            val videoSegmentIndex = pathSegments.indexOf("video")
            val videoId = pathSegments[videoSegmentIndex + 1]
            return if (videoId.startsWith("BV")) {
                AvBvConverter.bv2av(videoId)
            } else {
                videoId.drop(2).toLong()
            }
        }
    }

    fun parseBvidFromUrl(url: String) = parseAidFromUrl(url).toBv()
}

/**
 * 接口常下发 `//www.bilibili.com/...` 这种协议相对地址，或者干脆没有协议。
 *
 * 这类地址直接打开、生成二维码或分享时都不是合法 URL，统一补成 https 绝对地址。
 */
fun String.toHttpsUrl(): String = when {
    isBlank() -> this
    startsWith("//") -> "https:$this"
    startsWith("http://") || startsWith("https://") -> this
    else -> "https://$this"
}
