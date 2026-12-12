package dev.aaa1115910.bv.tv.component

import kotlin.test.Test
import kotlin.test.assertEquals

class ImagePanLimitTest {
    // 电视密度 2.0 时，48dp 的越界余量是 96px
    private val overshoot = 96f

    @Test
    fun `image that fits the viewport cannot be panned`() {
        assertEquals(0f, panLimit(contentLength = 1000f, viewportLength = 1920f, overshoot = overshoot))
        assertEquals(0f, panLimit(contentLength = 1920f, viewportLength = 1920f, overshoot = overshoot))
    }

    @Test
    fun `panning covers the overflowing part plus the overshoot`() {
        // 4000×3000 的图在 1920×1080 屏幕上按 0.36 贴合显示，放大到 2 倍后宽 2880
        val fit = fitScale(4000f, 3000f, 1920f, 1080f)
        val limit = panLimit(4000f * fit * 2f, 1920f, overshoot)

        assertEquals(0.36f, fit, absoluteTolerance = 0.0001f)
        assertEquals(480f + overshoot, limit, absoluteTolerance = 0.01f)
    }

    @Test
    fun `image edge can be pulled inside the viewport by the same amount in every direction`() {
        val viewportWidth = 1920f
        val viewportHeight = 1080f
        // 横向、纵向都超出视口的图片
        val contentWidth = viewportWidth + 300f
        val contentHeight = viewportHeight + 600f

        val limitX = panLimit(contentWidth, viewportWidth, overshoot)
        val limitY = panLimit(contentHeight, viewportHeight, overshoot)

        // 两个方向上平移到极限时露出的背景都是 overshoot
        assertEquals(
            overshoot,
            limitX - contentWidth / 2f + viewportWidth / 2f,
            absoluteTolerance = 0.01f
        )
        assertEquals(
            overshoot,
            limitY - contentHeight / 2f + viewportHeight / 2f,
            absoluteTolerance = 0.01f
        )
    }

    @Test
    fun `small image keeps its own size`() {
        assertEquals(1f, fitScale(600f, 600f, 1920f, 1080f))
    }

    @Test
    fun `unknown image size is not scaled`() {
        assertEquals(1f, fitScale(0f, 0f, 1920f, 1080f))
    }
}
