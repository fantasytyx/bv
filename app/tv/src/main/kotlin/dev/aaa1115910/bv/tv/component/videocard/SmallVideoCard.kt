package dev.aaa1115910.bv.tv.component.videocard

import android.content.res.Configuration
import android.graphics.Paint
import android.graphics.Typeface
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.entity.carddata.VideoCardData
import dev.aaa1115910.bv.tv.util.getRoundedCornerMaskBitmaps
import dev.aaa1115910.bv.tv.util.rememberCachedTintedVectorBitmap
import dev.aaa1115910.bv.ui.theme.BVTheme
import dev.aaa1115910.bv.util.ImageSize
import dev.aaa1115910.bv.util.resizedImageUrl
import kotlin.math.roundToInt

private val CardCoverBottomScrim = Color.Black.copy(alpha = 0.56f)
private val CardCoverPlaceholderColor = Color(0xFF1F1F1F)
private val CardCoverCornerRadius = 10.dp
private val CardCoverShape = RoundedCornerShape(CardCoverCornerRadius)
private val MediumTypeface: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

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
    // Match Scaffold's opaque background so unfocused card covers round cleanly with zero GPU clipRRect.
    val unfocusedMaskColor = androidx.compose.material3.MaterialTheme.colorScheme.background
    val interactionSource = remember { MutableInteractionSource() }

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
            modifier = if (showFocused) {
                Modifier
                    .graphicsLayer {
                        shape = CardCoverShape
                        clip = true
                    }
                    .background(CardCoverPlaceholderColor)
            } else {
                Modifier.background(CardCoverPlaceholderColor)
            },
            cover = data.cover,
            play = data.playString,
            danmaku = data.danmakuString,
            time = data.timeString,
            badges = data.coverBadges,
            cornerMaskColor = if (showFocused) null else unfocusedMaskColor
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
fun CardCover(
    modifier: Modifier = Modifier,
    cover: String,
    play: String,
    danmaku: String,
    time: String,
    badges: List<String> = emptyList(),
    showInfo: Boolean = true,
    cornerMaskColor: Color? = null
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val imageModel = remember(cover) {
        ImageRequest.Builder(context)
            .data(cover.resizedImageUrl(ImageSize.SmallVideoCardCover))
            // Keep zero-copy HardwareBitmap (no software RoundedCornersTransformation).
            .precision(Precision.INEXACT)
            .crossfade(false)
            .build()
    }

    val playIcon = if (showInfo && play.isNotBlank()) {
        rememberCachedTintedVectorBitmap(R.drawable.ic_play_count, android.graphics.Color.WHITE)
    } else null
    val danmakuIcon = if (showInfo && danmaku.isNotBlank()) {
        rememberCachedTintedVectorBitmap(R.drawable.ic_danmaku_count, android.graphics.Color.WHITE)
    } else null

    val coverTextPaint = remember(density) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = with(density) { 12.sp.toPx() }
            typeface = Typeface.DEFAULT
        }
    }
    val cornerRadiusPx = remember(density) { with(density) { CardCoverCornerRadius.toPx().roundToInt() } }
    val cornerMasks = remember(cornerRadiusPx, cornerMaskColor) {
        cornerMaskColor?.let { getRoundedCornerMaskBitmaps(cornerRadiusPx, it.toArgb()) }
    }

    val coverDrawModifier = Modifier.drawWithContent {
        drawContent()
        if (showInfo) {
            val scrimHeight = 34.dp.toPx()
            val scrimTop = size.height - scrimHeight
            drawRect(
                color = CardCoverBottomScrim,
                topLeft = Offset(0f, scrimTop),
                size = Size(size.width, scrimHeight)
            )
            val hPad = 10.dp.toPx()
            val iconGap = 2.dp.toPx()
            val groupGap = 8.dp.toPx()
            val centerY = scrimTop + scrimHeight * 0.5f
            val fm = coverTextPaint.fontMetrics
            val baselineY = centerY - (fm.ascent + fm.descent) * 0.5f

            drawIntoCanvas { canvas ->
                val nc = canvas.nativeCanvas
                var x = hPad
                if (play.isNotBlank()) {
                    playIcon?.let { bmp ->
                        nc.drawBitmap(bmp, x, centerY - bmp.height * 0.5f, null)
                        x += bmp.width + iconGap
                    }
                    nc.drawText(play, x, baselineY, coverTextPaint)
                    x += coverTextPaint.measureText(play)
                }
                if (danmaku.isNotBlank()) {
                    if (play.isNotBlank()) x += groupGap
                    danmakuIcon?.let { bmp ->
                        nc.drawBitmap(bmp, x, centerY - bmp.height * 0.5f, null)
                        x += bmp.width + iconGap
                    }
                    nc.drawText(danmaku, x, baselineY, coverTextPaint)
                }
                if (time.isNotBlank()) {
                    val timeWidth = coverTextPaint.measureText(time)
                    nc.drawText(time, size.width - hPad - timeWidth, baselineY, coverTextPaint)
                }
            }
        }
        if (cornerMasks != null) {
            val r = cornerMasks[0].width.toFloat()
            drawIntoCanvas { canvas ->
                val nc = canvas.nativeCanvas
                nc.drawBitmap(cornerMasks[0], 0f, 0f, null)
                nc.drawBitmap(cornerMasks[1], size.width - r, 0f, null)
                nc.drawBitmap(cornerMasks[2], 0f, size.height - r, null)
                nc.drawBitmap(cornerMasks[3], size.width - r, size.height - r, null)
            }
        }
    }

    if (badges.isEmpty()) {
        AsyncImage(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1.6f)
                .then(coverDrawModifier),
            model = imageModel,
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.BottomCenter
        ) {
            AsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.6f)
                    .then(coverDrawModifier),
                model = imageModel,
                contentDescription = null,
                contentScale = ContentScale.Crop
            )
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
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    } else {
                        Text(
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
    }
}

