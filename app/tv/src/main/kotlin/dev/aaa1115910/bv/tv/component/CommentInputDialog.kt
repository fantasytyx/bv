package dev.aaa1115910.bv.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.bv.util.toast
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 评论最大长度，与服务端限制一致 */
private const val MaxCommentLength = 1000

/**
 * 发表评论 / 回复的输入弹窗
 *
 * 电视端没有软键盘，输入依赖系统输入法：弹窗打开后直接把焦点交给输入框。
 *
 * @param title 弹窗标题
 * @param onSubmit 发送逻辑，抛异常表示发送失败
 * @param onSuccess 发送成功回调，在关闭弹窗前调用
 * @param onDismiss 关闭回调
 */
@Composable
fun CommentInputDialog(
    title: String,
    onSubmit: suspend (String) -> Unit,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val inputFocusRequester = remember { FocusRequester() }
    val sendFocusRequester = remember { FocusRequester() }
    // 电视设备的 dp 密度差异很大，宽度按屏宽取比例，避免在低密度屏上一屏放不下
    val dialogWidth = (LocalConfiguration.current.screenWidthDp * 0.45f)
        .coerceIn(400f, 640f)
        .dp

    // 收起输入法后按键才回到本窗口，这时下键用来把焦点交给发送按钮
    val focusSendButton = { runCatching { sendFocusRequester.requestFocus() }; Unit }

    var message by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        delay(200)
        runCatching { inputFocusRequester.requestFocus() }
    }

    val send: () -> Unit = {
        when {
            sending -> {}
            message.isBlank() -> error = "请输入评论内容"
            else -> {
                sending = true
                error = null
                keyboardController?.hide()
                scope.launch {
                    runCatching { onSubmit(message.trim()) }
                        .onSuccess {
                            "发送成功".toast(context)
                            onSuccess()
                            onDismiss()
                        }
                        .onFailure { error = it.message?.takeIf { m -> m.isNotBlank() } ?: "发送失败" }
                    sending = false
                }
            }
        }
    }

    Dialog(
        onDismissRequest = { if (!sending) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .width(dialogWidth)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TvText(
                    text = title,
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                        .focusRequester(inputFocusRequester)
                        .onPreviewKeyEvent { event ->
                            // 多行输入框会把上下键当光标移动吞掉，电视上就再也去不了按钮：
                            // 下键直接交给发送按钮，上键/左右键仍留给输入框
                            if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
                                focusSendButton()
                                true
                            } else false
                        },
                    value = message,
                    onValueChange = {
                        if (it.length <= MaxCommentLength) {
                            message = it
                            // 一改内容就清掉上一次的提示（空内容提示或发送失败原因）
                            if (error != null) error = null
                        }
                    },
                    placeholder = { TvText(text = "说点什么吧") },
                    enabled = !sending,
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    // 输入法会盖住下方的取消/发送按钮，按 Done 先收起输入法并把焦点交给发送按钮
                    keyboardActions = KeyboardActions(onDone = {
                        keyboardController?.hide()
                        focusSendButton()
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.inverseSurface,
                        cursorColor = MaterialTheme.colorScheme.inverseSurface
                    )
                )
                if (error != null) {
                    TvText(
                        text = error.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvText(
                        modifier = Modifier.weight(1f),
                        text = "${message.length}/$MaxCommentLength",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    OutlinedButton(
                        enabled = !sending,
                        onClick = {
                            keyboardController?.hide()
                            onDismiss()
                        }
                    ) {
                        TvText(text = "取消")
                    }
                    Button(
                        modifier = Modifier.focusRequester(sendFocusRequester),
                        enabled = !sending,
                        onClick = send
                    ) {
                        TvText(text = if (sending) "发送中" else "发送")
                    }
                }
            }
        }
    }
}
