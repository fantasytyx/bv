package dev.aaa1115910.bv.tv.component

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapRegionDecoder
import android.graphics.Rect
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ZoomIn
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.disk.DiskCache
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Size
import dev.aaa1115910.biliapi.entity.Picture
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.bv.util.DialogDrawInvalidation
import dev.aaa1115910.bv.util.observeDialogDrawInvalidation
import dev.aaa1115910.bv.util.rememberDialogDrawInvalidation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.math.roundToInt
import kotlin.math.sqrt
import dev.aaa1115910.bv.util.isDpadDown
import dev.aaa1115910.bv.util.isDpadLeft
import dev.aaa1115910.bv.util.isDpadRight
import dev.aaa1115910.bv.util.isDpadUp
import dev.aaa1115910.bv.util.isKeyDown

/**
 * 单张图片解码后的最长边上限（像素）。
 *
 * 部分设备 GPU 的最大纹理尺寸只有 4096；超过后硬件位图上传纹理会失败并让 RenderThread 崩溃
 * （`GL errors!` / `glTexImage2D` 返回 `GL_INVALID_VALUE`）。4096 同时把硬件位图/软件位图
 * 的内存占用封顶在可控范围（最坏约 64MB，常见长图只有几 MB）。
 */
internal const val DecodeMaxLongestSide = 4096

/** 把解码尺寸的最长边限制在 [maxLongestSide] 以内，保持宽高比（只缩不放）。 */
internal fun limitDecodeLongestSide(
    size: IntSize,
    maxLongestSide: Int = DecodeMaxLongestSide
): IntSize {
    val longest = maxOf(size.width, size.height)
    if (longest <= maxLongestSide || maxLongestSide <= 0) return size
    val scale = maxLongestSide.toFloat() / longest
    return IntSize(
        width = (size.width * scale).roundToInt().coerceAtLeast(1),
        height = (size.height * scale).roundToInt().coerceAtLeast(1)
    )
}

/**
 * 大图查看器的解码尺寸（像素）。
 *
 * 按原图尺寸解码会把相机直出的大图整张读进内存（8000×4000 就有 128MB），超过 Canvas 能绘制的
 * 上限（约 100MB）会直接崩（`Canvas: trying to draw too large … bitmap`）。而屏幕上最多也就显示
 * 这么多像素，所以按原图比例缩到「一屏的像素数」以内：1080p 下约 200 万像素（8MB），放大查看时
 * 按这个分辨率放大；最长边再限制在 [DecodeMaxLongestSide] 以内，避免超过部分 GPU 的纹理上限。
 *
 * @param width 原图宽（像素），0 表示接口没给
 */
internal fun decodeImageSize(
    width: Int,
    height: Int,
    screen: IntSize
): IntSize {
    val maxPixels = screen.width.toLong() * screen.height
    if (width <= 0 || height <= 0 || maxPixels <= 0) {
        return IntSize(screen.width.coerceAtLeast(1), screen.height.coerceAtLeast(1))
    }
    // 只缩不放：原图比一屏还小时按原尺寸解码
    val scale = minOf(1f, sqrt(maxPixels.toFloat() / (width.toLong() * height).toFloat()))
    return limitDecodeLongestSide(
        IntSize(
            width = (width * scale).toInt().coerceAtLeast(1),
            height = (height * scale).toInt().coerceAtLeast(1)
        )
    )
}

/**
 * 图片按 [ContentScale.Inside] 贴合视口后的显示比例：只缩小不放大。
 *
 * @return 1 表示按原图尺寸显示
 */
internal fun fitScale(
    imageWidth: Float,
    imageHeight: Float,
    viewportWidth: Float,
    viewportHeight: Float
): Float {
    if (imageWidth <= 0f || imageHeight <= 0f || viewportWidth <= 0f || viewportHeight <= 0f) return 1f
    return minOf(1f, viewportWidth / imageWidth, viewportHeight / imageHeight)
}

/** 平移时允许图片边缘越过屏幕边缘的距离，固定值保证上下左右露出的背景一样大 */
private val PanOvershoot = 48.dp

/** 页码指示器无操作后自动淡出的时长（毫秒） */
private const val PageIndicatorAutoHideMillis = 1_750L

/** 无操作后自动轮播下一张图片的间隔（毫秒） */
private const val AutoCarouselIntervalMillis = 5_000L

