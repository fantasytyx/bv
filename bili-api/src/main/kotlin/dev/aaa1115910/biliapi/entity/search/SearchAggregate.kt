package dev.aaa1115910.biliapi.entity.search

import dev.aaa1115910.biliapi.repositories.SearchType
import dev.aaa1115910.biliapi.repositories.SearchTypePage
import dev.aaa1115910.biliapi.repositories.SearchTypeResult
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

/** Parse each optional module independently: a malformed promotion must not hide search results. */
fun parseSearchAggregate(data: JsonObject): SearchTypeResult {
    val videos = mutableListOf<SearchTypeResult.Video>()
    val users = mutableListOf<SearchTypeResult.User>()
    val pgcs = mutableListOf<SearchTypeResult.Pgc>()
    val liveRooms = mutableListOf<SearchTypeResult.LiveRoom>()
    data.array("result").forEach { module ->
        val block = module as? JsonObject ?: return@forEach
        val resultType = block.text("result_type")
        block.array("data").forEach itemLoop@{ element ->
            val item = element as? JsonObject ?: return@itemLoop
            when (resultType) {
                "video" -> parseAggregateVideo(item)?.let(videos::add)
                "bili_user" -> item.number("mid").takeIf { it > 0 }?.let { mid ->
                    val name = item.text("uname")
                    val avatar = imageUrl(item.text("upic"))
                    users.add(
                        SearchTypeResult.User(
                            mid = mid,
                            name = name,
                            avatar = avatar,
                            sign = item.text("usign"),
                            recentVideos = item.array("res").mapNotNull { element ->
                                (element as? JsonObject)?.let(::parseAggregateVideo)?.copy(
                                    author = name,
                                    mid = mid,
                                    face = avatar
                                )
                            }
                        )
                    )
                }
                "media_bangumi", "media_ft" -> item.number("season_id")
                    .takeIf { it in 1..Int.MAX_VALUE }
                    ?.let { id ->
                        pgcs.add(
                            SearchTypeResult.Pgc(
                                title = item.text("title"),
                                cover = imageUrl(item.text("cover")),
                                star = (item["media_score"] as? JsonObject)
                                    ?.text("score")
                                    ?.toFloatOrNull() ?: 0f,
                                seasonId = id.toInt(),
                                type = if (resultType == "media_bangumi") SearchType.MediaBangumi else SearchType.MediaFt
                            )
                        )
                    }
                "live_room" -> parseAggregateLiveRoom(item)?.let(liveRooms::add)
            }
        }
    }
    val page = data.number("page").toInt().coerceAtLeast(1)
    val videoPages = (((data["pageinfo"] as? JsonObject)?.get("video") as? JsonObject)
        ?.get("pages") as? JsonPrimitive)?.intOrNull?.takeIf { it >= 0 }
    return SearchTypeResult(
        videos = videos.distinctBy { it.aid },
        pgcs = pgcs.distinctBy { it.seasonId },
        users = users.distinctBy { it.mid },
        liveRooms = liveRooms.distinctBy { it.roomId },
        page = SearchTypePage(nextPageForWeb = page + 1),
        pageSize = data.number("pagesize").toInt().takeIf { it > 0 } ?: 20,
        // A short aggregate first page does not imply a short video-only continuation.
        hasMore = videoPages?.let { it > page } ?: videos.isNotEmpty()
    )
}

private fun parseAggregateVideo(item: JsonObject): SearchTypeResult.Video? {
    val aid = item.number("aid").takeIf { it > 0 } ?: return null
    if (item.text("type") in setOf("live_room", "ketang")) return null
    val duration = item.text("duration")
        .split(':')
        .fold(0L) { sum, part -> sum * 60 + (part.toLongOrNull() ?: 0) }
    val danmaku = item.number("danmaku").takeIf { it > 0 } ?: item.number("dm")
    val pubTime = item.number("pubdate").takeIf { it > 0 } ?: item.number("senddate")
    return SearchTypeResult.Video(
        aid = aid,
        bvid = item.text("bvid"),
        title = item.text("title"),
        cover = imageUrl(item.text("pic")),
        author = item.text("author"),
        duration = duration.coerceIn(0, Int.MAX_VALUE.toLong()).toInt(),
        play = item.number("play"),
        danmaku = danmaku.coerceIn(0, Int.MAX_VALUE.toLong()).toInt(),
        pubTime = pubTime.coerceIn(0, Int.MAX_VALUE.toLong()).toInt(),
        pubDate = pubTime.coerceIn(0, Int.MAX_VALUE.toLong()).toInt(),
        mid = item.number("mid"),
        face = imageUrl(item.text("upic"))
    )
}

private fun parseAggregateLiveRoom(item: JsonObject): SearchTypeResult.LiveRoom? {
    val roomId = item.number("roomid").takeIf { it > 0 } ?: item.number("room_id")
    if (roomId <= 0) return null
    return SearchTypeResult.LiveRoom(
        roomId = roomId,
        title = item.text("title"),
        cover = imageUrl(item.text("cover")),
        userCover = imageUrl(item.text("user_cover")),
        uid = item.number("uid"),
        uname = item.text("uname"),
        face = imageUrl(item.text("uface")),
        online = item.number("online").coerceIn(0, Int.MAX_VALUE.toLong()).toInt(),
        liveStatus = item.number("live_status") == 1L,
        areaName = item.text("cate_name").ifBlank { null }
    )
}

private fun JsonObject.text(key: String): String =
    (this[key] as? JsonPrimitive)?.contentOrNull.orEmpty()

private fun JsonObject.number(key: String): Long =
    text(key).toLongOrNull() ?: text(key).toDoubleOrNull()?.toLong() ?: 0

private fun JsonObject.array(key: String): JsonArray =
    this[key] as? JsonArray ?: JsonArray(emptyList())

private fun imageUrl(url: String): String =
    if (url.startsWith("//")) "https:$url" else url

fun SearchTypeResult.SearchTypeResultItem.searchKey(): String = when (this) {
    is SearchTypeResult.Video -> "video:$aid"
    is SearchTypeResult.User -> "user:$mid"
    is SearchTypeResult.Pgc -> "pgc:$seasonId"
    is SearchTypeResult.LiveRoom -> "live:$roomId"
    else -> error("Unknown search result")
}
