package dev.aaa1115910.bv.tv.screens.user

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.aaa1115910.biliapi.entity.Picture
import dev.aaa1115910.biliapi.entity.user.ArticleViewData
import dev.aaa1115910.biliapi.repositories.FavoriteRepository
import dev.aaa1115910.biliapi.repositories.LikeRepository
import dev.aaa1115910.biliapi.repositories.UserRepository
import dev.aaa1115910.bv.tv.activities.video.VideoInfoActivity
import dev.aaa1115910.bv.tv.component.CommentPanel
import dev.aaa1115910.bv.tv.component.FullscreenImageViewer
import dev.aaa1115910.bv.tv.util.requestFocusWithRetry
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.compose.koinInject
import kotlin.math.abs

private const val ArticleChargeItemKey = "article-charge"
private const val ArticleVideoItemKey = "article-video"

/** 正文内容块的列表项 key：文字块与图片块按段落顺序交替 */
private fun articleBlockKey(index: Int) = "article-block-$index"

/** 列表底部的留白：滚到最后一项时把它一起露出来，提示"到底了" */
private val ArticleBottomContentPadding = 40.dp

/**
 * 一次焦点移动的目标。
 *
 * @param itemIndex 目标所在的列表项下标；-1 表示不在列表里（头部互动区），不需要先滚动
 */
private data class FocusTarget(val requester: FocusRequester, val itemIndex: Int)

/** 图文详情请求的超时时间：超时后落到错误态，用户可按 OK 重试，不会一直停在「加载中」 */
private const val ArticleLoadTimeoutMs = 20_000L