/**
 * 图片单边最多能平移的距离（像素）。
 *
 * 图片超出视口的部分可以全部拉进来（边缘正好贴住视口边缘），再额外多出 [overshoot] 像素，
 * 让图片边缘能往屏幕里挪一点、露出背景，方便看出图片边界；
 * 该方向上没有超出视口时不允许移动，这样未放大时图片仍然居中。
 */
internal fun panLimit(contentLength: Float, viewportLength: Float, overshoot: Float): Float {
    val overflow = (contentLength - viewportLength) / 2f
    return if (overflow <= 0f) 0f else overflow + overshoot
}

/**
 * 查看器里的「超长图」判定：高 ≥ 宽 × 2（宽高 1:2 及以上）。
 *
 * 这类图按整图适配屏幕时会被高度压成很窄的一条，即使放大 3 倍也看不清，所以改为按宽度适配。
 */
internal fun isWidthFitLongImage(width: Int, height: Int): Boolean =
    width > 0 && height > 0 && height.toLong() >= width.toLong() * 2L

/**
 * 查看器的基准显示比例（原图像素 → 屏幕像素）。
 *
 * - 普通图：整图适配屏幕（只缩不放，不超出一屏）。
 * - 超长图（见 [isWidthFitLongImage]）：按宽度适配，显示宽度等于视口宽度。
 */
internal fun viewerBaseScale(
    width: Int,
    height: Int,
    viewportWidth: Float,
    viewportHeight: Float
): Float {
    if (width <= 0 || height <= 0 || viewportWidth <= 0f || viewportHeight <= 0f) return 1f
    return if (isWidthFitLongImage(width, height)) {
        viewportWidth / width
    } else {
        fitScale(width.toFloat(), height.toFloat(), viewportWidth, viewportHeight)
    }
}

/** 超长图分片解码的单个 tile 最大像素数：约 5.6MB（ARGB_8888） */
internal const val TallImageTileMaxPixels = 1_400_000

/** 宽度适配（100%）时每个分片在屏幕上的目标高度占视口高度的比例：半屏一片 */
internal const val TallImageTileScreenHeightFraction = 0.5f

/** 单个分片在视口上下各多预解码视口高度的比例，合计可见窗口为 2 屏 */
internal const val TallImageTileOverscanFraction = 0.5f

internal data class TallImageTileSpec(
    val inSampleSize: Int,
    val tileSourceHeight: Int,
    val decodedWidth: Int,
    val decodedHeight: Int
)

/**
 * 超长图的分片方案。
 *
 * 分片在屏幕上的高度固定为视口的一半（宽度适配 100% 时），再用尽量小的 2 的幂采样率保证：
 * 单块解码后的最长边 ≤ [maxDecodedLongestSide]（GPU 纹理安全上限）、像素数 ≤ [maxTilePixels]。
 *
 * 一屏加上下半屏预解码最多跨 5 片，每片最多 [maxTilePixels] 像素（约 5.6MB），
 * 合计不超过 28MB，能被 [TallImageTileCacheBytes]（32MB）全部装下；
 * 不会出现分片太矮、可见区域需要的片数超过缓存容量而缺块的问题。
 */
internal fun tallImageTileSpec(
    sourceWidth: Int,
    sourceHeight: Int,
    viewportWidth: Float,
    viewportHeight: Float,
    maxTilePixels: Int = TallImageTileMaxPixels,
    maxDecodedLongestSide: Int = DecodeMaxLongestSide
): TallImageTileSpec {
    if (sourceWidth <= 0 || sourceHeight <= 0 || viewportWidth <= 0f || viewportHeight <= 0f) {
        return TallImageTileSpec(
            inSampleSize = 1,
            tileSourceHeight = sourceHeight.coerceAtLeast(1),
            decodedWidth = sourceWidth.coerceAtLeast(1),
            decodedHeight = sourceHeight.coerceAtLeast(1)
        )
    }
    val baseScale = viewportWidth / sourceWidth
    val desiredSourceTileHeight = ((viewportHeight * TallImageTileScreenHeightFraction) / baseScale)
        .roundToInt()
        .coerceIn(1, sourceHeight)
    var sample = 1
    while (true) {
        val decodedWidth = (sourceWidth + sample - 1) / sample
        val decodedHeight = (desiredSourceTileHeight + sample - 1) / sample
        val fitsPixels = decodedWidth.toLong() * decodedHeight <= maxTilePixels
        val fitsTexture = decodedWidth <= maxDecodedLongestSide && decodedHeight <= maxDecodedLongestSide
        if ((fitsPixels && fitsTexture) || sample >= maxDecodedLongestSide) {
            return TallImageTileSpec(
                inSampleSize = sample,
                tileSourceHeight = desiredSourceTileHeight,
                decodedWidth = decodedWidth,
                decodedHeight = decodedHeight
            )
        }
        sample *= 2
    }
}

