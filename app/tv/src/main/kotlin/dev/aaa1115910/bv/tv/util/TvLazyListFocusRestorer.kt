package dev.aaa1115910.bv.tv.util

import android.view.KeyEvent
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import dev.aaa1115910.bv.entity.carddata.VideoCardData
import dev.aaa1115910.bv.util.isDpadDown
import dev.aaa1115910.bv.util.isDpadLeft
import dev.aaa1115910.bv.util.isDpadRight
import dev.aaa1115910.bv.util.isDpadUp
import dev.aaa1115910.bv.util.isKeyDown
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** 目标行只需露出 1px 就会进入正常组合，光标不会再看 beyond-bounds 补出来的那一个 index */
internal const val RevealPx = 1

/** 等目标行进入组合的上限：超时说明这行滚不出来，这次按键直接吞掉，不交给 beyond-bounds 搜索 */
internal const val RevealTimeoutMs = 100L

/** 只看得见一行时算不出行距，会少算行间距；每次重试补这么多 */
private val RevealExtraStep = 32.dp

private const val RevealAttempts = 3

/** 一次按键最多在「补组合」上花的时间，超时就把这次按键吞掉，绝不长时间卡住方向键 */
private const val RevealBudgetMs = 500L

fun VideoCardData.stableItemKey(): Any {
    return when {
        seasonId != null -> "season-$seasonId-${epId ?: 0}-$upId"
        avid > 0 -> "av-$avid-$upId"
        else -> "$title|$upId"
    }
}

internal fun gridFocusItemCount(
    contentItemCount: Int,
    footerFocusable: Boolean,
    columnCount: Int,
    leadingItemCount: Int = 0
) = contentItemCount + leadingItemCount + if (footerFocusable) columnCount else 0

internal fun shouldBlockDownFocusExit(
    currentIndex: Int,
    itemCount: Int,
    columnCount: Int
): Boolean {
    if (itemCount <= 0 || currentIndex < 0 || columnCount <= 0) return true
    // 最后一行可能不满，不能只看 currentIndex + columnCount：只要当前行不是最后一行，下面就有内容
    val lastRowStart = (itemCount - 1) / columnCount * columnCount
    return currentIndex >= lastRowStart
}

/**
 * 网格内按 UP/DOWN 时保持「同一列」的焦点移动。
 *
 * Compose 的方向键焦点搜索只在**已组合**的节点里找；目标行还没组合时会走 beyond-bounds
 * 兜底，而 lazy 布局一次只补一个 index：向下补 `lastPlacedIndex + 1`（下一行第一个）、
 * 向上补 `firstPlacedIndex - 1`（上一行最后一个），焦点因此跳到行首/行尾。
 *
 * 这里只在「目标行还没组合」时接管：按行距只滚 1px 把目标行带进组合，等它出现后再
 * `moveFocus`，让默认的几何搜索选到同列卡片。目标行已在组合中时完全不介入，不改手感、
 * 不加延迟；接管期间吞掉后续方向键与重复投递，避免自己造出连跳。
 *
 * 单列列表（[state] 为 null）只保留「末尾行按 DOWN 不外逃」的原有行为。
 *
 * @param state 网格状态，单列列表传 null
 * @param currentIndexProvider 当前聚焦卡片在网格内容里的 index，未知时返回 -1
 * @param itemCount 网格的可聚焦条目数（含可聚焦的底部状态行，见 [gridFocusItemCount]）；
 *   状态行不可聚焦时不要把它算进来，这样末尾行按 DOWN 会被直接吞掉，不会交给几何搜索
 * @param leadingItemCount 内容前面还有几个整行条目（如 UGC 轮播图），用于换算网格 index
 * @param columnCount 列数
 */
