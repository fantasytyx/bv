package dev.aaa1115910.bv.player.entity

import android.view.KeyEvent

const val KEYCODE_CENTER_LONG = 763

private val confirmKeyCodes = setOf(
    KeyEvent.KEYCODE_DPAD_CENTER,
    KeyEvent.KEYCODE_ENTER,
    KeyEvent.KEYCODE_NUMPAD_ENTER,
    KEYCODE_CENTER_LONG
)

fun isConfirmPlayerKey(keyCode: Int): Boolean = keyCode in confirmKeyCodes

fun isBackPlayerKey(keyCode: Int): Boolean = keyCode == KeyEvent.KEYCODE_BACK

fun canonicalPlayerKeyCode(keyCode: Int): Int =
    if (isConfirmPlayerKey(keyCode)) KeyEvent.KEYCODE_DPAD_CENTER else keyCode

fun isForbiddenPlayerKeyBinding(binding: PlayerKeyBinding): Boolean =
    binding.gesture == PlayerKeyGesture.Short && (
        binding.keyCode == KeyEvent.KEYCODE_DPAD_CENTER || isBackPlayerKey(binding.keyCode)
    )

enum class PlayerKeyGesture(val displayName: String, val storageName: String) {
    Short("短按", "short"),
    Long("长按", "long"),
    Double("双击", "double")
}

data class PlayerKeyBinding(
    val keyCode: Int,
    val gesture: PlayerKeyGesture
) {
    val displayName: String
        get() = gesture.displayName + getPlayerKeyName(keyCode)
}

enum class PlayerShortcutAction(
    val displayName: String,
    val defaultBinding: PlayerKeyBinding?
) {
    ShowPlayerSettings(
        "显示播放器设置",
        PlayerKeyBinding(KeyEvent.KEYCODE_MENU, PlayerKeyGesture.Short)
    ),
    SpeedUp(
        "加速播放",
        PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_CENTER, PlayerKeyGesture.Long)
    ),
    ShowPlayList(
        "显示播放列表（合集/分P）",
        PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_UP, PlayerKeyGesture.Short)
    ),
    ShowControlBar(
        "* 显示播放器控制条",
        PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_DOWN, PlayerKeyGesture.Short)
    ),
    ShowRelated(
        "显示推荐视频/视频列表",
        PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_DOWN, PlayerKeyGesture.Double)
    ),
    NextVideo(
        "下一个视频",
        PlayerKeyBinding(KeyEvent.KEYCODE_DPAD_DOWN, PlayerKeyGesture.Long)
    ),
    Comment("显示评论", null),
    Description("显示视频简介", null),
    VideoDetail("打开视频详情页", null),
    OpenUpSpace("打开UP主空间页", null),
    Refresh("刷新", null),
    Rotation("画面旋转", null),
    PlaySpeed("设置播放速度", null),
    Resolution("设置画质", null),
    AudioCodec("设置音频编码", null),
    LiveLine("设置直播线路", null),
    PlayMode("设置播放模式", null),
    ToggleDanmaku("开/关弹幕", null),
    Subtitle("设置字幕", null),
}

data class PlayerKeyBindings(
    private val bindings: Map<PlayerShortcutAction, PlayerKeyBinding> = emptyMap()
) {
    fun bindingOf(action: PlayerShortcutAction): PlayerKeyBinding? = bindings[action]

    fun actionOf(keyCode: Int, gesture: PlayerKeyGesture): PlayerShortcutAction? {
        val canonicalKeyCode = canonicalPlayerKeyCode(keyCode)
        return bindings.entries.firstOrNull { (_, binding) ->
            binding.keyCode == canonicalKeyCode && binding.gesture == gesture
        }?.key
    }

    fun withBinding(action: PlayerShortcutAction, binding: PlayerKeyBinding): PlayerKeyBindings {
        val normalized = binding.copy(keyCode = canonicalPlayerKeyCode(binding.keyCode))
        if (isForbiddenPlayerKeyBinding(normalized)) return this
        val newBindings = bindings.toMutableMap()
        newBindings.entries.removeAll { (boundAction, boundBinding) ->
            boundAction != action &&
                boundBinding.keyCode == normalized.keyCode &&
                boundBinding.gesture == normalized.gesture
        }
        newBindings[action] = normalized
        return PlayerKeyBindings(newBindings)
    }

    fun reset(action: PlayerShortcutAction): PlayerKeyBindings {
        val newBindings = bindings.toMutableMap()
        newBindings.remove(action)
        val defaultBinding = action.defaultBinding?.let {
            it.copy(keyCode = canonicalPlayerKeyCode(it.keyCode))
        }
        if (defaultBinding != null) {
            newBindings.entries.removeAll { (boundAction, boundBinding) ->
                boundAction != action &&
                    boundBinding.keyCode == defaultBinding.keyCode &&
                    boundBinding.gesture == defaultBinding.gesture
            }
            newBindings[action] = defaultBinding
        }
        return PlayerKeyBindings(newBindings)
    }

    fun serialize(): String {
        val entries = bindings.entries
            .sortedBy { it.key.ordinal }
            .joinToString(";") { (action, binding) ->
                "${action.name}=${binding.keyCode}:${binding.gesture.storageName}"
            }
        return if (entries.isEmpty()) VERSION else "$VERSION;$entries"
    }

    companion object {
        private const val VERSION = "v1"

        val Default: PlayerKeyBindings = PlayerKeyBindings(
            PlayerShortcutAction.entries
                .mapNotNull { action -> action.defaultBinding?.let { action to it } }
                .toMap()
        )

        fun parse(value: String): PlayerKeyBindings {
            if (value.isBlank()) return Default
            val parts = value.split(";")
            if (parts.firstOrNull() != VERSION) return Default
            val parsed = mutableMapOf<PlayerShortcutAction, PlayerKeyBinding>()
            parts.drop(1).forEach { entry ->
                val fields = entry.split("=", ":")
                if (fields.size != 3) return@forEach
                val action = PlayerShortcutAction.entries.firstOrNull { it.name == fields[0] }
                    ?: return@forEach
                val keyCode = fields[1].toIntOrNull() ?: return@forEach
                val gesture = PlayerKeyGesture.entries.firstOrNull { it.storageName == fields[2] }
                    ?: return@forEach
                val binding = PlayerKeyBinding(canonicalPlayerKeyCode(keyCode), gesture)
                if (!isForbiddenPlayerKeyBinding(binding)) parsed[action] = binding
            }
            return PlayerKeyBindings(parsed)
        }
    }
}

