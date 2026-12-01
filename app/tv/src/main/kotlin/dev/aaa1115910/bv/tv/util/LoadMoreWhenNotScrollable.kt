package dev.aaa1115910.bv.tv.util

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import dev.aaa1115910.bv.viewmodel.user.PagingState

/**
 * 列表内容不足一屏（滚不动）时自动补下一页，直到能滚动或没有下一页。
 *
 * 这些列表的翻页挂在卡片焦点上（`onFocus` 里 index 接近末尾才请求）。首屏只有一两条时
 * 既没有焦点变化、也没有可滚动的距离，请求就永远发不出去（例如选中某个 UP 后「视频」tab
 * 只剩一条稿件，列表停在「加载更多」）。
 *
 * [paging] 的身份就是「当前是哪个数据源 / 哪个 tab」：换数据源时传入的是另一个对象，
 * 这里会重新判断并补第一页；[PagingState.canAutoLoad] 参与 key 所以上一页回来后还会再判断一次，
 * 出错时不会在这里空转重试。
 */
@Composable
fun LoadMoreWhenNotScrollable(
    state: LazyGridState,
    paging: PagingState,
    onLoadMore: () -> Unit
) {
    LaunchedEffect(state, paging, paging.canAutoLoad) {
        if (!paging.canAutoLoad) return@LaunchedEffect
        // 等这次布局落定再判断，否则刚追加上一页时读到的还是旧的「滚不动」
        withFrameNanos { }
        if (!state.canScrollForward) onLoadMore()
    }
}

/** [LazyStaggeredGridState] 版本，语义同 [LazyGridState] 那个重载 */
@Composable
fun LoadMoreWhenNotScrollable(
    state: LazyStaggeredGridState,
    paging: PagingState,
    onLoadMore: () -> Unit
) {
    LaunchedEffect(state, paging, paging.canAutoLoad) {
        if (!paging.canAutoLoad) return@LaunchedEffect
        withFrameNanos { }
        if (!state.canScrollForward) onLoadMore()
    }
}

/**
 * 状态行的加载态。
 *
 * 内容还铺不满一屏时会连续补页（见 [LoadMoreWhenNotScrollable]），这期间列表一直在请求下一页，
 * 状态行要显示成一个连续的「加载中」，不要每补完一页闪一下「加载更多」。
 */
@Composable
fun PagingState.statusLoading(state: LazyGridState): Boolean =
    loading || (canAutoLoad && !state.canScrollForward)

/** [LazyStaggeredGridState] 版本，语义同上 */
@Composable
fun PagingState.statusLoading(state: LazyStaggeredGridState): Boolean =
    loading || (canAutoLoad && !state.canScrollForward)
