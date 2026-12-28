package dev.aaa1115910.bv.tv.screens.user

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import dev.aaa1115910.bv.player.component.TvText
import coil.compose.AsyncImage
import dev.aaa1115910.biliapi.entity.Picture
import dev.aaa1115910.biliapi.entity.user.ArticleViewData
import dev.aaa1115910.biliapi.entity.user.ArticleVideo
import dev.aaa1115910.biliapi.entity.user.DynamicItem
import dev.aaa1115910.biliapi.entity.user.DynamicType
import dev.aaa1115910.biliapi.entity.user.toArticleVideo
import dev.aaa1115910.biliapi.entity.user.toQuotedArticle
import dev.aaa1115910.biliapi.repositories.LikeRepository
import dev.aaa1115910.biliapi.repositories.UserRepository
import dev.aaa1115910.biliapi.util.toHttpsUrl
import dev.aaa1115910.bv.tv.activities.video.VideoInfoActivity
import dev.aaa1115910.bv.tv.activities.video.VideoPlayerV3Activity
import dev.aaa1115910.bv.tv.component.CommentPanel
import dev.aaa1115910.bv.tv.component.FullscreenImageViewer
import dev.aaa1115910.bv.tv.component.LoadingTip
import dev.aaa1115910.bv.tv.util.requestFocusWithRetry
import dev.aaa1115910.bv.util.ImageSize
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.resizedImageUrl
import dev.aaa1115910.bv.util.toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

private const val DynamicBodyItemKey = "dynamic-body"
private const val DynamicQuoteItemKey = "dynamic-quote"
private const val DynamicBlockedItemKey = "dynamic-blocked"
private const val DynamicLiveItemKey = "dynamic-live"
private const val DynamicImagesItemKey = "dynamic-images"
private const val DynamicVideoItemKey = "dynamic-video"
private const val DynamicPgcItemKey = "dynamic-pgc"
private const val DynamicArticleItemKey = "dynamic-article"
private const val DynamicQuoteVideoItemKey = "dynamic-quote-video"

/** 文章正文内容块的列表项 key：文字块与图片块按段落顺序交替 */
private fun dynamicArticleBlockKey(index: Int) = "dynamic-article-block-$index"

/** 内容态淡入时长：切换后还要继续产生若干帧，保证内容真的被画出来（同 ArticleDetailScreen 的 ArticleContentFadeInMillis） */
private const val DynamicContentFadeInMillis = 240

