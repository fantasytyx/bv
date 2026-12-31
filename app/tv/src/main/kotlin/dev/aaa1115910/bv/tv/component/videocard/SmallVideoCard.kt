package dev.aaa1115910.bv.tv.component.videocard

import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aaa1115910.bv.player.component.TvText
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.entity.carddata.VideoCardData
import dev.aaa1115910.bv.tv.component.UpIcon
import dev.aaa1115910.bv.tv.util.rememberCachedVectorBitmapPainter
import dev.aaa1115910.bv.ui.theme.BVTheme
import dev.aaa1115910.bv.util.ImageSize
import dev.aaa1115910.bv.util.resizedImageUrl

/**
 * SmallVideoCard 在给定列宽下的总高度：顶部内边距 3dp + 1.6 比例封面（宽为列宽减左右各 3dp）
 * + 8dp 间隔 + 79dp 信息区。综合搜索等混排列表用它把其他卡片对齐到视频卡高度。
 */
internal fun smallVideoCardHeight(columnWidth: Dp): Dp =
    (columnWidth - 6.dp) / 1.6f + 90.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SmallVideoCard(
    modifier: Modifier = Modifier,
    data: VideoCardData,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    onFocus: () -> Unit = {},
    /** 仅用于预览：没有真实焦点时也绘制聚焦态背景 */
    initialFocus: Boolean = false,
    unfocusedBorderColor: Color? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val showFocused = isFocused || initialFocus
    val cardShape = MaterialTheme.shapes.medium
    val onBackground = MaterialTheme.colorScheme.onBackground
    val interactionSource = remember { MutableInteractionSource() }

    // Lightweight focus container replacing tv.material3.Surface: avoids per-card
    // nested rounded-rect RenderNode clips, transparent border strokes, and focus
    // indication animations on unfocused grid items.
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                when {
                    showFocused -> Modifier
                        .background(onBackground.copy(alpha = 0.2f), cardShape)
                        .border(2.dp, onBackground.copy(alpha = 0.7f), cardShape)
                    unfocusedBorderColor != null -> Modifier
                        .border(2.dp, unfocusedBorderColor, cardShape)
                    else -> Modifier
                }
            )
            .onFocusChanged {
                val focused = it.isFocused
                if (isFocused != focused) isFocused = focused
                if (focused) onFocus()
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(top = 3.dp, start = 3.dp, end = 3.dp),
    ) {
        CardCover(
            modifier = Modifier
                .graphicsLayer {
                    shape = cardShape
                    clip = true
                }
                .background(CardCoverPlaceholderColor),
            cover = data.cover,
            play = data.playString,
            danmaku = data.danmakuString,
            time = data.timeString,
            badges = data.coverBadges
        )
        Spacer(modifier = Modifier.height(8.dp))
        CardInfo(
            modifier = Modifier
                .fillMaxWidth()
                .height(79.dp)
                .padding(horizontal = 1.dp),
            title = data.title,
            upName = data.upName,
            pubTime = data.pubTime
        )
    }
}

@Composable
private fun CoverBottomInfo(
    play: String,
    danmaku: String,
    time: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(CardCoverBottomScrim)
            .padding(start = 10.dp, end = 10.dp, top = 22.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (play.isNotBlank()) {
            Icon(
                painter = rememberCachedVectorBitmapPainter(R.drawable.ic_play_count),
                contentDescription = null,
                tint = Color.White
            )
            Spacer(Modifier.width(2.dp))
            TvText(
                text = play,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White
            )
        }

        if (danmaku.isNotBlank()) {
            if (play.isNotBlank()) Spacer(Modifier.width(8.dp))
            Icon(
                painter = rememberCachedVectorBitmapPainter(R.drawable.ic_danmaku_count),
                contentDescription = null,
                tint = Color.White
            )
            Spacer(Modifier.width(2.dp))
            TvText(
                text = danmaku,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White
            )
        }

        Spacer(Modifier.weight(1f))
        TvText(
            text = time,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
            maxLines = 1
        )
    }
}

private val CardCoverBottomScrim = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            Color.Black.copy(alpha = 0.8f)
        )
    )
private val CardCoverPlaceholderColor = Color(0xFF1F1F1F)

