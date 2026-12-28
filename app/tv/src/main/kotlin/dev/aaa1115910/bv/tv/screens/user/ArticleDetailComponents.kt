package dev.aaa1115910.bv.tv.screens.user

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.size.Size
import dev.aaa1115910.biliapi.entity.Picture
import dev.aaa1115910.biliapi.entity.user.ArticleParagraph
import dev.aaa1115910.biliapi.entity.user.ArticleViewData
import dev.aaa1115910.biliapi.entity.user.ArticleVideo
import dev.aaa1115910.biliapi.entity.user.DynamicItem
import dev.aaa1115910.bv.component.QrImage
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.bv.tv.component.DecodeMaxLongestSide
import dev.aaa1115910.bv.tv.component.limitDecodeLongestSide
import dev.aaa1115910.bv.util.ImageSize
import dev.aaa1115910.bv.util.focusedBorder
import dev.aaa1115910.bv.util.resizedImageUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal val AccentColor = Color(0xFFFB7299)

/** 详情列表的底部留白：滚到最后一项时把它一起滚出来，提示「已经到底了」 */
internal val DetailBottomContentPadding = 40.dp

/**
 * 图文/动态详情页共用的头部。
 *
 * @param title 标题，为空时不占位
 * @param favoriteCount 传 null 表示该详情页没有收藏操作
 * @param firstActionFocusRequester 互动区第一个按钮的焦点落点，正文里按右键时聚焦到它
 */
@Composable
fun DetailHeader(
    authorName: String,
    publishTime: String,
    commentCount: Int,
    likeCount: Int,
    liked: Boolean,
    firstActionFocusRequester: FocusRequester,
    onHorizontalFocusChanged: (Boolean) -> Unit,
    onComment: () -> Unit,
    onLike: () -> Unit,
    onShare: () -> Unit,
    title: String = "",
    favoriteCount: Int? = null,
    favorited: Boolean = false,
    onFavorite: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 48.dp, end = 48.dp, top = 24.dp, bottom = 12.dp)
    ) {
        if (title.isNotBlank()) {
            TvText(
                text = title,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                TvText(
                    text = authorName.ifBlank { "未知作者" },
                    color = AccentColor,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (publishTime.isNotBlank()) {
                    TvText(
                        text = publishTime,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailActionChip(
                    text = "评论 ${formatCount(commentCount)}",
                    modifier = Modifier.focusRequester(firstActionFocusRequester),
                    onFocusChanged = onHorizontalFocusChanged,
                    onClick = onComment
                )
                DetailActionChip(
                    text = "点赞 ${formatCount(likeCount)}",
                    isActive = liked,
                    onFocusChanged = onHorizontalFocusChanged,
                    onClick = onLike
                )
                if (favoriteCount != null) {
                    DetailActionChip(
                        text = "收藏 ${formatCount(favoriteCount)}",
                        isActive = favorited,
                        onFocusChanged = onHorizontalFocusChanged,
                        onClick = onFavorite
                    )
                }
                DetailActionChip(
                    text = "分享",
                    onFocusChanged = onHorizontalFocusChanged,
                    onClick = onShare
                )
            }
        }
    }
}

@Composable
fun DetailActionChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    onFocusChanged: (Boolean) -> Unit = {}
) {
    val shape = RoundedCornerShape(8.dp)
    Surface(
        modifier = modifier.onFocusChanged { onFocusChanged(it.isFocused) },
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            pressedContainerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        scale = ClickableSurfaceDefaults.scale(scale = 1f, focusedScale = 1f, pressedScale = 1f),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(2.dp, Color.Transparent), shape = shape),
            focusedBorder = Border(BorderStroke(2.dp, MaterialTheme.colorScheme.border), shape = shape)
        )
    ) {
        TvText(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = if (isActive) AccentColor else MaterialTheme.colorScheme.onSurface,
            fontSize = 16.sp
        )
    }
}

@Composable
fun DetailBody(
    text: String,
    focusRequester: FocusRequester,
    onPreviewKey: (KeyEvent) -> Boolean,
    onFocusChanged: (Boolean) -> Unit = {}
) {
    val shape = RoundedCornerShape(8.dp)
    TvText(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { onFocusChanged(it.isFocused) }
            .focusable()
            .focusedBorder(shape = shape)
            .onPreviewKeyEvent(onPreviewKey)
            .padding(vertical = 4.dp),
        fontSize = 20.sp,
        lineHeight = 32.sp,
        // 正文里常有整段 URL 这类超长单词，默认策略不会在词内断行，会被裁掉
        style = TextStyle(lineBreak = LineBreak.Paragraph),
        color = MaterialTheme.colorScheme.onSurface
    )
}

/**
 * 正文单次按键的滚动量 = 视口高度 × 该比例，见 [detailScrollStepPx]。
 *
 * 图文正文的滚动完全由上下键驱动，一次按键就得走够看得见的距离。旧实现固定 120px（只占一屏的
 * 15%），连按好几次才挪一屏，手感很慢；跟随视口高度还能自动适配不同分辨率。
 *
 * 调整该比例时，[DetailScrollMinRemainRatio] 要跟着重算（见其说明）。
 */
private const val DetailScrollStepRatio = 0.5f

/**
 * 这一项只剩不到「步长 × 该比例」没露出来时，不再为它单滚一次，直接按「到边界」处理。
 *
 * 否则会出现只滚一两像素、看起来像没反应的废按键（旧实现里实测出现过 `downScroll by=1.0`）。
 *
 * 阈值锚定在**步长**而不是视口高度：它判断的是"这一次按键的位移小到不值得算一次吗"，
 * 所以必须随步长等比缩放。实际让出去的余量 = 视口高 × [DetailScrollStepRatio] × 本比例，
 * 期望落在视口高度的 0.15~0.25 之间——余量太小会为几像素额外消耗一次按键，太大则一大块内容
 * 还没露出来就换到下一项。因此：
 * - 调大 [DetailScrollStepRatio] 时本比例要相应调小，让 `StepRatio × 本比例` 不超过约 0.25；
 * - 调小时可以保持不变（余量随之变小，但仍够明显）。
 * 取值必须严格小于 1：否则 `hidden > minRemain` 与 `hidden > step` 等价，长图/长文的尾部
 * 永远滚不出来。
 */
