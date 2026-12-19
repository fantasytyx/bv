package dev.aaa1115910.bv.tv.util

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.annotation.DrawableRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat
import java.util.concurrent.ConcurrentHashMap

private val cachedVectorPainters = ConcurrentHashMap<Long, BitmapPainter>()

/**
 * Rasterizes a static vector drawable once per (resId, density) and shares a
 * single [BitmapPainter] across all cards, avoiding per-item Compose VectorPainter
 * offscreen DrawCache textures and RenderTargets inside lazy grids.
 */
@Composable
fun rememberCachedVectorBitmapPainter(@DrawableRes resId: Int): Painter {
    val context = LocalContext.current
    val density = LocalDensity.current
    val densityKey = java.lang.Float.floatToIntBits(density.density)
    val cacheKey = (resId.toLong() shl 32) or (densityKey.toLong() and 0xffffffffL)
    val cached = remember(cacheKey) {
        cachedVectorPainters[cacheKey] ?: ContextCompat.getDrawable(context, resId)?.let { drawable ->
            val width = drawable.intrinsicWidth.coerceAtLeast(1)
            val height = drawable.intrinsicHeight.coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, width, height)
            drawable.draw(canvas)
            val painter = BitmapPainter(bitmap.asImageBitmap())
            cachedVectorPainters.putIfAbsent(cacheKey, painter) ?: painter
        }
    }
    return cached ?: painterResource(id = resId)
}

@OptIn(ExperimentalFoundationApi::class)
private val TvGridCacheWindow = LazyLayoutCacheWindow(
    // Prefetch slightly more than one row ahead so covers decode before scrolling.
    aheadFraction = 0.45f,
    behindFraction = 0.30f
)

/**
 * TV-tuned [LazyGridState] backed by [LazyLayoutCacheWindow] so upcoming rows
 * prefetch during idle frames and recently scrolled rows stay warm.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberTvLazyGridState(
    initialFirstVisibleItemIndex: Int = 0,
    initialFirstVisibleItemScrollOffset: Int = 0
): LazyGridState = rememberLazyGridState(
    cacheWindow = TvGridCacheWindow,
    initialFirstVisibleItemIndex = initialFirstVisibleItemIndex,
    initialFirstVisibleItemScrollOffset = initialFirstVisibleItemScrollOffset
)

/**
 * Keeps up to [maxCachedTabs] recently visited tabs composed so switching back
 * and forth between tabs is instant instead of destroying and recreating entire
 * [androidx.compose.foundation.lazy.grid.LazyVerticalGrid] trees.
 *
 * Inactive tabs are neither measured nor placed, so they incur zero draw calls
 * and cannot steal D-pad focus.
 */
@Composable
fun <T : Any> KeepAliveTabHost(
    currentTab: T,
    modifier: Modifier = Modifier,
    maxCachedTabs: Int = 4,
    content: @Composable (T) -> Unit
) {
    val cachedTabs = remember { ArrayList<T>(maxCachedTabs) }
    val existingIndex = cachedTabs.indexOf(currentTab)
    if (existingIndex < 0) {
        if (cachedTabs.size >= maxCachedTabs) {
            cachedTabs.removeAt(0)
        }
        cachedTabs.add(currentTab)
    } else if (existingIndex != cachedTabs.lastIndex) {
        cachedTabs.removeAt(existingIndex)
        cachedTabs.add(currentTab)
    }

    Layout(
        modifier = modifier,
        content = {
            cachedTabs.forEach { tab ->
                key(tab) {
                    androidx.compose.foundation.layout.Box(modifier = Modifier.layoutId(tab)) {
                        content(tab)
                    }
                }
            }
        }
    ) { measurables, constraints ->
        val activeMeasurable = measurables.firstOrNull { it.layoutId == currentTab }
        val placeable = activeMeasurable?.measure(constraints)
        val width = placeable?.width ?: constraints.minWidth
        val height = placeable?.height ?: constraints.minHeight
        layout(width, height) {
            placeable?.placeRelative(0, 0)
        }
    }
}
