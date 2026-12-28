package dev.aaa1115910.bv.tv.util

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Provides a [BringIntoViewSpec] that calculates the scroll offset for a child item in a LazyList
 * with intelligent positioning logic.
 *
 * The positioning logic:
 * 1. If the focused element is fully visible within the padding, don't scroll
 * 2. If the focused element is in the upper, align its top edge with container top + topPadding
 * 3. If the focused element is in the lower, align its bottom edge with container bottom - bottomPadding
 *
 * @param padding 焦点项停靠时与容器边缘保留的间距（不是 LazyList 的 contentPadding）。单位是dp。
 *     这里只负责计算停靠滚动距离，不负责防止焦点跳列：普通网格由 `keepGridFocus` 在目标行
 *     尚未组合时先露出 1px 再 `moveFocus`，动态瀑布流由 `DynamicWaterfall` 按锚点显式查找
 *     同列卡片并 `requestFocus`，各自的同列防漂移逻辑不在本组件内。
 * @param topPadding 容器上边距。默认与 [padding] 相同
 * @param bottomPadding 容器下边距。默认与 [padding] 相同
 * @param content 包含在 LazyList 中的内容
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProvideListBringIntoViewSpec(
    padding: Dp = 22.dp,
    topPadding: Dp = padding,
    bottomPadding: Dp = padding,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val topPaddingPx = remember(topPadding, density) { with(density) { topPadding.toPx() } }
    val bottomPaddingPx = remember(bottomPadding, density) { with(density) { bottomPadding.toPx() } }
    val bringIntoViewSpec = remember(topPaddingPx, bottomPaddingPx) {
        object : BringIntoViewSpec {
            // 不要覆盖 scrollAnimationSpec：Compose 1.12 的 UpdatableAnimationState 会每帧把
            // 剩余距离重新作为起点应用 Spec；tween 在这种用法下会退化成很长的指数拖尾。
            // 保持默认 spring，普通列表和瀑布流都会走同一套 Compose 默认滚动动画。
            override fun calculateScrollDistance(
                offset: Float,
                size: Float,
                containerSize: Float
            ): Float = calculateScrollDistanceWithPadding(
                offset = offset,
                size = size,
                containerSize = containerSize,
                topPadding = topPaddingPx,
                bottomPadding = bottomPaddingPx,
            )
        }
    }
    CompositionLocalProvider(
        LocalBringIntoViewSpec provides bringIntoViewSpec,
        content = content,
    )
}

private fun calculateScrollDistanceWithPadding(
    offset: Float,
    size: Float,
    containerSize: Float,
    topPadding: Float, // 容器上边距
    bottomPadding: Float, // 容器下边距
): Float {
    val trailingEdge = offset + size + bottomPadding
    val leadingEdge = offset - topPadding
    return when {

        // 如果组件已经完整显示，不滚动
        leadingEdge >= 0 && trailingEdge <= containerSize -> 0f

        // 如果组件可见但比容器大，不滚动
        leadingEdge < 0 && trailingEdge > containerSize -> 0f

        // 找出使其中一条边与容器的边重合所需的最小滚动量
        abs(leadingEdge) < abs(trailingEdge - containerSize) -> leadingEdge
        else -> trailingEdge - containerSize
    }
}