internal fun tallImageTileCount(sourceHeight: Int, tileSourceHeight: Int): Int {
    if (sourceHeight <= 0 || tileSourceHeight <= 0) return 0
    return (sourceHeight + tileSourceHeight - 1) / tileSourceHeight
}

/**
 * 当前视口可见（含上下 [overscanPx] 预解码余量）的 tile 下标范围。
 *
 * @param totalScale 原图像素 → 屏幕像素的总比例（宽度适配基准比例 × 缩放档位）
 * @param offsetY 以视口中心为基准的纵向平移量（向下为正），与查看器平移逻辑一致
 */
internal fun visibleTallTileRange(
    sourceHeight: Int,
    tileSourceHeight: Int,
    viewportHeight: Float,
    totalScale: Float,
    offsetY: Float,
    overscanPx: Float
): IntRange? {
    if (sourceHeight <= 0 || tileSourceHeight <= 0 || viewportHeight <= 0f || totalScale <= 0f) return null
    val contentHeight = sourceHeight * totalScale
    val top = (viewportHeight - contentHeight) / 2f + offsetY
    val startSource = (((-top - overscanPx) / totalScale).coerceIn(0f, sourceHeight.toFloat()))
    val endSource = (((viewportHeight - top + overscanPx) / totalScale).coerceIn(0f, sourceHeight.toFloat()))
    if (endSource <= startSource) return null
    val tileCount = tallImageTileCount(sourceHeight, tileSourceHeight)
    val firstTile = (startSource / tileSourceHeight).toInt().coerceIn(0, tileCount - 1)
    val lastTile = ((endSource - 0.0001f) / tileSourceHeight).toInt().coerceIn(firstTile, tileCount - 1)
    return firstTile..lastTile
}

/**
 * 全屏图片查看器
 *
 * @param pictures 图片列表
 * @param initialIndex 初始显示的图片索引
 * @param onDismiss 关闭回调
 * @param bitmapOverrides 指定索引使用内存位图替代 URL 加载
 */