private const val DetailScrollMinRemainRatio = 0.5f

/**
 * 正文滚动的动画：短促匀速。
 *
 * 弹簧动画（`animateScrollBy` 的默认值）长按/连按时每来一次按键就被取消重来，实际速度反而更慢，
 * 也看不出滚了多少；匀速短动画每次按键的位移都一致、可预期。
 */
private val DetailScrollAnimationSpec = tween<Float>(
    durationMillis = 120,
    easing = LinearEasing
)

/** 正文上下键的单次滚动量（px） */
internal fun detailScrollStepPx(listState: LazyListState): Float {
    val info = listState.layoutInfo
    return (info.viewportEndOffset - info.viewportStartOffset) * DetailScrollStepRatio
}

/** 正文滚动：统一用 [DetailScrollAnimationSpec]，不要用默认的弹簧动画 */
internal suspend fun LazyListState.animateDetailScrollBy(delta: Float) {
    animateScrollBy(delta, animationSpec = DetailScrollAnimationSpec)
}

/**
 * 焦点丢失兜底。
 *
 * 详情页的焦点全靠内容项自己持有。内容看完全部以后按方向键，焦点搜索会落空（Android 上这一步在
 * Compose 之后由 View 层做），落空后焦点会被清掉：焦点不在任何控件上，之后整页方向键、确认键都失灵。
 * 这里盯住「页面里还有没有焦点」，发现没了就把它交还给视口里的内容；如果刚才按的是下键，顺便把最后
 * 一项没露全的部分和底部留白滚出来（提示「已经到底了」）。
 *
 * @param pageFocused 详情页里任意控件是否有焦点（把 onFocusChanged 挂在页面根节点上）
 * @param blocked 有弹窗 / 大图打开时焦点离开内容是正常的，不要抢
 * @param isDownward true：最近一次上下键按的是下键，交还焦点时从最后一项开始
 * @param onRestore 交还焦点的动作
 */
@Composable
fun DetailFocusLossGuard(
    pageFocused: Boolean,
    listState: LazyListState,
    blocked: Boolean,
    isDownward: () -> Boolean,
    onRestore: suspend (fromBottom: Boolean) -> Unit
) {
    val view = LocalView.current
    LaunchedEffect(pageFocused, blocked) {
        if (pageFocused || blocked) return@LaunchedEffect
        // 等这一帧：落空的焦点搜索与焦点事件派发都在这一帧里完成
        delay(FocusLossRestoreDelayMs)
        if (pageFocused || blocked) return@LaunchedEffect
        // 滚动中被清掉的焦点，由页面在滚动结束时交还
        if (listState.isScrollInProgress) return@LaunchedEffect
        // 页面已经切走（打开播放页等）时不要抢焦点
        if (!view.hasWindowFocus()) return@LaunchedEffect
        val fromBottom = isDownward()
        if (fromBottom) {
            val info = listState.layoutInfo
            val lastItem = info.visibleItemsInfo.lastOrNull()
            val remaining = if (lastItem == null) {
                0f
            } else {
                (lastItem.offset + lastItem.size - info.viewportEndOffset).toFloat() +
                    info.afterContentPadding
            }
            if (remaining > 0f) listState.animateDetailScrollBy(remaining)
        }
        onRestore(fromBottom)
    }
}

/** [DetailFocusLossGuard] 交还焦点前的等待（ms）：焦点的清掉与派发都发生在按键那一帧 */
private const val FocusLossRestoreDelayMs = 60L

/**
 * 页面最后一个焦点落点的「再按下键」：把最后一项没露全的部分和底部留白滚出来，并吞掉这一下。
 *
 * 只挂在页面最后一个落点上（宫格的最后一行、内嵌转发内容里最后一个可聚焦控件、最后一张卡片）：
 * 挂在别的落点上会把「下移到下一项」也一起吞掉。
 */
fun Modifier.revealListEndOnDown(
    listState: LazyListState,
    scope: CoroutineScope
): Modifier = onKeyEvent { event ->
    if (event.type != KeyEventType.KeyDown || event.key != Key.DirectionDown) {
        return@onKeyEvent false
    }
    scope.launch { listState.revealEndPadding() }
    true
}

/** 把最后一项没露全的部分和底部留白滚出来（提示「已经到底了」） */
internal suspend fun LazyListState.revealEndPadding() {
    val info = layoutInfo
    val lastItem = info.visibleItemsInfo.lastOrNull() ?: return
    val remaining = (lastItem.offset + lastItem.size - info.viewportEndOffset).toFloat() +
        info.afterContentPadding
    if (remaining > 0f) animateDetailScrollBy(remaining)
}

/**
 * 高度可能超过视口的内容项（正文、长图）获得焦点时，上下键先滚动列表把没显示的部分露出来，
 * 滚到边界再交给 [onUpAtTop] / [onDownAtBottom] 换焦点（见 ArticleDetailScreen 里的 focusItem）。
 *
 * @param itemKey 内容项所在列表项的 key
 * @param onUpAtTop 已经滚到顶部时按上键的处理，null 表示交给默认的焦点搜索
 * @param onDownAtBottom 已经滚到底部时按下键的处理，null 表示交给默认的焦点搜索
 *   （页面最后一项没有下一项，按下去落空后由 [DetailFocusLossGuard] 把焦点交还回来）
 */
