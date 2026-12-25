package dev.aaa1115910.bv.player.entity

import android.view.KeyEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlayerKeyBindingTest {

    @Test
    fun `default bindings keep the previous player keys`() {
        val defaults = PlayerKeyBindings.Default
        assertEquals(
            PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_UP, PlayerKeyGesture.Short),
            defaults.bindingOf(PlayerShortcutAction.ShowPlayList)
        )
        assertEquals(
            PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_DOWN, PlayerKeyGesture.Short),
            defaults.bindingOf(PlayerShortcutAction.ShowControlBar)
        )
        assertEquals(
            PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_DOWN, PlayerKeyGesture.Double),
            defaults.bindingOf(PlayerShortcutAction.ShowRelated)
        )
        assertEquals(
            PlayerKeyBinding(KeyEvent.KEYCODE_MENU, PlayerKeyGesture.Short),
            defaults.bindingOf(PlayerShortcutAction.ShowPlayerSettings)
        )
        assertEquals(
            PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_DOWN, PlayerKeyGesture.Long),
            defaults.bindingOf(PlayerShortcutAction.NextVideo)
        )
        assertEquals(
            PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_CENTER, PlayerKeyGesture.Long),
            defaults.bindingOf(PlayerShortcutAction.SpeedUp)
        )
        PlayerShortcutAction.entries
            .filter { it !in listOf(
                PlayerShortcutAction.ShowPlayList,
                PlayerShortcutAction.ShowControlBar,
                PlayerShortcutAction.ShowRelated,
                PlayerShortcutAction.ShowPlayerSettings,
                PlayerShortcutAction.NextVideo,
                PlayerShortcutAction.SpeedUp
            ) }
            .forEach { assertNull(defaults.bindingOf(it), "${it.name} should be unbound by default") }
    }

    @Test
    fun `short press of confirm and back keys cannot be bound`() {
        val defaults = PlayerKeyBindings.Default
        for (confirmKey in listOf(
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER,
            KEYCODE_CENTER_LONG
        )) {
            assertEquals(
                defaults,
                defaults.withBinding(
                    PlayerShortcutAction.Refresh,
                    PlayerKeyBinding(confirmKey, PlayerKeyGesture.Short)
                )
            )
        }
        assertEquals(
            defaults,
            defaults.withBinding(
                PlayerShortcutAction.Refresh,
                PlayerKeyBinding(KeyEvent.KEYCODE_BACK, PlayerKeyGesture.Short)
            )
        )
        assertEquals(
            PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_CENTER, PlayerKeyGesture.Long),
            defaults.withBinding(
                PlayerShortcutAction.Refresh,
                PlayerKeyBinding(KeyEvent.KEYCODE_ENTER, PlayerKeyGesture.Long)
            ).bindingOf(PlayerShortcutAction.Refresh)
        )
        assertEquals(
            PlayerKeyBinding(KeyEvent.KEYCODE_BACK, PlayerKeyGesture.Double),
            defaults.withBinding(
                PlayerShortcutAction.Refresh,
                PlayerKeyBinding(KeyEvent.KEYCODE_BACK, PlayerKeyGesture.Double)
            ).bindingOf(PlayerShortcutAction.Refresh)
        )
    }

    @Test
    fun `binding takes the key gesture from another action and reset gives it back`() {
        val rebound = PlayerKeyBindings.Default.withBinding(
            PlayerShortcutAction.Refresh,
            PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_UP, PlayerKeyGesture.Short)
        )
        assertNull(rebound.bindingOf(PlayerShortcutAction.ShowPlayList))
        assertEquals(
            PlayerShortcutAction.Refresh,
            rebound.actionOf(KeyEvent.KEYCODE_DPAD_UP, PlayerKeyGesture.Short)
        )

        val reset = rebound.reset(PlayerShortcutAction.ShowPlayList)
        assertEquals(
            PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_UP, PlayerKeyGesture.Short),
            reset.bindingOf(PlayerShortcutAction.ShowPlayList)
        )
        assertNull(reset.bindingOf(PlayerShortcutAction.Refresh))
    }

    @Test
    fun `serialize and parse round trip including explicit empty bindings`() {
        val custom = PlayerKeyBindings.Default
            .withBinding(
                PlayerShortcutAction.Refresh,
                PlayerKeyBinding(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, PlayerKeyGesture.Double)
            )
            .reset(PlayerShortcutAction.ShowPlayerSettings)
            .reset(PlayerShortcutAction.SpeedUp)
        val parsed = PlayerKeyBindings.parse(custom.serialize())
        assertEquals(
            custom.bindingOf(PlayerShortcutAction.Refresh),
            parsed.bindingOf(PlayerShortcutAction.Refresh)
        )
        assertEquals(
            PlayerShortcutAction.ShowPlayerSettings.defaultBinding,
            parsed.bindingOf(PlayerShortcutAction.ShowPlayerSettings)
        )
        assertEquals(
            PlayerShortcutAction.SpeedUp.defaultBinding,
            parsed.bindingOf(PlayerShortcutAction.SpeedUp)
        )
        assertNull(custom.reset(PlayerShortcutAction.Refresh).bindingOf(PlayerShortcutAction.Refresh))

        val empty = PlayerKeyBindings(emptyMap())
        assertEquals(empty, PlayerKeyBindings.parse(empty.serialize()))
        assertEquals(PlayerKeyBindings.Default, PlayerKeyBindings.parse(""))
    }

    @Test
    fun `display name shows gesture and key name`() {
        assertEquals(
            "长按确认键",
            PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_CENTER, PlayerKeyGesture.Long).displayName
        )
        assertEquals(
            "双击下键",
            PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_DOWN, PlayerKeyGesture.Double).displayName
        )
        assertEquals(
            "短按上键",
            PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_UP, PlayerKeyGesture.Short).displayName
        )
    }
}
