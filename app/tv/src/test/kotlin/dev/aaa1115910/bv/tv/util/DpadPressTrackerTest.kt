package dev.aaa1115910.bv.tv.util

import android.view.KeyEvent
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DpadPressTrackerTest {
    private val down = KeyEvent.KEYCODE_DPAD_DOWN
    private val up = KeyEvent.KEYCODE_DPAD_UP

    @Test
    fun `the same press delivered twice is skipped`() {
        val tracker = DpadPressTracker()

        assertFalse(tracker.shouldSkip(down, downTime = 1000L, repeatCount = 0))
        // 同一次按压被重复投递：downTime 完全相同
        assertTrue(tracker.shouldSkip(down, downTime = 1000L, repeatCount = 0))
    }

    @Test
    fun `a redelivery inside the window is skipped`() {
        val tracker = DpadPressTracker()

        assertFalse(tracker.shouldSkip(down, downTime = 1000L, repeatCount = 0))
        assertTrue(
            tracker.shouldSkip(
                down,
                downTime = 1000L + DuplicateDeliveryWindowMs,
                repeatCount = 0
            )
        )
    }

    @Test
    fun `two real presses are both delivered`() {
        val tracker = DpadPressTracker()

        assertFalse(tracker.shouldSkip(down, downTime = 1000L, repeatCount = 0))
        assertFalse(
            tracker.shouldSkip(
                down,
                downTime = 1000L + DuplicateDeliveryWindowMs + 1,
                repeatCount = 0
            )
        )
    }

    @Test
    fun `auto repeat while holding the key is never skipped`() {
        val tracker = DpadPressTracker()

        assertFalse(tracker.shouldSkip(down, downTime = 1000L, repeatCount = 0))
        assertFalse(tracker.shouldSkip(down, downTime = 1000L, repeatCount = 1))
        assertFalse(tracker.shouldSkip(down, downTime = 1000L, repeatCount = 2))
    }

    @Test
    fun `a different key is never treated as a redelivery`() {
        val tracker = DpadPressTracker()

        assertFalse(tracker.shouldSkip(down, downTime = 1000L, repeatCount = 0))
        assertFalse(tracker.shouldSkip(up, downTime = 1000L, repeatCount = 0))
    }

    @Test
    fun `unknown down time is never skipped`() {
        val tracker = DpadPressTracker()

        assertFalse(tracker.shouldSkip(down, downTime = 0L, repeatCount = 0))
        assertFalse(tracker.shouldSkip(down, downTime = 0L, repeatCount = 0))
    }

    @Test
    fun `reset lets the next press through`() {
        val tracker = DpadPressTracker()

        assertFalse(tracker.shouldSkip(down, downTime = 1000L, repeatCount = 0))
        tracker.reset()
        assertFalse(tracker.shouldSkip(down, downTime = 1000L, repeatCount = 0))
    }
}
