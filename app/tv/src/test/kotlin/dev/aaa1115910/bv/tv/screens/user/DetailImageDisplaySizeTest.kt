package dev.aaa1115910.bv.tv.screens.user

import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DetailImageDisplaySizeTest {
    private val tallWidth = 1080
    private val tallHeight = 11119
    private val viewportHeight = 1080
    private val availableWidth = 1728

    @Test
    fun `ultra tall image keeps readable width and is capped at four screens tall`() {
        val size = detailImageDisplaySize(
            width = tallWidth,
            height = tallHeight,
            availableWidth = availableWidth,
            viewportHeight = viewportHeight
        )

        assertEquals(IntSize(420, 4320), size)
    }

    @Test
    fun `ultra tall image on 4k viewport is capped at four screens tall`() {
        val size = detailImageDisplaySize(
            width = tallWidth,
            height = tallHeight,
            availableWidth = 3648,
            viewportHeight = 2160
        )

        assertEquals(IntSize(839, 8640), size)
    }

    @Test
    fun `portrait screenshot fits inside one screen`() {
        val size = detailImageDisplaySize(
            width = 1080,
            height = 1920,
            availableWidth = availableWidth,
            viewportHeight = viewportHeight
        )

        assertEquals(IntSize(547, 972), size)
    }

    @Test
    fun `one to two screenshot fits inside one screen`() {
        val size = detailImageDisplaySize(
            width = 1080,
            height = 2160,
            availableWidth = availableWidth,
            viewportHeight = viewportHeight
        )

        assertEquals(IntSize(486, 972), size)
    }

    @Test
    fun `twenty to nine phone screenshot fills one screen height with floor width`() {
        val size = detailImageDisplaySize(
            width = 1080,
            height = 2400,
            availableWidth = availableWidth,
            viewportHeight = viewportHeight
        )

        assertEquals(IntSize(486, 1080), size)
    }

    @Test
    fun `landscape panorama is limited by available width`() {
        val size = detailImageDisplaySize(
            width = 4000,
            height = 800,
            availableWidth = availableWidth,
            viewportHeight = viewportHeight
        )

        assertEquals(IntSize(1728, 346), size)
    }

    @Test
    fun `landscape photo fits inside one screen`() {
        val size = detailImageDisplaySize(
            width = 4000,
            height = 3000,
            availableWidth = availableWidth,
            viewportHeight = viewportHeight
        )

        assertEquals(IntSize(1296, 972), size)
    }

    @Test
    fun `small picture keeps its own size`() {
        val size = detailImageDisplaySize(
            width = 600,
            height = 400,
            availableWidth = availableWidth,
            viewportHeight = viewportHeight
        )

        assertEquals(IntSize(600, 400), size)
    }

    @Test
    fun `narrow natural image is not upscaled`() {
        val size = detailImageDisplaySize(
            width = 300,
            height = 4000,
            availableWidth = availableWidth,
            viewportHeight = viewportHeight
        )

        assertEquals(IntSize(300, 4000), size)
    }

    @Test
    fun `unknown size or empty viewport falls back to caller`() {
        assertNull(
            detailImageDisplaySize(
                width = 0,
                height = 0,
                availableWidth = availableWidth,
                viewportHeight = viewportHeight
            )
        )
        assertNull(
            detailImageDisplaySize(
                width = tallWidth,
                height = tallHeight,
                availableWidth = availableWidth,
                viewportHeight = 0
            )
        )
    }
}