@Composable
fun FullscreenImageViewer(
    pictures: List<Picture>,
    initialIndex: Int = 0,
    onDismiss: () -> Unit,
    bitmapOverrides: Map<Int, ImageBitmap> = emptyMap()
) {
    var currentIndex by remember { mutableIntStateOf(initialIndex) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var viewportWidthPx by remember { mutableFloatStateOf(0f) }
    var viewportHeightPx by remember { mutableFloatStateOf(0f) }
    var imageWidthPx by remember { mutableFloatStateOf(0f) }
    var imageHeightPx by remember { mutableFloatStateOf(0f) }
    var showPageIndicator by remember { mutableStateOf(true) }
    // 每次用户操作递增，用于重置页码指示器与自动轮播的计时
    var userInteractionCount by remember { mutableIntStateOf(0) }

    val density = LocalDensity.current
    val panStepPx = with(density) { 40.dp.toPx() }
    val tallPanStepPx = with(density) { 96.dp.toPx() }
    val panOvershootPx = with(density) { PanOvershoot.toPx() }

    val focusRequester = remember { FocusRequester() }

    val context = LocalContext.current
    val screenSize = LocalWindowInfo.current.containerSize
    val isBitmapItem = currentIndex in bitmapOverrides
    val currentPicture = pictures.getOrNull(currentIndex)
    var tallUnavailableUrl by remember { mutableStateOf<String?>(null) }
    val useTallMode = currentPicture != null &&
        !isBitmapItem &&
        isWidthFitLongImage(currentPicture.width, currentPicture.height) &&
        currentPicture.url != tallUnavailableUrl
    val painter = if (useTallMode) {
        null
    } else if (isBitmapItem) {
        BitmapPainter(bitmapOverrides[currentIndex]!!)
    } else {
        val picture = pictures[currentIndex]
        // 显式给解码尺寸，不能让 Coil 按原图解码：相机直出的大图整张读进内存有上百 MB，
        // 超过 Canvas 能绘制的上限（100MB）会直接崩（"Canvas: trying to draw too large … bitmap"）。
        // 也不再依赖画布尺寸，避免切图时下一张沿用上一张的尺寸、越切越小。
        // 精度保持默认的 INEXACT：只缩小不拉伸，接口没给宽高时也不会被拉成屏幕比例
        val request = remember(picture.url, screenSize) {
            val decodeSize = decodeImageSize(picture.width, picture.height, screenSize)
            ImageRequest.Builder(context)
                .data(picture.url)
                .size(Size(decodeSize.width, decodeSize.height))
                .build()
        }
        rememberAsyncImagePainter(model = request)
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // 页码指示器：初始显示，无操作 2 秒后淡出，按任意键立即重新显示
    LaunchedEffect(userInteractionCount) {
        showPageIndicator = true
        delay(PageIndicatorAutoHideMillis)
        showPageIndicator = false
    }

    // 无操作 5 秒后自动轮播下一张，有操作则重新计时
    LaunchedEffect(userInteractionCount, currentIndex, pictures.size) {
        if (pictures.size <= 1) return@LaunchedEffect
        delay(AutoCarouselIntervalMillis)
        currentIndex = (currentIndex + 1) % pictures.size
        scale = 1f
        offsetX = 0f
        offsetY = 0f
    }

    LaunchedEffect(currentIndex, painter?.intrinsicSize) {
        val intrinsic = painter?.intrinsicSize ?: return@LaunchedEffect
        if (intrinsic.width > 0f && intrinsic.height > 0f &&
            viewportWidthPx > 0f && viewportHeightPx > 0f
        ) {
            imageWidthPx = intrinsic.width
            imageHeightPx = intrinsic.height
        }
    }

    // 超长图按宽度适配时从顶部开始看；切到普通图 / 解码兜底时回到整图居中的初始状态
    LaunchedEffect(currentIndex, useTallMode, viewportWidthPx, viewportHeightPx) {
        if (useTallMode) {
            val picture = pictures.getOrNull(currentIndex) ?: return@LaunchedEffect
            if (viewportWidthPx > 0f && viewportHeightPx > 0f) {
                val baseScale = viewerBaseScale(
                    width = picture.width,
                    height = picture.height,
                    viewportWidth = viewportWidthPx,
                    viewportHeight = viewportHeightPx
                )
                val contentHeight = picture.height * baseScale * scale
                offsetX = 0f
                offsetY = ((contentHeight - viewportHeightPx) / 2f).coerceAtLeast(0f)
            }
        } else {
            scale = 1f
            offsetX = 0f
            offsetY = 0f
        }
    }

    val dialogInvalidation = rememberDialogDrawInvalidation()
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .observeDialogDrawInvalidation(dialogInvalidation)
                .focusRequester(focusRequester)
                .onPreviewKeyEvent { event ->
                    if (!event.isKeyDown()) return@onPreviewKeyEvent false

                    userInteractionCount++

                    fun clampOffset() {
                        if (viewportWidthPx <= 0f || viewportHeightPx <= 0f) {
                            // 尺寸还没测出来时算不出边界，只能保证不偏移
                            offsetX = 0f
                            offsetY = 0f
                            return
                        }
                        if (useTallMode) {
                            val picture = pictures.getOrNull(currentIndex) ?: return
                            val baseScale = viewerBaseScale(
                                width = picture.width,
                                height = picture.height,
                                viewportWidth = viewportWidthPx,
                                viewportHeight = viewportHeightPx
                            )
                            val totalScale = baseScale * scale
                            val limitX = panLimit(picture.width * totalScale, viewportWidthPx, panOvershootPx)
                            val limitY = panLimit(picture.height * totalScale, viewportHeightPx, panOvershootPx)
                            offsetX = offsetX.coerceIn(-limitX, limitX)
                            offsetY = offsetY.coerceIn(-limitY, limitY)
                            return
                        }
                        if (imageWidthPx <= 0f || imageHeightPx <= 0f) {
                            offsetX = 0f
                            offsetY = 0f
                            return
                        }
                        // 屏幕上实际显示的是「原图 × 贴合比例」，边界要按它算而不是原图像素尺寸
                        val fit = fitScale(imageWidthPx, imageHeightPx, viewportWidthPx, viewportHeightPx)
                        val limitX = panLimit(imageWidthPx * fit * scale, viewportWidthPx, panOvershootPx)
                        val limitY = panLimit(imageHeightPx * fit * scale, viewportHeightPx, panOvershootPx)
                        offsetX = offsetX.coerceIn(-limitX, limitX)
                        offsetY = offsetY.coerceIn(-limitY, limitY)
                    }

                    when (event.key) {
                        Key.Back -> {
                            onDismiss()
                            true
                        }
                        Key.Enter, Key.DirectionCenter -> {
                            if (event.nativeKeyEvent.repeatCount > 0) return@onPreviewKeyEvent false
                            val levels = listOf(1f, 1.5f, 2f, 3f)
                            val idx = levels.indexOf(scale).coerceAtLeast(0)
                            val newScale = levels[(idx + 1) % levels.size]
                            val tallPicture = if (useTallMode) pictures.getOrNull(currentIndex) else null
                            if (tallPicture != null && viewportWidthPx > 0f && viewportHeightPx > 0f) {
                                // 超长图放大/缩小时保持视口中心对应的原图位置不变
                                val baseScale = viewerBaseScale(
                                    width = tallPicture.width,
                                    height = tallPicture.height,
                                    viewportWidth = viewportWidthPx,
                                    viewportHeight = viewportHeightPx
                                )
                                val oldTotal = baseScale * scale
                                val newTotal = baseScale * newScale
                                val oldContentWidth = tallPicture.width * oldTotal
                                val oldContentHeight = tallPicture.height * oldTotal
                                val centerSourceX = (oldContentWidth / 2f - offsetX) / oldTotal
                                val centerSourceY = (oldContentHeight / 2f - offsetY) / oldTotal
                                val newContentWidth = tallPicture.width * newTotal
                                val newContentHeight = tallPicture.height * newTotal
                                offsetX = newContentWidth / 2f - centerSourceX * newTotal
                                offsetY = newContentHeight / 2f - centerSourceY * newTotal
                                scale = newScale
                            } else {
                                if (newScale == 1f) {
                                    // 回到 100% 时重新居中
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    val ratio = newScale / scale
                                    offsetX *= ratio
                                    offsetY *= ratio
                                }
                                scale = newScale
                            }
                            clampOffset()
                            true
                        }
                        else -> {
                            val vertical = event.isDpadUp() || event.isDpadDown()
                            val horizontal = event.isDpadLeft() || event.isDpadRight()
                            when {
                                // 超长图 1x 时纵向也超出屏幕：上下键平移；普通图只有放大后才平移
                                vertical && (useTallMode || scale > 1f) -> {
                                    val step = if (useTallMode) tallPanStepPx else panStepPx
                                    when {
                                        event.isDpadUp() -> offsetY += step
                                        event.isDpadDown() -> offsetY -= step
                                    }
                                    clampOffset()
                                    true
                                }
                                horizontal && scale > 1f -> {
                                    when {
                                        event.isDpadLeft() -> offsetX += panStepPx
                                        event.isDpadRight() -> offsetX -= panStepPx
                                    }
                                    clampOffset()
                                    true
                                }
                                else -> {
                                    when {
                                        event.isDpadLeft() -> {
                                            if (pictures.isNotEmpty()) {
                                                currentIndex = (currentIndex - 1 + pictures.size) % pictures.size
                                                scale = 1f; offsetX = 0f; offsetY = 0f
                                            }
                                            true
                                        }
                                        event.isDpadRight() -> {
                                            if (pictures.isNotEmpty()) {
                                                currentIndex = (currentIndex + 1) % pictures.size
                                                scale = 1f; offsetX = 0f; offsetY = 0f
                                            }
                                            true
                                        }
                                        else -> false
                                    }
                                }
                            }
                        }
                    }
                },
            onClick = { userInteractionCount++ },
            colors = ClickableSurfaceDefaults.colors(
                containerColor = Color.Black.copy(alpha = 0.5f),
                focusedContainerColor = Color.Black.copy(alpha = 0.5f),
                pressedContainerColor = Color.Transparent
            ),
            scale = ClickableSurfaceDefaults.scale(focusedScale = 1f, pressedScale = 1f),
            shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(0.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { size ->
                        viewportWidthPx = size.width.toFloat()
                        viewportHeightPx = size.height.toFloat()
                    },
                contentAlignment = Alignment.Center
            ) {
                SideEffect { dialogInvalidation.invalidate() }
                val tallPicture = if (useTallMode) currentPicture else null
                if (tallPicture != null) {
                    // 超长图（高 ≥ 宽 × 2）按宽度适配：分片解码并按宽度铺满视口，上下平移查看
                    TallImageLayer(
                        picture = tallPicture,
                        scale = scale,
                        offsetX = offsetX,
                        offsetY = offsetY,
                        viewportWidth = viewportWidthPx,
                        viewportHeight = viewportHeightPx,
                        invalidation = dialogInvalidation,
                        onUnavailable = { tallUnavailableUrl = tallPicture.url }
                    )
                } else {
                    // 图片（加载指示器仅用于远程图片）
                    if (!isBitmapItem && painter != null) {
                        val painterState = (painter as AsyncImagePainter).state
                        if (painterState is AsyncImagePainter.State.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(36.dp),
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    if (painter != null) {
                        Image(
                            painter = painter,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offsetX
                                    translationY = offsetY
                                },
                            contentScale = ContentScale.Inside
                        )
                    }
                }

                // 页码指示器
                if (showPageIndicator) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 28.dp, end = 20.dp)
                            .background(
                                Color.Black.copy(alpha = 0.5f),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        val contentColor = Color.White.copy(alpha = 0.8f)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TvText(
                                text = "${currentIndex + 1}/${pictures.size}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor
                            )
                            Spacer(modifier = Modifier.size(12.dp))
                            Icon(
                                imageVector = Icons.Filled.ZoomIn,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(2.dp))
                            TvText(
                                text = "${(scale * 100).toInt()}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor
                            )
                        }
                    }
                }
            }
        }
    }
}