@Composable
fun CardCover(
    modifier: Modifier = Modifier,
    cover: String,
    play: String,
    danmaku: String,
    time: String,
    badges: List<String> = emptyList(),
    showInfo: Boolean = true
) {
    val context = LocalContext.current
    val imageModel = remember(cover) {
        ImageRequest.Builder(context)
            .data(cover.resizedImageUrl(ImageSize.SmallVideoCardCover))
            // Use the card's measured bounds for downsampling without exact scaling overhead.
            .precision(Precision.INEXACT)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter
    ) {
        AsyncImage(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.6f),
            model = imageModel,
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
        if (badges.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .padding(5.dp)
                    .align(Alignment.TopEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                badges.forEach { badge ->
                    if (badge == "互动视频") {
                        Row(
                            modifier = Modifier
                                .background(
                                    color = Color.Black.copy(0.3f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 4.dp, vertical = 0.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = null,
                                tint = Color.White
                            )
                            TvText(
                                text = badge,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    } else {
                        TvText(
                            modifier = Modifier
                                .background(
                                    color = Color.Black.copy(0.3f),
                                    shape = MaterialTheme.shapes.extraSmall
                                )
                                .padding(horizontal = 4.dp, vertical = 0.dp),
                            text = badge,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        if (showInfo) {
            CoverBottomInfo(
                play = play,
                danmaku = danmaku,
                time = time
            )
        }
    }
}

@Composable
private fun CardInfo(
    modifier: Modifier = Modifier,
    title: String,
    upName: String,
    pubTime: String?
) {
    val baseTitleStyle = MaterialTheme.typography.titleMedium
    val titleStyle = remember(baseTitleStyle) { baseTitleStyle.copy(fontSize = 15.sp) }
    Column(modifier = modifier) {
        TvText(
            modifier = Modifier,
            text = title,
            style = titleStyle,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (upName.isNotEmpty()) {
                UpIcon()
                TvText(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 2.dp),
                    text = upName,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            pubTime?.let {
                TvText(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Visible
                )
            }
        }
    }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SmallVideoCardWithoutFocusPreview() {
    val data = VideoCardData(
        avid = 0,
        title = "震惊！太震惊了！真的是太震惊了！我的天呐！真TMD震惊！",
        cover = "http://i2.hdslb.com/bfs/archive/af17fc07b8f735e822563cc45b7b5607a491dfff.jpg",
        upName = "震惊！太震惊了！真的是太震惊了！我的天呐！真TMD震惊！",
        play = 2333,
        danmaku = 666,
        time = 2333 * 1000,
        pubTime = "3小时前",
        isInteractive = true,
        isChargingArc = true
    )
    BVTheme {
        Surface(
            modifier = Modifier.width(300.dp)
        ) {
            SmallVideoCard(
                modifier = Modifier.padding(20.dp),
                data = data,
                initialFocus = false
            )
        }
    }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SmallVideoCardWithFocusPreview() {
    val data = VideoCardData(
        avid = 0,
        title = "震惊！太震惊了！真的是太震惊了！我的天呐！真TMD震惊！",
        cover = "http://i2.hdslb.com/bfs/archive/af17fc07b8f735e822563cc45b7b5607a491dfff.jpg",
        upName = "bishi",
        play = 2333,
        danmaku = 666,
        time = 2333 * 1000,
        pubTime = "3小时前"
    )
    BVTheme {
        Surface(
            modifier = Modifier.width(300.dp)
        ) {
            SmallVideoCard(
                modifier = Modifier.padding(20.dp),
                data = data,
                initialFocus = true
            )
        }
    }
}

@Preview(device = "id:tv_1080p")
@Preview(device = "id:tv_1080p", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SmallVideoCardsPreview() {
    val data = VideoCardData(
        avid = 0,
        title = "震惊！太震惊了！真的是太震惊了！我的天呐！真TMD震惊！",
        //cover = "http://i2.hdslb.com/bfs/archive/af17fc07b8f735e822563cc45b7b5607a491dfff.jpg",
        cover = "",
        upName = "bishi",
        play = 2333,
        danmaku = 666,
        time = 2333 * 1000,
        pubTime = "3小时前"
    )
    BVTheme {
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(20) {
                item {
                    SmallVideoCard(
                        data = data
                    )
                }
            }
        }
    }
}
