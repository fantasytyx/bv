package dev.aaa1115910.bv.tv.screens.user

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Surface
import dev.aaa1115910.bv.player.component.TvText
import coil.compose.AsyncImage
import dev.aaa1115910.biliapi.repositories.UserRepository
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.entity.proxy.ProxyArea
import dev.aaa1115910.bv.tv.activities.user.ArticleActivity
import dev.aaa1115910.bv.tv.activities.video.VideoInfoActivity
import dev.aaa1115910.bv.tv.component.TopNav
import dev.aaa1115910.bv.tv.component.TopNavItem
import dev.aaa1115910.bv.tv.component.videocard.SmallVideoCard
import dev.aaa1115910.bv.tv.manager.FollowStateManager
import dev.aaa1115910.bv.tv.util.ProvideListBringIntoViewSpec
import dev.aaa1115910.bv.tv.util.LoadMoreWhenNotScrollable
import dev.aaa1115910.bv.tv.util.archiveFocusIndex
import dev.aaa1115910.bv.tv.util.keepGridFocus
import dev.aaa1115910.bv.tv.util.gridFocusItemCount
import dev.aaa1115910.bv.tv.util.statusLoading
import dev.aaa1115910.bv.tv.util.stableItemKey
import dev.aaa1115910.bv.tv.util.requestFocusWithRetry
import dev.aaa1115910.bv.ui.theme.BVTheme
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.FollowedUp
import dev.aaa1115910.bv.util.collectAsStateLazily
import dev.aaa1115910.bv.util.fInfo
import dev.aaa1115910.bv.util.toast
import dev.aaa1115910.bv.viewmodel.user.UserSpaceTab
import dev.aaa1115910.bv.viewmodel.user.UserSpaceViewModel
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import dev.aaa1115910.bv.repository.VideoInfoRepository
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.getKoin
import org.koin.compose.koinInject

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun UpSpaceScreen(
    modifier: Modifier = Modifier,
    userSpaceViewModel: UserSpaceViewModel = koinViewModel(),
    userRepository: UserRepository = getKoin().get(),
) {
    val context = LocalContext.current
    val videoInfoRepository: VideoInfoRepository = koinInject()
    val scope = rememberCoroutineScope()
    val logger = KotlinLogging.logger { }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedTab by remember { mutableStateOf(UserSpaceTab.Videos) }

    var showFollowButton by remember { mutableStateOf(false) }
    var isFollowing by remember { mutableStateOf(false) }
    var isLongPress by remember { mutableStateOf(false) }
    val selectedArchive = userSpaceViewModel.selectedCollection != null ||
        userSpaceViewModel.selectedSeries != null
    val archiveTitle = archiveDisplayTitle(
        userSpaceViewModel.selectedCollection,
        userSpaceViewModel.selectedSeries
    )
    // 各列表的分页状态类型一致，UI 只需要当前分支那一个
    val listState = when {
        selectedArchive -> userSpaceViewModel.archives
        selectedTab == UserSpaceTab.Articles -> userSpaceViewModel.articles
        selectedTab == UserSpaceTab.Dynamics -> userSpaceViewModel.dynamics
        selectedTab == UserSpaceTab.Collections -> userSpaceViewModel.collections
        else -> userSpaceViewModel.videos
    }
    val contentCount = when {
        selectedArchive -> userSpaceViewModel.tvSpaceArchives.size
        selectedTab == UserSpaceTab.Articles -> userSpaceViewModel.tvSpaceArticles.size
        selectedTab == UserSpaceTab.Dynamics -> userSpaceViewModel.tvSpaceDynamics.size
        selectedTab == UserSpaceTab.Collections ->
            userSpaceViewModel.tvSpaceCollections.size + userSpaceViewModel.tvSpaceSeries.size

        else -> userSpaceViewModel.tvSpaceVideos.size
    }
    val error = listState.error
    val hasMore = listState.hasMore

    // 监听关注状态变化
    val followStateMap by FollowStateManager.followStateMap.collectAsState()

    // 当关注状态map变化时，更新当前用户的关注状态
    LaunchedEffect(followStateMap, userSpaceViewModel.upMid) {
        if (userSpaceViewModel.upMid > 0) {
            FollowStateManager.getFollowState(userSpaceViewModel.upMid)?.let { following ->
                isFollowing = following
            }
        }
    }

    val tabFocusRequester = remember { FocusRequester() }
    val lazyGridState = rememberLazyGridState()
    val archiveGridState = rememberLazyGridState()
    val dynamicGridState = rememberLazyStaggeredGridState()
    val tabItems = remember { UserSpaceTab.entries.map(::UpSpaceTopNavItem) }
    val navSwitchMode by Prefs.navSwitchModeFlow.collectAsStateLazily { Prefs.navSwitchMode }

    LaunchedEffect(Unit) {
        tabFocusRequester.requestFocusWithRetry()
    }
    val firstArchiveFocusRequester = remember { FocusRequester() }
    var openedArchiveKey by remember { mutableStateOf<String?>(null) }
    // 返回合集列表后要复原的卡片 key；合集详情是独立网格，列表会重新组合
    var archiveReturnKey by remember { mutableStateOf<String?>(null) }
    val collectionFocusRequesters = remember { mutableMapOf<String, FocusRequester>() }
    val collectionFocusRequesterFor: (String) -> FocusRequester = { key ->
        collectionFocusRequesters.getOrPut(key) { FocusRequester() }
    }

    // 打开合集/系列后把焦点放到第一个稿件卡片上，而不是头部按钮
    val firstArchiveKey = userSpaceViewModel.tvSpaceArchives.firstOrNull()?.stableItemKey()
    LaunchedEffect(selectedArchive, firstArchiveKey) {
        if (!selectedArchive || firstArchiveKey == null) return@LaunchedEffect
        firstArchiveFocusRequester.requestFocusWithRetry()
    }

    val closeArchiveAndRestoreFocus: () -> Unit = {
        currentIndex = 0
        archiveReturnKey = openedArchiveKey
        userSpaceViewModel.closeArchives()
    }

    LaunchedEffect(archiveReturnKey, selectedArchive) {
        val key = archiveReturnKey ?: return@LaunchedEffect
        if (selectedArchive) return@LaunchedEffect
        archiveReturnKey = null
        val index = archiveFocusIndex(
            key = key,
            seasonIds = userSpaceViewModel.tvSpaceCollections.map { it.seasonId },
            seriesIds = userSpaceViewModel.tvSpaceSeries.map { it.seriesId }
        )
        if (index < 0) return@LaunchedEffect
        lazyGridState.scrollToItem(index)
        collectionFocusRequesterFor(key).requestFocusWithRetry()
    }

    BackHandler(enabled = selectedTab == UserSpaceTab.Collections && selectedArchive) {
        closeArchiveAndRestoreFocus()
    }

    val addFollow: (afterModify: (success: Boolean) -> Unit) -> Unit = { afterModify ->
        scope.launch(Dispatchers.IO) {
            val userMid = userSpaceViewModel.upMid
            logger.fInfo { "Add follow to user $userMid" }
            val success = userRepository.followUser(
                mid = userMid,
                preferApiType = Prefs.apiType
            )
            logger.fInfo { "Add follow result: $success" }
            // 更新关注状态，并把新关注的 UP 同步进已关注列表缓存
            if (success) {
                FollowStateManager.applyFollowChange(
                    mid = userMid,
                    isFollowing = true,
                    up = FollowedUp(
                        mid = userMid,
                        name = userSpaceViewModel.upName,
                        avatar = userSpaceViewModel.upFace,
                        sign = userSpaceViewModel.sign
                    )
                )
            }
            afterModify(success)
        }
    }

    val delFollow: (afterModify: (success: Boolean) -> Unit) -> Unit = { afterModify ->
        scope.launch(Dispatchers.IO) {
            val userMid = userSpaceViewModel.upMid
            logger.fInfo { "Del follow to user $userMid" }
            val success = userRepository.unfollowUser(
                mid = userMid,
                preferApiType = Prefs.apiType
            )
            logger.fInfo { "Del follow result: $success" }
            // 更新关注状态，并从已关注列表缓存里移除
            if (success) {
                FollowStateManager.applyFollowChange(mid = userMid, isFollowing = false)
            }
            afterModify(success)
        }
    }

    LaunchedEffect(Unit) {
        val intent = (context as Activity).intent
        if (intent.hasExtra("mid")) {
            val mid = intent.getLongExtra("mid", 0)
            val name = intent.getStringExtra("name") ?: ""
            val face = intent.getStringExtra("face") ?: ""
            userSpaceViewModel.initialize(mid, name, face)
            scope.launch(Dispatchers.IO) {
                runCatching {
                    val userInfo = userRepository.getUserCardInfo(
                        mid = mid
                    )
                    withContext(Dispatchers.Main) {
                        userSpaceViewModel.upName = userInfo.card.name
                        userSpaceViewModel.upFace = userInfo.card.face
                        userSpaceViewModel.sign = userInfo.card.sign.replace("\n", "")
                        userSpaceViewModel.fans = userInfo.card.fans
                        userSpaceViewModel.likeNum = userInfo.likeNum
                        userSpaceViewModel.friend = userInfo.card.attention
                        userSpaceViewModel.currentLevel = userInfo.card.levelInfo.currentLevel
                        userSpaceViewModel.spacestaText = if(userInfo.card.spacesta == -2) "该账号封禁中" else if (userInfo.card.spacesta == 0) "" else ""
                        if (Prefs.isLogin) {
                            FollowStateManager.updateFollowState(mid, userInfo.following)
                            isFollowing = userInfo.following
                            showFollowButton = true
                        }
                    }
                }.onFailure {
                    logger.fInfo { "Get user info failed: ${it.stackTraceToString()}" }
                }
            }
        } else {
            context.finish()
        }
    }

    Scaffold(
        modifier = modifier
            .onPreviewKeyEvent {
                val isDpadCenter =
                    listOf(Key.Enter, Key.DirectionCenter).contains(it.key)

                if (isDpadCenter && it.type == KeyEventType.KeyDown) {
                    isLongPress = it.nativeKeyEvent.repeatCount > 0
                }
                false
            },
        topBar = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, top = 12.dp, bottom = 12.dp, end = 24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // 头像与昵称/数据同一行，签名另起一行从最左边开始
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // 接口给的头像可能已带 @ 后缀或 // 前缀，先归一化
                                val face = userSpaceViewModel.upFace
                                val originalAvatarUrl = remember(face) {
                                    face.takeIf { it.isNotBlank() }?.let {
                                        if (it.startsWith("//")) "https:$it" else it
                                    }
                                }
                                // 缩略图优先；解不出来时退回原图，别让头像一直空着
                                var useOriginalAvatar by remember(face) { mutableStateOf(false) }
                                val avatarUrl = originalAvatarUrl?.let {
                                    if (useOriginalAvatar) it
                                    else it.substringBefore('@') + "@128w_128h_1c_1s.webp"
                                }
                                // 首字兜底垫在底层：图片没加载出来时头部也不会空一块
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    TvText(
                                        text = userSpaceViewModel.upName.take(1),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                    )
                                    // model 为 null 时不发请求，只露出底下的首字
                                    AsyncImage(
                                        modifier = Modifier.fillMaxSize(),
                                        model = avatarUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        onError = { useOriginalAvatar = true }
                                    )
                                }
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TvText(
                                            text = userSpaceViewModel.upName,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                lineHeight = 28.sp
                                            )
                                        )
                                        // 关注按钮
                                        if (showFollowButton) {
                                            UpSpaceHeaderChip(
                                                onClick = {
                                                    if (isFollowing) {
                                                        delFollow { success ->
                                                            scope.launch(Dispatchers.Main) {
                                                                if (success) "已取消关注".toast(context)
                                                                else "取消关注失败".toast(context)
                                                            }
                                                        }
                                                    } else {
                                                        addFollow { success ->
                                                            scope.launch(Dispatchers.Main) {
                                                                if (success) "关注成功".toast(context)
                                                                else "关注失败".toast(context)
                                                            }
                                                        }
                                                    }
                                                }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(
                                                        horizontal = 8.dp,
                                                        vertical = 3.dp
                                                    ),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        modifier = Modifier.size(12.dp),
                                                        imageVector = if (isFollowing) Icons.Rounded.Done else Icons.Rounded.Add,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    TvText(
                                                        text = stringResource(
                                                            if (isFollowing) R.string.video_info_followed
                                                            else R.string.video_info_follow
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        fontSize = 12.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    TvText(
                                        modifier = Modifier.offset(y = 1.dp),
                                        text = listOf(
                                            stringResource(
                                                R.string.user_info_level,
                                                userSpaceViewModel.currentLevel
                                            ),
                                            stringResource(
                                                R.string.friend_count,
                                                userSpaceViewModel.friend.toCountText()
                                            ),
                                            stringResource(
                                                R.string.fans_count,
                                                userSpaceViewModel.fans.toCountText()
                                            ),
                                            stringResource(
                                                R.string.like_count,
                                                userSpaceViewModel.likeNum.toCountText()
                                            )
                                        ).joinToString(" · "),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            lineHeight = 16.sp
                                        )
                                    )
                                }
                            }
                            TvText(
                                text = userSpaceViewModel.sign,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 18.sp),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TvText(
                            text = stringResource(
                                // 已经到底时右上角直接给出「已加载全部共 N 条数据」
                                R.string.load_data_count,
                                contentCount
                            ),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    // up账号状态
                    if (userSpaceViewModel.spacestaText.isNotBlank()) {
                        Surface(
                            modifier = Modifier.align(Alignment.TopEnd),
                            colors = SurfaceDefaults.colors(
                                containerColor = Color.Transparent,
                                contentColor = Color.Yellow.copy(alpha = 0.8f)
                            ),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(1.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    modifier = Modifier.scale(0.8f),
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = Color.Yellow
                                )
                                TvText(text = userSpaceViewModel.spacestaText)
                            }
                        }
                    }
                }
                TopNav(
                    paddingTop = 0.dp,
                    items = tabItems,
                    initialSelectedItem = tabItems[UserSpaceTab.entries.indexOf(selectedTab)],
                    navSwitchMode = navSwitchMode,
                    tabFocusRequester = tabFocusRequester,
                    onSelectedChanged = { item ->
                        val tab = (item as UpSpaceTopNavItem).tab
                        if (selectedTab != tab) {
                            selectedTab = tab
                            currentIndex = 0
                            val shouldLoad = when (tab) {
                                UserSpaceTab.Videos -> userSpaceViewModel.tvSpaceVideos.isEmpty() &&
                                    userSpaceViewModel.videos.error == null

                                UserSpaceTab.Articles -> userSpaceViewModel.tvSpaceArticles.isEmpty() &&
                                    userSpaceViewModel.articles.error == null

                                UserSpaceTab.Dynamics -> userSpaceViewModel.tvSpaceDynamics.isEmpty() &&
                                    userSpaceViewModel.dynamics.error == null

                                UserSpaceTab.Collections -> userSpaceViewModel.tvSpaceCollections.isEmpty() &&
                                    userSpaceViewModel.tvSpaceSeries.isEmpty() &&
                                    userSpaceViewModel.collections.error == null
                            }
                            if (shouldLoad) userSpaceViewModel.load(tab)
                            scope.launch {
                                if (tab == UserSpaceTab.Dynamics) {
                                    dynamicGridState.scrollToItem(0)
                                } else {
                                    lazyGridState.scrollToItem(0)
                                }
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        val listModifier = Modifier
            .focusRestorer()
            .onPreviewKeyEvent {
                if (it.key == Key.Back && !selectedArchive) {
                    if (it.type == KeyEventType.KeyUp) {
                        tabFocusRequester.requestFocus()
                    }
                    true
                } else {
                    false
                }
            }
        ProvideListBringIntoViewSpec(padding = 24.dp) {
            // 视频/图文/合集三个 tab 共用 lazyGridState；动态与合集详情各有自己的列表，各自处理。
            // 首屏只有一两条时列表滚不动，焦点触发不到翻页，这里自动补到能滚为止
            if (!selectedArchive && selectedTab != UserSpaceTab.Dynamics) {
                LoadMoreWhenNotScrollable(
                    state = lazyGridState,
                    paging = listState,
                    onLoadMore = { userSpaceViewModel.load(selectedTab) }
                )
            }
            // 动态瀑布流同上
            if (selectedTab == UserSpaceTab.Dynamics && !selectedArchive) {
                LoadMoreWhenNotScrollable(
                    state = dynamicGridState,
                    paging = listState,
                    onLoadMore = { userSpaceViewModel.load(UserSpaceTab.Dynamics) }
                )
            }
            when {
                selectedTab == UserSpaceTab.Dynamics -> DynamicWaterfall(
                    items = userSpaceViewModel.tvSpaceDynamics,
                    state = dynamicGridState,
                    modifier = contentModifier.fillMaxSize().then(listModifier),
                    horizontalSpacing = 28.dp,
                    onItemClick = {
                        openDynamic(context, it, videoInfoRepository, userSpaceViewModel.tvSpaceDynamics)
                    },
                    onLoadMore = { userSpaceViewModel.load(UserSpaceTab.Dynamics) },
                    footerFocusable = error != null,
                    footer = {
                        SpaceContentStatus(
                            loading = listState.statusLoading(dynamicGridState),
                            error = error,
                            hasMore = hasMore,
                            onRetry = { userSpaceViewModel.load(UserSpaceTab.Dynamics) },
                            onFocused = { currentIndex = -1 }
                        )
                    }
                )

                // 合集/系列详情：头部固定在网格上方，网格只放稿件
                selectedArchive -> Column(modifier = contentModifier.fillMaxSize()) {
                    ArchiveHeader(
                        title = archiveTitle,
                        subscribed = userSpaceViewModel.collectionSubscribed,
                        showSubscribe = userSpaceViewModel.selectedCollection != null && Prefs.isLogin,
                        onFocused = { currentIndex = 0 },
                        onBack = closeArchiveAndRestoreFocus,
                        onToggleSubscribe = { userSpaceViewModel.toggleCollectionSubscription() }
                    )
                    // 首屏只有一两条稿件时列表滚不动，焦点触发不到翻页，这里补到能滚为止
                    LoadMoreWhenNotScrollable(
                        state = archiveGridState,
                        paging = userSpaceViewModel.archives,
                        onLoadMore = { userSpaceViewModel.loadArchives() }
                    )
                    LazyVerticalGrid(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(listModifier)
                            .keepGridFocus(
                                state = archiveGridState,
                                currentIndexProvider = { currentIndex },
                                itemCount = gridFocusItemCount(
                                    contentItemCount = contentCount,
                                    footerFocusable = error != null,
                                    columnCount = 4
                                ),
                                columnCount = 4
                            ),
                        columns = GridCells.Fixed(4),
                        state = archiveGridState,
                        contentPadding = PaddingValues(24.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        itemsIndexed(userSpaceViewModel.tvSpaceArchives, key = { _, video ->
                            video.stableItemKey()
                        }) { index, video ->
                            SmallVideoCard(
                                modifier = if (index == 0) {
                                    Modifier.focusRequester(firstArchiveFocusRequester)
                                } else {
                                    Modifier
                                },
                                data = video,
                                onClick = {
                                    if (!isLongPress) {
                                        videoInfoRepository.setPreloadedVideoList(userSpaceViewModel.tvSpaceArchives)
                                        VideoInfoActivity.actionStart(
                                            context = context,
                                            aid = video.avid,
                                            proxyArea = ProxyArea.checkProxyArea(video.title)
                                        )
                                    }
                                },
                                onFocus = {
                                    currentIndex = index
                                    if (index + 12 > userSpaceViewModel.tvSpaceArchives.size) {
                                        userSpaceViewModel.loadArchives()
                                    }
                                }
                            )
                        }

                        // 底部状态行常驻：稿件加载完后显示「没有更多内容」，也让到底后的 DOWN 有落点
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SpaceContentStatus(
                                loading = listState.statusLoading(archiveGridState),
                                error = error,
                                hasMore = hasMore,
                                onRetry = { userSpaceViewModel.loadArchives() },
                                onFocused = { currentIndex = -1 }
                            )
                        }
                    }
                }

                else -> LazyVerticalGrid(
                    modifier = contentModifier
                        .then(listModifier)
                        .keepGridFocus(
                            state = lazyGridState,
                            currentIndexProvider = { currentIndex },
                            itemCount = gridFocusItemCount(
                                contentItemCount = contentCount,
                                footerFocusable = error != null,
                                columnCount = 4
                            ),
                            columnCount = 4
                        ),
                    columns = GridCells.Fixed(4),
                    state = lazyGridState,
                    contentPadding = PaddingValues(24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    when (selectedTab) {
                        UserSpaceTab.Videos -> itemsIndexed(
                            items = userSpaceViewModel.tvSpaceVideos,
                            key = { index, video -> "$index-${video.stableItemKey()}" }
                        ) { index, video ->
                            SmallVideoCard(
                                data = video,
                                onClick = {
                                    if (!isLongPress) {
                                        videoInfoRepository.setPreloadedVideoList(userSpaceViewModel.tvSpaceVideos)
                                        VideoInfoActivity.actionStart(
                                            context = context,
                                            aid = video.avid,
                                            proxyArea = ProxyArea.checkProxyArea(video.title)
                                        )
                                    }
                                },
                                onFocus = {
                                    currentIndex = index
                                    if (index + 12 > userSpaceViewModel.tvSpaceVideos.size) {
                                        userSpaceViewModel.update()
                                    }
                                }
                            )
                        }

                        UserSpaceTab.Articles -> itemsIndexed(
                            userSpaceViewModel.tvSpaceArticles,
                            key = { _, article -> article.id }
                        ) { index, article ->
                            SpaceArticleCard(
                                article = article,
                                onClick = { ArticleActivity.actionStart(context, article.id) },
                                onFocus = {
                                    currentIndex = index
                                    if (index + 12 > userSpaceViewModel.tvSpaceArticles.size) {
                                        userSpaceViewModel.load(UserSpaceTab.Articles)
                                    }
                                }
                            )
                        }

                        // 动态走独立的瀑布流容器，合集详情走上方分支
                        UserSpaceTab.Dynamics -> Unit
                        UserSpaceTab.Collections -> {
                            itemsIndexed(
                                items = userSpaceViewModel.tvSpaceCollections,
                                key = { _, collection -> "season-${collection.seasonId}" }
                            ) { index, collection ->
                                SpaceCollectionCard(
                                    title = collection.title,
                                    cover = collection.cover,
                                    videoCount = collection.videoCount,
                                    typeLabel = "合集",
                                    updateTime = collection.updateTime,
                                    modifier = Modifier.focusRequester(
                                        collectionFocusRequesterFor("season-${collection.seasonId}")
                                    ),
                                    onClick = {
                                        openedArchiveKey = "season-${collection.seasonId}"
                                        currentIndex = 0
                                        scope.launch { archiveGridState.scrollToItem(0) }
                                        userSpaceViewModel.openCollection(collection)
                                    },
                                    onFocus = {
                                        currentIndex = index
                                        if (index + 12 > userSpaceViewModel.tvSpaceCollections.size) {
                                            userSpaceViewModel.load(UserSpaceTab.Collections)
                                        }
                                    }
                                )
                            }
                            itemsIndexed(
                                items = userSpaceViewModel.tvSpaceSeries,
                                key = { _, series -> "series-${series.seriesId}" }
                            ) { index, series ->
                                SpaceCollectionCard(
                                    title = series.title,
                                    cover = series.cover,
                                    videoCount = series.videoCount,
                                    typeLabel = "系列",
                                    updateTime = series.updateTime,
                                    modifier = Modifier.focusRequester(
                                        collectionFocusRequesterFor("series-${series.seriesId}")
                                    ),
                                    onClick = {
                                        openedArchiveKey = "series-${series.seriesId}"
                                        currentIndex = 0
                                        scope.launch { archiveGridState.scrollToItem(0) }
                                        userSpaceViewModel.openSeries(series)
                                    },
                                    onFocus = {
                                        currentIndex = userSpaceViewModel.tvSpaceCollections.size + index
                                        if (index + 12 > userSpaceViewModel.tvSpaceSeries.size) {
                                            userSpaceViewModel.load(UserSpaceTab.Collections)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // 四个列表都在底部常驻状态行：到底后显示「没有更多内容」
                    // 该行始终存在且可聚焦，所以 itemCount 里按可聚焦计入（否则到底后 DOWN 被守卫吞掉，这一行永远滚不进来）
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SpaceContentStatus(
                            loading = listState.statusLoading(lazyGridState),
                            error = error,
                            hasMore = hasMore,
                            onRetry = { userSpaceViewModel.load(selectedTab) },
                            onFocused = { currentIndex = -1 }
                        )
                    }
                }
            }
        }
    }
}

//https://i2.hdslb.com/bfs/face/ea9b2fd60b04b123d0b48477838f60532b6271cd.jpg
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun UpFacePreview() {
    BVTheme {
        AsyncImage(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape),
            model = "https://i2.hdslb.com/bfs/face/ea9b2fd60b04b123d0b48477838f60532b6271cd.jpg@80h_80w_1c.webp",
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
    }
}

private fun Int.toCountText(): String =
    if (this >= 10000) String.format("%.2f万", this / 10000.0) else toString()

private class UpSpaceTopNavItem(val tab: UserSpaceTab) : TopNavItem {
    override fun getDisplayName(context: Context): String = tab.label
}

/**
 * 合集/系列详情头部：返回、标题、订阅。固定在网格上方，不随稿件滚动。
 */
@Composable
private fun ArchiveHeader(
    title: String,
    subscribed: Boolean,
    showSubscribe: Boolean,
    onFocused: () -> Unit,
    onBack: () -> Unit,
    onToggleSubscribe: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 返回与订阅按钮沿用顶部关注按钮的聚焦样式（底色 + 聚焦描边）
        UpSpaceHeaderChip(
            modifier = Modifier.onFocusChanged { if (it.isFocused) onFocused() },
            onClick = onBack
        ) {
            Icon(
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 7.dp)
                    .size(20.dp),
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "返回合集和系列"
            )
        }
        TvText(
            modifier = Modifier.weight(1f, fill = false),
            text = title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        // 只有合集支持订阅，系列没有订阅
        if (showSubscribe) {
            UpSpaceHeaderChip(
                modifier = Modifier.onFocusChanged { if (it.isFocused) onFocused() },
                onClick = onToggleSubscribe
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        modifier = Modifier.size(18.dp),
                        imageVector = if (subscribed) Icons.Rounded.Done else Icons.Rounded.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    TvText(
                        text = if (subscribed) "已订阅" else "订阅",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

/**
 * 合集/系列详情头部的胶囊按钮，聚焦样式与顶部关注按钮保持一致。
 */
@Composable
internal fun UpSpaceHeaderChip(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        colors = ClickableSurfaceDefaults.colors(
            containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
            focusedContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
            pressedContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        ),
        shape = ClickableSurfaceDefaults.shape(shape = MaterialTheme.shapes.small),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(
                border = BorderStroke(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                ),
                shape = MaterialTheme.shapes.small
            )
        )
    ) {
        content()
    }
}
