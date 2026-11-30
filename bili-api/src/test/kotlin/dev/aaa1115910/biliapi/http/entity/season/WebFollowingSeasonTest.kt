package dev.aaa1115910.biliapi.http.entity.season

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WebFollowingSeasonTest {
    /** 与 [dev.aaa1115910.biliapi.http.BiliHttpClient.json] 一致的解码配置 */
    private val json = Json {
        coerceInputValues = true
        ignoreUnknownKeys = true
    }

    @Test
    fun `section without episode ids can be decoded`() {
        val section = Json.decodeFromString<WebFollowingSeason.Section>(
            """
            {
              "copyright": "",
              "limit_group": 0,
              "season_id": 1,
              "section_id": 1,
              "watch_platform": 0
            }
            """.trimIndent()
        )

        assertTrue(section.episodeIds.isEmpty())
    }

    @Test
    fun `comic drama with empty badge info can be decoded`() {
        val season = json.decodeFromString<WebFollowingSeason>(comicDramaJson)

        assertEquals(342056, season.seasonId)
        assertEquals("漫剧", season.seasonTypeName)
        assertEquals("", season.badgeInfo.bgColor)
    }

    @Test
    fun `comic drama without badge info can be decoded`() {
        val season = json.decodeFromString<WebFollowingSeason>(
            comicDramaJson.replace("\"badge_info\": {},", "")
        )

        assertEquals(342056, season.seasonId)
    }

    /**
     * 取自真实追番列表的漫剧条目，只删掉了与解码无关的未知字段。
     * 漫剧条目的 `badge_info` 是空对象，其他类型会带完整的 badge 信息。
     */
    private val comicDramaJson = """
        {
          "season_id": 342056,
          "media_id": 506500884,
          "season_type": 12,
          "season_type_name": "漫剧",
          "title": "那年那兔那些事儿长征篇",
          "cover": "https://i0.hdslb.com/bfs/bangumi/image/4b9436b43001b9476d5decc3a858e87bbf860954.jpg",
          "total_count": 12,
          "is_finish": 1,
          "is_started": 1,
          "is_play": 1,
          "badge": "",
          "badge_type": 0,
          "rights": {
            "is_selection": 1,
            "selection_style": 1,
            "is_rcmd": 1
          },
          "stat": {
            "follow": 5476589,
            "view": 735613,
            "danmaku": 3777,
            "reply": 1475,
            "coin": 12598,
            "series_follow": 5517159,
            "series_view": 1026433780,
            "likes": 29979,
            "favorite": 6425
          },
          "new_ep": {
            "id": 7225178,
            "index_show": "全12话",
            "cover": "http://i0.hdslb.com/bfs/archive/5934edf85371341cc952f85663c93581b7136385.jpg",
            "title": "12",
            "long_title": "保卫中华",
            "pub_time": "2026-10-27 12:00:11",
            "duration": 491000
          },
          "square_cover": "https://i0.hdslb.com/bfs/bangumi/image/2470f8374769eac4919d4a4d2823cac4aa397a7e.png",
          "season_status": 2,
          "season_title": "长征篇",
          "badge_ep": "",
          "media_attr": 0,
          "season_attr": 512,
          "evaluate": "",
          "areas": [
            {
              "name": "中国大陆"
            }
          ],
          "subtitle": "诠释长征精神",
          "first_ep": 0,
          "can_watch": 1,
          "series": {
            "series_id": 1135,
            "title": "那年那兔那些事儿",
            "season_count": 8,
            "new_season_id": 342056,
            "series_ord": 10,
            "area_owner": 1
          },
          "publish": {
            "pub_time": "2026-10-27 00:00:01",
            "pub_time_show": "10月27日00:00",
            "release_date": "2026-10-27",
            "release_date_show": "2026年10月27日"
          },
          "mode": 2,
          "section": [
            {
              "section_id": 706767,
              "season_id": 342056,
              "limit_group": 317,
              "watch_platform": 31,
              "copyright": "bilibili",
              "ban_area_show": 1,
              "season_type": 12
            }
          ],
          "url": "https://www.bilibili.com/bangumi/play/ss342056",
          "badge_info": {},
          "first_ep_info": {
            "id": 7225167,
            "cover": "http://i0.hdslb.com/bfs/archive/5934edf85371341cc952f85663c93581b7136385.jpg",
            "title": "1",
            "long_title": "星火燎原",
            "pub_time": "2026-10-27 12:00:06",
            "duration": 434000
          },
          "short_url": "https://b23.tv/ss342056",
          "season_version": "tv",
          "viewable_crowd_type": 18,
          "producers": [
            {
              "mid": 513412515,
              "type": 1,
              "is_contribute": 1,
              "title": "出品"
            }
          ],
          "summary": "",
          "follow_status": 2,
          "is_new": 0,
          "progress": "",
          "both_follow": false
        }
    """.trimIndent()
}
