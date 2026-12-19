package dev.aaa1115910.bv.tv.util

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId

@OptIn(ExperimentalFoundationApi::class)
private val TvGridCacheWindow = LazyLayoutCacheWindow(
    // Keep ~2 rows ahead and >1 full row behind warm so neither downward nor upward
    // D-pad scrolling triggers synchronous row composition during the scroll animation.
    aheadFraction = 0.85f,
    behindFraction = 0.50f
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
