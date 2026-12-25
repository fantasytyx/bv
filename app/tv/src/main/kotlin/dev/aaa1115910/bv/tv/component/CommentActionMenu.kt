package dev.aaa1115910.bv.tv.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.OutlinedButton
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.biliapi.entity.reply.Comment
import dev.aaa1115910.biliapi.repositories.CommentRepository
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.compose.getKoin

private val CommentActionedColor = Color(0xfffb7299)

/**
 * 点赞状态变化后同步列表里对应评论的点赞数（列表项按 rpid 定位）
 */
internal fun MutableList<Comment>.applyCommentLike(rpid: Long, liked: Boolean) {
    val index = indexOfFirst { it.rpid == rpid }
    if (index < 0) return
    val comment = this[index]
    this[index] = comment.copy(
        like = (comment.like + if (liked) 1 else -1).coerceAtLeast(0),
        liked = liked
    )
}

/**
 * 回复数变化后同步列表里对应评论的回复数（发表回复传 +1，删除回复传 -1）。
 *
 * 列表项只有在回复数大于 0 时才允许点开子评论，不同步的话刚回复过的评论仍然点不进去。
 */
internal fun MutableList<Comment>.applyCommentReplyDelta(rpid: Long, delta: Int) {
    val index = indexOfFirst { it.rpid == rpid }
    if (index < 0) return
    val comment = this[index]
    this[index] = comment.copy(
        repliesCount = (comment.repliesCount + delta).coerceAtLeast(0)
    )
}

/**
 * 评论项的操作菜单（长按确认键或按菜单键打开）
 *
 * [liked] 来自评论数据携带的当前用户点赞状态，点赞成功后由调用方同步更新。
 *
 * @param show 是否显示
 * @param comment 目标评论
 * @param liked 当前用户是否已点赞该评论
 * @param onDismiss 关闭回调
 * @param onLikedChanged 点赞状态变更成功回调
 * @param onReply 点击回复
 * @param onViewPictures 点击查看图片或链接二维码，只在评论带图片或链接时显示
 * @param onDeleted 删除成功回调
 */
@Composable
fun CommentActionMenu(
    show: Boolean,
    comment: Comment?,
    liked: Boolean,
    onDismiss: () -> Unit,
    onLikedChanged: (Comment, Boolean) -> Unit,
    onReply: (Comment) -> Unit,
    onViewPictures: (Comment) -> Unit,
    onDeleted: (Comment) -> Unit
) {
    if (!show || comment == null) return

    val context = LocalContext.current
    val commentRepository: CommentRepository = getKoin().get()
    // 点击菜单项会立刻关闭菜单，绑在组合上的 scope 会随菜单销毁而取消，
    // 请求就发不出去；与 VideoActionMenu 一致，用独立的 scope
    val scope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    // 菜单打开时对登录态取快照，不响应运行时登出
    val isLogin = remember { Prefs.isLogin }
    val isOwnComment = isLogin && comment.mid == Prefs.uid
    val hasPictures = comment.pictures.isNotEmpty() || extractUrls(comment.content).isNotEmpty()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val items = buildList {
        if (hasPictures) {
            add(
                CardActionMenuItem(icon = Icons.Rounded.Image, text = "查看图片或链接二维码") {
                    onViewPictures(comment)
                }
            )
        }
        if (isLogin) {
            add(
                CardActionMenuItem(
                    icon = if (liked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                    text = if (liked) "取消点赞" else "点赞",
                    tint = if (liked) CommentActionedColor else null
                ) {
                    scope.launch {
                        runCatching {
                            commentRepository.likeComment(
                                oid = comment.oid,
                                type = comment.type,
                                rpid = comment.rpid,
                                like = !liked
                            )
                        }.onSuccess {
                            onLikedChanged(comment, !liked)
                            (if (liked) "已取消点赞" else "已点赞").toast(context)
                        }.onFailure {
                            (it.message ?: if (liked) "取消点赞失败" else "点赞失败").toast(context)
                        }
                    }
                }
            )
            add(
                CardActionMenuItem(icon = Icons.AutoMirrored.Rounded.Reply, text = "回复") {
                    onReply(comment)
                }
            )
            if (isOwnComment) {
                add(
                    CardActionMenuItem(
                        icon = Icons.Rounded.Delete,
                        text = "删除",
                        textColor = CommentActionedColor,
                        // 删除要先确认，菜单保持打开，确认弹窗叠在菜单之上
                        dismissOnClick = false
                    ) {
                        showDeleteConfirm = true
                    }
                )
            }
        }
    }

    // 未登录且评论里没有图片/链接时没有任何可执行的操作，提示登录后收起
    if (items.isEmpty()) {
        LaunchedEffect(Unit) {
            "请先登录".toast(context)
            onDismiss()
        }
        return
    }

    CardActionMenu(
        show = true,
        onDismiss = onDismiss,
        items = items
    )

    if (showDeleteConfirm) {
        DeleteCommentConfirmDialog(
            onDismiss = {
                showDeleteConfirm = false
                onDismiss()
            },
            onConfirm = {
                showDeleteConfirm = false
                onDismiss()
                scope.launch {
                    runCatching {
                        commentRepository.deleteComment(
                            oid = comment.oid,
                            type = comment.type,
                            rpid = comment.rpid
                        )
                    }.onSuccess {
                        "已删除".toast(context)
                        onDeleted(comment)
                    }.onFailure {
                        (it.message ?: "删除失败").toast(context)
                    }
                }
            }
        )
    }
}

@Composable
private fun DeleteCommentConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val dismissFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { dismissFocusRequester.requestFocus() }
    }

    TvAlertDialog(
        onDismissRequest = onDismiss,
        title = { TvText(text = "删除评论") },
        text = { TvText(text = "删除后无法恢复，确定删除这条评论吗？") },
        confirmButton = {
            Button(
                modifier = Modifier.padding(end = 8.dp),
                onClick = onConfirm
            ) {
                TvText(text = "删除")
            }
        },
        dismissButton = {
            OutlinedButton(
                modifier = Modifier.focusRequester(dismissFocusRequester),
                onClick = onDismiss
            ) {
                TvText(text = "取消")
            }
        }
    )
}
