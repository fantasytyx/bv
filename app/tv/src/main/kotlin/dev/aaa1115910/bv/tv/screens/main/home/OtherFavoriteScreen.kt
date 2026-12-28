package dev.aaa1115910.bv.tv.screens.main.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.biliapi.entity.CollectedFavorite
import dev.aaa1115910.biliapi.entity.CollectedFavoriteType
import dev.aaa1115910.biliapi.entity.user.SpaceArticle
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.entity.proxy.ProxyArea
import dev.aaa1115910.bv.repository.VideoInfoRepository
import dev.aaa1115910.bv.tv.activities.user.ArticleActivity
import dev.aaa1115910.bv.tv.activities.video.SeasonInfoActivity
import dev.aaa1115910.bv.tv.activities.video.UpInfoActivity
import dev.aaa1115910.bv.tv.activities.video.VideoInfoActivity
import dev.aaa1115910.bv.tv.component.CardActionMenu
import dev.aaa1115910.bv.tv.component.CardActionMenuItem
import dev.aaa1115910.bv.tv.component.TopNav
import dev.aaa1115910.bv.tv.component.TopNavItem
import dev.aaa1115910.bv.tv.component.TvAlertDialog
import dev.aaa1115910.bv.tv.component.videocard.SmallVideoCard
import dev.aaa1115910.bv.tv.screens.user.AccentColor
import dev.aaa1115910.bv.tv.screens.user.SpaceArticleCard
import dev.aaa1115910.bv.tv.screens.user.SpaceCollectionCard
import dev.aaa1115910.bv.tv.screens.user.SpaceContentStatus
import dev.aaa1115910.bv.tv.screens.user.UpSpaceHeaderChip
import dev.aaa1115910.bv.tv.util.ProvideListBringIntoViewSpec
import dev.aaa1115910.bv.tv.util.LoadMoreWhenNotScrollable
import dev.aaa1115910.bv.tv.util.keepGridFocus
import dev.aaa1115910.bv.tv.util.gridFocusItemCount
import dev.aaa1115910.bv.tv.util.onMenuKeyDown
import dev.aaa1115910.bv.tv.util.statusLoading
import dev.aaa1115910.bv.tv.util.requestFocusWithRetry
import dev.aaa1115910.bv.tv.util.stableItemKey
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.collectAsStateLazily
import dev.aaa1115910.bv.util.toast
import dev.aaa1115910.bv.viewmodel.home.ArticleActionState
import dev.aaa1115910.bv.viewmodel.home.OtherFavoriteTab
import dev.aaa1115910.bv.viewmodel.home.OtherFavoriteViewModel
import dev.aaa1115910.bv.viewmodel.home.itemKey
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

private class OtherFavoriteTopNavItem(val tab: OtherFavoriteTab) : TopNavItem {
    override fun getDisplayName(context: android.content.Context): String = tab.label
}

/**
 * 首页「其它收藏」：图文收藏 + 收藏的合集/收藏夹
 *
 * 分类列表与内容列表共用一套 4 列网格；内容页头部固定在网格上方，把手感对齐 UP 空间页「合集和系列」。
 */