@Composable
fun Modifier.keepGridFocus(
    state: LazyGridState?,
    currentIndexProvider: () -> Int,
    itemCount: Int,
    columnCount: Int,
    leadingItemCount: Int = 0
): Modifier {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val tracker = remember { DpadPressTracker() }
    var moving by remember { mutableStateOf(false) }
    var hasFocus by remember { mutableStateOf(false) }
    val extraStepPx = remember(density) { with(density) { RevealExtraStep.roundToPx() } }

    val blockDownAtEnd = onPreviewKeyEvent { event ->
        val nativeEvent = event.nativeKeyEvent
        if (nativeEvent.keyCode != KeyEvent.KEYCODE_DPAD_DOWN) return@onPreviewKeyEvent false
        if (nativeEvent.action != KeyEvent.ACTION_DOWN && nativeEvent.action != KeyEvent.ACTION_UP) {
            return@onPreviewKeyEvent false
        }

        shouldBlockDownFocusExit(
            currentIndex = currentIndexProvider(),
            itemCount = itemCount,
            columnCount = columnCount
        )
    }

    if (state == null || columnCount <= 1) return blockDownAtEnd

    return onFocusChanged { hasFocus = it.hasFocus }
        .onPreviewKeyEvent { event ->
            val nativeEvent = event.nativeKeyEvent
            if (nativeEvent.action != KeyEvent.ACTION_DOWN) return@onPreviewKeyEvent false
            val isDirectionKey = event.isDpadUp() || event.isDpadDown() ||
                event.isDpadLeft() || event.isDpadRight()
            if (!isDirectionKey) return@onPreviewKeyEvent false
            // 同一次按压被投递两次：只让第一次生效（上下左右都算，避免横向也跳两格）
            if (tracker.shouldSkip(nativeEvent.keyCode, nativeEvent.downTime, nativeEvent.repeatCount)) {
                return@onPreviewKeyEvent true
            }
            val direction = when {
                event.isDpadDown() -> FocusDirection.Down
                event.isDpadUp() -> FocusDirection.Up
                else -> return@onPreviewKeyEvent false
            }
            // 上一次「补组合 + 换焦点」还没走完，吞掉，等它落定
            if (moving) return@onPreviewKeyEvent true
            // 数据还在加载、末尾行下面暂无内容：原本就吞 DOWN，不让焦点飞到导航栏
            if (direction == FocusDirection.Down &&
                shouldBlockDownFocusExit(currentIndexProvider(), itemCount, columnCount)
            ) {
                return@onPreviewKeyEvent true
            }
            // 这个方向已经滚不动：上面/下面没有内容，交回默认搜索（首行 UP 要能回到 tab 栏）
            val canScroll = when (direction) {
                FocusDirection.Down -> state.canScrollForward
                else -> state.canScrollBackward
            }
            if (!canScroll) return@onPreviewKeyEvent false

            val currentIndex = currentIndexProvider()
            // 焦点在底部状态行等非卡片位置：交回默认搜索
            if (currentIndex < 0) return@onPreviewKeyEvent false
            val info = state.layoutInfo
            val boxes = info.visibleItemsInfo.map { it.toGridItemBox() }
            val current = boxes.firstOrNull { it.index == currentIndex + leadingItemCount }
                ?: return@onPreviewKeyEvent false
            val neighbourPlaced = when (direction) {
                FocusDirection.Down -> hasGridRowBelow(boxes, current)
                else -> hasGridRowAbove(boxes, current)
            }
            // 目标行已经组合：交回默认焦点搜索
            if (neighbourPlaced) return@onPreviewKeyEvent false

            moving = true
            scope.launch {
                try {
                    val revealed = withTimeoutOrNull(RevealBudgetMs) {
                        revealNeighbourRow(state, direction, current.index, extraStepPx)
                    } == true
                    // 等待期间焦点被别人挪走时不要强行拽回
                    if (revealed && hasFocus && currentIndexProvider() == currentIndex) {
                        focusManager.moveFocus(direction)
                    }
                } finally {
                    moving = false
                }
            }
            true
        }
}

/** 下一行是否已经有卡片组合出来（底部的整行状态条也算） */
internal fun hasGridRowBelow(items: List<GridItemBox>, current: GridItemBox): Boolean =
    items.any { it.index != current.index && it.top >= current.top + current.height }

/** 上一行是否已经有卡片组合出来 */
internal fun hasGridRowAbove(items: List<GridItemBox>, current: GridItemBox): Boolean =
    items.any { it.index != current.index && it.top + it.height <= current.top }

/**
 * 行间距：同一行最高卡片底部到下一行 top 的距离；只看得见一行时算不出来，返回 null。
 *
 * 不能拿相邻行的 top 差当行距：综合搜索同行卡片高度差很多（影视海报卡比视频卡高一截），
 * 相邻 top 差其实是上一行自己的行距，套到当前行上会把下一行的位置估错，滚不到目标行。
 */
internal fun gridRowSpacing(items: List<GridItemBox>): Int? {
    val rowBottoms = items.groupBy { it.top }.mapValues { (_, row) -> row.maxOf { it.bottom } }
    return rowBottoms.keys.sorted()
        .zipWithNext { top, next -> next - rowBottoms.getValue(top) }
        .firstOrNull { it > 0 }
}

/** DOWN：让下一行只露出 [revealPx]，需要向下滚动的距离 */
internal fun gridRevealDistanceDown(
    currentRowTop: Int,
    currentRowHeight: Int,
    rowPitch: Int?,
    viewportEnd: Int,
    extra: Int = 0,
    revealPx: Int = RevealPx
): Int {
    val nextRowTop = currentRowTop + (rowPitch ?: currentRowHeight)
    return (nextRowTop + extra + revealPx - viewportEnd).coerceAtLeast(revealPx)
}

