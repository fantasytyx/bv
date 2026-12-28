package dev.aaa1115910.bv.tv.component

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FullscreenViewerLongImageTest {
    private val screenWidth = 1920
    private val screenHeight = 1080

    @Test
    fun `tall image is width fit when height is at least twice width`() {
        assertTrue(isWidthFitLongImage(1080, 2160))
        assertTrue(isWidthFitLongImage(1080, 11119))
        assertFalse(isWidthFitLongImage(1080, 2159))
        assertFalse(isWidthFitLongImage(1080, 1920))
        assertFalse(isWidthFitLongImage(1920, 1080))
        assertFalse(isWidthFitLongImage(0, 0))
    }

    @Test
    fun `base scale fits tall image to viewport width`() {
        // 1080×11119：宽度铺满 1920 视口
        assertEquals(
            screenWidth.toFloat() / 1080f,
            viewerBaseScale(1080, 11119, screenWidth.toFloat(), screenHeight.toFloat()),
            absoluteTolerance = 0.0001f
        )
    }

    @Test
    fun `base scale keeps whole-image fit for normal images`() {
        // 9:16 竖图仍按高度适配整图（不超过一屏）
        assertEquals(
            1080f / 1920f,
            viewerBaseScale(1080, 1920, screenWidth.toFloat(), screenHeight.toFloat()),
            absoluteTolerance = 0.0001f
        )
        // 横图按宽度适配，且不放大
        assertEquals(
            1920f / 4000f,
            viewerBaseScale(4000, 800, screenWidth.toFloat(), screenHeight.toFloat()),
            absoluteTolerance = 0.0001f
        )
        assertEquals(
            1f,
            viewerBaseScale(600, 400, screenWidth.toFloat(), screenHeight.toFloat()),
            absoluteTolerance = 0.0001f
        )
    }

    @Test
    fun `wide tall image is split into half-screen tiles with safe decode size`() {
        // 专栏/图文里 3607×9052 的竖图：分片必须按屏幕高度来切，不能按宽图的像素预算切得太矮
        val spec = tallImageTileSpec(3607, 9052, screenWidth.toFloat(), screenHeight.toFloat())

        assertEquals(2, spec.inSampleSize)
        assertEquals(1014, spec.tileSourceHeight)
        assertEquals(1804, spec.decodedWidth)
        assertEquals(507, spec.decodedHeight)
        assertEquals(
            screenHeight / 2f,
            spec.tileSourceHeight * (screenWidth.toFloat() / 3607f),
            absoluteTolerance = 1f
        )
        assertTrue(spec.decodedWidth.toLong() * spec.decodedHeight <= TallImageTileMaxPixels)
    }

    @Test
    fun `narrow tall image uses source resolution tiles`() {
        val spec = tallImageTileSpec(1080, 11119, screenWidth.toFloat(), screenHeight.toFloat())

        assertEquals(1, spec.inSampleSize)
        assertEquals(304, spec.tileSourceHeight)
        assertEquals(1080, spec.decodedWidth)
        assertEquals(304, spec.decodedHeight)
        assertEquals(37, tallImageTileCount(11119, spec.tileSourceHeight))
    }

    @Test
    fun `medium tiled tall image can keep sample size one`() {
        // 2160×5000：1x 采样的单块像素仍在预算内，保持更高清晰度
        val spec = tallImageTileSpec(2160, 5000, screenWidth.toFloat(), screenHeight.toFloat())

        assertEquals(1, spec.inSampleSize)
        assertEquals(608, spec.tileSourceHeight)
        assertEquals(2160, spec.decodedWidth)
        assertEquals(608, spec.decodedHeight)
        assertTrue(spec.decodedWidth.toLong() * spec.decodedHeight <= TallImageTileMaxPixels)
    }

    @Test
    fun `four k viewport keeps half-screen tile height and bounded decode size`() {
        val spec = tallImageTileSpec(3607, 9052, 3840f, 2160f)

        assertEquals(2, spec.inSampleSize)
        assertEquals(1014, spec.tileSourceHeight)
        assertEquals(1804, spec.decodedWidth)
        assertEquals(507, spec.decodedHeight)
        assertEquals(
            2160f / 2f,
            spec.tileSourceHeight * (3840f / 3607f),
            absoluteTolerance = 1f
        )
    }

    @Test
    fun `tile spec always respects texture and pixel budgets`() {
        val viewports = listOf(1920f to 1080f, 3840f to 2160f, 1280f to 720f)
        val widths = listOf(100, 1080, 2160, 3607, 4096, 5000, 8000, 10000)
        for ((viewportWidth, viewportHeight) in viewports) {
            for (sourceWidth in widths) {
                val sourceHeight = sourceWidth * 3
                val spec = tallImageTileSpec(sourceWidth, sourceHeight, viewportWidth, viewportHeight)

                assertTrue(spec.inSampleSize > 0 && spec.inSampleSize and (spec.inSampleSize - 1) == 0)
                assertTrue(spec.tileSourceHeight in 1..sourceHeight)
                assertTrue(spec.decodedWidth <= DecodeMaxLongestSide, "width=$sourceWidth $spec")
                assertTrue(spec.decodedHeight <= DecodeMaxLongestSide, "width=$sourceWidth $spec")
                assertTrue(
                    spec.decodedWidth.toLong() * spec.decodedHeight <= TallImageTileMaxPixels,
                    "width=$sourceWidth $spec exceeds pixel budget"
                )
                val tileCount = tallImageTileCount(sourceHeight, spec.tileSourceHeight)
                assertTrue(tileCount * spec.tileSourceHeight >= sourceHeight)
            }
        }
    }

    @Test
    fun `visible tile range fits into the tile cache for a wide tall image`() {
        val sourceWidth = 3607
        val sourceHeight = 9052
        val spec = tallImageTileSpec(sourceWidth, sourceHeight, screenWidth.toFloat(), screenHeight.toFloat())
        val totalScale = viewerBaseScale(sourceWidth, sourceHeight, screenWidth.toFloat(), screenHeight.toFloat())
        val contentHeight = sourceHeight * totalScale
        val maxOffsetY = (contentHeight - screenHeight) / 2f

        var maxTilesInWindow = 0
        var offsetY = -maxOffsetY
        while (offsetY <= maxOffsetY) {
            val range = visibleTallTileRange(
                sourceHeight = sourceHeight,
                tileSourceHeight = spec.tileSourceHeight,
                viewportHeight = screenHeight.toFloat(),
                totalScale = totalScale,
                offsetY = offsetY,
                overscanPx = screenHeight * TallImageTileOverscanFraction
            )
            if (range != null) {
                maxTilesInWindow = maxOf(maxTilesInWindow, range.last - range.first + 1)
            }
            offsetY += 97f
        }

        assertTrue(maxTilesInWindow in 1..5, "visible window spans $maxTilesInWindow tiles")
        assertTrue(
            TallImageTileMaxPixels.toLong() * 4L * maxTilesInWindow <= TallImageTileCacheBytes,
            "visible tiles $maxTilesInWindow cannot fit in tile cache"
        )
    }

    @Test
    fun `visible tile range starts at the first tile and ends at the last tile`() {
        val sourceHeight = 11119
        val spec = tallImageTileSpec(1080, sourceHeight, screenWidth.toFloat(), screenHeight.toFloat())
        val totalScale = viewerBaseScale(1080, sourceHeight, screenWidth.toFloat(), screenHeight.toFloat())
        val contentHeight = sourceHeight * totalScale
        val topAlignedOffsetY = (contentHeight - screenHeight) / 2f

        val atTop = visibleTallTileRange(
            sourceHeight = sourceHeight,
            tileSourceHeight = spec.tileSourceHeight,
            viewportHeight = screenHeight.toFloat(),
            totalScale = totalScale,
            offsetY = topAlignedOffsetY,
            overscanPx = screenHeight * TallImageTileOverscanFraction
        )
        assertNotNull(atTop)
        assertEquals(0, atTop.first)

        val atBottom = visibleTallTileRange(
            sourceHeight = sourceHeight,
            tileSourceHeight = spec.tileSourceHeight,
            viewportHeight = screenHeight.toFloat(),
            totalScale = totalScale,
            offsetY = -topAlignedOffsetY,
            overscanPx = screenHeight * TallImageTileOverscanFraction
        )
        assertNotNull(atBottom)
        assertEquals(36, atBottom.last)
    }

    @Test
    fun `decode order prioritizes visible tiles then nearest overscan below`() {
        assertEquals(
            listOf(2, 3, 4, 1, 5, 0),
            tallTileDecodeOrder(visible = 2..3, decodeWindow = 0..5)
        )
        assertEquals(
            listOf(2, 3, 4, 5),
            tallTileDecodeOrder(visible = 2..3, decodeWindow = 2..5)
        )
    }

    @Test
    fun `visible tile range is null when viewport is not measured`() {
        assertNull(
            visibleTallTileRange(
                sourceHeight = 11119,
                tileSourceHeight = 304,
                viewportHeight = 0f,
                totalScale = 1.7f,
                offsetY = 0f,
                overscanPx = 0f
            )
        )
    }
}