@Composable
fun OtherFavoriteScreen(
    modifier: Modifier = Modifier,
    articleGridState: LazyGridState = rememberLazyGridState(),
    folderGridState: LazyGridState = rememberLazyGridState(),
    contentGridState: LazyGridState = rememberLazyGridState(),
    viewModel: OtherFavoriteViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val videoInfoRepository: VideoInfoRepository = koinInject()
    val navSwitchMode by Prefs.navSwitchModeFlow.collectAsStateLazily { Prefs.navSwitchMode }
    val tabFocusRequester = remember { FocusRequester() }
    val firstContentFocusRequester = remember { FocusRequester() }

    var currentIndex by remember { mutableIntStateOf(0) }
    var contentHasFocus by remember { mutableStateOf(false) }
    // 从内容页返回时要复原的卡片 key，以及本次进入的是哪一个
    var openedFolderKey by remember { mutableStateOf<String?>(null) }
    var returnFolderKey by remember { mutableStateOf<String?>(null) }
    val folderFocusRequesters = remember { mutableMapOf<String, FocusRequester>() }
    val folderFocusRequesterFor: (String) -> FocusRequester = { key ->
        folderFocusRequesters.getOrPut(key) { FocusRequester() }
    }

    // 卡片菜单与删除模式
    var menuArticle by remember { mutableStateOf<SpaceArticle?>(null) }
    var menuFolder by remember { mutableStateOf<CollectedFavorite?>(null) }
    var deleteMode by remember { mutableStateOf(false) }
    var pendingDeleteArticle by remember { mutableStateOf<SpaceArticle?>(null) }
    var pendingDeleteSeason by remember { mutableStateOf<CollectedFavorite?>(null) }
    val articleFocusRequesters = remember { mutableMapOf<Long, FocusRequester>() }
    val articleFocusRequesterFor: (Long) -> FocusRequester = { id ->
        articleFocusRequesters.getOrPut(id) { FocusRequester() }
    }

    val selectedFolder = viewModel.selectedFolder
    val tabItems = remember { OtherFavoriteTab.entries.map(::OtherFavoriteTopNavItem) }

    val closeFolder: () -> Unit = {
        returnFolderKey = openedFolderKey
        currentIndex = 0
        viewModel.closeContent()
    }

    // 删除会把卡片移出列表，先把焦点交给相邻卡片，否则焦点会掉到导航栏
    val deleteSuccessText = stringResource(R.string.favorite_delete_success)
    val deleteFailedText = stringResource(R.string.favorite_delete_failed)
    val deleteArticle: (SpaceArticle) -> Unit = { article ->
        val index = viewModel.articles.indexOfFirst { it.id == article.id }
        val neighbourIndex = if (index < viewModel.articles.size - 1) index + 1 else index - 1
        viewModel.articles.getOrNull(neighbourIndex)
            ?.let { runCatching { articleFocusRequesterFor(it.id).requestFocus() } }
        scope.launch {
            runCatching { viewModel.removeArticle(article) }
                .onSuccess { deleteSuccessText.toast(context) }
                .onFailure { deleteFailedText.toast(context) }
            if (viewModel.articles.isEmpty()) deleteMode = false
        }
    }

    val deleteSeason: (CollectedFavorite) -> Unit = { folder ->
        val index = viewModel.folders.indexOfFirst { it.itemKey() == folder.itemKey() }
        val neighbourIndex = if (index < viewModel.folders.size - 1) index + 1 else index - 1
        viewModel.folders.getOrNull(neighbourIndex)
            ?.let { next -> runCatching { folderFocusRequesterFor(next.itemKey()).requestFocus() } }
        scope.launch {
            runCatching { viewModel.removeSeason(folder) }
                .onSuccess { "取消订阅成功".toast(context) }
                .onFailure { "取消订阅失败".toast(context) }
            if (viewModel.folders.isEmpty()) deleteMode = false
        }
    }

    // 收藏夹没有订阅与取消收藏的接口，菜单里只剩 UP 主页；一个可点项都没有时就不弹空菜单
    val openFolderMenu: (CollectedFavorite) -> Unit = { folder ->
        if (folder.ownerMid > 0 || folder.type == CollectedFavoriteType.Season) {
            menuFolder = folder
        }
    }

    // 打开内容后把焦点放到第一张卡片上，而不是头部返回按钮
    val firstContentKey = viewModel.contentVideos.firstOrNull()?.stableItemKey()
    LaunchedEffect(selectedFolder, firstContentKey) {
        if (selectedFolder == null || firstContentKey == null) return@LaunchedEffect
        firstContentFocusRequester.requestFocusWithRetry()
    }

    // 返回列表后把焦点放回刚打开的那一项
    LaunchedEffect(returnFolderKey, selectedFolder) {
        val key = returnFolderKey ?: return@LaunchedEffect
        if (selectedFolder != null) return@LaunchedEffect
        returnFolderKey = null
        val index = viewModel.folders.indexOfFirst { it.itemKey() == key }
        if (index < 0) return@LaunchedEffect
        folderGridState.scrollToItem(index)
        folderFocusRequesterFor(key).requestFocusWithRetry()
    }

    // 内容区按返回：先回到二级 Tab；没有展开的内容页时才由这里接管
    BackHandler(enabled = contentHasFocus && selectedFolder == null && !deleteMode) {
        tabFocusRequester.requestFocus()
    }
    BackHandler(enabled = selectedFolder != null) { closeFolder() }
    // 后注册的优先：删除模式先吃掉返回键，退回普通列表
    BackHandler(enabled = deleteMode) { deleteMode = false }

    // 登录后首次进入时可能还没人触发加载；已有数据或正在加载时是空操作
    LaunchedEffect(Unit) { viewModel.loadIfEmpty() }

    Column(modifier = modifier.fillMaxSize()) {
        TopNav(
            paddingTop = 0.dp,
            items = tabItems,
            useSmallSize = true,
            initialSelectedItem = tabItems[OtherFavoriteTab.entries.indexOf(viewModel.currentTab)],
            navSwitchMode = navSwitchMode,
            tabFocusRequester = tabFocusRequester,
            onSelectedChanged = { item ->
                val tab = (item as OtherFavoriteTopNavItem).tab
                if (tab != viewModel.currentTab) {
                    currentIndex = 0
                    returnFolderKey = null
                    openedFolderKey = null
                    deleteMode = false
                    menuArticle = null
                    menuFolder = null
                    if (viewModel.selectedFolder != null) viewModel.closeContent()
                    viewModel.selectTab(tab)
                    scope.launch {
                        when (tab) {
                            OtherFavoriteTab.Articles -> articleGridState.scrollToItem(0)
                            OtherFavoriteTab.Collections -> folderGridState.scrollToItem(0)
                        }
                    }
                }
            },
            // 再次确认当前二级 Tab：清空并重新拉取该分类，与一级 Tab 的刷新一致
            onClick = { viewModel.refresh() }
        )

        if (deleteMode) {
            TvText(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = GridPadding, top = 4.dp, bottom = 2.dp),
                text = "删除模式 · 单击卡片确认删除，按返回键退出",
                color = Color.Red.copy(alpha = 0.8f),
                fontSize = 12.sp,
                textAlign = TextAlign.End
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .onFocusChanged { contentHasFocus = it.hasFocus }
        ) {
            when {
                selectedFolder != null -> Column(modifier = Modifier.fillMaxSize()) {
                    FolderContentHeader(
                        title = "${selectedFolder.type.label}·${selectedFolder.title}",
                        onFocused = { currentIndex = 0 },
                        onBack = closeFolder
                    )
                    // 首屏只有一两条时列表滚不动，焦点触发不到翻页，这里补到能滚为止
                    LoadMoreWhenNotScrollable(
                        state = contentGridState,
                        paging = viewModel.contentPaging,
                        onLoadMore = { viewModel.loadMore() }
                    )
                    LazyVerticalGrid(
                        modifier = Modifier
                            .fillMaxSize()
                            .focusRestorer()
                            .keepGridFocus(
                                state = contentGridState,
                                currentIndexProvider = { currentIndex },
                                itemCount = gridFocusItemCount(
                                    contentItemCount = viewModel.contentVideos.size,
                                    footerFocusable = viewModel.contentPaging.error != null,
                                    columnCount = GridColumns
                                ),
                                columnCount = GridColumns
                            ),
                        columns = GridCells.Fixed(GridColumns),
                        state = contentGridState,
                        contentPadding = PaddingValues(GridPadding),
                        verticalArrangement = Arrangement.spacedBy(GridSpacing),
                        horizontalArrangement = Arrangement.spacedBy(GridSpacing)
                    ) {
                        itemsIndexed(
                            items = viewModel.contentVideos,
                            key = { _, video -> video.stableItemKey() }
                        ) { index, video ->
                            SmallVideoCard(
                                modifier = if (index == 0) {
                                    Modifier.focusRequester(firstContentFocusRequester)
                                } else {
                                    Modifier
                                },
                                data = video,
                                onClick = {
                                    videoInfoRepository.setPreloadedVideoList(viewModel.contentVideos)
                                    val proxyArea = ProxyArea.checkProxyArea(video.title)
                                    if (video.jumpToSeason) {
                                        SeasonInfoActivity.actionStart(
                                            context = context,
                                            epId = video.epId,
                                            seasonId = video.seasonId,
                                            proxyArea = proxyArea
                                        )
                                    } else {
                                        VideoInfoActivity.actionStart(
                                            context = context,
                                            aid = video.avid,
                                            proxyArea = proxyArea
                                        )
                                    }
                                },
                                onFocus = {
                                    currentIndex = index
                                    if (index + LoadMoreThreshold > viewModel.contentVideos.size) {
                                        viewModel.loadMore()
                                    }
                                }
                            )
                        }

                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SpaceContentStatus(
                                loading = viewModel.contentPaging.statusLoading(contentGridState),
                                error = viewModel.contentPaging.error,
                                hasMore = viewModel.contentPaging.hasMore,
                                onRetry = { viewModel.loadMore() },
                                onFocused = { currentIndex = -1 }
                            )
                        }
                    }
                }

                viewModel.currentTab == OtherFavoriteTab.Articles -> ProvideListBringIntoViewSpec(
                    padding = GridPadding
                ) {
                    // 首屏只有一两条时列表滚不动，焦点触发不到翻页，这里补到能滚为止
                    LoadMoreWhenNotScrollable(
                        state = articleGridState,
                        paging = viewModel.articlesPaging,
                        onLoadMore = { viewModel.loadMore() }
                    )
                    LazyVerticalGrid(
                        modifier = Modifier
                            .fillMaxSize()
                            .focusRestorer()
                            .keepGridFocus(
                                state = articleGridState,
                                currentIndexProvider = { currentIndex },
                                itemCount = gridFocusItemCount(
                                    contentItemCount = viewModel.articles.size,
                                    footerFocusable = viewModel.articlesPaging.error != null,
                                    columnCount = GridColumns
                                ),
                                columnCount = GridColumns
                            )
                            .onMenuKeyDown {
                                if (!deleteMode) {
                                    viewModel.articles.getOrNull(currentIndex)?.let { menuArticle = it }
                                }
                            },
                        columns = GridCells.Fixed(GridColumns),
                        state = articleGridState,
                        contentPadding = PaddingValues(GridPadding),
                        verticalArrangement = Arrangement.spacedBy(GridSpacing),
                        horizontalArrangement = Arrangement.spacedBy(GridSpacing)
                    ) {
                        itemsIndexed(
                            items = viewModel.articles,
                            key = { _, article -> article.id }
                        ) { index, article ->
                            SpaceArticleCard(
                                modifier = Modifier.focusRequester(articleFocusRequesterFor(article.id)),
                                article = article,
                                showUpInfo = true,
                                onClick = {
                                    if (deleteMode) {
                                        pendingDeleteArticle = article
                                    } else {
                                        ArticleActivity.actionStart(context, article.id)
                                    }
                                },
                                onLongClick = {
                                    if (deleteMode) deleteArticle(article) else menuArticle = article
                                },
                                onFocus = {
                                    currentIndex = index
                                    if (index + LoadMoreThreshold > viewModel.articles.size) {
                                        viewModel.loadMore()
                                    }
                                }
                            )
                        }

                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SpaceContentStatus(
                                loading = viewModel.articlesPaging.statusLoading(articleGridState),
                                error = viewModel.articlesPaging.error,
                                hasMore = viewModel.articlesPaging.hasMore,
                                onRetry = { viewModel.loadMore() },
                                onFocused = { currentIndex = -1 }
                            )
                        }
                    }
                }

                else -> ProvideListBringIntoViewSpec(padding = GridPadding) {
                    // 首屏只有一两条时列表滚不动，焦点触发不到翻页，这里补到能滚为止
                    LoadMoreWhenNotScrollable(
                        state = folderGridState,
                        paging = viewModel.foldersPaging,
                        onLoadMore = { viewModel.loadMore() }
                    )
                    LazyVerticalGrid(
                        modifier = Modifier
                            .fillMaxSize()
                            .focusRestorer()
                            .keepGridFocus(
                                state = folderGridState,
                                currentIndexProvider = { currentIndex },
                                itemCount = gridFocusItemCount(
                                    contentItemCount = viewModel.folders.size,
                                    footerFocusable = viewModel.foldersPaging.error != null,
                                    columnCount = GridColumns
                                ),
                                columnCount = GridColumns
                            )
                            .onMenuKeyDown {
                                if (!deleteMode) {
                                    viewModel.folders.getOrNull(currentIndex)?.let(openFolderMenu)
                                }
                            },
                        columns = GridCells.Fixed(GridColumns),
                        state = folderGridState,
                        contentPadding = PaddingValues(GridPadding),
                        verticalArrangement = Arrangement.spacedBy(GridSpacing),
                        horizontalArrangement = Arrangement.spacedBy(GridSpacing)
                    ) {
                        itemsIndexed(
                            items = viewModel.folders,
                            key = { _, folder -> folder.itemKey() }
                        ) { index, folder ->
                            SpaceCollectionCard(
                                title = folder.title,
                                cover = folder.cover,
                                videoCount = folder.mediaCount,
                                typeLabel = folder.type.label,
                                updateTime = folder.updateTime.takeIf { it > 0 },
                                badgeText = if (folder.invalid) {
                                    "已失效"
                                } else {
                                    null
                                },
                                modifier = Modifier.focusRequester(
                                    folderFocusRequesterFor(folder.itemKey())
                                ),
                                onClick = {
                                    when {
                                        // 只有合集能取消订阅，收藏夹没有对应接口
                                        deleteMode && folder.type == CollectedFavoriteType.Season ->
                                            pendingDeleteSeason = folder

                                        deleteMode || folder.invalid -> Unit

                                        else -> {
                                            openedFolderKey = folder.itemKey()
                                            currentIndex = 0
                                            scope.launch { contentGridState.scrollToItem(0) }
                                            viewModel.openFolder(folder)
                                        }
                                    }
                                },
                                onLongClick = {
                                    if (deleteMode) {
                                        if (folder.type == CollectedFavoriteType.Season) {
                                            deleteSeason(folder)
                                        }
                                    } else {
                                        openFolderMenu(folder)
                                    }
                                },
                                onFocus = {
                                    currentIndex = index
                                    if (index + LoadMoreThreshold > viewModel.folders.size) {
                                        viewModel.loadMore()
                                    }
                                }
                            )
                        }

                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SpaceContentStatus(
                                loading = viewModel.foldersPaging.statusLoading(folderGridState),
                                error = viewModel.foldersPaging.error,
                                hasMore = viewModel.foldersPaging.hasMore,
                                onRetry = { viewModel.loadMore() },
                                onFocused = { currentIndex = -1 }
                            )
                        }
                    }
                }
            }
        }
    }

    menuArticle?.let { article ->
        val actionState = viewModel.articleActionState(article.id)
        // 图文收藏列表没有点赞状态，也没有作者 mid，打开菜单时从图文详情补一次
        LaunchedEffect(article.id) { viewModel.refreshArticleActionState(article) }
        ArticleActionMenu(
            actionState = actionState,
            onDismiss = { menuArticle = null },
            onUpInfo = {
                scope.launch {
                    val mid = viewModel.articleUpId(article)
                    if (mid > 0) {
                        UpInfoActivity.actionStart(
                            context = context,
                            mid = mid,
                            name = article.upName,
                            face = ""
                        )
                    }
                }
            },
            onDetail = { ArticleActivity.actionStart(context, article.id) },
            onToggleLike = {
                scope.launch {
                    runCatching { viewModel.setArticleLiked(article, liked = !actionState.liked) }
                        .onFailure { (it.message ?: "点赞失败").toast(context) }
                }
            },
            onToggleFavorite = {
                scope.launch {
                    runCatching { viewModel.setArticleFavorited(article, favorited = !actionState.favorited) }
                        .onFailure { (it.message ?: "收藏失败").toast(context) }
                }
            },
            onBatchDelete = { deleteMode = true }
        )
    }

    menuFolder?.let { folder ->
        val subscribed = viewModel.isSeasonSubscribed(folder.id)
        FolderActionMenu(
            folder = folder,
            subscribed = subscribed,
            onDismiss = { menuFolder = null },
            onUpInfo = {
                UpInfoActivity.actionStart(
                    context = context,
                    mid = folder.ownerMid,
                    name = folder.upperName,
                    face = ""
                )
            },
            onToggleSubscribe = {
                scope.launch {
                    runCatching { viewModel.setSeasonSubscribed(folder.id, !subscribed) }
                        .onFailure { (it.message ?: "订阅操作失败").toast(context) }
                }
            },
            onBatchDelete = { deleteMode = true }
        )
    }

    pendingDeleteArticle?.let { article ->
        RemoveConfirmDialog(
            title = stringResource(R.string.favorite_delete_confirm_dialog_title),
            // 图文的 title 就是整段正文，不往确认框里塞
            message = "确认取消收藏这篇图文吗？",
            onConfirm = {
                pendingDeleteArticle = null
                deleteArticle(article)
            },
            onDismiss = { pendingDeleteArticle = null }
        )
    }

    pendingDeleteSeason?.let { folder ->
        RemoveConfirmDialog(
            title = "取消订阅",
            message = "确认取消订阅「${folder.title}」吗？",
            onConfirm = {
                pendingDeleteSeason = null
                deleteSeason(folder)
            },
            onDismiss = { pendingDeleteSeason = null }
        )
    }
}

