package dev.aaa1115910.bv.tv.component.videocard

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class SmallVideoCardHeightTest {
    @Test
    fun `video card height is derived from its column width`() {
        assertEquals(
            217.5.dp,
            smallVideoCardHeight(columnWidth = 210.dp)
        )
    }
}
