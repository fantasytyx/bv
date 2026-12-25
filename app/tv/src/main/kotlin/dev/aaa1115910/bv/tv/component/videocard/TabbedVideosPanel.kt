package dev.aaa1115910.bv.tv.component.videocard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Tab
import androidx.tv.material3.TabDefaults
import androidx.tv.material3.TabRow
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.biliapi.entity.FavoriteResourceType
import dev.aaa1115910.bv.entity.carddata.VideoCardData
import dev.aaa1115910.bv.tv.component.VideoActionMenu
import dev.aaa1115910.bv.tv.util.onMenuKeyDown
import dev.aaa1115910.bv.tv.util.stableItemKey
import dev.aaa1115910.bv.util.ifElse
import dev.aaa1115910.bv.util.isDpadDown
import dev.aaa1115910.bv.util.isKeyDown

@Composable
fun TabbedVideosPanel(
    modifier: Modifier = Modifier,
    relatedVideos: List<VideoCardData>,
    preloadedVideos: List<VideoCardData>,
    currentAid: Long,
    focusRequester: FocusRequester,
    onOpenSeasonInfo: (VideoCardData, Boolean) -> Unit = { _, _ -> },
    onOpenVideoInfo: (VideoCardData, Boolean) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    // 在卡片上按下键切 tab 后，等新 tab 的卡片就位再把焦点落上去
    var focusCardAfterTabSwitch by remember { mutableStateOf(false) }
    var hasFocus by remember { mutableStateOf(false) }
    val titleFontSize by animateFloatAsState(
        targetValue = 24f,
        label = "title font size",
        animationSpec = tween(durationMillis = 120)
    )
    var rowHeight by remember { mutableStateOf(0.dp) }
    var currentIndex by remember { mutableIntStateOf(0) }

    // Build tabs: always show "推荐视频", show "视频列表" only when preloaded is not empty
    val tabs = remember(relatedVideos.size, preloadedVideos.size) {
        buildList {
            add("推荐视频" to relatedVideos)
            if (preloadedVideos.isNotEmpty()) {
                add("列表视频" to preloadedVideos)
            }
        }
    }

    // Clamp selectedTabIndex
    LaunchedEffect(tabs.size) {
        if (selectedTabIndex >= tabs.size) selectedTabIndex = 0
    }

    // 只在有内容的 tab 之间循环：空 tab 没有可聚焦卡片，切过去焦点会掉出去
    val tabsWithItems = remember(tabs) { tabs.indices.filter { tabs[it].second.isNotEmpty() } }

    val currentVideos = tabs.getOrNull(selectedTabIndex)?.second ?: emptyList()

    // Find index of current video in the preloaded list tab
    val currentVideoIndexInPreloaded = remember(preloadedVideos, currentAid) {
        preloadedVideos.indexOfFirst { it.avid == currentAid }
    }

    val relatedListState = rememberLazyListState()
    val preloadedListState = rememberLazyListState()

    val isPreloadedTab = tabs.size > 1 && selectedTabIndex == 1
    val lazyListState = if (isPreloadedTab) preloadedListState else relatedListState

    // 列表 tab 定位到当前视频，推荐 tab 定位到第一张；当前视频不在列表里时退回第一张
    val targetIndex =
        if (isPreloadedTab && currentVideoIndexInPreloaded >= 0) currentVideoIndexInPreloaded else 0
    LaunchedEffect(selectedTabIndex, targetIndex, currentVideos.size) {
        if (currentVideos.isNotEmpty()) {
            lazyListState.scrollToItem(targetIndex)
            if (focusCardAfterTabSwitch) {
                focusCardAfterTabSwitch = false
                // 等新 tab 的卡片挂上 focusRequester，否则 requestFocus 会抛异常
                withFrameNanos { }
                runCatching { focusRequester.requestFocus() }
            }
        }
    }

    // 长按菜单状态
    var showVideoActionMenu by remember { mutableStateOf(false) }
    var menuAid by remember { mutableLongStateOf(0L) }
    var menuUpId by remember { mutableLongStateOf(0L) }
    var menuUpName by remember { mutableStateOf("") }
    var menuUpFace by remember { mutableStateOf("") }
    var menuVideo by remember { mutableStateOf<VideoCardData?>(null) }
    var menuResourceType by remember { mutableStateOf(FavoriteResourceType.Video) }
    var menuFromUGCList by remember { mutableStateOf(false) }

    val onLongClickVideo: (VideoCardData) -> Unit = { videoCard ->
        menuAid = videoCard.avid
        menuUpId = videoCard.upId
        menuUpName = videoCard.upName
        menuUpFace = videoCard.upFace
        menuResourceType = videoCard.favoriteResourceType
        menuVideo = videoCard
        menuFromUGCList = selectedTabIndex == 1
        showVideoActionMenu = true
    }

    Column(
        modifier = modifier
            .onFocusChanged { hasFocus = it.hasFocus }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.7f)
                    )
                )
            )
    ) {
        // Tab row - only show if more than one tab
        if (tabs.size > 1) {
            TabRow(
                modifier = Modifier.padding(start = 36.dp, top = 3.dp, bottom = 3.dp),
                selectedTabIndex = selectedTabIndex,
                separator = { TvText("  ") }
            ) {
                tabs.forEachIndexed { index, (title, _) ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onFocus = { selectedTabIndex = index },
                        onClick = { selectedTabIndex = index },
                        colors = TabDefaults.pillIndicatorTabColors(),
                    ) {
                        TvText(
                            text = title,
                            fontSize = titleFontSize.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        } else {
            TvText(
                modifier = Modifier.padding(start = 36.dp, top = 3.dp, bottom = 3.dp),
                text = tabs.firstOrNull()?.first ?: "",
                fontSize = titleFontSize.sp
            )
        }
        LazyRow(
            modifier = Modifier
                .padding(vertical = 15.dp)
                .onGloballyPositioned {
                    rowHeight = with(density) { it.size.height.toDp() }
                }
                // 焦点恢复失败时（如切换 tab 后 item key 全变了）兜底聚焦到目标卡片
                .focusRestorer(focusRequester)
                .onMenuKeyDown {
                    currentVideos.getOrNull(currentIndex)?.let(onLongClickVideo)
                }
                // 卡片上按下键：循环切到下一个有内容的 tab
                .onPreviewKeyEvent { event ->
                    if (!event.isDpadDown() || tabsWithItems.size < 2) {
                        return@onPreviewKeyEvent false
                    }
                    if (event.isKeyDown() && event.nativeKeyEvent.repeatCount == 0) {
                        selectedTabIndex = tabsWithItems.firstOrNull { it > selectedTabIndex }
                            ?: tabsWithItems.first()
                        focusCardAfterTabSwitch = true
                    }
                    // 长按重复与 KeyUp 一并吞掉，避免焦点从面板掉下去
                    true
                },
            state = lazyListState,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(horizontal = 36.dp)
        ) {
            itemsIndexed(
                items = currentVideos,
                key = { index, videoData -> "${selectedTabIndex}-${index}-${videoData.stableItemKey()}" }
            ) { index, videoData ->
                val isCurrentVideo = isPreloadedTab && index == currentVideoIndexInPreloaded
                SmallVideoCard(
                    modifier = Modifier
                        .width(200.dp)
                        .ifElse(index == targetIndex, Modifier.focusRequester(focusRequester)),
                    data = videoData,
                    unfocusedBorderColor = if (isCurrentVideo) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else null,
                    onClick = {
                        val fromUGCList = selectedTabIndex == 1
                        if (videoData.jumpToSeason) {
                            onOpenSeasonInfo(videoData, fromUGCList)
                        } else {
                            onOpenVideoInfo(videoData, fromUGCList)
                        }
                    },
                    onLongClick = { onLongClickVideo(videoData) },
                    onFocus = { currentIndex = index }
                )
            }
        }
    }

    VideoActionMenu(
        show = showVideoActionMenu,
        aid = menuAid,
        upId = menuUpId,
        upName = menuUpName,
        upFace = menuUpFace,
        onDismiss = { showVideoActionMenu = false },
        resourceType = menuResourceType,
        onDetailClick = {
            menuVideo?.let {
                if (it.jumpToSeason) {
                    onOpenSeasonInfo(it, menuFromUGCList)
                } else {
                    onOpenVideoInfo(it, menuFromUGCList)
                }
            }
        }
    )
}