/**
 * 图文卡片的长按/菜单键菜单
 *
 * 点赞与收藏状态来自 [dev.aaa1115910.bv.viewmodel.home.ArticleActionState]，切换后菜单项文案与颜色跟着变。
 */
@Composable
private fun ArticleActionMenu(
    actionState: ArticleActionState,
    onDismiss: () -> Unit,
    onUpInfo: () -> Unit,
    onDetail: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleFavorite: () -> Unit,
    onBatchDelete: () -> Unit
) {
    CardActionMenu(
        show = true,
        onDismiss = onDismiss,
        items = listOf(
            CardActionMenuItem(icon = Icons.Rounded.Person, text = "UP 主页") { onUpInfo() },
            CardActionMenuItem(icon = Icons.Rounded.Info, text = "详情") { onDetail() },
            CardActionMenuItem(
                icon = if (actionState.liked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                text = if (actionState.liked) "已点赞" else "点赞",
                tint = if (actionState.liked) AccentColor else null
            ) { onToggleLike() },
            CardActionMenuItem(
                icon = if (actionState.favorited) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                text = if (actionState.favorited) "已收藏" else "收藏",
                tint = if (actionState.favorited) AccentColor else null
            ) { onToggleFavorite() },
            CardActionMenuItem(icon = Icons.Rounded.DeleteSweep, text = "批量删除") { onBatchDelete() }
        )
    )
}

/** 合集/收藏夹卡片的长按/菜单键菜单：收藏夹没有订阅与取消收藏接口，只剩 UP 主页 */
@Composable
private fun FolderActionMenu(
    folder: CollectedFavorite,
    subscribed: Boolean,
    onDismiss: () -> Unit,
    onUpInfo: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onBatchDelete: () -> Unit
) {
    CardActionMenu(
        show = true,
        onDismiss = onDismiss,
        items = buildList {
            if (folder.ownerMid > 0) {
                add(CardActionMenuItem(icon = Icons.Rounded.Person, text = "UP 主页") { onUpInfo() })
            }
            if (folder.type == CollectedFavoriteType.Season) {
                add(
                    CardActionMenuItem(
                        icon = if (subscribed) Icons.Rounded.Done else Icons.Rounded.Add,
                        text = if (subscribed) "已订阅" else "订阅",
                        tint = if (subscribed) AccentColor else null
                    ) { onToggleSubscribe() }
                )
                add(CardActionMenuItem(icon = Icons.Rounded.DeleteSweep, text = "批量删除") { onBatchDelete() })
            }
        }
    )
}

/** 删除模式下的确认框；默认焦点在「取消」上，长按后的那次抬起不会误删 */
@Composable
private fun RemoveConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    TvAlertDialog(
        onDismissRequest = onDismiss,
        title = { TvText(text = title) },
        text = { TvText(text = message) },
        confirmButton = {
            Button(onClick = onConfirm) {
                TvText(text = stringResource(R.string.favorite_delete_confirm_dialog_confirm))
            }
        },
        dismissButton = {
            OutlinedButton(
                modifier = Modifier.focusRequester(focusRequester),
                onClick = onDismiss
            ) {
                TvText(text = stringResource(R.string.favorite_delete_confirm_dialog_dismiss))
            }
        }
    )
}

private const val GridColumns = 4
private const val LoadMoreThreshold = 12
private val GridPadding = 24.dp
private val GridSpacing = 24.dp

/** 卡片角标与内容页标题共用的类型文案 */
private val CollectedFavoriteType.label: String
    get() = when (this) {
        CollectedFavoriteType.Season -> "合集"
        CollectedFavoriteType.Folder -> "收藏夹"
    }

@Composable
private fun FolderContentHeader(
    title: String,
    onFocused: () -> Unit,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = GridPadding, end = GridPadding, top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        UpSpaceHeaderChip(
            modifier = Modifier.onFocusChanged { if (it.isFocused) onFocused() },
            onClick = onBack
        ) {
            Icon(
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 7.dp)
                    .size(20.dp),
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "返回合集/收藏夹列表"
            )
        }
        TvText(
            modifier = Modifier.weight(1f, fill = false),
            text = title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