fun handleDetailScrollKey(
    event: KeyEvent,
    listState: LazyListState,
    scope: CoroutineScope,
    itemKey: String,
    onUpAtTop: (() -> Unit)? = null,
    onDownAtBottom: (() -> Unit)? = null
): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    val layoutInfo = listState.layoutInfo
    val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.key == itemKey }
    val step = detailScrollStepPx(listState)
    // 剩这么点就不值得再为它滚一次了，直接交给边界处理（换焦点时也会滚满一步）
    val minRemain = step * DetailScrollMinRemainRatio

    return when (event.key) {
        Key.DirectionUp -> {
            // 这一项顶部还藏在视口上方的高度
            val hidden = itemInfo?.let { (layoutInfo.viewportStartOffset - it.offset).toFloat() } ?: 0f
            when {
                // 只滚到这一项顶部刚好进视口，避免一下越过整张长图
                hidden > minRemain -> {
                    scope.launch { listState.animateDetailScrollBy(-step.coerceAtMost(hidden)) }
                    true
                }

                onUpAtTop != null -> {
                    onUpAtTop()
                    true
                }

                else -> false
            }
        }

        Key.DirectionDown -> {
            // 这一项底部还没露出来的高度
            val hidden = itemInfo?.let {
                (it.offset + it.size - layoutInfo.viewportEndOffset).toFloat()
            } ?: 0f
            when {
                hidden > minRemain -> {
                    scope.launch { listState.animateDetailScrollBy(step.coerceAtMost(hidden)) }
                    true
                }

                onDownAtBottom != null -> {
                    onDownAtBottom()
                    true
                }

                else -> false
            }
        }

        else -> false
    }
}

/** 上键：从下方进入图片宫格 */
internal fun KeyEvent.isEnterImageGridUpKey(): Boolean =
    type == KeyEventType.KeyDown && key == Key.DirectionUp

/**
 * 宫格下方的列表项：上键改为进入图片宫格。
 *
 * 方向键默认的焦点搜索按几何位置就近匹配：从宫格下方上移会落到与焦点水平对齐的那一张
 * （三列时是中间那张），而不是期望的最后一张。
 *
 * @param onEnter 进入宫格时要聚焦的那一张（宫格还没被组合出来时由它自己先滚过去）
 */
fun Modifier.enterImageGridOnUp(
    scope: CoroutineScope,
    onEnter: suspend () -> Unit
): Modifier = onPreviewKeyEvent { event ->
    if (event.isEnterImageGridUpKey()) {
        scope.launch { onEnter() }
        true
    } else {
        false
    }
}

/**
 * 把焦点送进图片宫格，落到调用方指定的那一张。
 *
 * 宫格整项都还在视口外时 LazyColumn 不会组合它，requester 找不到落点：朝宫格方向滚一点
 * 让它进视口再重试。
 *
 * @param fromAbove true：从宫格上方进入，向下滚；false：从下方进入，向上滚
 */
suspend fun focusImageGrid(
    listState: LazyListState,
    requester: FocusRequester,
    fromAbove: Boolean
) {
    if (requester.requestFocusWhenAttached()) return
    listState.animateScrollBy(
        (if (fromAbove) 1 else -1) * listState.layoutInfo.viewportEndOffset / 4f
    )
    requester.requestFocusWhenAttached()
}

private suspend fun FocusRequester.requestFocusWhenAttached(attempts: Int = 3): Boolean {
    repeat(attempts) {
        if (runCatching { requestFocus() }.getOrDefault(false)) return true
        delay(30L)
    }
    return false
}

/**
 * 列表项里的焦点落点。
 *
 * @param first 项内第一个可聚焦控件（从顶部进入时用）
 * @param last 项内最后一个可聚焦控件（回到底部时用，例如图片宫格的最后一张）
 * @param itemIndex 该项在列表里的下标：滚动后把焦点拉回视口里时用（-1 表示未登记）
 */
class DetailItemFocus(
    val first: FocusRequester,
    val last: FocusRequester? = null,
    val itemIndex: Int = -1
)

/**
 * 把焦点交还给视口里可见的列表项。
 *
 * 列表项被滚出组合范围时 Compose 会连同焦点一起把它移除，页面上就没有焦点目标了：
 * 方向键不再做焦点搜索，头部的互动按钮也就再也聚焦不到。程序滚动结束后必须重新交还焦点。
 *
 * @param itemFocus 列表项 key 到焦点落点的映射，未登记的项（不可聚焦）会被跳过
 * @param fromBottom true：优先取视口最下面那一项及其末位落点，false：优先取最上面那一项及其首位落点
 */
suspend fun restoreListFocus(
    listState: LazyListState,
    itemFocus: Map<String, DetailItemFocus>,
    fromBottom: Boolean
) {
    // 滚动的目标项要等布局更新后才存在，所以整段重试
    repeat(20) {
        val visible = listState.layoutInfo.visibleItemsInfo
        val ordered = if (fromBottom) {
            visible.sortedByDescending { it.index }
        } else {
            visible.sortedBy { it.index }
        }
        val candidates = ordered.flatMap { info ->
            val focus = itemFocus[info.key as? String] ?: return@flatMap emptyList()
            if (fromBottom) {
                listOfNotNull(focus.last, focus.first).distinct()
            } else {
                // 首个落点可能因为媒体已可见而被跳过（见 EmbeddedArticleContent），退回本项末位落点
                listOfNotNull(focus.first, focus.last).distinct()
            }
        }
        for (candidate in candidates) {
            // requestFocus 失败有两种：requester 还没 attach（抛异常）或节点暂时不可聚焦（返回 false），
            // 都要继续试下一个落点，否则这一项就再也聚焦不上了
            if (runCatching { candidate.requestFocus() }.getOrDefault(false)) return
        }
        delay(50)
    }
}

/**
 * 宫格里每张图的焦点落点。
 *
 * 退出大图后要精确回到点开的那一张，所以每张图都要有自己的 requester，不能只保留首/末两个。
 */
@Composable
fun rememberDetailImageFocusRequesters(pictures: List<Picture>): List<FocusRequester> =
    remember(pictures) { List(pictures.size) { FocusRequester() } }

/**
 * 图文正文的内容块：连续的文字合成一块，同一个图片组的连续图片合成一块。
 *
 * 接口按段落顺序下发文字与图片，只有按块渲染图片才能留在它原本的位置（图文混排），
 * 而不是全部堆到正文末尾。
 */
internal sealed interface DetailContentBlock {
    data class Text(val text: String) : DetailContentBlock

    /** @param startIndex 图片在整页图片列表中的起始下标；@param count 块内图片张数 */
    data class Images(val startIndex: Int, val count: Int) : DetailContentBlock {
        val lastIndex: Int get() = startIndex + count - 1
    }
}