/** UP：让上一行只露出 [revealPx]，需要向上滚动的距离（正数） */
internal fun gridRevealDistanceUp(
    currentRowTop: Int,
    currentRowHeight: Int,
    rowPitch: Int?,
    viewportStart: Int = 0,
    extra: Int = 0,
    revealPx: Int = RevealPx
): Int {
    val previousRowBottom =
        currentRowTop - (rowPitch ?: currentRowHeight) + currentRowHeight
    return (viewportStart - previousRowBottom + extra + revealPx).coerceAtLeast(revealPx)
}

/** 滚动把目标行带进组合；行距算不准时每次多补一点，最多试 [RevealAttempts] 次 */
private suspend fun revealNeighbourRow(
    state: LazyGridState,
    direction: FocusDirection,
    gridIndex: Int,
    extraStepPx: Int
): Boolean {
    var extra = 0
    repeat(RevealAttempts) {
        val info = state.layoutInfo
        val boxes = info.visibleItemsInfo.map { it.toGridItemBox() }
        val current = boxes.firstOrNull { it.index == gridIndex } ?: return false
        // 行高按同一行里最高的卡片算，卡高不一致时不会少算
        val rowHeight = boxes.filter { it.top == current.top }.maxOf { it.height }
        // 行距 = 当前行最高卡高 + 实测行间距；行高不一致时不能用相邻 top 差
        val rowPitch = gridRowSpacing(boxes)?.let { rowHeight + it }
        val distance = when (direction) {
            FocusDirection.Down -> gridRevealDistanceDown(
                currentRowTop = current.top,
                currentRowHeight = rowHeight,
                rowPitch = rowPitch,
                viewportEnd = info.viewportEndOffset,
                extra = extra
            )

            else -> gridRevealDistanceUp(
                currentRowTop = current.top,
                currentRowHeight = rowHeight,
                rowPitch = rowPitch,
                viewportStart = info.viewportStartOffset,
                extra = extra
            )
        }
        val consumed = state.scrollBy(
            if (direction == FocusDirection.Down) distance.toFloat() else -distance.toFloat()
        )
        // 已经滚不动（到底/到顶）：不会再冒出新的行，这次按键吞掉就好
        if (consumed == 0f) return false
        if (awaitNeighbourRow(state, direction, gridIndex)) return true
        extra += extraStepPx
    }
    return false
}

private suspend fun awaitNeighbourRow(
    state: LazyGridState,
    direction: FocusDirection,
    gridIndex: Int
): Boolean {
    val placed = withTimeoutOrNull(RevealTimeoutMs) {
        snapshotFlow {
            val boxes = state.layoutInfo.visibleItemsInfo.map { it.toGridItemBox() }
            val current = boxes.firstOrNull { it.index == gridIndex }
            current != null && when (direction) {
                FocusDirection.Down -> hasGridRowBelow(boxes, current)
                else -> hasGridRowAbove(boxes, current)
            }
        }.first { it }
    }
    if (placed != true) return false
    // 刚组合出来的卡片，焦点节点要到下一帧 apply 之后才 attach；不等这一帧，
    // 默认焦点搜索看不到它，会越过网格边界落到左侧导航栏
    withFrameNanos { }
    return true
}

private fun LazyGridItemInfo.toGridItemBox(): GridItemBox = GridItemBox(
    index = index,
    left = offset.x,
    top = offset.y,
    right = offset.x + size.width,
    bottom = offset.y + size.height
)

/**
 * 在最左列按 LEFT 时，把焦点直接交给 [focusRequester]（左侧「已关注 UP」面板的「全部」）。
 *
 * 交给默认的几何焦点搜索时，面板里几何上最近的是某个 UP 行（可能在列表中途），列表为把它
 * 滚进视口会先滚一段，随后面板再把焦点重定向到「全部」，表现为进面板时列表乱滚。
 * [isAtLeftEdge] 判断当前聚焦项是否已在最左列：不在时返回 false，交回默认焦点搜索在网格内左移。
 */
fun Modifier.redirectLeftFocusAtLeftEdge(
    isAtLeftEdge: () -> Boolean,
    focusRequester: FocusRequester
): Modifier = onPreviewKeyEvent { event ->
    if (!event.isKeyDown() || !event.isDpadLeft() || !isAtLeftEdge()) {
        return@onPreviewKeyEvent false
    }
    // 目标还没组合出来时 requestFocus 会抛异常，此时不消费，交回默认焦点搜索
    runCatching { focusRequester.requestFocus() }.isSuccess
}
