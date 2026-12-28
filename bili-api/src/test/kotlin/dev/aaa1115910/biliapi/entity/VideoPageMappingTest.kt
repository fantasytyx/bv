package dev.aaa1115910.biliapi.entity

import bilibili.app.archive.v1.Page
import dev.aaa1115910.biliapi.entity.video.VideoPage
import dev.aaa1115910.biliapi.http.BiliHttpClient
import dev.aaa1115910.biliapi.http.entity.video.VideoPage as HttpVideoPage
import bilibili.app.archive.v1.Dimension as ProtoDimension
import kotlin.test.Test
import kotlin.test.assertEquals

class VideoPageMappingTest {
    @Test
    fun `http video page parses first frame as cover`() {
        val raw = """
        {
          "cid": 44828657331,
          "page": 2,
          "from": "vupload",
          "part": "2. 悄悄的告诉你",
          "duration": 272,
          "vid": "",
          "weblink": "",
          "dimension": {"width": 1920, "height": 1080, "rotate": 0},
          "first_frame": "http://i1.hdslb.com/bfs/storyff/cover_firsti.jpg"
        }
        """.trimIndent()

        val page = BiliHttpClient.json.decodeFromString<HttpVideoPage>(raw)

        assertEquals("http://i1.hdslb.com/bfs/storyff/cover_firsti.jpg", page.firstFrame)
        assertEquals("http://i1.hdslb.com/bfs/storyff/cover_firsti.jpg", VideoPage.fromVideoPage(page).cover)
    }

    @Test
    fun `missing first frame maps to empty cover`() {
        val page = HttpVideoPage(
            cid = 1,
            page = 1,
            from = "vupload",
            part = "p1",
            duration = 10,
            vid = "",
            weblink = "",
            dimension = dev.aaa1115910.biliapi.http.entity.video.Dimension(1920, 1080, 0)
        )

        assertEquals("", VideoPage.fromVideoPage(page).cover)
    }

    @Test
    fun `grpc archive page maps first frame to cover`() {
        val page = Page.newBuilder()
            .setCid(1)
            .setPage(1)
            .setPart("p1")
            .setDuration(10)
            .setDimension(ProtoDimension.newBuilder().setWidth(1920).setHeight(1080))
            .setFirstFrame("http://i1.hdslb.com/bfs/storyff/grpc_firsti.jpg")
            .build()

        assertEquals("http://i1.hdslb.com/bfs/storyff/grpc_firsti.jpg", VideoPage.fromPage(page).cover)
    }
}
