package dev.aaa1115910.bv.util

import kotlin.test.Test
import kotlin.test.assertEquals

class LiveRetryBackoffTest {

    @Test
    fun `starts at the shortest interval and repeats it once`() {
        val backoff = LiveRetryBackoff()
        assertEquals(2_000, backoff.currentDelayMs)
        backoff.onAttempt()
        assertEquals(2_000, backoff.currentDelayMs)
        backoff.onAttempt()
        assertEquals(4_000, backoff.currentDelayMs)
    }

    @Test
    fun `delay grows and stays capped`() {
        val backoff = LiveRetryBackoff()
        repeat(20) { backoff.onAttempt() }
        assertEquals(30_000, backoff.currentDelayMs)
    }

    @Test
    fun `reset restores the shortest interval`() {
        val backoff = LiveRetryBackoff()
        repeat(4) { backoff.onAttempt() }
        backoff.reset()
        assertEquals(2_000, backoff.currentDelayMs)
    }

    @Test
    fun `reading the delay does not consume an attempt`() {
        val backoff = LiveRetryBackoff()
        repeat(3) { backoff.currentDelayMs }
        assertEquals(2_000, backoff.currentDelayMs)
    }

    @Test
    fun `single element schedule never overflows`() {
        val backoff = LiveRetryBackoff(listOf(1_000))
        repeat(5) { backoff.onAttempt() }
        assertEquals(1_000, backoff.currentDelayMs)
    }
}
