package dev.aaa1115910.biliapi.entity.search

import dev.aaa1115910.biliapi.repositories.SearchType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchAggregateTest {
    @Test
    fun `parses each aggregate module independently`() {
        val raw = """
        {
          "page": 1,
          "pagesize": 20,
          "pageinfo": { "video": { "numResults": 40, "pages": 2, "total": 40 } },
          "result": [
            { "result_type": "tips", "data": [] },
            { "result_type": "media_ft", "data": [
              { "season_id": 318350, "title": "2026跨年晚会", "cover": "//i0.hdslb.com/bangumi.jpg", "media_score": { "score": 9.6 } }
            ] },
            { "result_type": "media_bangumi", "data": [
              { "season_id": 1001, "title": "番剧", "cover": "//i0.hdslb.com/anime.jpg", "media_score": { "score": 8.1 } }
            ] },
            { "result_type": "bili_user", "data": [
              { "mid": 401742377, "uname": "测试UP", "usign": "签名", "fans": 21047818, "upic": "//i0.hdslb.com/face.jpg",
                "res": [
                  { "aid": 999, "bvid": "BV1User", "title": "UP投稿", "pic": "//i0.hdslb.com/user-video.jpg",
                    "duration": "1:02", "play": "12345", "dm": "67", "pubdate": 1700000000 }
                ]
              }
            ] },
            { "result_type": "live_room", "data": [
              { "roomid": 21738461, "uid": 489412051, "title": "直播标题", "uname": "主播", "uface": "//i0.hdslb.com/uface.jpg",
                "online": 321066996, "cover": "//i0.hdslb.com/live-cover.jpg", "user_cover": "//i0.hdslb.com/user-cover.jpg",
                "live_status": 1, "cate_name": "跨年晚会",
                "watched_show": { "switch": false, "num": 321066996, "text_small": "3.2亿", "text_large": "3.2亿人看过" }
              }
            ] },
            { "result_type": "video", "data": [
              { "aid": 111868918, "bvid": "BV1Video", "title": "综合视频", "pic": "//i0.hdslb.com/video.jpg",
                "author": "官方", "mid": 100, "upic": "//i0.hdslb.com/up.jpg", "duration": "03:12",
                "play": 2255050, "danmaku": 11018, "pubdate": 1798603200, "type": "video" },
              { "aid": 111868918, "bvid": "BV1Video", "title": "重复视频", "pic": "//i0.hdslb.com/video.jpg",
                "author": "官方", "duration": "3:12", "play": 1, "danmaku": 0, "pubdate": 1798603200, "type": "video" },
              { "aid": 0, "title": "跳过直播", "type": "live_room" },
              { "aid": 222, "title": "跳过课堂", "type": "ketang" }
            ] },
            { "result_type": "broken", "data": "not-an-array" },
            "not-an-object"
          ]
        }
        """.trimIndent()

        val result = parseSearchAggregate(Json.parseToJsonElement(raw).jsonObject)

        assertEquals(1, result.videos.size)
        val video = result.videos.single()
        assertEquals(111868918L, video.aid)
        assertEquals("https://i0.hdslb.com/video.jpg", video.cover)
        assertEquals(192, video.duration)
        assertEquals(2255050L, video.play)
        assertEquals(11018, video.danmaku)

        assertEquals(2, result.pgcs.size)
        val pgc = result.pgcs.first { it.seasonId == 318350 }
        assertEquals(318350, pgc.seasonId)
        assertEquals(9.6f, pgc.star)
        assertEquals("https://i0.hdslb.com/bangumi.jpg", pgc.cover)
        assertEquals(SearchType.MediaFt, pgc.type)
        assertEquals(SearchType.MediaBangumi, result.pgcs.first { it.seasonId == 1001 }.type)

        val user = result.users.single()
        assertEquals(401742377L, user.mid)
        assertEquals("测试UP", user.name)
        assertEquals("https://i0.hdslb.com/face.jpg", user.avatar)
        val recentVideo = user.recentVideos.single()
        assertEquals("测试UP", recentVideo.author)
        assertEquals(401742377L, recentVideo.mid)
        assertEquals("https://i0.hdslb.com/face.jpg", recentVideo.face)
        assertEquals(62, recentVideo.duration)
        assertEquals(12345L, recentVideo.play)
        assertEquals(67, recentVideo.danmaku)

        val liveRoom = result.liveRooms.single()
        assertEquals(21738461L, liveRoom.roomId)
        assertEquals("https://i0.hdslb.com/user-cover.jpg", liveRoom.userCover)
        assertEquals("https://i0.hdslb.com/live-cover.jpg", liveRoom.cover)
        assertEquals("https://i0.hdslb.com/uface.jpg", liveRoom.face)
        assertTrue(liveRoom.liveStatus)
        assertEquals(2, result.page.nextPageForWeb)
        assertEquals(20, result.pageSize)
        assertEquals(true, result.hasMore)
    }

    @Test
    fun `stops paging when aggregate reports no more video pages`() {
        val raw = """
        {
          "page": 1,
          "pagesize": 20,
          "pageinfo": { "video": { "pages": 1 } },
          "result": [
            { "result_type": "bili_user", "data": [
              { "mid": 1, "uname": "UP", "upic": "//face", "res": [] }
            ] },
            { "result_type": "video", "data": [
              { "aid": 1, "bvid": "BV1", "title": "视频", "pic": "//pic", "duration": "", "play": 0, "danmaku": 0, "pubdate": 0 }
            ] }
          ]
        }
        """.trimIndent()

        val result = parseSearchAggregate(Json.parseToJsonElement(raw).jsonObject)

        assertEquals(1, result.users.size)
        assertEquals(1, result.videos.size)
        assertEquals(false, result.hasMore)
    }
}
