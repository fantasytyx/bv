package dev.aaa1115910.bv.player.danmaku

import kotlin.test.Test
import kotlin.test.assertEquals

class DanmakuDurationTest {

    @Test
    fun `rolling duration follows official width bands`() {
        assertEquals(4_500, DanmakuEngine.officialRollingDurationMs(557.9f))
        assertEquals(7_100, DanmakuEngine.officialRollingDurationMs(558f))
        assertEquals(7_100, DanmakuEngine.officialRollingDurationMs(800f))
        assertEquals(7_100, DanmakuEngine.officialRollingDurationMs(888f))
        assertEquals(8_100, DanmakuEngine.officialRollingDurationMs(888.1f))
        assertEquals(8_100, DanmakuEngine.officialRollingDurationMs(960f))
        assertEquals(8_100, DanmakuEngine.officialRollingDurationMs(1082f))
        assertEquals(9_100, DanmakuEngine.officialRollingDurationMs(1083f))
        assertEquals(9_100, DanmakuEngine.officialRollingDurationMs(1108f))
        assertEquals(9_100, DanmakuEngine.officialRollingDurationMs(1246f))
        assertEquals(10_100, DanmakuEngine.officialRollingDurationMs(1247f))
        assertEquals(10_100, DanmakuEngine.officialRollingDurationMs(1452f))
        assertEquals(11_100, DanmakuEngine.officialRollingDurationMs(1453f))
        assertEquals(11_100, DanmakuEngine.officialRollingDurationMs(1744f))
        assertEquals(13_100, DanmakuEngine.officialRollingDurationMs(1745f))
        assertEquals(13_100, DanmakuEngine.officialRollingDurationMs(2314f))
        assertEquals(14_100, DanmakuEngine.officialRollingDurationMs(2315f))
        assertEquals(14_100, DanmakuEngine.officialRollingDurationMs(2560f))
        assertEquals(16_100, DanmakuEngine.officialRollingDurationMs(2561f))
        assertEquals(17_100, DanmakuEngine.officialRollingDurationMs(3060f))
    }

    @Test
    fun `fixed duration stays longer for smaller fonts`() {
        // bv 默认字号（25 号、125% 缩放）对齐官方默认档位
        assertEquals(4_500, DanmakuEngine.fixedDanmakuDurationMs(1.25f))
        assertEquals(4_500, DanmakuEngine.fixedDanmakuDurationMs(2f))
        assertEquals(5_625, DanmakuEngine.fixedDanmakuDurationMs(1f))
        assertEquals(6_250, DanmakuEngine.fixedDanmakuDurationMs(0.9f))
        assertEquals(11_250, DanmakuEngine.fixedDanmakuDurationMs(0.5f))
        assertEquals(20_000, DanmakuEngine.fixedDanmakuDurationMs(0.25f))
        assertEquals(4_500, DanmakuEngine.fixedDanmakuDurationMs(Float.NaN))
    }
}
