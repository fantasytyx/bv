package dev.aaa1115910.bv.tv.util

import dev.aaa1115910.bv.tv.component.DynamicsTopNavItem
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * 首页「动态」二级 tab 的顺序与显隐：保存的是枚举 ordinal，负数表示隐藏。
 * 与 UGC/PGC 不同，这里必须至少保留一个可见项——全隐藏时保留排序最靠前的一项。
 */
class DynamicsNavItemsOrderTest {

    @Test
    fun `blank order shows both tabs in enum order`() {
        assertEquals(
            listOf(DynamicsTopNavItem.Video, DynamicsTopNavItem.All),
            parseDynamicsNavItemsOrder("")
        )
    }

    @Test
    fun `saved order is respected`() {
        assertEquals(
            listOf(DynamicsTopNavItem.All, DynamicsTopNavItem.Video),
            parseDynamicsNavItemsOrder("1,0")
        )
    }

    @Test
    fun `hidden tab is filtered out`() {
        assertEquals(
            listOf(DynamicsTopNavItem.All),
            parseDynamicsNavItemsOrder("-0,1")
        )
        assertEquals(
            listOf(DynamicsTopNavItem.Video),
            parseDynamicsNavItemsOrder("0,-1")
        )
    }

    @Test
    fun `hiding every tab keeps the first one in saved order`() {
        assertEquals(
            listOf(DynamicsTopNavItem.Video),
            parseDynamicsNavItemsOrder("-0,-1")
        )
        assertEquals(
            listOf(DynamicsTopNavItem.All),
            parseDynamicsNavItemsOrder("-1,-0")
        )
    }

    @Test
    fun `unknown ordinals are ignored`() {
        assertEquals(
            listOf(DynamicsTopNavItem.Video, DynamicsTopNavItem.All),
            parseDynamicsNavItemsOrder("7,0,x,1")
        )
    }
}