/**
 * 把正文段落切成「文字块 / 图片块」序列。
 *
 * 只有同一个图片组（图文里同一段落的多张图、图集帖的多张图、动态的一个图集）才连排成宫格；
 * 分属不同段落的图片各自成块，按原图比例单独展示——那是作者一段一张的排版，套宫格会把
 * 长截图裁成方块。
 *
 * 图片下标与 `paragraphs.mapNotNull { it.imageUrl }` 的顺序一致，供大图查看器与焦点落点复用。
 */
internal fun buildDetailContentBlocks(paragraphs: List<ArticleParagraph>): List<DetailContentBlock> {
    val blocks = mutableListOf<DetailContentBlock>()
    val texts = mutableListOf<String>()
    var imageStart = -1
    var imageCount = 0
    var currentGroup: Int? = null
    var imageIndex = 0

    fun flushText() {
        if (texts.isEmpty()) return
        blocks += DetailContentBlock.Text(texts.joinToString("\n"))
        texts.clear()
    }

    fun flushImages() {
        if (imageStart < 0) return
        blocks += DetailContentBlock.Images(imageStart, imageCount)
        imageStart = -1
        imageCount = 0
        currentGroup = null
    }

    paragraphs.forEach { paragraph ->
        val text = paragraph.text.trim()
        if (text.isNotEmpty()) {
            flushImages()
            texts += text
        }
        val imageUrl = paragraph.imageUrl
        if (!imageUrl.isNullOrBlank()) {
            flushText()
            val group = paragraph.imageGroup
            val sameGroup = group != null && imageStart >= 0 && group == currentGroup
            if (imageStart >= 0 && !sameGroup) flushImages()
            if (imageStart < 0) {
                imageStart = imageIndex
                currentGroup = group
            }
            imageCount++
            imageIndex++
        }
    }
    flushText()
    flushImages()
    return blocks
}

/** 块内第一个可聚焦控件（从上方进入时用） */
internal fun DetailContentBlock.firstFocusRequester(
    blockIndex: Int,
    textRequesters: List<FocusRequester>,
    imageRequesters: List<FocusRequester>
): FocusRequester? = when (this) {
    is DetailContentBlock.Text -> textRequesters.getOrNull(blockIndex)
    is DetailContentBlock.Images -> imageRequesters.getOrNull(startIndex)
}

/** 块内最后一个可聚焦控件（从下方进入时用） */
internal fun DetailContentBlock.lastFocusRequester(
    blockIndex: Int,
    textRequesters: List<FocusRequester>,
    imageRequesters: List<FocusRequester>
): FocusRequester? = when (this) {
    is DetailContentBlock.Text -> textRequesters.getOrNull(blockIndex)
    is DetailContentBlock.Images -> imageRequesters.getOrNull(lastIndex)
}

/**
 * 详情页的焦点滚动策略：**尽量不滚，只把焦点露出来。**
 *
 * 正文的滚动完全由上下键驱动（见 [handleDetailScrollKey]），焦点换到下一项时不能反过来动滚动位置：
 * TV 上默认的 bring-into-view 会把聚焦内容对齐到视口约 30% 处，于是"按键滚过去 → 聚焦新项 →
 * 又被拽回来一段"，看起来就是滚过头再回弹。这里只按需补最小的一段位移：
 *
 * - 目标有一部分在视口里、且比视口矮（宫格里的一张图、一小段文字）：滚够露出来就行；
 * - 目标比视口还高（长文、长图）：交给上下键滚动，这里一动不动；
 * - 目标整块在视口外：交给默认策略，保证焦点不会落在看不见的地方。
 */
@OptIn(ExperimentalFoundationApi::class)
internal class DetailBringIntoViewSpec(
    private val default: BringIntoViewSpec
) : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        val entirelyAbove = offset + size <= 0f
        val entirelyBelow = offset >= containerSize
        if (entirelyAbove || entirelyBelow) {
            return default.calculateScrollDistance(offset, size, containerSize)
        }
        if (size > containerSize) return 0f
        return when {
            offset < 0f -> offset
            offset + size > containerSize -> offset + size - containerSize
            else -> 0f
        }
    }
}

/** 详情页的滚动区域：统一装上 [DetailBringIntoViewSpec]，换焦点时不把内容拽来拽去 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DetailScrollContainer(content: @Composable () -> Unit) {
    val defaultSpec = LocalBringIntoViewSpec.current
    val spec = remember(defaultSpec) { DetailBringIntoViewSpec(defaultSpec) }
    CompositionLocalProvider(LocalBringIntoViewSpec provides spec, content = content)
}

/** 详情页图片的聚焦边框宽度 */
private val DetailImageBorderWidth = 3.dp

/**
 * 图片内容相对边框的内收量。
 *
 * tv-material 的 Surface 边框画在内容上，图片贴边时白边会压在最亮的像素上，聚焦反而看不出明显轮廓；
 * 让图片再向内收 1dp，边框就落在页面底色上，和图片之间也留出一条可见的间隙。
 */
private val DetailImageContentInset = DetailImageBorderWidth + 1.dp

/**
 * 宫格最左 / 最右列的左右键改为「取消焦点搜索」。
 *
 * 宫格同一行内的左右移动交给默认的几何搜索（同一行都已组合，一定找得到）；但最边缘那一列再往外
 * 没有目标，搜索落空会把焦点清掉、之后整页方向键都失灵，所以这里把边缘方向钉住，焦点留在原地。
 */
private fun Modifier.gridRowEdgeFocus(column: Int, columns: Int): Modifier = focusProperties {
    if (column == 0) left = FocusRequester.Cancel
    if (column == columns - 1) right = FocusRequester.Cancel
}

/**
 * 图片块。
 *
 * 块内只有一张图时不用宫格：按原图宽度铺满内容区、高度等比缩放（长图会超过一屏，
 * 聚焦后用上下键滚动查看），点击进大图看原图；两张及以上排成三列宫格显示缩略图。
 *
 * @param imageFocusRequesters 与 [pictures] 一一对应的焦点落点：进入图片块、退出大图后回到原图都靠它定位
 * @param startIndex 本块第一张图在 [pictures] 中的下标
 * @param count 本块图片张数
 * @param onPreviewKey 单张图块获得焦点时的按键处理（长图的上下键滚动），宫格不经过它
 * @param modifier 整块的布局修饰符（动态详情用它判断宫格是否已经滚进视口）
 * @param lastRowModifier 只挂给最后一行图片的修饰符（页面最后一个落点用它露出底部留白）
 */
