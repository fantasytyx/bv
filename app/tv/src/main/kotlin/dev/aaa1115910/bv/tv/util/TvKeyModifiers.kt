package dev.aaa1115910.bv.tv.util

import android.view.KeyEvent
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import kotlin.math.abs

/** 同一次按压被重复投递时，[KeyEvent.getDownTime] 的最大差值 */
internal const val DuplicateDeliveryWindowMs = 24L

/**
 * 方向键去重：一次物理按压偶尔会被投递两次 KeyDown，焦点就会跑两格。
 *
 * 判据用 [KeyEvent.getDownTime]（同一次按压的所有事件共享它），不用时间阈值去区分长按/单击：
 * 同键且 downTime 相同（或相差不超过 [duplicateWindowMs]）视为同一次按压的重复投递；
 * `repeatCount > 0` 是系统长按自动重复，一律放行，按住方向键仍能连续移动。
 */
class DpadPressTracker(
    private val duplicateWindowMs: Long = DuplicateDeliveryWindowMs
) {
    private var lastKeyCode = KeyEvent.KEYCODE_UNKNOWN
    private var lastDownTime = 0L

    /** 返回 true 表示这次按下应被吞掉（同一次按压的重复投递） */
    fun shouldSkip(keyCode: Int, downTime: Long, repeatCount: Int): Boolean {
        if (repeatCount > 0) {
            remember(keyCode, downTime)
            return false
        }
        val duplicated = keyCode == lastKeyCode &&
            downTime != 0L &&
            lastDownTime != 0L &&
            abs(downTime - lastDownTime) <= duplicateWindowMs
        remember(keyCode, downTime)
        return duplicated
    }

    /** 收不到对应的 KeyUp（窗口失焦等）时清零，避免下一次按键被误吞 */
    fun reset() {
        lastKeyCode = KeyEvent.KEYCODE_UNKNOWN
        lastDownTime = 0L
    }

    private fun remember(keyCode: Int, downTime: Long) {
        lastKeyCode = keyCode
        lastDownTime = downTime
    }
}

/** 方向键在一次按压里被投递两次时只让第一次生效，挂在根布局上覆盖整个页面 */
fun Modifier.singleStepDpadKeys(tracker: DpadPressTracker): Modifier = onPreviewKeyEvent { event ->
    val nativeEvent = event.nativeKeyEvent
    if (nativeEvent.action != KeyEvent.ACTION_DOWN) return@onPreviewKeyEvent false
    if (!nativeEvent.isDirectionKey()) return@onPreviewKeyEvent false
    tracker.shouldSkip(nativeEvent.keyCode, nativeEvent.downTime, nativeEvent.repeatCount)
}

private fun KeyEvent.isDirectionKey(): Boolean = when (keyCode) {
    KeyEvent.KEYCODE_DPAD_UP,
    KeyEvent.KEYCODE_DPAD_DOWN,
    KeyEvent.KEYCODE_DPAD_LEFT,
    KeyEvent.KEYCODE_DPAD_RIGHT -> true

    else -> false
}

/**
 * 遥控器菜单键按下时回调 [onMenuKeyDown]，并消费掉菜单键的按下/抬起事件，避免被其它层再处理
 */
fun Modifier.onMenuKeyDown(onMenuKeyDown: () -> Unit): Modifier = onPreviewKeyEvent { event ->
    if (event.key != Key.Menu) return@onPreviewKeyEvent false
    if (event.type == KeyEventType.KeyDown) onMenuKeyDown()
    true
}