internal const val TallImageTileCacheBytes = 32 * 1024 * 1024

private data class TallTileWindow(
    val visible: IntRange,
    val decode: IntRange
)

/**
 * 分片解码顺序：先解码当前视口内的片，再解码视口外的预解码片。
 *
 * 预解码片按离视口的距离由近到远排序，同距离优先下方（快速向下滚更常用），
 * 避免快速滚动时把时间花在即将离开视口的旧分片上。
 */
internal fun tallTileDecodeOrder(visible: IntRange, decodeWindow: IntRange): List<Int> {
    val visibleTiles = visible.toList()
    val overscanTiles = decodeWindow
        .filter { it < visible.first || it > visible.last }
        .sortedWith(
            compareBy<Int> { index ->
                if (index < visible.first) visible.first - index else index - visible.last
            }.thenByDescending { it }
        )
    return visibleTiles + overscanTiles
}

/**
 * 超长图按宽度适配时的图片层。
 *
 * 不把整张长图交给 Coil 解码（1080×11119 解码成单张硬件位图会超过 4096 的 GPU 纹理上限），
 * 也不另建一套文件缓存：直接复用 Coil 磁盘缓存里已有的原图文件，用 [BitmapRegionDecoder]
 * 从该文件按视口分片解码。每片同时受像素预算与最长边 4096 限制，只缓存视口附近几片，
 * 放大、平移时按需补片；读取原文件只产生读操作，不会反复写闪存。
 * 原图尚未进 Coil 磁盘缓存时交由 Coil 正常取图并写入它已有的缓存（统一做容量淘汰）。
 * 解码失败时回调 [onUnavailable]，由外层退回整图适配。
 */
