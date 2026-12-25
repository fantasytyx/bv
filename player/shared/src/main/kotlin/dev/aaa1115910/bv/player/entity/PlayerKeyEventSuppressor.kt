package dev.aaa1115910.bv.player.entity

import android.view.KeyEvent

/**
 * 长按快捷键在 KeyDown 触发动作后，焦点可能立刻移到新打开的界面（评论、弹窗、新 Activity 等）。
 * 记录被触发的那次按下，吞掉随后落到新界面的重复 KeyDown 和 KeyUp，避免新界面误响应。
 */
object PlayerKeyEventSuppressor {
    private const val TIMEOUT_MS = 5000L

    private var suppressedKeyCode = 0
    private var suppressedAt = 0L

    fun suppressRelease(rawKeyCode: Int) {
        suppressedKeyCode = canonicalPlayerKeyCode(rawKeyCode)
        suppressedAt = System.currentTimeMillis()
    }

    fun consumeIfSuppressed(rawKeyCode: Int, action: Int, repeatCount: Int = 0): Boolean {
        val targetKeyCode = suppressedKeyCode
        if (targetKeyCode == 0) return false
        if (canonicalPlayerKeyCode(rawKeyCode) != targetKeyCode) return false
        if (action == KeyEvent.ACTION_DOWN && repeatCount == 0) {
            // 下一次全新按下说明上一次的 KeyUp 已被别处消费/丢失，清理残留而不吞掉这次按下
            suppressedKeyCode = 0
            return false
        }
        if (System.currentTimeMillis() - suppressedAt > TIMEOUT_MS) {
            suppressedKeyCode = 0
            return false
        }
        if (action == KeyEvent.ACTION_UP) {
            suppressedKeyCode = 0
        }
        return true
    }

    fun clear() {
        suppressedKeyCode = 0
        suppressedAt = 0L
    }
}
