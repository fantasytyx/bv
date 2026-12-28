package dev.aaa1115910.bv.tv.component

import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ImageDecodeSizeTest {
    private val screen = IntSize(1920, 1080)

    private fun assertWithinScreenSize(width: Int, height: Int) {
        assertTrue(
            width.toLong() * height <= screen.width.toLong() * screen.height,
            "decoded bitmap $width x $height exceeds one screen worth of pixels"
        )
    }

    @Test
    fun `huge photo is decoded within one screen worth of pixels`() {
        val size = decodeImageSize(width = 8000, height = 4000, screen = screen)

        assertWithinScreenSize(size.width, size.height)
        assertEquals(2f, size.width.toFloat() / size.height, absoluteTolerance = 0.01f)
    }

    @Test
    fun `small picture keeps its own size`() {
        val size = decodeImageSize(width = 600, height = 600, screen = screen)

        assertEquals(600, size.width)
        assertEquals(600, size.height)
    }

    @Test
    fun `long screenshot is bounded but keeps its shape`() {
        val size = decodeImageSize(width = 1080, height = 20000, screen = screen)

        assertWithinScreenSize(size.width, size.height)
        assertEquals(1080f / 20000, size.width.toFloat() / size.height, absoluteTolerance = 0.001f)
    }

    @Test
    fun `unknown picture size falls back to the screen size`() {
        val size = decodeImageSize(width = 0, height = 0, screen = screen)

        assertEquals(1920, size.width)
        assertEquals(1080, size.height)
    }

    @Test
    fun `decoded longest side is capped at 4096`() {
        val size = limitDecodeLongestSide(IntSize(420, 4320))

        assertEquals(IntSize(398, 4096), size)
    }
}