fun getPlayerKeyName(keyCode: Int): String {
    val canonicalKeyCode = canonicalPlayerKeyCode(keyCode)
    return when (canonicalKeyCode) {
        KeyEvent.KEYCODE_DPAD_CENTER -> "确认键"
        KeyEvent.KEYCODE_BACK -> "返回键"
        KeyEvent.KEYCODE_DPAD_UP -> "上键"
        KeyEvent.KEYCODE_DPAD_DOWN -> "下键"
        KeyEvent.KEYCODE_DPAD_LEFT -> "左键"
        KeyEvent.KEYCODE_DPAD_RIGHT -> "右键"
        KeyEvent.KEYCODE_MENU -> "菜单键"
        KeyEvent.KEYCODE_HOME -> "主页键"
        KeyEvent.KEYCODE_SPACE -> "空格键"
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> "播放/暂停键"
        KeyEvent.KEYCODE_MEDIA_PLAY -> "播放键"
        KeyEvent.KEYCODE_MEDIA_PAUSE -> "暂停键"
        KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> "快进键"
        KeyEvent.KEYCODE_MEDIA_REWIND -> "快退键"
        KeyEvent.KEYCODE_MEDIA_NEXT -> "下一曲键"
        KeyEvent.KEYCODE_MEDIA_PREVIOUS -> "上一曲键"
        KeyEvent.KEYCODE_VOLUME_UP -> "音量+键"
        KeyEvent.KEYCODE_VOLUME_DOWN -> "音量-键"
        KeyEvent.KEYCODE_VOLUME_MUTE -> "静音键"
        KeyEvent.KEYCODE_CHANNEL_UP -> "频道+键"
        KeyEvent.KEYCODE_CHANNEL_DOWN -> "频道-键"
        KeyEvent.KEYCODE_PAGE_UP -> "上一页键"
        KeyEvent.KEYCODE_PAGE_DOWN -> "下一页键"
        KeyEvent.KEYCODE_DEL -> "删除键"
        KeyEvent.KEYCODE_FORWARD_DEL -> "向后删除键"
        KeyEvent.KEYCODE_TAB -> "制表键"
        KeyEvent.KEYCODE_ESCAPE -> "退出键"
        KeyEvent.KEYCODE_INFO -> "信息键"
        KeyEvent.KEYCODE_SETTINGS -> "设置键"
        KeyEvent.KEYCODE_GUIDE -> "指南键"
        KeyEvent.KEYCODE_TV_INPUT -> "信号源键"
        KeyEvent.KEYCODE_SEARCH -> "搜索键"
        KeyEvent.KEYCODE_CAPTIONS -> "字幕键"
        KeyEvent.KEYCODE_MOVE_HOME -> "行首键"
        KeyEvent.KEYCODE_MOVE_END -> "行尾键"
        KeyEvent.KEYCODE_PROG_RED -> "红色键"
        KeyEvent.KEYCODE_PROG_GREEN -> "绿色键"
        KeyEvent.KEYCODE_PROG_YELLOW -> "黄色键"
        KeyEvent.KEYCODE_PROG_BLUE -> "蓝色键"
        in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> "数字键${canonicalKeyCode - KeyEvent.KEYCODE_0}"
        in KeyEvent.KEYCODE_A..KeyEvent.KEYCODE_Z -> {
            "字母键${('A' + canonicalKeyCode - KeyEvent.KEYCODE_A)}"
        }
        in KeyEvent.KEYCODE_F1..KeyEvent.KEYCODE_F12 -> {
            "F${canonicalKeyCode - KeyEvent.KEYCODE_F1 + 1}键"
        }
        else -> KeyEvent.keyCodeToString(canonicalKeyCode).removePrefix("KEYCODE_")
    }
}