private class CardInfoDrawCache {
    var widthPx: Int = -1
    var title: String = ""
    var upName: String = ""
    var pubTime: String? = null
    var colorArgb: Int = 0
    var titleLayout: StaticLayout? = null
    var ellipsizedUpName: CharSequence = ""
    var pubTimeWidth: Float = 0f
}

@Composable
private fun CardInfo(
    modifier: Modifier = Modifier,
    title: String,
    upName: String,
    pubTime: String?
) {
    val density = LocalDensity.current
    val textColorArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val upIcon = if (upName.isNotEmpty()) {
        rememberCachedTintedVectorBitmap(R.drawable.ic_up, textColorArgb)
    } else null

    val titlePaint = remember(density, textColorArgb) {
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColorArgb
            textSize = with(density) { 15.sp.toPx() }
            typeface = MediumTypeface
        }
    }
    val upNamePaint = remember(density, textColorArgb) {
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColorArgb
            textSize = with(density) { 12.sp.toPx() }
            typeface = MediumTypeface
        }
    }
    val pubTimePaint = remember(density, textColorArgb) {
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColorArgb
            textSize = with(density) { 11.sp.toPx() }
            typeface = MediumTypeface
        }
    }
    val cache = remember { CardInfoDrawCache() }

    Spacer(
        modifier = modifier.drawBehind {
            val widthInt = size.width.roundToInt().coerceAtLeast(1)
            val gapPx = 4.dp.toPx()
            val endPadPx = 2.dp.toPx()
            val lineSpacingPx = 3.dp.toPx()

            if (cache.widthPx != widthInt ||
                cache.title != title ||
                cache.upName != upName ||
                cache.pubTime != pubTime ||
                cache.colorArgb != textColorArgb
            ) {
                cache.widthPx = widthInt
                cache.title = title
                cache.upName = upName
                cache.pubTime = pubTime
                cache.colorArgb = textColorArgb
                cache.titleLayout = StaticLayout.Builder
                    .obtain(title, 0, title.length, titlePaint, widthInt)
                    .setMaxLines(2)
                    .setEllipsize(TextUtils.TruncateAt.END)
                    .setIncludePad(false)
                    .setLineSpacing(lineSpacingPx, 1f)
                    .build()
                cache.pubTimeWidth = if (pubTime.isNullOrEmpty()) 0f else pubTimePaint.measureText(pubTime)
                val iconWidth = upIcon?.width?.toFloat() ?: 0f
                val reservedRight = if (cache.pubTimeWidth > 0f) cache.pubTimeWidth + gapPx else 0f
                val maxUpWidth = (size.width - iconWidth - gapPx - endPadPx - reservedRight).coerceAtLeast(0f)
                cache.ellipsizedUpName = if (upName.isNotEmpty() && maxUpWidth > 0f) {
                    TextUtils.ellipsize(upName, upNamePaint, maxUpWidth, TextUtils.TruncateAt.END)
                } else {
                    ""
                }
            }

            drawIntoCanvas { canvas ->
                val nc = canvas.nativeCanvas
                cache.titleLayout?.draw(nc)

                val metaRowHeight = 24.dp.toPx()
                val metaCenterY = size.height - metaRowHeight * 0.5f
                if (upName.isNotEmpty()) {
                    var x = 0f
                    upIcon?.let { bmp ->
                        nc.drawBitmap(bmp, x, metaCenterY - bmp.height * 0.5f, null)
                        x += bmp.width + gapPx
                    }
                    val upText = cache.ellipsizedUpName
                    if (upText.isNotEmpty()) {
                        val fm = upNamePaint.fontMetrics
                        val baseY = metaCenterY - (fm.ascent + fm.descent) * 0.5f
                        nc.drawText(upText, 0, upText.length, x, baseY, upNamePaint)
                    }
                }
                if (!pubTime.isNullOrEmpty()) {
                    val fm = pubTimePaint.fontMetrics
                    val baseY = metaCenterY - (fm.ascent + fm.descent) * 0.5f
                    nc.drawText(pubTime, size.width - cache.pubTimeWidth, baseY, pubTimePaint)
                }
            }
        }
    )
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
