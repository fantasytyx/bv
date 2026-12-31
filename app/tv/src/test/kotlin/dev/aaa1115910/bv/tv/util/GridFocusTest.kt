package dev.aaa1115910.bv.tv.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GridFocusTest {
    private fun box(index: Int, top: Int, height: Int = 276, left: Int = 0, width: Int = 300) =
        GridItemBox(
            index = index,
            left = left,
            top = top,
            right = left + width,
            bottom = top + height
        )
    @Test
    fun `focus can move down from last content row to a focusable footer`() {
        val columns = 4
        val contentCount = 13
        val itemCount = gridFocusItemCount(
            contentItemCount = contentCount,
            footerFocusable = true,
            columnCount = columns
        )

        assertFalse(
            shouldBlockDownFocusExit(
                currentIndex = 12,
                itemCount = itemCount,
                columnCount = columns
            )
        )
    }

    @Test
    fun `focus remains in grid when no footer is focusable`() {
        val columns = 4
        val itemCount = gridFocusItemCount(
            contentItemCount = 13,
            footerFocusable = false,
            columnCount = columns
        )

        assertTrue(
            shouldBlockDownFocusExit(
                currentIndex = 12,
                itemCount = itemCount,
                columnCount = columns
            )
        )
    }

    @Test
    fun `focus can move from archive heading to retry when archive list is empty`() {
        val columns = 4
        val itemCount = gridFocusItemCount(
            contentItemCount = 0,
            footerFocusable = true,
            columnCount = columns,
            leadingItemCount = 1
        )

        assertFalse(
            shouldBlockDownFocusExit(
                currentIndex = 0,
                itemCount = itemCount,
                columnCount = columns
            )
        )
    }

    @Test
    fun `focus can move down inside a partially filled last row`() {
        // 10 个条目、3 列：最后一行只有 index 9，从 index 8 往下应该还能到 9
        assertFalse(
            shouldBlockDownFocusExit(
                currentIndex = 8,
                itemCount = 10,
                columnCount = 3
            )
        )
        assertTrue(
            shouldBlockDownFocusExit(
                currentIndex = 9,
                itemCount = 10,
                columnCount = 3
            )
        )
    }

    @Test
    fun `focus can move down from the first row of a full last row`() {
        // 12 个条目、4 列：最后一行是 8..11，从 7 往下要能到 8
        assertFalse(
            shouldBlockDownFocusExit(
                currentIndex = 7,
                itemCount = 12,
                columnCount = 4
            )
        )
        assertTrue(
            shouldBlockDownFocusExit(
                currentIndex = 8,
                itemCount = 12,
                columnCount = 4
            )
        )
    }

    @Test
    fun `row spacing is measured from the tallest card bottom of the row`() {
        // 同一行卡片高度不同：按最高卡片底部到下一行 top 量，而不是按 top 差
        assertEquals(
            24,
            gridRowSpacing(
                listOf(
                    box(0, 0, height = 276),
                    box(1, 0, height = 150),
                    box(4, 300, height = 276)
                )
            )
        )
        // 只看得见一行时算不出行间距
        assertNull(gridRowSpacing(listOf(box(0, 0), box(1, 0))))
    }

    @Test
    fun `mixed height rows use the current row height plus the measured spacing`() {
        // 第 2 行有一张 600 高的影视卡（整行行高 600），第 3 行 top = 300 + 600 + 24 = 924。
        // 旧算法拿第一段 top 差 300 当行距 → 估成 600，永远滚不到 924
        val boxes = listOf(
            box(0, 0, height = 276),
            box(4, 300, height = 600),
            box(8, 924, height = 276)
        )
        val rowHeight = boxes.filter { it.top == 300 }.maxOf { it.height }
        val rowPitch = gridRowSpacing(boxes)!! + rowHeight
        assertEquals(624, rowPitch)
        assertEquals(
            25,
            gridRevealDistanceDown(
                currentRowTop = 300,
                currentRowHeight = rowHeight,
                rowPitch = rowPitch,
                viewportEnd = 900
            )
        )
    }

    @Test
    fun `down reveals the next row by the row pitch`() {
        // 下一行 top = 900 + 300 = 1200，视口底 1000：滚 201 刚好露出 1px
        assertEquals(
            201,
            gridRevealDistanceDown(
                currentRowTop = 900,
                currentRowHeight = 276,
                rowPitch = 300,
                viewportEnd = 1000
            )
        )
    }

    @Test
    fun `down falls back to the card height when the pitch is unknown`() {
        // 拿不到行距时先按卡高算，少算的行间距由重试补
        assertEquals(
            177,
            gridRevealDistanceDown(
                currentRowTop = 900,
                currentRowHeight = 276,
                rowPitch = null,
                viewportEnd = 1000
            )
        )
        assertEquals(
            193,
            gridRevealDistanceDown(
                currentRowTop = 900,
                currentRowHeight = 276,
                rowPitch = null,
                viewportEnd = 1000,
                extra = 16
            )
        )
    }

    @Test
    fun `up reveals the previous row by the row pitch`() {
        // 上一行 bottom = 10 - 300 + 276 = -14，滚 15 刚好露出 1px
        assertEquals(
            15,
            gridRevealDistanceUp(
                currentRowTop = 10,
                currentRowHeight = 276,
                rowPitch = 300,
                viewportStart = 0
            )
        )
    }

    @Test
    fun `reveal distance never goes below the minimum step`() {
        // 目标行已经在视口里时不该往回滚
        assertEquals(
            RevealPx,
            gridRevealDistanceDown(
                currentRowTop = 100,
                currentRowHeight = 276,
                rowPitch = 300,
                viewportEnd = 1000
            )
        )
        assertEquals(
            RevealPx,
            gridRevealDistanceUp(
                currentRowTop = 900,
                currentRowHeight = 276,
                rowPitch = 300,
                viewportStart = 0
            )
        )
    }

    @Test
    fun `composed rows above and below are detected by geometry`() {
        val current = box(index = 5, top = 0, height = 276)
        val sameRow = box(index = 4, top = 0, height = 276)
        val nextRow = box(index = 8, top = 300, height = 276)
        val previousRow = box(index = 1, top = -300, height = 276)

        assertFalse(hasGridRowBelow(listOf(current, sameRow), current))
        assertTrue(hasGridRowBelow(listOf(current, sameRow, nextRow), current))
        assertFalse(hasGridRowAbove(listOf(current, sameRow), current))
        assertTrue(hasGridRowAbove(listOf(current, previousRow), current))
    }

    @Test
    fun `a full span status row below counts as the next row`() {
        val lastCard = box(index = 12, top = 800)
        val footer = GridItemBox(
            index = 13,
            left = 0,
            top = 1100,
            right = 1280,
            bottom = 1180
        )

        assertTrue(hasGridRowBelow(listOf(lastCard, footer), lastCard))
    }
}
