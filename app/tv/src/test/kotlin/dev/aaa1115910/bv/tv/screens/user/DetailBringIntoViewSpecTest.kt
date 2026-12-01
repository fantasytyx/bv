package dev.aaa1115910.bv.tv.screens.user

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * [DetailBringIntoViewSpec] 只按需补最小滚动：宫格里的一张图要完整露出来，长文/长图交给上下键。
 */
@OptIn(ExperimentalFoundationApi::class)
class DetailBringIntoViewSpecTest {
    private val defaultDistance = 600f
    private val spec = DetailBringIntoViewSpec(object : BringIntoViewSpec {
        override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float) =
            defaultDistance
    })

    @Test
    fun `content already fully visible is not scrolled`() {
        assertEquals(0f, spec.calculateScrollDistance(offset = 100f, size = 400f, containerSize = 1080f))
    }

    @Test
    fun `short content hidden at the bottom scrolls just enough`() {
        // 顶部在 780，高 400，视口 1080：只差最下面 100px
        assertEquals(100f, spec.calculateScrollDistance(offset = 780f, size = 400f, containerSize = 1080f))
    }

    @Test
    fun `short content hidden at the top scrolls back by its hidden part`() {
        assertEquals(-60f, spec.calculateScrollDistance(offset = -60f, size = 400f, containerSize = 1080f))
    }

    @Test
    fun `content taller than the viewport is left to the arrow keys`() {
        assertEquals(0f, spec.calculateScrollDistance(offset = 200f, size = 2000f, containerSize = 1080f))
    }

    @Test
    fun `content entirely outside falls back to the default spec`() {
        assertEquals(
            defaultDistance,
            spec.calculateScrollDistance(offset = 1200f, size = 400f, containerSize = 1080f)
        )
        assertEquals(
            defaultDistance,
            spec.calculateScrollDistance(offset = -400f, size = 400f, containerSize = 1080f)
        )
    }
}
