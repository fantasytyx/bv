package dev.aaa1115910.bv.tv.screens.user

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import dev.aaa1115910.bv.player.component.TvText
import coil.compose.AsyncImage
import dev.aaa1115910.biliapi.entity.ugc.toSmartDate
import dev.aaa1115910.biliapi.entity.user.SpaceArticle
import dev.aaa1115910.biliapi.entity.user.SpaceCollection
import dev.aaa1115910.biliapi.entity.user.SpaceSeries
import dev.aaa1115910.bv.tv.component.LoadingTip
import dev.aaa1115910.bv.tv.component.UpIcon
import dev.aaa1115910.bv.util.ImageSize
import dev.aaa1115910.bv.util.resizedImageUrl

@Composable
fun SpaceArticleCard(
    article: SpaceArticle,
    modifier: Modifier = Modifier,
    showUpInfo: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onFocus: () -> Unit
) {
    val likeText = formatCount(article.likeCount)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { if (it.isFocused) onFocus() },
        onClick = onClick,
        onLongClick = onLongClick,
        shape = ClickableSurfaceDefaults.shape(shape = MaterialTheme.shapes.medium),
        scale = ClickableSurfaceDefaults.scale(scale = 1f, focusedScale = 1f),
        border = spaceCardBorder()
    ) {
        Column {
            if (article.cover.isNotBlank()) {
                Box {
                    AsyncImage(
                        model = article.cover.resizedImageUrl(ImageSize.ArticleCardCover),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(156.dp),
                        contentScale = ContentScale.Crop
                    )
                    DynamicBadge(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(5.dp),
                        text = likeText,
                        icon = Icons.Outlined.ThumbUp
                    )
                }
            }
            Column(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TvText(article.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                // 没有封面时没有图片区可以压角标，点赞数仍然放在标题下面
                if (article.cover.isBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            modifier = Modifier.size(14.dp),
                            imageVector = Icons.Outlined.ThumbUp,
                            contentDescription = null,
                            tint = LocalContentColor.current.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        TvText(
                            likeText,
                            color = LocalContentColor.current.copy(alpha = 0.9f),
                            fontSize = 13.sp
                        )
                    }
                }
                if (showUpInfo) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (article.upName.isNotBlank()) {
                            // 跟随 Surface 的内容色，聚焦反色时图标和文字一起变
                            UpIcon(color = LocalContentColor.current)
                            TvText(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 2.dp),
                                text = article.upName,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (article.pubTime.isNotBlank()) {
                            TvText(
                                text = article.pubTime,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Visible
                            )
                        }
                    }
                }
            }
        }
    }
}

fun archiveDisplayTitle(collection: SpaceCollection?, series: SpaceSeries?): String = when {
    collection != null -> "合集·${collection.title}"
    series != null -> "系列·${series.title}"
    else -> ""
}

@Composable
private fun spaceCardBorder() = ClickableSurfaceDefaults.border(
    focusedBorder = Border(
        border = BorderStroke(
            width = 2.dp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        ),
        shape = MaterialTheme.shapes.medium,
        inset = 2.dp
    )
)

@Composable
fun SpaceCollectionCard(
    title: String,
    cover: String,
    videoCount: Int,
    typeLabel: String,
    updateTime: Long?,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onFocus: () -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { if (it.isFocused) onFocus() },
        onClick = onClick,
        onLongClick = onLongClick,
        shape = ClickableSurfaceDefaults.shape(shape = MaterialTheme.shapes.medium),
        scale = ClickableSurfaceDefaults.scale(scale = 1f, focusedScale = 1f),
        border = spaceCardBorder()
    ) {
        Column {
            if (cover.isNotBlank()) {
                Box {
                    AsyncImage(
                        model = cover.resizedImageUrl(ImageSize.CollectionCardCover),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f),
                        contentScale = ContentScale.Crop
                    )
                    DynamicBadge(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp),
                        text = badgeText ?: "$typeLabel · $videoCount 个视频"
                    )
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TvText(title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                val updateText = remember(updateTime) { updateTime?.toSmartDate() }
                if (updateText != null) {
                    TvText(
                        text = "$updateText 更新",
                        color = LocalContentColor.current.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

/**
 * 列表底部的加载/错误/没有更多状态行。
 *
 * 作为 lazy 列表的 item 使用时不要给它提供 key：内容为空时状态行是唯一的 item，
 * 数据插入到它前面后，布局会按 key 继续把它锚定在视口顶部，首屏就停在列表底部。
 */
@Composable
fun SpaceContentStatus(
    loading: Boolean,
    error: String?,
    hasMore: Boolean,
    onRetry: () -> Unit,
    onFocused: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    // 只有出错时才占焦点：正常翻页/追加时，焦点落在状态行上会因整行被挤出组合而被销毁，
    // 之后焦点就掉到左侧导航栏；出错态没有在途请求，重试按钮的焦点是稳定的
    val canRetry = error != null
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
            .onFocusChanged {
                focused = it.hasFocus
                if (it.hasFocus) onFocused()
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (error != null) {
            TvText(
                text = error,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .then(
                    if (canRetry) {
                        Modifier
                            .background(
                                if (focused) MaterialTheme.colorScheme.surfaceVariant
                                else MaterialTheme.colorScheme.surface
                            )
                            .focusable()
                            .onPreviewKeyEvent { event ->
                                val isConfirm = event.key == Key.DirectionCenter ||
                                    event.key == Key.Enter
                                if (!isConfirm || event.type != KeyEventType.KeyUp) {
                                    return@onPreviewKeyEvent false
                                }
                                // 先把焦点交回上面的卡片再发起请求：重试成功后列表追加，
                                // 留在这一行会被挤出组合、焦点丢失
                                runCatching { focusManager.moveFocus(FocusDirection.Up) }
                                onRetry()
                                true
                            }
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when {
                loading -> LoadingTip()

                error != null -> TvText("重试")

                hasMore -> TvText("加载更多")

                else -> TvText(
                    text = "没有更多内容",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}
