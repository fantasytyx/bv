package dev.aaa1115910.bv.player.cdn

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class RangeGuardTest {

    @Test
    fun `no range header always passes`() {
        assertEquals(RangeDecision.Pass, RangeGuard.check(null, 200, null))
        assertEquals(RangeDecision.Pass, RangeGuard.check(" ", 206, "bytes 0-9/100"))
    }

    @Test
    fun `matching 206 start passes`() {
        assertEquals(RangeDecision.Pass, RangeGuard.check("bytes=1234-", 206, "bytes 1234-5678/99999"))
        assertEquals(RangeDecision.Pass, RangeGuard.check("bytes=1234-5678", 206, "bytes 1234-5678/99999"))
        assertEquals(RangeDecision.Pass, RangeGuard.check("bytes=1234-", 206, "bytes 1234-5678/*"))
    }

    @Test
    fun `mismatched 206 start is a mismatch`() {
        val decision = assertIs<RangeDecision.Mismatch>(
            RangeGuard.check("bytes=1234-", 206, "bytes 0-5678/99999")
        )
        assertEquals(1234, decision.requestedStart)
        assertEquals(0, decision.actualStart)
    }

    @Test
    fun `200 means the node ignored range and is unverified`() {
        assertIs<RangeDecision.PassUnverified>(RangeGuard.check("bytes=1234-", 200, null))
    }

    @Test
    fun `206 without usable content range is unverified`() {
        assertIs<RangeDecision.PassUnverified>(RangeGuard.check("bytes=1234-", 206, null))
        assertIs<RangeDecision.PassUnverified>(RangeGuard.check("bytes=1234-", 206, "bytes oops"))
    }

    @Test
    fun `suffix and multi range requests pass untouched`() {
        assertEquals(RangeDecision.Pass, RangeGuard.check("bytes=-500", 206, "bytes 0-499/1000"))
        assertEquals(RangeDecision.Pass, RangeGuard.check("bytes=0-99,200-299", 206, "bytes 0-99/1000"))
    }

    @Test
    fun `non 200 and non 206 responses pass`() {
        assertEquals(RangeDecision.Pass, RangeGuard.check("bytes=1234-", 416, null))
        assertEquals(RangeDecision.Pass, RangeGuard.check("bytes=1234-", 302, null))
    }

    @Test
    fun `request range is parsed case insensitively and tolerates spaces`() {
        assertEquals(
            RangeDecision.Pass,
            RangeGuard.check(" Bytes = 1234- ", 206, " Bytes 1234-5678/99999 ")
        )
    }
}
