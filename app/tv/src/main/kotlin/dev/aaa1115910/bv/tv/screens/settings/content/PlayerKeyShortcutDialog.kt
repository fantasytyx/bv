package dev.aaa1115910.bv.tv.screens.settings.content

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.MaterialTheme
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.bv.player.entity.KEYCODE_CENTER_LONG
import dev.aaa1115910.bv.player.entity.PlayerKeyBinding
import dev.aaa1115910.bv.player.entity.PlayerKeyBindings
import dev.aaa1115910.bv.player.entity.PlayerKeyGesture
import dev.aaa1115910.bv.player.entity.PlayerShortcutAction
import dev.aaa1115910.bv.player.entity.canonicalPlayerKeyCode
import dev.aaa1115910.bv.player.entity.isBackPlayerKey
import dev.aaa1115910.bv.player.entity.isConfirmPlayerKey
import dev.aaa1115910.bv.player.entity.isForbiddenPlayerKeyBinding
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.invalidateDrawOnRecompose
import dev.aaa1115910.bv.util.requestFocus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PlayerKeyShortcutDialog(
    modifier: Modifier = Modifier,
    show: Boolean,
    onHideDialog: () -> Unit
) {
    if (!show) return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val actions = PlayerShortcutAction.entries

    var bindings by remember { mutableStateOf(PlayerKeyBindings.parse(Prefs.playerKeyBindings)) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var selectedColumn by remember { mutableIntStateOf(0) }
    var capturingAction by remember { mutableStateOf<PlayerShortcutAction?>(null) }
    var pendingBinding by remember { mutableStateOf<PlayerKeyBinding?>(null) }
    var captureLongTriggered by remember { mutableStateOf(false) }
    var captureAwaitingKey by remember { mutableIntStateOf(0) }
    var captureAwaitingTime by remember { mutableLongStateOf(0L) }
    var captureAwaitingJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus(scope)
    }
    LaunchedEffect(selectedIndex) {
        listState.animateScrollToItem(index = (selectedIndex - 2).coerceAtLeast(0))
    }

    fun resetCaptureState() {
        captureAwaitingJob?.cancel()
        captureAwaitingJob = null
        captureAwaitingKey = 0
        captureAwaitingTime = 0L
        captureLongTriggered = false
    }

    fun startCapture(action: PlayerShortcutAction) {
        resetCaptureState()
        capturingAction = action
        pendingBinding = null
    }

    fun cancelCapture() {
        resetCaptureState()
        capturingAction = null
        pendingBinding = null
    }

    fun resetAction(action: PlayerShortcutAction) {
        bindings = bindings.reset(action)
        Prefs.playerKeyBindings = bindings.serialize()
    }

    fun resetAllActions() {
        bindings = PlayerKeyBindings.Default
        Prefs.playerKeyBindings = bindings.serialize()
    }

    fun closeDialog() {
        cancelCapture()
        if (bindings.bindingOf(PlayerShortcutAction.ShowControlBar) == null) {
            bindings = bindings.reset(PlayerShortcutAction.ShowControlBar)
            Prefs.playerKeyBindings = bindings.serialize()
            val defaultBindingName = PlayerShortcutAction.ShowControlBar.defaultBinding?.displayName
            val message = if (defaultBindingName.isNullOrBlank()) {
                "显示控制条必须绑定按键，已重置为默认值"
            } else {
                "显示控制条必须绑定按键，已重置为默认值：$defaultBindingName"
            }
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
        onHideDialog()
    }

    fun finishCaptureTap(keyCode: Int) {
        val binding = PlayerKeyBinding(canonicalPlayerKeyCode(keyCode), PlayerKeyGesture.Short)
        if (isForbiddenPlayerKeyBinding(binding)) {
            if (isBackPlayerKey(keyCode)) {
                cancelCapture()
            }
            return
        }
        pendingBinding = binding
    }

    fun handleCaptureEvent(event: androidx.compose.ui.input.key.KeyEvent): Boolean {
        val native = event.nativeKeyEvent
        val rawKey = native.keyCode
        val canonicalKey = canonicalPlayerKeyCode(rawKey)
        val isDown = event.type == KeyEventType.KeyDown
        val isUp = event.type == KeyEventType.KeyUp
        if (!isDown && !isUp) return true

        if (isDown) {
            if (rawKey == KEYCODE_CENTER_LONG || native.isLongPress) {
                if (!captureLongTriggered) {
                    captureLongTriggered = true
                    captureAwaitingJob?.cancel()
                    captureAwaitingJob = null
                    captureAwaitingKey = 0
                    pendingBinding = PlayerKeyBinding(canonicalKey, PlayerKeyGesture.Long)
                }
                return true
            }
            val awaitingKey = captureAwaitingKey
            if (awaitingKey != 0 && awaitingKey != canonicalKey) {
                captureAwaitingJob?.cancel()
                captureAwaitingJob = null
                captureAwaitingKey = 0
                finishCaptureTap(awaitingKey)
            }
            return true
        }

        if (captureLongTriggered) {
            captureLongTriggered = false
            return true
        }

        val currentPending = pendingBinding
        if (currentPending != null && isConfirmPlayerKey(rawKey) && !native.isLongPress) {
            capturingAction?.let { action ->
                bindings = bindings.withBinding(action, currentPending)
                Prefs.playerKeyBindings = bindings.serialize()
            }
            resetCaptureState()
            capturingAction = null
            pendingBinding = null
            return true
        }

        val now = System.currentTimeMillis()
        if (captureAwaitingKey == canonicalKey && now - captureAwaitingTime < 300) {
            captureAwaitingJob?.cancel()
            captureAwaitingJob = null
            captureAwaitingKey = 0
            pendingBinding = PlayerKeyBinding(canonicalKey, PlayerKeyGesture.Double)
            return true
        }

        val awaitingKey = captureAwaitingKey
        if (awaitingKey != 0) {
            captureAwaitingJob?.cancel()
            captureAwaitingJob = null
            captureAwaitingKey = 0
            finishCaptureTap(awaitingKey)
            if (capturingAction == null) return true
        }
        captureAwaitingKey = canonicalKey
        captureAwaitingTime = now
        captureAwaitingJob = scope.launch {
            delay(300)
            if (captureAwaitingKey == canonicalKey) {
                captureAwaitingKey = 0
                captureAwaitingJob = null
                finishCaptureTap(canonicalKey)
            }
        }
        return true
    }

    val captureHintText = if (pendingBinding != null) {
        "按确认键完成绑定 · 按返回键放弃绑定退出编辑"
    } else {
        "请按下目标按键（短按/长按/双击）· 确认键和返回键的短按不允许绑定操作"
    }

    Dialog(
        onDismissRequest = { closeDialog() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = modifier.fillMaxSize().invalidateDrawOnRecompose(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(640.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                        .focusRequester(focusRequester)
                        .focusable()
                        .onPreviewKeyEvent { event ->
                            if (capturingAction != null) {
                                handleCaptureEvent(event)
                            } else {
                                if (event.type == KeyEventType.KeyDown) {
                                    when (event.key) {
                                        Key.DirectionUp -> {
                                            when {
                                                selectedIndex > 0 -> selectedIndex--
                                                selectedIndex == 0 -> {
                                                    selectedIndex = -1
                                                    selectedColumn = 1
                                                }
                                            }
                                            true
                                        }

                                        Key.DirectionDown -> {
                                            when {
                                                selectedIndex < 0 -> {
                                                    selectedIndex = 0
                                                    selectedColumn = 1
                                                }

                                                selectedIndex < actions.lastIndex -> selectedIndex++
                                            }
                                            true
                                        }

                                        Key.DirectionLeft -> {
                                            if (selectedIndex >= 0) selectedColumn = 0
                                            true
                                        }

                                        Key.DirectionRight -> {
                                            if (selectedIndex >= 0) selectedColumn = 1
                                            true
                                        }

                                        Key.Enter, Key.DirectionCenter -> {
                                            if (event.nativeKeyEvent.repeatCount == 0) {
                                                if (selectedIndex < 0) {
                                                    resetAllActions()
                                                } else {
                                                    val action = actions[selectedIndex]
                                                    if (selectedColumn == 0) {
                                                        startCapture(action)
                                                    } else {
                                                        resetAction(action)
                                                    }
                                                }
                                            }
                                            true
                                        }

                                        Key.Back -> {
                                            if (event.nativeKeyEvent.repeatCount == 0) closeDialog()
                                            true
                                        }

                                        else -> false
                                    }
                                } else if (event.type == KeyEventType.KeyUp) {
                                    event.key in listOf(
                                        Key.DirectionUp,
                                        Key.DirectionDown,
                                        Key.DirectionLeft,
                                        Key.DirectionRight,
                                        Key.Enter,
                                        Key.DirectionCenter,
                                        Key.Back
                                    )
                                } else {
                                    false
                                }
                            }
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TvText(
                            text = "播放器操作快捷键",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (capturingAction != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                TvText(
                                    text = "按键设置中",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    TvText(
                        modifier = Modifier.offset(y = 4.dp),
                        text = if (capturingAction != null) {
                            captureHintText
                        } else {
                            "请设置播放器各操作的遥控器按键（短按、长按、双击）"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (capturingAction != null) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TvText(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp),
                            text = "操作名",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TvText(
                            modifier = Modifier.width(168.dp),
                            text = "键绑定",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        ShortcutCell(
                            modifier = Modifier.width(78.dp),
                            text = "重置所有",
                            selected = selectedIndex < 0,
                            dimmed = false,
                            isCapturing = false
                        )
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        itemsIndexed(
                            items = actions,
                            key = { _, action -> action.name }
                        ) { index, action ->
                            val isCapturingThis = capturingAction == action
                            val binding = bindings.bindingOf(action)
                            val bindingText = when {
                                isCapturingThis -> pendingBinding?.let { "待确认：${it.displayName}" } ?: "请按下按键…"
                                binding != null -> binding.displayName
                                else -> "未绑定"
                            }
                            PlayerKeyShortcutRow(
                                actionName = action.displayName,
                                bindingText = bindingText,
                                hasBinding = isCapturingThis || binding != null,
                                selectedRow = index == selectedIndex,
                                selectedColumn = selectedColumn,
                                isCapturing = isCapturingThis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerKeyShortcutRow(
    actionName: String,
    bindingText: String,
    hasBinding: Boolean,
    selectedRow: Boolean,
    selectedColumn: Int,
    isCapturing: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TvText(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            text = actionName,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selectedRow) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        ShortcutCell(
            modifier = Modifier.width(210.dp),
            text = bindingText,
            selected = selectedRow && selectedColumn == 0,
            dimmed = !hasBinding,
            isCapturing = isCapturing
        )
        ShortcutCell(
            modifier = Modifier.width(78.dp),
            text = "重置",
            selected = selectedRow && selectedColumn == 1,
            dimmed = false,
            isCapturing = false
        )
    }
}

@Composable
private fun ShortcutCell(
    modifier: Modifier,
    text: String,
    selected: Boolean,
    dimmed: Boolean,
    isCapturing: Boolean
) {
    val shape = RoundedCornerShape(10.dp)
    val backgroundColor = when {
        isCapturing && selected -> MaterialTheme.colorScheme.primary
        selected -> MaterialTheme.colorScheme.onBackground
        isCapturing -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        else -> Color.Transparent
    }
    val contentColor = when {
        isCapturing && selected -> MaterialTheme.colorScheme.onPrimary
        selected -> MaterialTheme.colorScheme.background
        dimmed -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .then(
                if (isCapturing) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        TvText(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = contentColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
