package dev.aaa1115910.biliapi.entity.video.season

import dev.aaa1115910.biliapi.http.entity.video.UgcSeason
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UgcSeasonEpisodeMappingTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun episodeJson(redirectUrl: String?): String {
        val redirectField = redirectUrl?.let { ",\"redirect_url\":\"$it\"" } ?: ""
        return """
            {
              "season_id": 9866474,
              "section_id": 11086448,
              "id": 241036538,
              "aid": 117835565113237,
              "cid": 44706368913,
              "title": "谁是BLG的“公认”歌王？",
              "attribute": 0,
              "arc": {
                "aid": 117835565113237,
                "videos": 0,
                "type_id": 0,
                "type_name": "",
                "copyright": 0,
                "pic": "cover",
                "title": "谁是BLG的“公认”歌王？",
                "pubdate": 0,
                "ctime": 0,
                "desc": "",
                "state": 0,
                "duration": 314,
                "rights": {
                  "bp": 0, "elec": 0, "download": 0, "movie": 0, "pay": 0, "hd5": 0,
                  "no_reprint": 0, "autoplay": 0, "ugc_pay": 0, "is_cooperation": 0,
                  "ugc_pay_preview": 0, "arc_pay": 0
                },
                "stat": {},
                "dynamic": "",
                "is_chargeable_season": false,
                "is_blooper": false
                $redirectField
              },
              "page": {
                "cid": 44706368913, "page": 1, "from": "vupload",
                "part": "谁是BLG的“公认”歌王？", "duration": 314, "vid": "", "weblink": "",
                "dimension": {"width": 1920, "height": 1080, "rotate": 0}
              },
              "bvid": "BV1HMUDzSEHZ",
              "pages": []
            }
        """.trimIndent()
    }

    private fun mapEpisode(redirectUrl: String?): Episode {
        val season = json.decodeFromString<UgcSeason>(
            """{"id":1,"title":"合集","cover":"c","mid":1,"intro":"","sign_state":0,"attribute":0,
            "sections":[{"season_id":1,"id":1,"title":"跨晚花絮","type":0,
            "episodes":[${episodeJson(redirectUrl)}]}]}"""
        )
        return Episode.fromEpisode(season.sections.first().episodes.first())
    }

    @Test
    fun `ugc season episode redirects to pgc and keeps epid`() {
        val episode = mapEpisode("https://www.bilibili.com/bangumi/play/ep9256053")

        assertEquals(9256053, episode.epid)
    }

    @Test
    fun `plain ugc season episode has no epid`() {
        assertNull(mapEpisode(null).epid)
    }
}