/** 内容态淡入时长，见 [ArticleStatusBox] 里关于「切帧被设备丢掉」的说明 */
private const val ArticleContentFadeInMillis = 240

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ArticleDetailScreen(
    articleId: Long,
    userRepository: UserRepository = koinInject(),
    likeRepository: LikeRepository = koinInject(),
    favoriteRepository: FavoriteRepository = koinInject()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var article by remember(articleId) { mutableStateOf<ArticleViewData?>(null) }
    var error by remember(articleId) { mutableStateOf<String?>(null) }
    var loading by remember(articleId) { mutableStateOf(true) }
    // 自增即重新请求：错误态里的「重试」按钮
    var reloadToken by remember(articleId) { mutableIntStateOf(0) }
    var imageIndex by remember(articleId) { mutableStateOf<Int?>(null) }
    // 退出大图后要聚焦回点开的那一张（用户在大图里翻过页也回到进入前那张）
    var pendingImageFocusIndex by remember(articleId) { mutableStateOf<Int?>(null) }
    var showComments by remember(articleId) { mutableStateOf(false) }
    var showShare by remember(articleId) { mutableStateOf(false) }
    // 充电专属图文：点了充电卡片后要显示的充电地址，null 表示弹窗关闭
    var chargeUrl by remember(articleId) { mutableStateOf<String?>(null) }
    var liked by remember(articleId) { mutableStateOf(false) }
    var favorited by remember(articleId) { mutableStateOf(false) }
    var likeCount by remember(articleId) { mutableIntStateOf(0) }
    var favoriteCount by remember(articleId) { mutableIntStateOf(0) }
    // 焦点在图片宫格或顶部操作按钮上时，左右键需要留给焦点移动
    var isHorizontalFocusActive by remember(articleId) { mutableStateOf(false) }
    // 焦点落在正文上时界面上没有任何卡片被选中，右键改为进入头部互动区
    var isBodyFocused by remember(articleId) { mutableStateOf(false) }
    // 焦点所在的列表项下标：滚动停下后把滑出视口的焦点拉回来（见下面的 LaunchedEffect）
    var focusedItemIndex by remember(articleId) { mutableStateOf<Int?>(null) }

    val chargeFocusRequester = remember { FocusRequester() }
    val videoFocusRequester = remember { FocusRequester() }
    val firstActionFocusRequester = remember { FocusRequester() }
    val loadingFocusRequester = remember { FocusRequester() }
    val errorFocusRequester = remember { FocusRequester() }
    val retryFocusRequester = remember { FocusRequester() }

    LaunchedEffect(articleId, reloadToken) {
        loading = true
        error = null
        try {
            val loaded = withTimeoutOrNull(ArticleLoadTimeoutMs) {
                withContext(Dispatchers.IO) {
                    userRepository.getSpaceArticle(articleId)
                }
            }
            if (loaded == null) {
                error = "加载超时"
            } else {
                article = loaded
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            // 服务端 message 比笼统的「图文加载失败」有用（风控、凭证、参数错误各不相同）
            error = exception.message?.takeIf { it.isNotBlank() } ?: "图文加载失败"
        } finally {
            loading = false
        }
    }

    /**
     * 加载态/错误态自己取焦。
     *
     * 这两个状态下页面没有任何其它可聚焦控件，没有焦点落点时遥控器按键不会被处理；
     * 内容态由 [restoreContentFocus] 接管焦点。
     */
    LaunchedEffect(article, loading, error) {
        if (article != null) return@LaunchedEffect
        // 错误态把焦点交给「重试」按钮，按 OK 直接重试；加载态给自己（此时页面没有别的可聚焦控件）
        val requester = if (error != null) retryFocusRequester else loadingFocusRequester
        requester.requestFocusWithRetry()
    }

    LaunchedEffect(article) {
        article?.let {
            liked = it.liked
            favorited = it.favorited
            likeCount = it.likeCount
            favoriteCount = it.favoriteCount
        }
    }

    val pictures = remember(article) {
        article?.paragraphs.orEmpty()
            .mapNotNull { paragraph ->
                val url = paragraph.imageUrl?.takeIf(String::isNotBlank) ?: return@mapNotNull null
                paragraph to url
            }
            .mapIndexed { index, (paragraph, url) ->
                Picture(
                    url = url,
                    width = paragraph.imageWidth,
                    height = paragraph.imageHeight,
                    key = "article-image-$index"
                )
            }
    }
    // 正文按段落顺序切成文字块与图片块，图片留在它原本的位置（图文混排）
    val contentBlocks = remember(article) {
        buildDetailContentBlocks(article?.paragraphs.orEmpty())
    }
    val imageFocusRequesters = rememberDetailImageFocusRequesters(pictures)
    // 文字块各自的焦点落点；图片块用 imageFocusRequesters 里对应的那一张
    val textBlockFocusRequesters = remember(contentBlocks) {
        List(contentBlocks.size) { FocusRequester() }
    }
    // 滚到页面最后一项时把列表底部留白一起露出来，否则内容底边正好贴住视口，看起来像还有内容
    val bottomPaddingPx = with(LocalDensity.current) { ArticleBottomContentPadding.toPx() }
    // 充电卡片占用一个列表项，正文块与视频卡的列表下标都要顺延
    val chargeItemOffset = if (article?.blocked != null) 1 else 0
    val videoItemIndex = chargeItemOffset + contentBlocks.size
    val itemFocus = remember(
        article,
        contentBlocks,
        imageFocusRequesters,
        textBlockFocusRequesters,
        chargeItemOffset
    ) {
        buildMap<String, DetailItemFocus> {
            if (article?.blocked != null) {
                put(ArticleChargeItemKey, DetailItemFocus(chargeFocusRequester, itemIndex = 0))
            }
            contentBlocks.forEachIndexed { index, block ->
                val first = block.firstFocusRequester(
                    blockIndex = index,
                    textRequesters = textBlockFocusRequesters,
                    imageRequesters = imageFocusRequesters
                )
                val last = block.lastFocusRequester(
                    blockIndex = index,
                    textRequesters = textBlockFocusRequesters,
                    imageRequesters = imageFocusRequesters
                )
                if (first != null && last != null) {
                    put(
                        articleBlockKey(index),
                        DetailItemFocus(first, last, itemIndex = chargeItemOffset + index)
                    )
                }
            }
            if (article?.video != null) {
                put(
                    ArticleVideoItemKey,
                    DetailItemFocus(videoFocusRequester, itemIndex = videoItemIndex)
                )
            }
        }
    }
    // 列表下标 → 焦点落点：滚动停下后把滑出视口的焦点拉回来时用
    val itemFocusByIndex = remember(itemFocus) {
        itemFocus.values.associateBy { it.itemIndex }
    }

    // 延迟执行的恢复逻辑（LaunchedEffect 里捕获的是旧闭包）要读最新的映射与图片落点
    val latestItemFocus = rememberUpdatedState(itemFocus)
    val latestItemFocusByIndex = rememberUpdatedState(itemFocusByIndex)
    val latestImageFocusRequesters = rememberUpdatedState(imageFocusRequesters)
    val latestArticle = rememberUpdatedState(article)

    /**
     * 程序滚动后把焦点交还给内容。
     *
     * 焦点所在的列表项被滚出组合范围时 Compose 会清掉焦点，页面上就没有焦点目标了：
     * 方向键不再做焦点搜索，头部的互动按钮也就再也聚焦不到。
     */
    suspend fun restoreContentFocus() {
        if (latestArticle.value == null) return
        restoreListFocus(listState, latestItemFocus.value, fromBottom = false)
    }

    /**
     * 退出大图后聚焦回宫格里点开的那一张。
     *
     * 宫格所在列表项一直保持组合（大图是 Dialog，不会把底层列表移出组合），所以直接请求焦点即可；
     * 拿不到（图片列表刚好刷新）时退回 [restoreContentFocus]。
     */
    suspend fun focusImageViewerEntry(index: Int): Boolean =
        latestImageFocusRequesters.value.getOrNull(index)
            ?.requestFocusWithRetry(attempts = 5, delayMs = 30L)
            ?: false

    LaunchedEffect(article) {
        if (article == null) return@LaunchedEffect
        delay(120)
        restoreContentFocus()
    }

    /**
     * 滚动停下后，把焦点拉回视口里。
     *
     * 正文块（长图、整段文字）常常比一屏还高，滚过去以后焦点所在的块会滑出视口：高亮看不见，
     * OK 也变成了打开屏幕外的东西。这里在滚动结束后把焦点交给视口里离它最近的一项。
     * 请求焦点不会动滚动位置（见 [DetailBringIntoViewSpec]），所以不会出现「回弹」。
     */
    LaunchedEffect(article) {
        snapshotFlow {
            val info = listState.layoutInfo
            Triple(
                info.visibleItemsInfo.map { it.index to (it.offset - info.viewportStartOffset) },
                focusedItemIndex,
                listState.isScrollInProgress
            )
        }.collect { (visible, focused, scrolling) ->
            if (scrolling || focused == null || visible.isEmpty()) return@collect
            if (visible.any { it.first == focused }) return@collect
            // 只挑「顶部还在视口里」的项：宫格的第一个焦点是左上角那张图，块顶已滑出视口时
            // 把焦点交给它，会聚焦到屏幕外的那张图上，高亮照样看不见
            val candidates = visible.filter { it.second >= 0 }
            val nearest = (candidates.ifEmpty { visible }).minByOrNull { abs(it.first - focused) }
                ?: return@collect
            val target = latestItemFocusByIndex.value[nearest.first] ?: return@collect
            runCatching { target.first.requestFocus() }
        }
    }

    fun toggleLike() {
        val current = article ?: return
        if (Prefs.uid <= 0) {
            "请先登录".toast(context)
            return
        }
        scope.launch {
            val target = !liked
            val success = runCatching {
                withContext(Dispatchers.IO) {
                    likeRepository.setDynamicLike(current.id, target)
                }
            }.isSuccess
            if (success) {
                liked = target
                likeCount = (likeCount + if (target) 1 else -1).coerceAtLeast(0)
            } else {
                (if (target) "点赞失败" else "取消点赞失败").toast(context)
            }
        }
    }

    fun toggleFavorite() {
        if (Prefs.uid <= 0) {
            "请先登录".toast(context)
            return
        }
        scope.launch {
            val target = !favorited
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    favoriteRepository.setOpusFavorite(opusId = articleId, favorite = target)
                }
            }
            if (result.isSuccess) {
                favorited = target
                favoriteCount = (favoriteCount + if (target) 1 else -1).coerceAtLeast(0)
            } else {
                // 服务端 message 比笼统的「收藏失败」有用，例如风控或凭证问题
                result.exceptionOrNull()?.message?.takeIf { it.isNotBlank() }?.toast(context)
                    ?: (if (target) "收藏失败" else "取消收藏失败").toast(context)
            }
        }
    }

    fun openComments() {
        val current = article ?: return
        if (current.commentId <= 0) {
            "评论尚未加载完成".toast(context)
            return
        }
        showComments = true
    }

    fun share() {
        val url = article?.displayJumpUrl.orEmpty()
        if (url.isBlank()) {
            "暂无可分享的链接".toast(context)
            return
        }
        showShare = true
    }

    /** 充电专属卡片的点击：TV 上没法完成支付，只能把充电地址做成二维码给用户扫 */
    fun showChargeQr(url: String) {
        if (url.isBlank()) {
            "暂无充电地址".toast(context)
            return
        }
        chargeUrl = url
    }

    /** 块内首个可聚焦控件；preferLast = true 时取最后一个 */
    fun blockRequester(blockIndex: Int, preferLast: Boolean): FocusRequester? {
        val block = contentBlocks.getOrNull(blockIndex) ?: return null
        return if (preferLast) {
            block.lastFocusRequester(blockIndex, textBlockFocusRequesters, imageFocusRequesters)
        } else {
            block.firstFocusRequester(blockIndex, textBlockFocusRequesters, imageFocusRequesters)
        }
    }

    fun blockTarget(blockIndex: Int, preferLast: Boolean): FocusTarget? {
        val requester = blockRequester(blockIndex, preferLast) ?: return null
        return FocusTarget(requester, chargeItemOffset + blockIndex)
    }

    /** 上移目标：上一块 → 充电卡片 → 头部互动区（后者保证页面最上方不会落空） */
    fun upTarget(blockIndex: Int): FocusTarget? = when {
        blockIndex > 0 -> blockTarget(blockIndex - 1, preferLast = true)
        article?.blocked != null -> FocusTarget(chargeFocusRequester, itemIndex = 0)
        // 头部互动区不在列表里，不需要先滚动
        else -> FocusTarget(firstActionFocusRequester, itemIndex = -1)
    }

    /** 下移目标：下一块 → 视频卡；没有下一项时返回 null（消费掉按键，保持焦点） */
    fun downTarget(blockIndex: Int): FocusTarget? = when {
        blockIndex + 1 < contentBlocks.size -> blockTarget(blockIndex + 1, preferLast = false)
        article?.video != null -> FocusTarget(videoFocusRequester, chargeItemOffset + contentBlocks.size)
        else -> null
    }

    /** 这一块之后还有没有内容：没有的话按键到底要露出底部留白 */
    fun hasContentAfter(blockIndex: Int): Boolean =
        blockIndex + 1 < contentBlocks.size || article?.video != null

    /** 视频卡的上移目标：最后一块 → 充电卡片 → 头部互动区 */
    fun videoUpTarget(): FocusTarget? = when {
        contentBlocks.isNotEmpty() -> blockTarget(contentBlocks.lastIndex, preferLast = true)
        article?.blocked != null -> FocusTarget(chargeFocusRequester, itemIndex = 0)
        else -> FocusTarget(firstActionFocusRequester, itemIndex = -1)
    }

    /**
     * 把焦点交给某一项，并顺带滚一步。
     *
     * 目标项在视口外时列表还不会组合它，直接 requestFocus 会落空（之后方向键看起来像"没反应"），
     * 所以先滚再聚焦。这里**瞬移**一个步长（[detailScrollStepPx]），而不是把目标对齐到视口顶部，理由有两个：
     * 1. `animateScrollToItem` 会整屏跳，而且目标落到顶部后 bring-into-view 又把它拽回 30% 处，
     *    观感就是「滚过头再回弹」；
     * 2. 动画期间连按会不断取消上一段滚动，若焦点请求和滚动在同一个协程里，焦点请求也会跟着
     *    被取消，高亮就卡在旧项上（与 ProvideListBringIntoViewSpec 同一个坑）。
     *
     * @param direction 1：向下；-1：向上
     */
    suspend fun focusItem(target: FocusTarget?, direction: Int) {
        target ?: return
        if (target.itemIndex >= 0) {
            listState.scroll { scrollBy(direction * detailScrollStepPx(listState)) }
        }
        if (target.requester.requestFocusWithRetry()) return
        // 目标还没被组合出来（滚一步没够到）：退回逐项对齐，至少保证焦点不丢
        if (target.itemIndex >= 0) {
            listState.animateScrollToItem(target.itemIndex)
            target.requester.requestFocusWithRetry()
        }
    }

    /**
     * 左右键整页跳转。
     *
     * 滚动会把原来的焦点项移出组合范围，焦点随之丢失（之后连互动按钮都聚焦不到），
     * 所以跳转结束后必须把焦点重新交给视口里的内容。
     */
    fun scrollToPage(fromBottom: Boolean) {
        isHorizontalFocusActive = false
        // 跳转后焦点会重新落到视口里的列表项上，标记交给 onFocusChanged 重新计算
        isBodyFocused = false
        scope.launch {
            val lastIndex = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
            listState.animateScrollToItem(if (fromBottom) lastIndex else 0)
            // 动画期间可能弹出了评论/分享/大图，此时不能把焦点抢回列表
            if (showComments || showShare || imageIndex != null || chargeUrl != null) return@launch
            restoreListFocus(listState, itemFocus, fromBottom)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    // 菜单键：显示评论
                    Key.Menu -> {
                        if (!showComments && !showShare && imageIndex == null && chargeUrl == null) {
                            openComments()
                            true
                        } else {
                            false
                        }
                    }
                    // 左键回到顶部
                    // 焦点在图片宫格或顶部操作按钮时让位给默认的横向移动
                    Key.DirectionLeft -> {
                        if (isHorizontalFocusActive) {
                            false
                        } else {
                            scrollToPage(fromBottom = false)
                            true
                        }
                    }

                    // 右键：正文（此时界面上没有任何选中态）聚焦到互动区第一个按钮
                    Key.DirectionRight -> when {
                        isHorizontalFocusActive -> false
                        isBodyFocused -> runCatching {
                            firstActionFocusRequester.requestFocus()
                        }.getOrDefault(false)

                        else -> false
                    }

                    else -> false
                }
            }
    ) {
        Column(Modifier.fillMaxSize()) {
            article?.let { current ->
                Box(
                    modifier = Modifier.onPreviewKeyEvent { event ->
                        // 头部已经在页面最上方：上键不再交给焦点搜索，避免落空后整页失去焦点
                        event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp
                    }
                ) {
                    DetailHeader(
                        title = current.title,
                        authorName = current.authorName,
                        publishTime = current.publishTime,
                        commentCount = current.commentCount,
                        likeCount = likeCount,
                        favoriteCount = favoriteCount,
                        liked = liked,
                        favorited = favorited,
                        firstActionFocusRequester = firstActionFocusRequester,
                        onHorizontalFocusChanged = { isHorizontalFocusActive = it },
                        onComment = ::openComments,
                        onLike = ::toggleLike,
                        onFavorite = ::toggleFavorite,
                        onShare = ::share
                    )
                }
            }

            when {
                error != null -> ArticleStatusBox(focusRequester = errorFocusRequester) {
                    Text(
                        text = error.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 18.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    DetailActionChip(
                        text = "重试",
                        onClick = { reloadToken++ },
                        modifier = Modifier.focusRequester(retryFocusRequester)
                    )
                }

                article == null -> ArticleStatusBox(focusRequester = loadingFocusRequester) {
                    CircularProgressIndicator(modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(text = "加载中…", fontSize = 18.sp)
                }
            }

            // 内容态淡入：切换后还要继续产生若干帧，保证内容真的被画出来（原因见 ArticleStatusBox）
            val defaultBringIntoViewSpec = LocalBringIntoViewSpec.current
            val detailScrollSpec = remember(defaultBringIntoViewSpec) {
                DetailBringIntoViewSpec(defaultBringIntoViewSpec)
            }
            CompositionLocalProvider(LocalBringIntoViewSpec provides detailScrollSpec) {
                AnimatedVisibility(
                    visible = article != null,
                    enter = fadeIn(animationSpec = tween(durationMillis = ArticleContentFadeInMillis))
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = PaddingValues(
                            start = 48.dp,
                            end = 48.dp,
                            bottom = ArticleBottomContentPadding
                        )
                    ) {
                        article?.blocked?.let { blocked ->
                            item(key = ArticleChargeItemKey) {
                                ChargeBlockedCard(
                                    blocked = blocked,
                                    focusRequester = chargeFocusRequester,
                                    modifier = Modifier
                                        .onFocusChanged {
                                            if (it.isFocused) focusedItemIndex = 0
                                        }
                                        .onPreviewKeyEvent { event ->
                                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                            when (event.key) {
                                                // 页面最上方：上键交给头部互动区，不留给焦点搜索（落空会让整页丢掉焦点）
                                                Key.DirectionUp -> {
                                                    scope.launch {
                                                        focusItem(
                                                            FocusTarget(firstActionFocusRequester, -1),
                                                            direction = -1
                                                        )
                                                    }
                                                    true
                                                }

                                                Key.DirectionDown -> {
                                                    scope.launch {
                                                        focusItem(
                                                            if (contentBlocks.isNotEmpty()) {
                                                                blockTarget(0, preferLast = false)
                                                            } else {
                                                                FocusTarget(videoFocusRequester, chargeItemOffset)
                                                            },
                                                            direction = 1
                                                        )
                                                    }
                                                    true
                                                }

                                                else -> false
                                            }
                                        },
                                    onClick = { showChargeQr(blocked.jumpUrl) }
                                )
                            }
                        }

                        contentBlocks.forEachIndexed { blockIndex, block ->
                            val key = articleBlockKey(blockIndex)
                            when (block) {
                                is DetailContentBlock.Text -> item(key = key) {
                                    DetailBody(
                                        text = block.text,
                                        focusRequester = textBlockFocusRequesters[blockIndex],
                                        onFocusChanged = {
                                            if (it) focusedItemIndex = chargeItemOffset + blockIndex
                                            isBodyFocused = it
                                        },
                                        onPreviewKey = { event ->
                                            handleDetailScrollKey(
                                                event = event,
                                                listState = listState,
                                                scope = scope,
                                                itemKey = key,
                                                endPaddingPx = if (hasContentAfter(blockIndex)) {
                                                    0f
                                                } else {
                                                    bottomPaddingPx
                                                },
                                                // 上下键到边界时显式交给相邻项：留给默认焦点搜索会落空并丢掉焦点
                                                onUpAtTop = {
                                                    scope.launch {
                                                        focusItem(upTarget(blockIndex), direction = -1)
                                                    }
                                                },
                                                onDownAtBottom = {
                                                    val target = downTarget(blockIndex)
                                                    scope.launch {
                                                        if (target != null) {
                                                            focusItem(target, direction = 1)
                                                        } else {
                                                            // 页面到底：滚出底部留白
                                                            listState.animateDetailScrollBy(bottomPaddingPx)
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    )
                                }

                                is DetailContentBlock.Images -> item(key = key) {
                                    DetailImageGrid(
                                        pictures = pictures,
                                        imageFocusRequesters = imageFocusRequesters,
                                        startIndex = block.startIndex,
                                        count = block.count,
                                        onFocusChanged = {
                                            if (it) focusedItemIndex = chargeItemOffset + blockIndex
                                            isHorizontalFocusActive = it
                                        },
                                        onImageClick = { index -> imageIndex = index },
                                        // 单张长图铺满宽度后比一屏还高：上下键先滚动查看没显示的部分，到边界再换焦点
                                        onPreviewKey = { event ->
                                            if (block.count != 1 || event.type != KeyEventType.KeyDown) {
                                                return@DetailImageGrid false
                                            }
                                            when (event.key) {
                                                Key.DirectionUp, Key.DirectionDown -> {
                                                    val scrolled = handleDetailScrollKey(
                                                        event = event,
                                                        listState = listState,
                                                        scope = scope,
                                                        itemKey = key,
                                                        endPaddingPx = if (hasContentAfter(blockIndex)) {
                                                            0f
                                                        } else {
                                                            bottomPaddingPx
                                                        }
                                                    )
                                                    if (!scrolled) {
                                                        val direction = if (event.key == Key.DirectionUp) -1 else 1
                                                        val target = if (direction < 0) {
                                                            upTarget(blockIndex)
                                                        } else {
                                                            downTarget(blockIndex)
                                                        }
                                                        scope.launch {
                                                            if (target != null) {
                                                                focusItem(target, direction)
                                                            } else if (direction > 0) {
                                                                // 页面到底：滚出底部留白，避免底边贴住视口像还有内容
                                                                listState.animateDetailScrollBy(bottomPaddingPx)
                                                            }
                                                        }
                                                    }
                                                    true
                                                }

                                                else -> false
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        article?.video?.let { video ->
                            item(key = ArticleVideoItemKey) {
                                DetailVideoCard(
                                    video = video,
                                    focusRequester = videoFocusRequester,
                                    modifier = Modifier
                                        .onFocusChanged {
                                            if (it.isFocused) focusedItemIndex = videoItemIndex
                                        }
                                        .onPreviewKeyEvent { event ->
                                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                            when (event.key) {
                                                Key.DirectionUp -> {
                                                    scope.launch {
                                                        focusItem(videoUpTarget(), direction = -1)
                                                    }
                                                    true
                                                }

                                                // 页面末尾：滚出底部留白提示到底，并保持焦点（不交给会落空的焦点搜索）
                                                Key.DirectionDown -> {
                                                    scope.launch {
                                                        listState.animateDetailScrollBy(bottomPaddingPx)
                                                    }
                                                    true
                                                }

                                                else -> false
                                            }
                                        },
                                    onClick = {
                                        VideoInfoActivity.actionStart(context, video.aid)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val currentArticle = article
    if (currentArticle != null) {
        CommentPanel(
            show = showComments,
            oid = currentArticle.commentId,
            commentType = currentArticle.commentType.takeIf { it > 0 } ?: 11L,
            onHide = {
                showComments = false
            }
        )
    }

    LaunchedEffect(showComments, showShare, imageIndex, chargeUrl) {
        if (!showComments && !showShare && imageIndex == null && chargeUrl == null) {
            delay(150)
            // 刚从大图退出时精确回到点开的那张，其余情况（评论/分享弹窗关闭）交还给视口内容
            val imageEntryIndex = pendingImageFocusIndex
            pendingImageFocusIndex = null
            val restored = imageEntryIndex?.let { focusImageViewerEntry(it) } ?: false
            if (!restored) restoreContentFocus()
        }
    }

    if (showShare) {
        DetailShareDialog(
            url = article?.displayJumpUrl.orEmpty(),
            onDismiss = { showShare = false }
        )
    }

    chargeUrl?.let { url ->
        ChargeQrCodeDialog(url = url, onDismiss = { chargeUrl = null })
    }

    imageIndex?.let { index ->
        if (index in pictures.indices) {
            FullscreenImageViewer(
                pictures = pictures,
                initialIndex = index,
                onDismiss = {
                    pendingImageFocusIndex = index
                    imageIndex = null
                }
            )
        }
    }
}

/**
 * 加载态 / 错误态容器。
 *
 * 两个细节缺一不可，否则部分机型（实测小米电视 S Pro MiniLED）会「卡在加载中」：
 *
 * 1. **这一屏必须一直有动画**（转圈）。加载态静止时不产生新帧，而「加载中 → 内容」这一帧
 *    如果被设备丢掉（切换时窗口/图层刚好在重建），页面就停在上一次绘制的「加载中」上，
 *    只能靠按一下遥控器按键触发重绘才显示内容——纯文本图文正是这种情况；带图片的图文会
 *    被 Coil 图片解码完成后的一次重绘顺带刷出来，所以看起来是好的。
 * 2. **自身可聚焦**。此时页面没有任何其它可聚焦控件，没有焦点落点时遥控器按键不会被处理。
 */
@Composable
private fun ArticleStatusBox(
    focusRequester: FocusRequester,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        content = content
    )
}
