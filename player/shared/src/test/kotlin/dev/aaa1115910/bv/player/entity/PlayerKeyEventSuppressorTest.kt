package dev.aaa1115910.bv.player.entity

import android.view.KeyEvent
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlayerKeyEventSuppressorTest {

    @AfterTest
    fun cleanup() {
        PlayerKeyEventSuppressor.clear()
    }

    @Test
    fun `consumes remaining events of the triggered long press until key up`() {
        PlayerKeyEventSuppressor.suppressRelease(KeyEvent.KEYCODE_ENTER)

        assertTrue(PlayerKeyEventSuppressor.consumeIfSuppressed(KeyEvent.KEYCODE_ENTER, KeyEvent.ACTION_DOWN, 1))
        assertTrue(PlayerKeyEventSuppressor.consumeIfSuppressed(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.ACTION_DOWN, 2))
        assertTrue(PlayerKeyEventSuppressor.consumeIfSuppressed(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.ACTION_UP))
        assertFalse(PlayerKeyEventSuppressor.consumeIfSuppressed(KeyEvent.KEYCODE_ENTER, KeyEvent.ACTION_UP))
    }

    @Test
    fun `does not consume other keys while a release is suppressed`() {
        PlayerKeyEventSuppressor.suppressRelease(KeyEvent.KEYCODE_ENTER)

        assertFalse(PlayerKeyEventSuppressor.consumeIfSuppressed(KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.ACTION_DOWN))
        assertTrue(PlayerKeyEventSuppressor.consumeIfSuppressed(KeyEvent.KEYCODE_ENTER, KeyEvent.ACTION_UP))
    }

    @Test
    fun `fresh key down clears a stale suppression instead of being swallowed`() {
        PlayerKeyEventSuppressor.suppressRelease(KeyEvent.KEYCODE_ENTER)

        assertFalse(
            PlayerKeyEventSuppressor.consumeIfSuppressed(
                KeyEvent.KEYCODE_ENTER,
                KeyEvent.ACTION_DOWN,
                repeatCount = 0
            )
        )
        assertFalse(PlayerKeyEventSuppressor.consumeIfSuppressed(KeyEvent.KEYCODE_ENTER, KeyEvent.ACTION_UP))
    }
}