@Composable
private fun TallImageLayer(
    picture: Picture,
    scale: Float,
    offsetX: Float,
    offsetY: Float,
    viewportWidth: Float,
    viewportHeight: Float,
    invalidation: DialogDrawInvalidation,
    onUnavailable: () -> Unit
) {
    val context = LocalContext.current
    var store by remember(picture.url, viewportWidth, viewportHeight) {
        mutableStateOf<TallImageTileStore?>(null)
    }
    var tileVersion by remember(picture.url, viewportWidth, viewportHeight) { mutableIntStateOf(0) }
    val decodeRequests = remember(picture.url, viewportWidth, viewportHeight) {
        Channel<TallTileWindow>(Channel.CONFLATED)
    }
    SideEffect { invalidation.invalidate() }

    LaunchedEffect(picture.url, viewportWidth, viewportHeight) {
        if (viewportWidth <= 0f || viewportHeight <= 0f) return@LaunchedEffect
        var opened: TallImageTileStore? = null
        var snapshot: DiskCache.Snapshot? = null
        try {
            snapshot = openTallImageSnapshot(context.applicationContext, picture.url)
                ?: throw IOException("原图不在缓存中")
            val file = snapshot.data.toFile()
            @Suppress("DEPRECATION")
            val decoder: BitmapRegionDecoder? = withContext(Dispatchers.IO) {
                BitmapRegionDecoder.newInstance(file.absolutePath, false)
            }
            if (decoder != null && decoder.width > 0 && decoder.height > 0) {
                opened = TallImageTileStore(
                    decoder = decoder,
                    snapshot = snapshot,
                    sourceWidth = decoder.width,
                    sourceHeight = decoder.height,
                    viewportWidth = viewportWidth,
                    viewportHeight = viewportHeight
                )
                store = opened
            } else {
                decoder?.recycle()
                throw IOException("无法解码长图")
            }
        } catch (e: CancellationException) {
            if (opened != null) opened?.close() else snapshot?.close()
            throw e
        } catch (e: Throwable) {
            if (opened != null) opened?.close() else snapshot?.close()
            onUnavailable()
        }
    }

    DisposableEffect(picture.url, viewportWidth, viewportHeight) {
        onDispose {
            decodeRequests.close()
            store?.close()
        }
    }

    val currentStore = store
    if (currentStore == null) {
        CircularProgressIndicator(
            modifier = Modifier.size(36.dp),
            color = Color.White.copy(alpha = 0.8f)
        )
        return
    }

    val baseScale = viewerBaseScale(
        width = picture.width,
        height = picture.height,
        viewportWidth = viewportWidth,
        viewportHeight = viewportHeight
    )
    val totalScale = baseScale * scale

    val visibleRange = visibleTallTileRange(
        sourceHeight = currentStore.sourceHeight,
        tileSourceHeight = currentStore.tileSourceHeight,
        viewportHeight = viewportHeight,
        totalScale = totalScale,
        offsetY = offsetY,
        overscanPx = 0f
    )
    val decodeRange = visibleTallTileRange(
        sourceHeight = currentStore.sourceHeight,
        tileSourceHeight = currentStore.tileSourceHeight,
        viewportHeight = viewportHeight,
        totalScale = totalScale,
        offsetY = offsetY,
        overscanPx = viewportHeight * TallImageTileOverscanFraction
    )
    LaunchedEffect(visibleRange, decodeRange, decodeRequests) {
        if (visibleRange != null && decodeRange != null) {
            decodeRequests.trySend(TallTileWindow(visibleRange, decodeRange))
        }
    }

    // 常驻解码循环：不随 offset 变化取消，避免快速平移时解码任务被反复打断、
    // 或分片已入库却漏掉通知导致画面不刷新。新窗口通过 conflated channel 覆盖旧请求。
    LaunchedEffect(currentStore, decodeRequests) {
        for (window in decodeRequests) {
            for (index in tallTileDecodeOrder(window.visible, window.decode)) {
                if (currentStore.cached(index) != null) continue
                val bitmap = currentStore.decode(index)
                if (bitmap == null) {
                    onUnavailable()
                    return@LaunchedEffect
                }
                tileVersion++
                invalidation.invalidate()
            }
        }
    }

    key(tileVersion) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (viewportWidth <= 0f || viewportHeight <= 0f || totalScale <= 0f) return@Canvas
            val contentWidth = picture.width * totalScale
            val contentHeight = picture.height * totalScale
            val left = (viewportWidth - contentWidth) / 2f + offsetX
            val top = (viewportHeight - contentHeight) / 2f + offsetY
            val range = visibleTallTileRange(
                sourceHeight = currentStore.sourceHeight,
                tileSourceHeight = currentStore.tileSourceHeight,
                viewportHeight = viewportHeight,
                totalScale = totalScale,
                offsetY = offsetY,
                overscanPx = viewportHeight * TallImageTileOverscanFraction
            ) ?: return@Canvas
            val dstLeft = left.roundToInt()
            val dstWidth = contentWidth.roundToInt().coerceAtLeast(1)
            for (index in range) {
                val bitmap = currentStore.cached(index) ?: continue
                val tileTop = currentStore.tileTop(index)
                val dstTop = (top + tileTop * totalScale).roundToInt()
                val dstBottom = (top + currentStore.tileBottom(index) * totalScale).roundToInt()
                drawImage(
                    image = bitmap.asImageBitmap(),
                    dstOffset = IntOffset(x = dstLeft, y = dstTop),
                    dstSize = IntSize(
                        width = dstWidth,
                        height = (dstBottom - dstTop).coerceAtLeast(1)
                    ),
                    filterQuality = FilterQuality.Low
                )
            }
        }
    }
}

