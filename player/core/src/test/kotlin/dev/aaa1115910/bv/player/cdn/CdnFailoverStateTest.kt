package dev.aaa1115910.bv.player.cdn

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CdnFailoverStateTest {
    private val candidates = listOf(
        "https://upos-sz-mirroraliov.bilivideo.com/a.m4s",
        "https://upos-sz-mirrorcosov.bilivideo.com/a.m4s",
        "https://upos-sz-mirrorhw.bilivideo.com/a.m4s",
    )

    @Test
    fun `describeActive reports index and host`() {
        assertEquals("[1/3] upos-sz-mirroraliov.bilivideo.com", CdnFailoverState(candidates).describeActive())
    }

    @Test
    fun `advanceToNext rotates to the next candidate`() {
        val state = CdnFailoverState(candidates)
        assertTrue(state.advanceToNext())
        assertEquals(1, state.preferredIndex)
        assertEquals("[2/3] upos-sz-mirrorcosov.bilivideo.com", state.describeActive())
    }

    @Test
    fun `advanceToNext wraps around`() {
        val state = CdnFailoverState(candidates)
        repeat(3) { assertTrue(state.advanceToNext()) }
        assertEquals(0, state.preferredIndex)
    }

    @Test
    fun `advanceToNext is a no-op with a single candidate`() {
        val state = CdnFailoverState(listOf(candidates[0]))
        assertFalse(state.advanceToNext())
        assertEquals(0, state.preferredIndex)
    }

    @Test
    fun `blank candidates are dropped and empty state has no description`() {
        assertEquals(1, CdnFailoverState(listOf(" ", candidates[0])).candidates.size)
        assertNull(CdnFailoverState(emptyList()).describeActive())
    }
}