@Composable
fun DetailImageGrid(
    pictures: List<Picture>,
    imageFocusRequesters: List<FocusRequester>,
    onFocusChanged: (Boolean) -> Unit,
    onImageClick: (Int) -> Unit,
    startIndex: Int = 0,
    count: Int = pictures.size - startIndex,
    thumbnailSize: ImageSize = ImageSize.DetailImageCover,
    onPreviewKey: (KeyEvent) -> Boolean = { false },
    modifier: Modifier = Modifier,
    lastRowModifier: Modifier = Modifier
) {
    val endIndex = (startIndex + count).coerceAtMost(pictures.size)
    if (endIndex <= startIndex) return

    if (endIndex - startIndex == 1) {
        DetailSingleImage(
            picture = pictures[startIndex],
            modifier = modifier
                .then(lastRowModifier)
                .focusProperties { left = FocusRequester.Cancel; right = FocusRequester.Cancel }
                .then(
                    imageFocusRequesters.getOrNull(startIndex)
                        ?.let { Modifier.focusRequester(it) }
                        ?: Modifier
                ),
            onFocusChanged = onFocusChanged,
            onPreviewKey = onPreviewKey,
            onClick = { onImageClick(startIndex) }
        )
        return
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val rows = (startIndex until endIndex).chunked(3)
        rows.forEachIndexed { rowIndex, rowIndices ->
            val rowModifier = if (rowIndex == rows.lastIndex) lastRowModifier else Modifier
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowIndices.forEachIndexed { column, index ->
                    DetailImageTile(
                        // 宫格里用缩略图；点开大图时 FullscreenImageViewer 仍用 picture.url 原图
                        model = pictures[index].url.resizedImageUrl(thumbnailSize),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .then(rowModifier)
                            .gridRowEdgeFocus(column = column, columns = rowIndices.size)
                            .then(
                                imageFocusRequesters.getOrNull(index)
                                    ?.let { Modifier.focusRequester(it) }
                                    ?: Modifier
                            ),
                        onFocusChanged = onFocusChanged,
                        onClick = { onImageClick(index) }
                    )
                }
                repeat(3 - rowIndices.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/** 普通图片完整落在视口内的最大高度比例（留出上下呼吸空间与焦点边框） */
private const val DetailOneScreenHeightFraction = 0.9f

/** 高超过宽多少倍算「超长图」 */
private const val DetailTallImageAspectThreshold = 2f

/** 超长图最多占几屏高度 */
private const val DetailTallImageMaxScreens = 4f

/**
 * 详情页单图的展示尺寸（像素）规格：
 *
 * - 普通图（含横图与高度不超过宽 2 倍的竖图）：等比缩进「一屏盒」——宽不超过 [availableWidth]、
 *   高不超过视口高度的 90%，只缩不放。横图由宽度受限，竖图/长图由高度受限，尽量一屏看全图。
 * - 超长图（高 > 宽 × 2）：按「一屏高度 / 2」作为宽度保底（1080p 下约 486px），高度最多占 4 屏；
 *   两个上限取更小比例，并仍受 [availableWidth] 与原始尺寸约束——不会缩成一根细条，
 *   仍可上下滚动看完。
 *
 * 展示尺寸同时是 Coil 的解码尺寸依据（再由 [limitDecodeLongestSide] 把最长边封顶 4096）。
 * 宽高未知或视口无效时返回 null，由调用方按实际加载结果或可用区域兜底。
 */
internal fun detailImageDisplaySize(
    width: Int,
    height: Int,
    availableWidth: Int,
    viewportHeight: Int
): IntSize? {
    if (width <= 0 || height <= 0 || availableWidth <= 0 || viewportHeight <= 0) return null
    val oneScreenHeight = viewportHeight * DetailOneScreenHeightFraction
    val scale = if (height <= width * DetailTallImageAspectThreshold) {
        minOf(
            1f,
            availableWidth.toFloat() / width,
            oneScreenHeight / height
        )
    } else {
        val tallMinWidth = oneScreenHeight / DetailTallImageAspectThreshold
        val tallMaxHeight = viewportHeight * DetailTallImageMaxScreens
        minOf(
            1f,
            availableWidth.toFloat() / width,
            tallMinWidth / width,
            tallMaxHeight / height
        )
    }
    return IntSize(
        width = (width * scale).roundToInt().coerceAtLeast(1),
        height = (height * scale).roundToInt().coerceAtLeast(1)
    )
}

/**
 * 单张图：不套宫格，按 [detailImageDisplaySize] 的规格等比展示，不把窄图/小图拉伸到满屏。
 * 普通图尽量一屏看全；超长图保底宽度、最多 4 屏高，可上下滚动看完。
 */
@Composable
private fun DetailSingleImage(
    picture: Picture,
    modifier: Modifier = Modifier,
    onFocusChanged: (Boolean) -> Unit = {},
    onPreviewKey: (KeyEvent) -> Boolean = { false },
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val viewportHeight = LocalWindowInfo.current.containerSize.height
        .takeIf { it > 0 } ?: context.resources.displayMetrics.heightPixels
    val oneScreenHeight = (viewportHeight * DetailOneScreenHeightFraction)
        .roundToInt().coerceAtLeast(1)
    val tallMaxHeight = (viewportHeight * DetailTallImageMaxScreens)
        .roundToInt().coerceAtLeast(1)
    val shape = RoundedCornerShape(8.dp)
    BoxWithConstraints(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val availableWidth = constraints.maxWidth
        val knownDisplaySize = remember(picture.width, picture.height, availableWidth, viewportHeight) {
            detailImageDisplaySize(
                width = picture.width,
                height = picture.height,
                availableWidth = availableWidth,
                viewportHeight = viewportHeight
            )
        }
        val request = remember(picture.url, knownDisplaySize, availableWidth, tallMaxHeight) {
            val requestSize = if (knownDisplaySize != null) {
                limitDecodeLongestSide(knownDisplaySize)
            } else {
                // 宽高未知：在安全解码范围内给一个限定框，加载后再按实际比例定展示尺寸
                IntSize(
                    width = availableWidth.coerceIn(1, DecodeMaxLongestSide),
                    height = tallMaxHeight.coerceIn(1, DecodeMaxLongestSide)
                )
            }
            ImageRequest.Builder(context)
                .data(picture.url)
                .size(Size(requestSize.width, requestSize.height))
                .build()
        }
        val painter = rememberAsyncImagePainter(model = request)
        val intrinsic = painter.intrinsicSize
        val intrinsicDisplaySize = remember(intrinsic.width, intrinsic.height, availableWidth, viewportHeight) {
            if (intrinsic.width > 0f && intrinsic.height > 0f) {
                detailImageDisplaySize(
                    width = intrinsic.width.roundToInt(),
                    height = intrinsic.height.roundToInt(),
                    availableWidth = availableWidth,
                    viewportHeight = viewportHeight
                )
            } else {
                null
            }
        }
        val displaySize = knownDisplaySize ?: intrinsicDisplaySize
        val ratio = when {
            intrinsic.width > 0f && intrinsic.height > 0f -> intrinsic.width / intrinsic.height
            // 动态的图片自带宽高，加载完成前就能按真实比例占位
            picture.width > 0 && picture.height > 0 -> picture.width.toFloat() / picture.height
            else -> 16f / 9f
        }
        val sizeModifier = if (displaySize != null) {
            Modifier.size(
                width = with(density) { displaySize.width.toDp() },
                height = with(density) { displaySize.height.toDp() }
            )
        } else {
            // 宽高未知且尚未加载完成：先按一屏内的 16:9 占位
            Modifier
                .widthIn(max = with(density) { availableWidth.toDp() })
                .heightIn(max = with(density) { oneScreenHeight.toDp() })
                .aspectRatio(ratio)
        }
        Surface(
            modifier = modifier
                .then(sizeModifier)
                .onPreviewKeyEvent(onPreviewKey)
                .onFocusChanged { onFocusChanged(it.isFocused) },
            onClick = onClick,
            shape = ClickableSurfaceDefaults.shape(shape = shape),
            colors = ClickableSurfaceDefaults.colors(
                containerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                pressedContainerColor = Color.Transparent
            ),
            scale = ClickableSurfaceDefaults.scale(scale = 1f, focusedScale = 1f, pressedScale = 1f),
            border = ClickableSurfaceDefaults.border(
                border = Border(BorderStroke(DetailImageBorderWidth, Color.Transparent), shape = shape),
                focusedBorder = Border(
                    BorderStroke(
                        DetailImageBorderWidth,
                        MaterialTheme.colorScheme.onBackground
                    ),
                    shape = shape
                )
            )
        ) {
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(DetailImageContentInset)
                    .clip(RoundedCornerShape(3.dp)),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
private fun DetailImageTile(
    model: String,
    modifier: Modifier = Modifier,
    onFocusChanged: (Boolean) -> Unit = {},
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Surface(
        modifier = modifier.onFocusChanged { onFocusChanged(it.isFocused) },
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color.Transparent,
            focusedContainerColor = Color.Transparent,
            pressedContainerColor = Color.Transparent
        ),
        scale = ClickableSurfaceDefaults.scale(scale = 1f, focusedScale = 1f, pressedScale = 1f),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(DetailImageBorderWidth, Color.Transparent), shape = shape),
            focusedBorder = Border(
                BorderStroke(
                    DetailImageBorderWidth,
                    MaterialTheme.colorScheme.onBackground
                ),
                shape = shape
            )
        )
    ) {
        AsyncImage(
            model = model,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .padding(DetailImageContentInset)
                .clip(RoundedCornerShape(3.dp)),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun DetailVideoCard(
    video: ArticleVideo,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            pressedContainerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        scale = ClickableSurfaceDefaults.scale(scale = 1f, focusedScale = 1f, pressedScale = 1f),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(2.dp, Color.Transparent), shape = shape),
            focusedBorder = Border(BorderStroke(2.dp, MaterialTheme.colorScheme.border), shape = shape)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(260.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(6.dp))
            ) {
                AsyncImage(
                    model = video.cover.resizedImageUrl(ImageSize.WideCover),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (video.duration.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        TvText(text = video.duration, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            Column(Modifier.padding(start = 16.dp)) {
                TvText(
                    text = video.title.ifBlank { "视频" },
                    fontSize = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    if (video.play.isNotBlank()) {
                        TvText(
                            text = "播放 ${video.play}",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    }
                    if (video.danmaku.isNotBlank()) {
                        TvText(
                            text = "弹幕 ${video.danmaku}",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * 转发动态里引用的图文内容，用背景框和动态详情正文区分开。
 *
 * 只展示内容本身，不带头部与互动操作；正文里的图文块与主图文详情一致，按 [contentBlocks]
 * 的顺序把文字与图片交替渲染，图片块直接复用 [DetailImageGrid] 的展示与尺寸处理。
 *
 * @param contentBlocks 由 [buildDetailContentBlocks] 按段落切好的文字 / 图片块
 * @param textBlockFocusRequesters 与 [contentBlocks] 等长的文字块焦点落点（图片块复用 [imageFocusRequesters]）
 * @param listState 外层列表：块获得焦点时按块在上下的隐藏量滚动列表，滚到边界再换块
 * @param itemKey 整段引用内容在外层列表里的 key，用于定位它在视口里的偏移
 * @param videoFocusRequester 内嵌视频卡的焦点落点。传进来时由调用方登记，页面的焦点交还
 *   （[restoreListFocus]）才能落在这张卡上；不传则自己建一个
 * @param endModifier 只挂给「最后一个可聚焦控件」的修饰符（转发内容是页面最后一项时露出底部留白）
 */
@Composable
internal fun EmbeddedArticleContent(
    article: ArticleViewData,
    contentBlocks: List<DetailContentBlock>,
    pictures: List<Picture>,
    imageFocusRequesters: List<FocusRequester>,
    textBlockFocusRequesters: List<FocusRequester>,
    listState: LazyListState,
    itemKey: String,
    onImageClick: (Int) -> Unit,
    onVideoClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    videoFocusRequester: FocusRequester? = null,
    endModifier: Modifier = Modifier,
    onFocusChanged: (Boolean) -> Unit = {},
    onBodyFocusChanged: (Boolean) -> Unit = {}
) {
    val shape = RoundedCornerShape(8.dp)
    val scope = rememberCoroutineScope()
    val internalVideoFocusRequester = remember { FocusRequester() }
    val videoRequester = videoFocusRequester ?: internalVideoFocusRequester
    // 整段引用是外层列表的一项；块位置相对本项顶部固定，用来计算某个块在列表视口里的隐藏量
    val itemCoordinates = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val blockCoordinates = remember(contentBlocks) {
        arrayOfNulls<LayoutCoordinates>(contentBlocks.size)
    }
    val videoCoordinates = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val imageBlockIndices = remember(contentBlocks) {
        contentBlocks.indices.filter { contentBlocks[it] is DetailContentBlock.Images }
    }

    fun isCoordinateVisible(
        layoutInfo: LazyListLayoutInfo,
        itemOffset: Int,
        coordinates: LayoutCoordinates?
    ): Boolean {
        val itemRootY = runCatching { itemCoordinates[0]?.positionInRoot()?.y }
            .getOrNull() ?: return false
        val position = runCatching { coordinates?.positionInRoot() }.getOrNull() ?: return false
        val size = runCatching { coordinates?.size }.getOrNull() ?: return false
        val top = itemOffset + (position.y - itemRootY)
        val bottom = top + size.height
        return bottom > layoutInfo.viewportStartOffset && top < layoutInfo.viewportEndOffset
    }

    /**
     * 转发正文短到一屏能看全、且转发的图片 / 视频已经在视口里时，正文块不再作为焦点落点：
     * 否则从外层正文下键会先停在转发正文上，要按两次才能聚焦到图片 / 视频。
     * 长正文与视口里还没有媒体时保持原样，仍靠它滚动查看转发内容。
     */
    fun shouldSkipTextBlockFocus(blockIndex: Int): Boolean {
        val layoutInfo = listState.layoutInfo
        val viewportHeight = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
        if (viewportHeight <= 0) return false
        val textCoordinates = blockCoordinates.getOrNull(blockIndex) ?: return false
        val textHeight = runCatching { textCoordinates.size.height }.getOrNull() ?: return false
        if (textHeight <= 0 || textHeight > viewportHeight) return false
        val quoteInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.key == itemKey } ?: return false
        val quoteLayout = itemCoordinates[0] ?: return false
        val quotePosition = runCatching { quoteLayout.positionInRoot() }.getOrNull() ?: return false
        val imageVisible = imageBlockIndices.any { index ->
            isCoordinateVisible(layoutInfo, quoteInfo.offset, blockCoordinates.getOrNull(index))
        }
        val videoVisible = article.video != null &&
            isCoordinateVisible(layoutInfo, quoteInfo.offset, videoCoordinates[0])
        if (!imageVisible && !videoVisible) return false
        val textPosition = runCatching { textCoordinates.positionInRoot() }.getOrNull() ?: return false
        val textTop = quoteInfo.offset + (textPosition.y - quotePosition.y)
        val textBottom = textTop + textHeight
        return textBottom > layoutInfo.viewportStartOffset &&
            textTop < layoutInfo.viewportEndOffset
    }

    /** 把焦点交给相邻块的第一个 / 最后一个可聚焦控件 */
    fun focusBlock(blockIndex: Int, fromBottom: Boolean) {
        val block = contentBlocks.getOrNull(blockIndex) ?: return
        val requester = if (fromBottom) {
            block.lastFocusRequester(blockIndex, textBlockFocusRequesters, imageFocusRequesters)
        } else {
            block.firstFocusRequester(blockIndex, textBlockFocusRequesters, imageFocusRequesters)
        } ?: return
        scope.launch { requester.requestFocusWhenAttached() }
    }

    /** 当前块之外下一块可聚焦的块下标：跳过因媒体已可见而不再取焦的转发正文块 */
    fun findFocusableBlock(fromIndex: Int, step: Int): Int? {
        var index = fromIndex
        while (index in contentBlocks.indices) {
            val block = contentBlocks[index]
            if (block !is DetailContentBlock.Text || !shouldSkipTextBlockFocus(index)) return index
            index += step
        }
        return null
    }

    /**
     * 引用块内上下键：与图文详情的块滚动一致，先滚出当前块没露全的部分，块边界再换到相邻块。
     * 最后一块的下键交给内嵌视频卡 / 外层焦点搜索（页面最后一项由 [endModifier] 露出底部留白）。
     */
    fun handleBlockKey(blockIndex: Int, event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        if (event.key != Key.DirectionUp && event.key != Key.DirectionDown) return false
        val layoutInfo = listState.layoutInfo
        val quoteInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.key == itemKey } ?: return false
        val itemLayout = itemCoordinates[0] ?: return false
        val blockLayout = blockCoordinates.getOrNull(blockIndex) ?: return false
        val itemPosition = runCatching { itemLayout.positionInRoot() }.getOrNull() ?: return false
        val blockPosition = runCatching { blockLayout.positionInRoot() }.getOrNull() ?: return false
        // boundsInRoot 会被列表视口裁剪，块比一屏高时拿不到完整高度；size 才是块自身的真实尺寸
        val blockHeight = blockLayout.size.height.toFloat()
        val blockTop = quoteInfo.offset + (blockPosition.y - itemPosition.y)
        val blockBottom = blockTop + blockHeight
        val step = detailScrollStepPx(listState)
        val minRemain = step * DetailScrollMinRemainRatio
        return when (event.key) {
            Key.DirectionUp -> {
                val hidden = layoutInfo.viewportStartOffset - blockTop
                when {
                    hidden > minRemain -> {
                        scope.launch { listState.animateDetailScrollBy(-step.coerceAtMost(hidden)) }
                        true
                    }

                    blockIndex > 0 -> {
                        val previous = findFocusableBlock(blockIndex - 1, step = -1)
                        if (previous == null) {
                            false
                        } else {
                            focusBlock(previous, fromBottom = true)
                            true
                        }
                    }

                    else -> false
                }
            }

            Key.DirectionDown -> {
                val hidden = blockBottom - layoutInfo.viewportEndOffset
                when {
                    hidden > minRemain -> {
                        scope.launch { listState.animateDetailScrollBy(step.coerceAtMost(hidden)) }
                        true
                    }

                    else -> {
                        val next = findFocusableBlock(blockIndex + 1, step = 1)
                        when {
                            next != null -> {
                                focusBlock(next, fromBottom = false)
                                true
                            }

                            article.video != null -> {
                                scope.launch { videoRequester.requestFocusWhenAttached() }
                                true
                            }

                            else -> false
                        }
                    }
                }
            }

            else -> false
        }
    }

    // 内嵌视频卡上键进入图片块时落到最后一张；只有一张图时默认焦点搜索本来就只可能是它
    val lastImageEntryRequester = (contentBlocks.lastOrNull() as? DetailContentBlock.Images)
        ?.takeIf { it.count > 1 }
        ?.let { imageFocusRequesters.getOrNull(it.lastIndex) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { itemCoordinates[0] = it }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (article.title.isNotBlank() || article.authorName.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (article.title.isNotBlank()) {
                        TvText(
                            text = article.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (article.authorName.isNotBlank()) {
                        TvText(
                            text = listOf(article.authorName, article.publishTime)
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            contentBlocks.forEachIndexed { blockIndex, block ->
                when (block) {
                    is DetailContentBlock.Text -> {
                        val requester = textBlockFocusRequesters.getOrNull(blockIndex)
                        TvText(
                            text = block.text,
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    blockCoordinates[blockIndex] = coordinates
                                }
                                .then(
                                    if (requester != null) {
                                        Modifier.focusRequester(requester)
                                    } else {
                                        Modifier
                                    }
                                )
                                .focusProperties {
                                    canFocus = !shouldSkipTextBlockFocus(blockIndex)
                                }
                                .onFocusChanged { onBodyFocusChanged(it.isFocused) }
                                .focusable()
                                .focusedBorder(shape = RoundedCornerShape(6.dp))
                                .onPreviewKeyEvent { event -> handleBlockKey(blockIndex, event) }
                                // 没有后续图片块、也没有视频时，引用正文就是这段内容的最后一个落点
                                .then(
                                    if (article.video == null && blockIndex == contentBlocks.lastIndex) {
                                        endModifier
                                    } else {
                                        Modifier
                                    }
                                ),
                            fontSize = 18.sp,
                            lineHeight = 28.sp,
                            // 引用正文里也可能有整段 URL
                            style = TextStyle(lineBreak = LineBreak.Paragraph),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    is DetailContentBlock.Images -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    blockCoordinates[blockIndex] = coordinates
                                }
                        ) {
                            DetailImageGrid(
                                pictures = pictures,
                                imageFocusRequesters = imageFocusRequesters,
                                onFocusChanged = onFocusChanged,
                                onImageClick = onImageClick,
                                startIndex = block.startIndex,
                                count = block.count,
                                onPreviewKey = { event -> handleBlockKey(blockIndex, event) },
                                lastRowModifier = if (
                                    article.video == null && blockIndex == contentBlocks.lastIndex
                                ) {
                                    endModifier
                                } else {
                                    Modifier
                                }
                            )
                        }
                    }
                }
            }
            article.video?.let { video ->
                DetailVideoCard(
                    video = video,
                    focusRequester = videoRequester,
                    modifier = Modifier
                        .onGloballyPositioned { coordinates -> videoCoordinates[0] = coordinates }
                        .then(
                            if (lastImageEntryRequester != null) {
                                Modifier.enterImageGridOnUp(scope) {
                                    lastImageEntryRequester.requestFocusWhenAttached()
                                }
                            } else {
                                Modifier
                            }
                        )
                        .then(endModifier),
                    onClick = { onVideoClick(video.aid) }
                )
            }
        }
    }
}

@Composable
fun DetailShareDialog(
    url: String,
    onDismiss: () -> Unit
) = DetailQrCodeDialog(title = "分享", url = url, onDismiss = onDismiss)

/** 充电专属卡片点击后的二维码，内容是接口下发的充电页地址 */
@Composable
fun ChargeQrCodeDialog(
    url: String,
    onDismiss: () -> Unit
) = DetailQrCodeDialog(title = "充电地址", url = url, onDismiss = onDismiss)

@Composable
private fun DetailQrCodeDialog(
    title: String,
    url: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier
                        // 内容自身决定宽度，二维码不跟着窗口铺满
                        .widthIn(max = 320.dp)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TvText(
                        text = title,
                        color = Color.Black,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(14.dp))
                    QrImage(
                        modifier = Modifier.size(220.dp),
                        content = url,
                        borderWidth = 8.dp,
                        shape = RoundedCornerShape(4.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    TvText(
                        text = url,
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    TvText(
                        text = "按返回键关闭",
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

/**
 * 充电专属内容的锁定面板（图文详情与动态详情共用）。
 *
 * 未充电时服务端只下发标题、提示、图标与按钮文案，没有正文；整张卡片是一个焦点目标，
 * 按 OK 由调用方弹出充电地址二维码（TV 上无法完成支付）。
 */
@Composable
fun ChargeBlockedCard(
    blocked: DynamicItem.DynamicBlockedModule,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            pressedContainerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        scale = ClickableSurfaceDefaults.scale(scale = 1f, focusedScale = 1f, pressedScale = 1f),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(2.dp, Color.Transparent), shape = shape),
            focusedBorder = Border(BorderStroke(2.dp, MaterialTheme.colorScheme.border), shape = shape)
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (blocked.iconUrl.isNotBlank()) {
                AsyncImage(
                    model = blocked.iconUrl,
                    contentDescription = null,
                    modifier = Modifier.size(96.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.width(20.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (blocked.title.isNotBlank()) {
                    TvText(text = blocked.title, fontSize = 22.sp)
                }
                if (blocked.hintMessage.isNotBlank()) {
                    TvText(
                        text = blocked.hintMessage,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 16.sp
                    )
                }
                TvText(
                    text = listOf(blocked.buttonText.takeIf { it.isNotBlank() }, "按 OK 显示充电二维码")
                        .filterNotNull()
                        .joinToString(" · "),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp
                )
            }
        }
    }
}