private class TallImageTileStore(
    private val decoder: BitmapRegionDecoder,
    private val snapshot: DiskCache.Snapshot,
    val sourceWidth: Int,
    val sourceHeight: Int,
    viewportWidth: Float,
    viewportHeight: Float
) {
    private val spec = tallImageTileSpec(sourceWidth, sourceHeight, viewportWidth, viewportHeight)
    private val inSampleSize = spec.inSampleSize
    val tileSourceHeight = spec.tileSourceHeight
    private val decoderLock = Any()
    private val decodeMutex = Mutex()
    private val cache = object : LruCache<Int, Bitmap>(TallImageTileCacheBytes) {
        override fun sizeOf(key: Int, value: Bitmap): Int = value.byteCount
    }
    @Volatile
    private var closed = false

    fun tileTop(index: Int): Int = index * tileSourceHeight

    fun tileBottom(index: Int): Int = minOf(sourceHeight, (index + 1) * tileSourceHeight)

    fun cached(index: Int): Bitmap? = cache.get(index)

    suspend fun decode(index: Int): Bitmap? {
        cache.get(index)?.let { return it }
        return decodeMutex.withLock {
            cache.get(index)?.let { return@withLock it }
            if (closed) return@withLock null
            withContext(Dispatchers.IO) {
                try {
                    val options = BitmapFactory.Options().apply { inSampleSize = this@TallImageTileStore.inSampleSize }
                    val bitmap: Bitmap? = synchronized(decoderLock) {
                        if (closed || decoder.isRecycled) {
                            null
                        } else {
                            decoder.decodeRegion(
                                Rect(0, tileTop(index), sourceWidth, tileBottom(index)),
                                options
                            )
                        }
                    }
                    if (bitmap != null) cache.put(index, bitmap)
                    bitmap
                } catch (e: CancellationException) {
                    throw e
                } catch (e: OutOfMemoryError) {
                    null
                } catch (e: Exception) {
                    null
                }
            }
        }
    }

    fun close() {
        closed = true
        synchronized(decoderLock) {
            if (!decoder.isRecycled) decoder.recycle()
        }
        cache.evictAll()
        snapshot.close()
    }
}