@Composable
fun DynamicDetailScreen(
    dynamicId: String,
    userRepository: UserRepository = koinInject(),
    likeRepository: LikeRepository = koinInject()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var dynamic by remember(dynamicId) { mutableStateOf<DynamicItem?>(null) }
    var quotedArticle by remember(dynamicId) { mutableStateOf<ArticleViewData?>(null) }
    // 文章动态的段落顺序与图片只在 opus 详情里：动态详情的正文是一段带 `[图片]` 占位符的文本，
    // 有些接口连图片都不下发。抓到正文后按段落做图文混排。
    var articleContent by remember(dynamicId) { mutableStateOf<ArticleViewData?>(null) }
    var error by remember(dynamicId) { mutableStateOf<String?>(null) }
    var imageIndex by remember(dynamicId) { mutableStateOf<Int?>(null) }
    // 退出大图后要聚焦回点开的那一张（用户在大图里翻过页也回到进入前那张）
    var pendingImageFocusIndex by remember(dynamicId) { mutableStateOf<Int?>(null) }
    var showComments by remember(dynamicId) { mutableStateOf(false) }
    var showShare by remember(dynamicId) { mutableStateOf(false) }
    // 充电专属动态：点了充电卡片后要显示的充电地址，null 表示弹窗关闭
    var chargeUrl by remember(dynamicId) { mutableStateOf<String?>(null) }
    var liked by remember(dynamicId) { mutableStateOf(false) }
    var likeCount by remember(dynamicId) { mutableIntStateOf(0) }
    // 焦点在图片宫格或顶部操作按钮上时，左右键需要留给焦点移动
    var isHorizontalFocusActive by remember(dynamicId) { mutableStateOf(false) }
    // 焦点落在正文（含转发引用里的正文）上时界面上没有任何卡片被选中，右键改为进入头部互动区
    var isBodyFocused by remember(dynamicId) { mutableStateOf(false) }
    // 列表里是否还有焦点：焦点所在的项被滚出组合范围时 Compose 会直接清掉焦点，靠它发现问题
    var contentFocused by remember(dynamicId) { mutableStateOf(false) }
    // 页面里是否还有焦点：焦点被方向键搜索落空清掉后靠它发现，见 DetailFocusLossGuard
    var pageFocused by remember(dynamicId) { mutableStateOf(false) }
    // 最近一次上下键按的是不是下键：焦点丢了以后从哪一头交还
    var downwardKey by remember(dynamicId) { mutableStateOf(false) }

    val bodyFocusRequester = remember { FocusRequester() }
    val blockedFocusRequester = remember { FocusRequester() }
    val videoFocusRequester = remember { FocusRequester() }
    val pgcFocusRequester = remember { FocusRequester() }
    val liveFocusRequester = remember { FocusRequester() }
    // 转发内容里的视频卡：图文引用（EmbeddedArticleContent）与只转发视频是两条渲染路径
    val quotedEmbeddedVideoFocusRequester = remember { FocusRequester() }
    val quotedVideoFocusRequester = remember { FocusRequester() }
    val firstActionFocusRequester = remember { FocusRequester() }

    LaunchedEffect(dynamicId) {
        try {
            dynamic = withContext(Dispatchers.IO) {
                userRepository.getDynamicDetail(dynamicId, Prefs.apiType)
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            error = exception.message ?: "动态加载失败"
        }
    }

    LaunchedEffect(dynamic) {
        val current = dynamic ?: return@LaunchedEffect
        liked = current.footer?.liked == true
        likeCount = current.footer?.like ?: 0

        // 引用内容已经在动态详情的 orig 里，不需要再请求一次图文详情
        quotedArticle = current.orig?.toQuotedArticle()

        // 文章动态补一次 opus 详情：正文图片与段落顺序只在那里，动态详情只会把图片压成 `[图片]`。
        // 旧版专栏动态（`/read/cv…`）取不到 opus 内容，请求失败后保持原有的正文 + 封面宫格。
        if (current.type == DynamicType.Article && current.blocked == null) {
            current.id?.toLongOrNull()?.let { opusId ->
                articleContent = runCatching {
                    withContext(Dispatchers.IO) { userRepository.getSpaceArticle(opusId) }
                }.getOrNull()
            }
        }
    }

    // 文章正文按段落切成「文字块 / 图片块」，图片留在它原本的位置（图文混排）
    val articleBlocks = remember(articleContent) {
        buildDetailContentBlocks(articleContent?.paragraphs.orEmpty())
    }
    val pictures = remember(dynamic, articleContent) {
        articleContent?.paragraphs
            ?.mapNotNull { paragraph ->
                val url = paragraph.imageUrl?.takeIf(String::isNotBlank) ?: return@mapNotNull null
                paragraph to url
            }
            ?.mapIndexed { index, (paragraph, url) ->
                Picture(url, paragraph.imageWidth, paragraph.imageHeight, "article-image-$index")
            }
            ?: dynamic?.draw?.images?.takeIf { it.isNotEmpty() }
            ?: dynamic?.article?.covers.orEmpty().mapIndexed { index, url ->
                Picture(url, 0, 0, "article-cover-$index")
            }
    }
    // 文章正文里每个文字块各有一个焦点落点；图片块复用 imageFocusRequesters 里对应的那几张
    val textBlockFocusRequesters = remember(articleBlocks) {
        List(articleBlocks.size) { FocusRequester() }
    }
    val quotedPictures = remember(quotedArticle) {
        quotedArticle?.paragraphs.orEmpty()
            .mapNotNull { paragraph ->
                val url = paragraph.imageUrl?.takeIf(String::isNotBlank) ?: return@mapNotNull null
                paragraph to url
            }
            .mapIndexed { index, (paragraph, url) ->
                Picture(
                    url = url,
                    width = paragraph.imageWidth,
                    height = paragraph.imageHeight,
                    key = "quoted-cover-$index"
                )
            }
    }
    // 转发引用也按段落做图文混排：不额外请求 opus 详情，图片位置来自动态正文里的 [图片] 占位符
    val quotedBlocks = remember(quotedArticle) {
        buildDetailContentBlocks(quotedArticle?.paragraphs.orEmpty())
    }
    val quotedTextBlockFocusRequesters = remember(quotedBlocks) {
        List(quotedBlocks.size) { FocusRequester() }
    }
    val imageFocusRequesters = rememberDetailImageFocusRequesters(pictures)
    val quotedImageFocusRequesters = rememberDetailImageFocusRequesters(quotedPictures)
    // 转发内容里带视频卡时，它才是这段内容的最后一个焦点落点（渲染顺序：正文块 → 图片块 → 视频卡）
    val quotedVideoAvailable = quotedArticle?.video != null
    // 转发内容的第一个 / 最后一个焦点落点，按渲染顺序：图文块 → 视频卡
    val quotedFirstFocusRequester = quotedBlocks.firstOrNull()?.firstFocusRequester(
        blockIndex = 0,
        textRequesters = quotedTextBlockFocusRequesters,
        imageRequesters = quotedImageFocusRequesters
    ) ?: quotedEmbeddedVideoFocusRequester
    val quotedLastFocusRequester = if (quotedVideoAvailable) {
        quotedEmbeddedVideoFocusRequester
    } else {
        quotedBlocks.lastOrNull()?.lastFocusRequester(
            blockIndex = quotedBlocks.lastIndex,
            textRequesters = quotedTextBlockFocusRequesters,
            imageRequesters = quotedImageFocusRequesters
        ) ?: quotedEmbeddedVideoFocusRequester
    }

    /**
     * 大图查看器串起整页图片：动态自己的图片宫格 + 转发内容里的图片宫格。
     * 打开任意一张后左右切换能一路看完，不用退出重进。
     */
    val viewerPictures = remember(pictures, quotedPictures) { pictures + quotedPictures }
    val itemFocus = remember(
        imageFocusRequesters,
        quotedImageFocusRequesters,
        quotedBlocks,
        quotedTextBlockFocusRequesters,
        quotedVideoAvailable,
        articleBlocks,
        textBlockFocusRequesters
    ) {
        buildMap<String, DetailItemFocus> {
            put(DynamicLiveItemKey, DetailItemFocus(liveFocusRequester))
            put(DynamicBlockedItemKey, DetailItemFocus(blockedFocusRequester))
            if (articleBlocks.isEmpty()) {
                put(DynamicBodyItemKey, DetailItemFocus(bodyFocusRequester))
                if (imageFocusRequesters.isNotEmpty()) {
                    put(
                        DynamicImagesItemKey,
                        DetailItemFocus(imageFocusRequesters.first(), imageFocusRequesters.last())
                    )
                }
            } else {
                articleBlocks.forEachIndexed { index, block ->
                    val first = block.firstFocusRequester(
                        blockIndex = index,
                        textRequesters = textBlockFocusRequesters,
                        imageRequesters = imageFocusRequesters
                    ) ?: return@forEachIndexed
                    put(
                        dynamicArticleBlockKey(index),
                        DetailItemFocus(
                            first = first,
                            last = block.lastFocusRequester(
                                blockIndex = index,
                                textRequesters = textBlockFocusRequesters,
                                imageRequesters = imageFocusRequesters
                            )
                        )
                    )
                }
            }
            put(DynamicVideoItemKey, DetailItemFocus(videoFocusRequester))
            put(DynamicPgcItemKey, DetailItemFocus(pgcFocusRequester))
            put(
                DynamicQuoteItemKey,
                DetailItemFocus(quotedFirstFocusRequester, quotedLastFocusRequester)
            )
            put(DynamicQuoteVideoItemKey, DetailItemFocus(quotedVideoFocusRequester))
        }
    }
    val bodyText = remember(dynamic) {
        dynamic?.draw?.text.orEmpty()
            .ifBlank { dynamic?.word?.text.orEmpty() }
            .ifBlank { dynamic?.article?.text.orEmpty() }
            .ifBlank { dynamic?.none?.text.orEmpty() }
    }

    /**
     * 程序滚动后把焦点交还给内容。
     *
     * 焦点所在的列表项被滚出组合范围时 Compose 会清掉焦点，页面上就没有焦点目标了：
     * 方向键不再做焦点搜索，头部的互动按钮也就再也聚焦不到。
     */
    suspend fun restoreContentFocus() {
        restoreListFocus(listState, itemFocus, fromBottom = false)
    }

    /**
     * 退出大图后聚焦回宫格里点开的那一张。
     *
     * 索引指向大图查看器的整页图片列表（动态自己的宫格在前、转发内容的宫格在后）。
     * 宫格所在列表项一直保持组合（大图是 Dialog，不会把底层列表移出组合），所以直接请求焦点即可；
     * 拿不到（图片列表刚好刷新）时退回 [restoreContentFocus]。
     */
    suspend fun focusImageViewerEntry(index: Int): Boolean {
        val requester = if (index < pictures.size) {
            imageFocusRequesters.getOrNull(index)
        } else {
            quotedImageFocusRequesters.getOrNull(index - pictures.size)
        }
        return requester?.requestFocusWithRetry(attempts = 5, delayMs = 30L) ?: false
    }

    /**
     * 程序滚动后把焦点交还给内容，兼做「焦点丢了」的兜底。
     *
     * 焦点所在的项被滚出组合范围时 Compose 会连着把焦点清掉，页面上就没有焦点目标了：方向键不再做
     * 焦点搜索，头部的互动按钮也聚焦不到；而「宫格焦点」标记还停在 true，左右键的整页跳转也会失效。
     * 所以每次滚动停下都确认一次焦点还在不在，不在就交给视口里的内容。
     */
    LaunchedEffect(dynamic) {
        if (dynamic == null) return@LaunchedEffect
        snapshotFlow { listState.isScrollInProgress }.collect { scrolling ->
            if (scrolling) return@collect
            // 等这一帧的布局与组合落定：焦点正是随这次滚动被清掉的
            delay(80)
            if (contentFocused) return@collect
            isHorizontalFocusActive = false
            isBodyFocused = false
            restoreContentFocus()
        }
    }

    // 焦点兜底：方向键的焦点搜索一旦落空，Compose/平台会把焦点清掉，之后整页方向键、确认键都失灵。
    // 这里盯住页面焦点，发现没了就把焦点交还给视口里的内容；刚才按的是下键时顺手把底部留白滚出来。
    DetailFocusLossGuard(
        pageFocused = pageFocused,
        listState = listState,
        blocked = showComments || showShare || imageIndex != null || chargeUrl != null,
        isDownward = { downwardKey },
        onRestore = { fromBottom ->
            isHorizontalFocusActive = false
            isBodyFocused = false
            restoreListFocus(listState, itemFocus, fromBottom)
        }
    )

    fun toggleLike() {
        val current = dynamic ?: return
        val id = current.id
        if (id.isNullOrBlank()) {
            "动态尚未加载完成".toast(context)
            return
        }
        if (Prefs.uid <= 0) {
            "请先登录".toast(context)
            return
        }
        scope.launch {
            val target = !liked
            val success = runCatching {
                withContext(Dispatchers.IO) {
                    likeRepository.setDynamicLike(id, target)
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

    fun openComments() {
        val current = dynamic ?: return
        if (current.commentId <= 0) {
            "评论尚未加载完成".toast(context)
            return
        }
        showComments = true
    }

    fun share() {
        val url = dynamicShareUrl(dynamic, dynamicId)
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

    /**
     * 进入图片宫格。
     *
     * 方向键默认的焦点搜索按几何位置就近匹配：从正文下移、从下方卡片上移都会落到与焦点
     * 水平对齐的那一张（三列时是中间那张），期望的却是首张/末张，所以这里显式指定落点。
     *
     * @param fromAbove true：从宫格上方进入（落到第一张）；false：从下方进入（落到最后一张）
     */
    suspend fun enterImages(fromAbove: Boolean) {
        if (imageFocusRequesters.isEmpty()) return
        // 只有一张图时首末是同一张
        val requester = if (fromAbove || imageFocusRequesters.size == 1) {
            imageFocusRequesters.first()
        } else {
            imageFocusRequesters.last()
        }
        focusImageGrid(listState, requester, fromAbove)
    }

    fun enterImagesFromBody() {
        scope.launch { enterImages(fromAbove = true) }
    }

    fun enterImagesFromBelow() {
        scope.launch { enterImages(fromAbove = false) }
    }

    /** 宫格下方那些简单卡片的上键处理：进入宫格落到最后一张 */
    fun gridEnterModifier(): Modifier =
        if (pictures.size > 1) {
            Modifier.enterImageGridOnUp(scope) { enterImagesFromBelow() }
        } else {
            Modifier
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
            if (showComments || showShare || imageIndex != null || chargeUrl != null) {
                return@launch
            }
            restoreListFocus(listState, itemFocus, fromBottom)
        }
    }

    // 列表里的最后一项：只有它的「再按下键」用来露出底部留白（见 revealListEndOnDown）
    val quoted = dynamic?.orig
    val quotedHasArticleContent = quoted != null &&
        (quoted.draw != null || quoted.article != null || quoted.word != null)
    val lastItemKey = dynamic?.let { current ->
        listOfNotNull(
            current.blocked?.let { DynamicBlockedItemKey },
            current.liveRcmd?.let { DynamicLiveItemKey },
            when {
                // 文章正文按段落混排，最后一个内容块才是正文的末尾
                articleBlocks.isNotEmpty() -> dynamicArticleBlockKey(articleBlocks.lastIndex)
                pictures.isNotEmpty() -> DynamicImagesItemKey
                bodyText.isNotBlank() -> DynamicBodyItemKey
                else -> null
            },
            current.video?.let { DynamicVideoItemKey },
            current.pgc?.let { DynamicPgcItemKey },
            // 文章正文已经就地渲染，不再需要「打开专栏」
            current.article?.takeIf { articleContent == null }?.let { DynamicArticleItemKey },
            when {
                quotedArticle != null -> DynamicQuoteItemKey
                quoted?.video != null && !quotedHasArticleContent -> DynamicQuoteVideoItemKey
                else -> null
            }
        ).lastOrNull()
    }

    // 页面最后一项再按下键：把剩下的位移（最后一项没露全的部分 + 底部留白）滚出来
    val revealEnd: () -> Unit = { scope.launch { listState.revealEndPadding() } }

    /** 页面最后一项才需要「再按下键露出底部留白」 */
    fun endModifier(key: String): Modifier =
        if (lastItemKey == key) Modifier.revealListEndOnDown(listState, scope) else Modifier

    /** 文章正文块在列表里的下标：块前面还有充电卡片与直播卡片 */
    fun articleBlockItemIndex(index: Int): Int =
        (if (dynamic?.blocked != null) 1 else 0) + (if (dynamic?.liveRcmd != null) 1 else 0) + index

    /**
     * 把焦点交给某个正文块。
     *
     * 目标块已经排在视口里就直接聚焦；还没组合出来时先按一个步长把它滚进来再试，
     * 最后退回逐项对齐，保证上下键不会因为块太长而落空。
     */
    fun focusArticleBlock(index: Int, fromBottom: Boolean) {
        val block = articleBlocks.getOrNull(index) ?: return
        val requester = if (fromBottom) {
            block.lastFocusRequester(index, textBlockFocusRequesters, imageFocusRequesters)
        } else {
            block.firstFocusRequester(index, textBlockFocusRequesters, imageFocusRequesters)
        } ?: return
        val itemIndex = articleBlockItemIndex(index)
        scope.launch {
            val placed = listState.layoutInfo.visibleItemsInfo.any { it.index == itemIndex }
            if (placed && requester.requestFocusWithRetry(attempts = 1, delayMs = 0L)) return@launch
            listState.animateScrollBy((if (fromBottom) -1 else 1) * detailScrollStepPx(listState))
            if (requester.requestFocusWithRetry(attempts = 2, delayMs = 20L)) return@launch
            listState.animateScrollToItem(itemIndex)
            requester.requestFocusWithRetry(attempts = 2, delayMs = 20L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onFocusChanged { pageFocused = it.hasFocus }
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                // 记下上下键方向：焦点被清掉后靠它决定从哪一头交还
                when (event.key) {
                    Key.DirectionDown -> downwardKey = true
                    Key.DirectionUp -> downwardKey = false
                }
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
                    // 左键回到顶部、右键回到底部，正文里右键改为进入头部互动区；
                    // 焦点在图片宫格或顶部操作按钮时让位给默认的横向移动
                    Key.DirectionLeft -> {
                        if (isHorizontalFocusActive) {
                            false
                        } else {
                            scrollToPage(fromBottom = false)
                            true
                        }
                    }

                    Key.DirectionRight -> when {
                        isHorizontalFocusActive -> false
                        // 正文（此时界面上没有任何选中态）聚焦到互动区第一个按钮
                        isBodyFocused -> runCatching {
                            firstActionFocusRequester.requestFocus()
                        }.getOrDefault(false)

                        else -> {
                            scrollToPage(fromBottom = true)
                            true
                        }
                    }

                    else -> false
                }
            }
    ) {
        val currentDynamic = dynamic
        Column(Modifier.fillMaxSize()) {
            currentDynamic?.let { current ->
                DetailHeader(
                    title = current.draw?.title.orEmpty()
                        .ifBlank { current.article?.title.orEmpty() },
                    authorName = current.author.author,
                    publishTime = current.author.pubTime,
                    commentCount = current.footer?.comment ?: 0,
                    likeCount = likeCount,
                    liked = liked,
                    firstActionFocusRequester = firstActionFocusRequester,
                    onHorizontalFocusChanged = { isHorizontalFocusActive = it },
                    onComment = ::openComments,
                    onLike = ::toggleLike,
                    onShare = ::share
                )
            }

            when {
                error != null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    TvText(
                        text = error.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 18.sp
                    )
                }

                currentDynamic == null -> LoadingTip(
                    modifier = Modifier.fillMaxSize(),
                    appearDelayMillis = 0L
                )
            }

            // 内容态淡入：切换后还要继续产生若干帧，保证内容真的被画出来（原因见 ArticleDetailScreen 的 ArticleStatusBox）
            AnimatedVisibility(
                visible = currentDynamic != null,
                enter = fadeIn(animationSpec = tween(durationMillis = DynamicContentFadeInMillis))
            ) {
                if (currentDynamic != null) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .onFocusChanged { contentFocused = it.hasFocus },
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = PaddingValues(
                            start = 48.dp,
                            end = 48.dp,
                            bottom = DetailBottomContentPadding
                        )
                    ) {
                        currentDynamic.blocked?.let { blocked ->
                            item(key = DynamicBlockedItemKey) {
                                ChargeBlockedCard(
                                    blocked = blocked,
                                    focusRequester = blockedFocusRequester,
                                    modifier = endModifier(DynamicBlockedItemKey),
                                    onClick = { showChargeQr(blocked.jumpUrl) }
                                )
                            }
                        }

                        currentDynamic.liveRcmd?.let { live ->
                            item(key = DynamicLiveItemKey) {
                                DetailLiveCard(
                                    live = live,
                                    focusRequester = liveFocusRequester,
                                    modifier = endModifier(DynamicLiveItemKey),
                                    onClick = {
                                        if (live.roomId <= 0) {
                                            "该直播间信息不完整".toast(context)
                                        } else {
                                            VideoPlayerV3Activity.actionStartLive(
                                                context = context,
                                                roomId = live.roomId,
                                                title = live.title,
                                                upName = currentDynamic.author.author,
                                                watchedText = if (live.online > 0) {
                                                    "${live.online} 人气"
                                                } else {
                                                    live.watchedText
                                                },
                                                upId = currentDynamic.author.mid,
                                                upFace = currentDynamic.author.avatar
                                            )
                                        }
                                    }
                                )
                            }
                        }

                        if (articleBlocks.isEmpty()) {
                            if (bodyText.isNotBlank()) {
                                item(key = DynamicBodyItemKey) {
                                    DetailBody(
                                        text = bodyText,
                                        focusRequester = bodyFocusRequester,
                                        onFocusChanged = { isBodyFocused = it },
                                        onPreviewKey = { event ->
                                            handleDetailScrollKey(
                                                event = event,
                                                listState = listState,
                                                scope = scope,
                                                itemKey = DynamicBodyItemKey,
                                                onDownAtBottom = when {
                                                    pictures.isNotEmpty() -> ::enterImagesFromBody
                                                    // 正文是页面最后一项：再按下键露出底部留白
                                                    lastItemKey == DynamicBodyItemKey -> revealEnd

                                                    else -> null
                                                }
                                            )
                                        }
                                    )
                                }
                            }

                            if (pictures.isNotEmpty()) {
                                item(key = DynamicImagesItemKey) {
                                    DetailImageGrid(
                                        pictures = pictures,
                                        imageFocusRequesters = imageFocusRequesters,
                                        onFocusChanged = { isHorizontalFocusActive = it },
                                        onImageClick = { index -> imageIndex = index },
                                        // 单张长图铺满宽度后比一屏还高：上下键滚动查看没显示的部分
                                        onPreviewKey = { event ->
                                            handleDetailScrollKey(
                                                event = event,
                                                listState = listState,
                                                scope = scope,
                                                itemKey = DynamicImagesItemKey
                                            )
                                        },
                                        lastRowModifier = endModifier(DynamicImagesItemKey)
                                    )
                                }
                            }
                        } else {
                            // 文章正文按段落混排：文字块与图片块交替，图片留在它原本的位置
                            articleBlocks.forEachIndexed { blockIndex, block ->
                                val key = dynamicArticleBlockKey(blockIndex)
                                when (block) {
                                    is DetailContentBlock.Text -> item(key = key) {
                                        DetailBody(
                                            text = block.text,
                                            focusRequester = textBlockFocusRequesters[blockIndex],
                                            onFocusChanged = { isBodyFocused = it },
                                            onPreviewKey = { event ->
                                                handleDetailScrollKey(
                                                    event = event,
                                                    listState = listState,
                                                    scope = scope,
                                                    itemKey = key,
                                                    onUpAtTop = if (blockIndex > 0) {
                                                        { focusArticleBlock(blockIndex - 1, fromBottom = true) }
                                                    } else {
                                                        null
                                                    },
                                                    onDownAtBottom = when {
                                                        blockIndex < articleBlocks.lastIndex -> {
                                                            { focusArticleBlock(blockIndex + 1, fromBottom = false) }
                                                        }

                                                        lastItemKey == key -> revealEnd
                                                        else -> null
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
                                            onFocusChanged = { isHorizontalFocusActive = it },
                                            onImageClick = { index -> imageIndex = index },
                                            // 单张长图铺满宽度后比一屏还高：上下键先滚动看全，到边界再换块
                                            onPreviewKey = { event ->
                                                if (block.count != 1) {
                                                    false
                                                } else {
                                                    handleDetailScrollKey(
                                                        event = event,
                                                        listState = listState,
                                                        scope = scope,
                                                        itemKey = key,
                                                        onUpAtTop = if (blockIndex > 0) {
                                                            {
                                                                focusArticleBlock(
                                                                    blockIndex - 1,
                                                                    fromBottom = true
                                                                )
                                                            }
                                                        } else {
                                                            null
                                                        },
                                                        onDownAtBottom = when {
                                                            blockIndex < articleBlocks.lastIndex -> {
                                                                {
                                                                    focusArticleBlock(
                                                                        blockIndex + 1,
                                                                        fromBottom = false
                                                                    )
                                                                }
                                                            }

                                                            lastItemKey == key -> revealEnd
                                                            else -> null
                                                        }
                                                    )
                                                }
                                            },
                                            lastRowModifier = endModifier(key)
                                        )
                                    }
                                }
                            }
                        }

                        currentDynamic.video?.let { video ->
                            item(key = DynamicVideoItemKey) {
                                DetailVideoCard(
                                    video = video.toArticleVideo(),
                                    focusRequester = videoFocusRequester,
                                    modifier = gridEnterModifier().then(endModifier(DynamicVideoItemKey)),
                                    onClick = {
                                        VideoInfoActivity.actionStart(context, video.aid)
                                    }
                                )
                            }
                        }

                        currentDynamic.pgc?.let { pgc ->
                            item(key = DynamicPgcItemKey) {
                                DetailVideoCard(
                                    video = ArticleVideo(
                                        aid = pgc.aid,
                                        title = pgc.title,
                                        cover = pgc.cover
                                    ),
                                    focusRequester = pgcFocusRequester,
                                    modifier = gridEnterModifier().then(endModifier(DynamicPgcItemKey)),
                                    onClick = {
                                        if (pgc.aid > 0) {
                                            VideoInfoActivity.actionStart(context, pgc.aid)
                                        } else {
                                            "暂不支持播放该番剧".toast(context)
                                        }
                                    }
                                )
                            }
                        }

                        // 文章正文已经就地渲染（图文混排）时不再提供「打开专栏」
                        currentDynamic.article?.takeIf { articleContent == null }?.let { article ->
                            item(key = DynamicArticleItemKey) {
                                DetailActionChip(
                                    text = "打开专栏：${article.title}",
                                    modifier = gridEnterModifier().then(endModifier(DynamicArticleItemKey)),
                                    onClick = { openDynamicUrl(context, article.url) }
                                )
                            }
                        }

                        // 转发动态引用的内容：图文用背景框嵌入，视频用视频卡片
                        val currentQuotedArticle = quotedArticle
                        when {
                            currentQuotedArticle != null -> item(key = DynamicQuoteItemKey) {
                                EmbeddedArticleContent(
                                    article = currentQuotedArticle,
                                    contentBlocks = quotedBlocks,
                                    pictures = quotedPictures,
                                    imageFocusRequesters = quotedImageFocusRequesters,
                                    textBlockFocusRequesters = quotedTextBlockFocusRequesters,
                                    listState = listState,
                                    itemKey = DynamicQuoteItemKey,
                                    videoFocusRequester = quotedEmbeddedVideoFocusRequester,
                                    endModifier = endModifier(DynamicQuoteItemKey),
                                    onFocusChanged = { isHorizontalFocusActive = it },
                                    onBodyFocusChanged = { isBodyFocused = it },
                                    // 大图索引指向整页图片列表，转发内容的图片排在动态自己的图片之后
                                    onImageClick = { index -> imageIndex = pictures.size + index },
                                    onVideoClick = { aid ->
                                        VideoInfoActivity.actionStart(context, aid)
                                    }
                                )
                            }

                            quoted?.video != null && !quotedHasArticleContent -> item(key = DynamicQuoteVideoItemKey) {
                                val quotedVideo = quoted.video ?: return@item
                                DetailVideoCard(
                                    video = quotedVideo.toArticleVideo(),
                                    focusRequester = quotedVideoFocusRequester,
                                    modifier = gridEnterModifier()
                                        .then(endModifier(DynamicQuoteVideoItemKey)),
                                    onClick = {
                                        VideoInfoActivity.actionStart(context, quotedVideo.aid)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val currentDynamic = dynamic
    if (currentDynamic != null) {
        CommentPanel(
            show = showComments,
            oid = currentDynamic.commentId,
            commentType = currentDynamic.commentType.takeIf { it > 0 } ?: 17L,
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
            url = dynamicShareUrl(dynamic, dynamicId),
            onDismiss = { showShare = false }
        )
    }

    chargeUrl?.let { url ->
        ChargeQrCodeDialog(url = url, onDismiss = { chargeUrl = null })
    }

    imageIndex?.let { index ->
        if (index in viewerPictures.indices) {
            FullscreenImageViewer(
                pictures = viewerPictures,
                initialIndex = index,
                onDismiss = {
                    pendingImageFocusIndex = index
                    imageIndex = null
                }
            )
        }
    }
}

@Composable
private fun DetailLiveCard(
    live: DynamicItem.DynamicLiveRcmdModule,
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
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (live.cover.isNotBlank()) {
                    AsyncImage(
                        model = live.cover.resizedImageUrl(ImageSize.WideCover),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color.Black.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(28.dp),
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
            Column(Modifier.padding(start = 16.dp)) {
                TvText(
                    text = live.title.ifBlank { "直播" },
                    fontSize = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiveStatusChip(
                        status = live.liveStatus,
                        fontSize = 13.sp,
                        horizontalPadding = 6.dp,
                        verticalPadding = 2.dp
                    )
                    val meta = liveMetaText(live)
                    if (meta.isNotBlank()) {
                        TvText(
                            text = meta,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                TvText(
                    text = "按 OK 进入直播间",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 13.sp
                )
            }
        }
    }
}

private fun dynamicShareUrl(dynamic: DynamicItem?, dynamicId: String): String =
    dynamic?.jumpUrl?.toHttpsUrl()?.takeIf { it.isNotBlank() }
        ?: "https://t.bilibili.com/$dynamicId"

private fun openDynamicUrl(context: Context, url: String) {
    // 接口下发的是 //www.bilibili.com/... 这种协议相对地址，直接 ACTION_VIEW 会找不到应用
    val normalized = url.toHttpsUrl()
    try {
        if (normalized.isBlank()) throw IllegalArgumentException("empty url")
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
    } catch (exception: Exception) {
        "无法打开此链接".toast(context)
    }
}
