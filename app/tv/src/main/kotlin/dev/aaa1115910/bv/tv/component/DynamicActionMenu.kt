package dev.aaa1115910.bv.tv.component

import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import dev.aaa1115910.biliapi.entity.FavoriteResourceType
import dev.aaa1115910.biliapi.entity.user.DynamicItem
import dev.aaa1115910.bv.tv.activities.dynamic.DynamicDetailActivity
import dev.aaa1115910.bv.tv.activities.user.ArticleActivity
import dev.aaa1115910.bv.tv.activities.user.FollowActivity
import dev.aaa1115910.bv.tv.activities.video.UpInfoActivity
import dev.aaa1115910.bv.tv.manager.DynamicUserActionManager
import dev.aaa1115910.bv.tv.screens.user.opusId
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private val ActionedColor = Color(0xfffb7299)

/**
 * 动态卡片的长按菜单：视频卡直接复用 [VideoActionMenu]，其余卡片用 [CardActionMenu] 拼动态专属项。
 * 点赞/收藏状态由 [DynamicUserActionManager] 持有，菜单每次打开都会刷新一次服务端状态。
 */
@Composable
fun DynamicActionMenu(
    show: Boolean,
    dynamic: DynamicItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    // 点击菜单项会立刻关闭菜单。绑在组合上的 scope 会随菜单销毁而取消，
    // 请求中途被取消就表现为「点了没反应」（点赞/收藏都没生效），所以用独立的 scope，
    // 与 VideoActionMenu 一致。
    val scope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    val video = dynamic.video
    val upInfo: () -> Unit = {
        if (dynamic.author.mid > 0) {
            UpInfoActivity.actionStart(
                context = context,
                mid = dynamic.author.mid,
                name = dynamic.author.author,
                face = dynamic.author.avatar
            )
        }
    }
    val followList: () -> Unit = {
        context.startActivity(Intent(context, FollowActivity::class.java))
    }

    // 视频卡：详情/点赞/收藏/投币/稍后再看全部交给现成的视频菜单
    if (video != null) {
        VideoActionMenu(
            show = show,
            aid = video.aid,
            upId = dynamic.author.mid,
            upName = dynamic.author.author,
            upFace = dynamic.author.avatar,
            onDismiss = onDismiss,
            showUpInfoAction = true,
            resourceType = FavoriteResourceType.Video,
            extraItems = listOf(
                VideoActionMenuExtraItem(
                    CardActionMenuItem(icon = Icons.Rounded.People, text = "已关注 UP 列表") {
                        followList()
                    }
                )
            )
        )
        return
    }

    val dynamicId = dynamic.id
    // 图文/文章（opus）动态进图文详情、菜单里有收藏；其余卡片进动态详情
    val isOpus = DynamicUserActionManager.isOpus(dynamic)
    // 菜单打开时对登录态取快照，不响应运行时登出
    val isLogin = remember { Prefs.isLogin }
    val actionState by DynamicUserActionManager.getStateFlow(dynamic).collectAsState()
    // 列表里的状态不可靠（没有收藏、点赞也可能过期），每次打开都拉一次权威值
    LaunchedEffect(dynamicId) { DynamicUserActionManager.refresh(dynamic) }

    val detail: () -> Unit = {
        val opusId = dynamic.opusId()
        if (opusId != null) {
            ArticleActivity.actionStart(context, opusId)
        } else {
            dynamicId?.let { DynamicDetailActivity.actionStart(context, it) }
        }
    }

    CardActionMenu(
        show = show,
        onDismiss = onDismiss,
        items = buildList {
            add(CardActionMenuItem(icon = Icons.Rounded.Person, text = "UP 主页") { upInfo() })
            add(CardActionMenuItem(icon = Icons.Rounded.Info, text = "详情") { detail() })
            if (isLogin && dynamicId != null) {
                add(
                    CardActionMenuItem(
                        icon = if (actionState.liked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                        text = if (actionState.liked) "已点赞" else "点赞",
                        tint = if (actionState.liked) ActionedColor else null
                    ) {
                        scope.launch {
                            DynamicUserActionManager.setLike(dynamic, like = !actionState.liked)
                                .onFailure { (it.message ?: "点赞失败").toast(context) }
                        }
                    }
                )
                if (isOpus) {
                    add(
                        CardActionMenuItem(
                            icon = if (actionState.favorited) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            text = if (actionState.favorited) "已收藏" else "收藏",
                            tint = if (actionState.favorited) ActionedColor else null
                        ) {
                            scope.launch {
                                DynamicUserActionManager.setFavorite(dynamic, favorite = !actionState.favorited)
                                    .onFailure { (it.message ?: "收藏失败").toast(context) }
                            }
                        }
                    )
                }
            }
            add(CardActionMenuItem(icon = Icons.Rounded.People, text = "已关注 UP 列表") { followList() })
        }
    )
}