/**
 * 取 Coil 磁盘缓存里的原图快照（持有 snapshot 期间该缓存项不会被淘汰）。
 *
 * Coil 原本就会把所有网络图片的源文件缓存在磁盘上（TV 端 256MB，按 LRU 淘汰），
 * 查看器的长图分片直接读这一份文件，不再额外下载一份、也不维护第二套缓存目录/淘汰逻辑。
 * 首次遇到尚未入缓存的原图时，只请求一张 64×64 的极小缩略图，让 Coil 按正常流程把源文件
 * 写入它自己的磁盘缓存（仅写一次，之后的打开与平移都只读文件）。
 */
private suspend fun openTallImageSnapshot(context: Context, url: String): DiskCache.Snapshot? {
    val imageLoader = context.imageLoader
    val diskCache = imageLoader.diskCache ?: return null

    fun openValidSnapshot(): DiskCache.Snapshot? {
        val snapshot = diskCache.openSnapshot(url) ?: return null
        return if (snapshot.data.toFile().length() > 0L) {
            snapshot
        } else {
            snapshot.close()
            null
        }
    }

    openValidSnapshot()?.let { return it }

    val request = ImageRequest.Builder(context)
        .data(url)
        .diskCacheKey(url)
        .size(64, 64)
        .memoryCachePolicy(CachePolicy.DISABLED)
        .build()
    try {
        imageLoader.execute(request)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        return null
    }
    return openValidSnapshot()
}
