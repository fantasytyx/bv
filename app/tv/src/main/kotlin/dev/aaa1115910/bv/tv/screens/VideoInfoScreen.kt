package dev.aaa1115910.bv.tv.screens

import android.app.Activity
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.LocalTextStyle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.SuggestionChip
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Tab
import androidx.tv.material3.TabRow
import dev.aaa1115910.bv.player.component.TvText
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.transform.BlurTransformation
import dev.aaa1115910.biliapi.entity.ApiType
import dev.aaa1115910.biliapi.entity.FavoriteFolderMetadata
import dev.aaa1115910.biliapi.entity.video.Dimension
import dev.aaa1115910.biliapi.entity.video.Tag
import dev.aaa1115910.biliapi.entity.video.VideoDetail
import dev.aaa1115910.biliapi.entity.video.VideoPage
import dev.aaa1115910.biliapi.entity.video.season.Episode
import dev.aaa1115910.biliapi.http.BiliPlusHttpApi
import dev.aaa1115910.biliapi.repositories.UserRepository
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.entity.proxy.ProxyArea
import dev.aaa1115910.bv.player.entity.VideoListItem
import dev.aaa1115910.bv.player.entity.VideoListPart
import dev.aaa1115910.bv.player.entity.VideoListUgcEpisode
import dev.aaa1115910.bv.player.entity.VideoListUgcEpisodeTitle
import dev.aaa1115910.bv.repository.VideoInfoRepository
import dev.aaa1115910.bv.tv.activities.video.SeasonInfoActivity
import dev.aaa1115910.bv.tv.activities.video.TagActivity
import dev.aaa1115910.bv.tv.activities.video.UpInfoActivity
import dev.aaa1115910.bv.tv.activities.video.VideoInfoActivity
import dev.aaa1115910.bv.tv.component.CommentPanel
import dev.aaa1115910.bv.tv.component.GeetestTvVerifyDialog
import dev.aaa1115910.bv.tv.component.LoadingTip
import dev.aaa1115910.bv.tv.component.TvAlertDialog
import dev.aaa1115910.bv.tv.component.UpIcon
import dev.aaa1115910.bv.tv.component.buttons.LikeButton
import dev.aaa1115910.bv.tv.component.buttons.CoinButton
import dev.aaa1115910.bv.tv.component.buttons.FavoriteButton
import dev.aaa1115910.bv.tv.manager.VideoUserActionManager
import dev.aaa1115910.bv.tv.manager.VideoUserActionManager.getStateFlow
import dev.aaa1115910.bv.tv.component.videocard.VideosRow
import dev.aaa1115910.bv.tv.util.launchPlayerActivity
import dev.aaa1115910.bv.tv.manager.FollowStateManager
import dev.aaa1115910.bv.ui.theme.BVTheme
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.FollowedUp
import dev.aaa1115910.bv.util.fInfo
import dev.aaa1115910.bv.util.fWarn
import dev.aaa1115910.bv.util.focusedBorder
import dev.aaa1115910.bv.util.formatHourMinSec
import dev.aaa1115910.bv.util.formatPubTimeString
import dev.aaa1115910.bv.util.ifElse
import dev.aaa1115910.bv.util.ImageSize
import dev.aaa1115910.bv.util.resizedImageUrl
import dev.aaa1115910.bv.util.onBackPressed
import dev.aaa1115910.bv.util.requestFocus
import dev.aaa1115910.bv.util.swapListWithMainContext
import dev.aaa1115910.bv.util.toast
import dev.aaa1115910.bv.viewmodel.video.VideoDetailViewModel
import dev.aaa1115910.bv.viewmodel.video.VideoInfoState
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.getKoin
import java.util.Date
import kotlin.math.ceil

@Composable
fun VideoInfoScreen(
    modifier: Modifier = Modifier,
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    videoInfoRepository: VideoInfoRepository = getKoin().get(),
    videoDetailViewModel: VideoDetailViewModel = koinViewModel(),
    userRepository: UserRepository = getKoin().get(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val screenScope = lifecycleOwner.lifecycleScope
    val intent = (context as Activity).intent
    val logger = KotlinLogging.logger { }
    val defaultFocusRequester = remember { FocusRequester() }
    val lazyListState = rememberLazyListState()

    var showFollowButton by remember { mutableStateOf(false) }
    var isFollowing by remember { mutableStateOf(false) }

    // 监听关注状态变化
    val followStateMap by FollowStateManager.followStateMap.collectAsState()

    // 当关注状态map变化时，更新当前用户的关注状态
    LaunchedEffect(followStateMap, videoDetailViewModel.videoDetail?.author?.mid) {
        videoDetailViewModel.videoDetail?.author?.mid?.let { mid ->
            FollowStateManager.getFollowState(mid)?.let { following ->
                isFollowing = following
            }
        }
    }

    // 添加用于管理简介对话框的状态
    var showDescriptionDialog by remember { mutableStateOf(false) }

    // 添加用于管理评论浮层的状态
    var showCommentPanel by remember { mutableStateOf(false) }
    val commentButtonFocusRequester = remember { FocusRequester() }

    var lastPlayedCid by remember { mutableLongStateOf(0) }
    var lastPlayedTime by remember { mutableIntStateOf(0) }

    var tip by remember { mutableStateOf("Loading") }
    var showUGCVideoInfo by remember { mutableStateOf(Prefs.showUGCVideoInfo) }
    var fromSeason by remember { mutableStateOf(false) }
    var fromPlayer by remember { mutableStateOf(false) }
    var forceShowDetail by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var proxyArea by remember { mutableStateOf(ProxyArea.MainLand) }
    var intentAid by remember { mutableLongStateOf(0L) }
    var intentCid by remember { mutableLongStateOf(0L) }
    var intentPlayed by remember { mutableLongStateOf(0L) }

    // 首次详情加载被风控拦截时置为 true，验证通过后 VM 重试 loadDetail 时补跑收尾与自动起播
    var pendingDetailPostLoad by remember { mutableStateOf(false) }

    val containsVerticalScreenVideo by remember {
        derivedStateOf {
            videoDetailViewModel.videoDetail?.pages?.any { it.dimension.isVertical } ?: false
        }
    }

    // subscribe shared action state by aid
    val aid = videoDetailViewModel.videoDetail?.aid ?: 0L
    val sharedActionStateFlow = remember(aid) { getStateFlow(aid, Prefs.uid) }
    val sharedState by sharedActionStateFlow.collectAsState()

    val setHistory = {
        logger.info { "play history: ${videoDetailViewModel.videoDetail?.history}" }
        lastPlayedCid = videoDetailViewModel.videoDetail?.history?.lastPlayedCid ?: 0
        lastPlayedTime = videoDetailViewModel.videoDetail?.history?.progress ?: 0
    }

    val updateHistory = {
        screenScope.launch(Dispatchers.IO) {
            runCatching {
                videoDetailViewModel.loadDetailOnlyUpdateHistory(videoDetailViewModel.videoDetail!!.aid)
            }
            withContext(Dispatchers.Main) {
                setHistory()
            }
        }
    }


    val updateFollowingState: () -> Unit = {
        screenScope.launch(Dispatchers.IO) {
            val userMid = videoDetailViewModel.videoDetail?.author?.mid ?: -1
            logger.fInfo { "Checking is following user $userMid" }
            val result = FollowStateManager.ensureFollowState(userMid)
            logger.fInfo { "Following user result: $result" }
            withContext(Dispatchers.Main) {
                showFollowButton = result != null
                if (result != null) {
                    isFollowing = result
                }
            }
        }
    }

    val addFollow: (afterModify: (success: Boolean) -> Unit) -> Unit = { afterModify ->
        screenScope.launch(Dispatchers.IO) {
            val userMid = videoDetailViewModel.videoDetail?.author?.mid ?: -1
            logger.fInfo { "Add follow to user $userMid" }
            val success = userRepository.followUser(
                mid = userMid,
                preferApiType = Prefs.apiType
            )
            logger.fInfo { "Add follow result: $success" }
            // 更新关注状态，并把新关注的 UP 同步进已关注列表缓存
            if (success) {
                val author = videoDetailViewModel.videoDetail?.author
                FollowStateManager.applyFollowChange(
                    mid = userMid,
                    isFollowing = true,
                    up = author?.let { FollowedUp(it.mid, it.name, it.face, "") }
                )
            }
            afterModify(success)
        }
    }

    val delFollow: (afterModify: (success: Boolean) -> Unit) -> Unit = { afterModify ->
        screenScope.launch(Dispatchers.IO) {
            val userMid = videoDetailViewModel.videoDetail?.author?.mid ?: -1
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

    val updateVideoFavoriteData: (List<Long>) -> Unit = { folderIds ->
        screenScope.launch {
            val success =
                VideoUserActionManager.updateVideoFavoriteFolders(aid, folderIds, Prefs.uid)
            if (!success) {
                "收藏操作失败！此收藏夹收藏数量已达上限（1000）".toast(context)
            }
        }
    }

    val addVideoToDefaultFavoriteFolder: () -> Unit = {
        screenScope.launch {
            val success = VideoUserActionManager.addToDefaultFavoriteFolder(aid, Prefs.uid)
            if (!success) {
                "添加收藏失败！默认收藏夹不存在？".toast(context)
            }
        }
    }

    val updateVideoUserActionData: suspend () -> Unit = {
        // 详情加载后用统一的 ensureStateLoaded 拉取点赞/收藏/投币状态与收藏夹归属
        val configAid = videoDetailViewModel.videoDetail?.aid ?: 0L
        VideoUserActionManager.ensureStateLoaded(configAid, Prefs.uid)
    }

    val updateUgcSeasonSectionVideoList: (Int) -> Unit = { sectionIndex ->
        val partVideoList = mutableListOf<VideoListItem>()
        val sectionTitle =
            videoDetailViewModel.videoDetail!!.ugcSeason!!.sections[sectionIndex]?.title ?: ""
        videoDetailViewModel.videoDetail!!.ugcSeason!!.sections[sectionIndex].episodes.mapIndexed { epIndex, episode ->
            if (episode.pages.size == 1) {
                episode.pages.mapIndexed { pageInd, videoPage ->
                    partVideoList.add(
                        VideoListUgcEpisode(
                            aid = episode.aid,
                            cid = videoPage.cid,
                            epid = episode.epid,
                            title = if (sectionTitle == "正片") episode.title else sectionTitle,
                            partTitle = if (sectionTitle == "正片") "" else episode.title,
                            index = epIndex,
                            cover = episode.cover,
                            duration = episode.duration,
                            pubDate = episode.pubDate,
                        )
                    )
                }
            } else {
                partVideoList.add(
                    VideoListUgcEpisodeTitle(
                        title = episode.title,
                        index = epIndex,
                    )
                )
                episode.pages.mapIndexed { pageIndex, videoPage ->
                    partVideoList.add(
                        VideoListPart(
                            aid = episode.aid,
                            cid = videoPage.cid,
                            title = episode.title,
                            partTitle = videoPage.title,
                            index = pageIndex,
                            cover = videoPage.cover.ifBlank { episode.cover },
                            duration = videoPage.duration,
                            pubDate = episode.pubDate,
                        )
                    )
                }
            }
        }
        videoInfoRepository.videoList.clear()
        videoInfoRepository.videoList.addAll(partVideoList)
    }


    suspend fun addVideoLike(): Boolean {
        val configAid = videoDetailViewModel.videoDetail?.aid ?: 0L
        return VideoUserActionManager.addLike(configAid, Prefs.uid)
    }

    suspend fun delVideoLike(): Boolean {
        val configAid = videoDetailViewModel.videoDetail?.aid ?: 0L
        return VideoUserActionManager.delLike(configAid, Prefs.uid)
    }


    suspend fun addVideoCoin(): Boolean {
        val configAid = videoDetailViewModel.videoDetail?.aid ?: 0L
        return VideoUserActionManager.addCoin(configAid, Prefs.uid)
    }

    // 详情加载成功后应做的事：同步用户操作/历史/仓库数据，并按设置自动起播。
    // 抽成可复用逻辑，使首次加载与风控验证通过后的重试都能走同一套流程。
    val onVideoDetailLoaded: suspend () -> Unit = onLoaded@{
        val detail = videoDetailViewModel.videoDetail ?: return@onLoaded

        // PGC 跳转由下面 LaunchedEffect 统一处理；这里先拦住自动起播，
        // 否则关掉「显示视频详情」时会直接用 UGC 播放器起播，回不到 PGC
        if (!fromSeason && detail.redirectToEp && (detail.epid ?: 0) > 0) return@onLoaded

        updateVideoUserActionData()
        withContext(Dispatchers.Main) {
            setHistory()
        }

        videoInfoRepository.relatedVideos.clear()
        videoInfoRepository.description = detail.description
        videoInfoRepository.tags = detail.tags
        if (!fromSeason) {
            if (Prefs.isLogin) updateFollowingState()

            videoInfoRepository.relatedVideos.addAll(
                videoDetailViewModel.relatedVideos.subList(
                    0,
                    videoDetailViewModel.relatedVideos.size))
        }
        // 从播放器推荐视频打开时 fromPlayer=true 并显示loading。300m后 fromPlayer改成false，此后从播放器返回详情页，正常显示详情内容
        //如果是从剧集跳转过来的或设置不显示视频详情，就直接播放 P1
        // forceShowDetail 时强制显示详情页，用于播放器控制条"详情"按钮
        if (forceShowDetail || !(fromSeason || !showUGCVideoInfo || fromPlayer)) return@onLoaded

        val shouldFinishAfterAutoLaunch = fromPlayer && !Prefs.videoInfoHistoryIncludeFromPlayer
        val detailHistoryCid = detail.history.lastPlayedCid
        val targetPage = detail.pages.firstOrNull { it.cid == intentCid }
            ?: detail.pages.firstOrNull { it.cid == detailHistoryCid }
            ?: detail.pages.firstOrNull()
            ?: return@onLoaded
        val targetCid = targetPage.cid
        val targetPlayed = when {
            targetCid == detailHistoryCid && detail.history.progress > 0 -> detail.history.progress * 1000
            targetCid == intentCid && intentPlayed > 0 -> intentPlayed.toInt()
            else -> 0
        }

        if (detail.ugcSeason !== null) {
            val sectionIndex = detail.ugcSeason!!.sections.indexOfFirst { section ->
                section.episodes.any { it.cid == targetCid || it.pages.any { it.cid == targetCid } }
            }
            if (sectionIndex >= 0) updateUgcSeasonSectionVideoList(sectionIndex)
        }

        // 检查Activity是否已经finish，如果已关闭则不启动播放器
        if (!context.isFinishing && !context.isDestroyed) {
            launchPlayerActivity(
                context = context,
                avid = detail.aid,
                cid = targetCid,
                title = detail.title,
                partTitle = targetPage.title,
                played = targetPlayed,
                fromSeason = fromSeason,
                isVerticalVideo = targetPage.dimension.isVertical,
                playerIconIdle = detail.playerIcon?.idle ?: "",
                playerIconMoving = detail.playerIcon?.moving ?: "",
                play = detail.stat.view,
                danmaku = detail.stat.danmaku,
                like = detail.stat.like,
                coin = detail.stat.coin,
                favorite = detail.stat.favorite,
                upName = detail.author.name,
                upId = detail.author.mid,
                upFace = detail.author.face,
                pubTime = detail.publishDate.formatPubTimeString()
            )
        }
        if (shouldFinishAfterAutoLaunch) {
            context.finish()
        } else if (fromPlayer) {
            // 清除标记, 以便从播放器返回过来的可以进入详情页
            scope.launch {
                delay(1200)
                fromPlayer = false
                intent.removeExtra("fromPlayer")
                if (!showUGCVideoInfo) {
                    context.finish()
                }
            }
        }
        if (!fromPlayer) {
            context.finish()
        }
    }

    LaunchedEffect(Unit) {
        if (intent.hasExtra("aid")) {
            val aid = intent.getLongExtra("aid", 170001)
            intentAid = aid
            intentCid = intent.getLongExtra("cid", 0)
            intentPlayed = intent.getLongExtra("played", 0)
            fromSeason = intent.getBooleanExtra("fromSeason", false)
            fromPlayer = intent.getBooleanExtra("fromPlayer", false)
            forceShowDetail = intent.getBooleanExtra("forceShowDetail", false)
            proxyArea = ProxyArea.entries[intent.getIntExtra("proxy_area", 0)]
            //获取视频信息
            screenScope.launch(Dispatchers.IO) {
                if (proxyArea != ProxyArea.MainLand) {
                    runCatching {
                        val seasonId = BiliPlusHttpApi.getSeasonIdByAvid(aid)
                        logger.info { "Get season id from biliplus: $seasonId" }
                        seasonId?.let {
                            logger.fInfo { "Redirect to season $seasonId" }
                            SeasonInfoActivity.actionStart(
                                context = context,
                                seasonId = seasonId,
                                proxyArea = proxyArea
                            )
                            context.finish()
                        }
                    }.onFailure {
                        logger.fWarn { "Redirect failed: ${it.stackTraceToString()}" }
                    }
                }

                runCatching {
                    // 风控验证由本屏幕组合的弹窗负责，ViewModel 只发布待验证凭证
                    videoDetailViewModel.loadDetail(aid, fromSeason)
                    // 首次加载被风控拦截时 loadDetail 会静默返回并弹出验证弹窗，
                    // videoDetail 仍为 null，此时不能继续，收尾与自动起播由验证通过后的重试补跑
                    if (videoDetailViewModel.videoDetail == null) {
                        pendingDetailPostLoad = true
                        return@runCatching
                    }
                    pendingDetailPostLoad = false
                    onVideoDetailLoaded()
                }.onFailure {
                    val errorMessage = it.localizedMessage
                    val isVideoNotFound = when (Prefs.apiType) {
                        ApiType.Web -> errorMessage == "啥都木有"
                        ApiType.App -> errorMessage == "访问权限不足"
                    }

                    logger.fInfo { "Get video info failed: ${it.stackTraceToString()}" }
                    if (!isVideoNotFound || !Prefs.enableProxy) {
                        withContext(Dispatchers.Main) {
                            tip = it.localizedMessage ?: "未知错误"
                        }
                        return@onFailure
                    }
                    withContext(Dispatchers.Main) {
                        videoDetailViewModel.state = VideoInfoState.Loading
                    }

                    logger.fInfo { "Trying get video info through proxy server" }
                    runCatching {
                        val seasonId = BiliPlusHttpApi.getSeasonIdByAvid(aid)
                        logger.info { "Get season id from biliplus: $seasonId" }
                        seasonId?.let {
                            logger.fInfo { "Redirect to season $seasonId" }
                            SeasonInfoActivity.actionStart(
                                context = context,
                                seasonId = seasonId,
                                proxyArea = ProxyArea.HongKong
                            )
                            context.finish()
                        } ?: let {
                            withContext(Dispatchers.Main) {
                                tip = "视频不存在"
                                videoDetailViewModel.state = VideoInfoState.Error
                            }
                        }
                    }.onFailure { e ->
                        logger.fWarn { "Redirect failed: ${e.stackTraceToString()}" }
                        withContext(Dispatchers.Main) {
                            tip = e.localizedMessage ?: "未知错误"
                            videoDetailViewModel.state = VideoInfoState.Error
                        }
                    }
                }
            }
        }
    }

    // 首次加载被风控拦截后，VM 在验证通过时会重试 loadDetail；
    // 这里在 state 变为 Success 时补跑被中断的收尾与自动起播
    LaunchedEffect(videoDetailViewModel.state) {
        if (!pendingDetailPostLoad) return@LaunchedEffect
        when (videoDetailViewModel.state) {
            VideoInfoState.Success -> {
                pendingDetailPostLoad = false
                onVideoDetailLoaded()
            }

            VideoInfoState.Error -> pendingDetailPostLoad = false
            else -> {}
        }
    }

    LaunchedEffect(videoDetailViewModel.videoDetail) {
        // 从剧集页跳回来的不需要再跳；PGC 跳转不受「显示视频详情」开关影响
        if (fromSeason) return@LaunchedEffect
        videoDetailViewModel.videoDetail?.let {
            val epId = it.epid?.takeIf { id -> id > 0 }
            if (it.redirectToEp && epId != null) {
                runCatching {
                    if (fromPlayer) {
                        // 从播放器合集列表点击「UGC 壳、实为 PGC」的稿件时直接起播对应剧集
                        logger.fInfo { "Redirect to ep $epId and play directly" }
                        launchPlayerActivity(
                            context = context,
                            avid = it.aid,
                            cid = it.cid,
                            title = it.title,
                            partTitle = "",
                            played = 0,
                            fromSeason = false,
                            epid = epId,
                            proxyArea = proxyArea,
                            playerIconIdle = it.playerIcon?.idle ?: "",
                            playerIconMoving = it.playerIcon?.moving ?: "",
                            play = it.stat.view,
                            danmaku = it.stat.danmaku,
                            like = it.stat.like,
                            coin = it.stat.coin,
                            favorite = it.stat.favorite,
                            upName = it.author.name,
                            upId = it.author.mid,
                            upFace = it.author.face,
                            pubTime = it.publishDate.formatPubTimeString()
                        )
                    } else {
                        logger.fInfo { "Redirect to ep $epId" }
                        SeasonInfoActivity.actionStart(
                            context = context,
                            epId = epId,
                            proxyArea = proxyArea
                        )
                    }
                    context.finish()
                }.onFailure {
                    logger.fWarn { "Redirect failed: ${it.stackTraceToString()}" }
                }
            } else {
                logger.fInfo { "No redirection required" }
                defaultFocusRequester.requestFocus(scope)
            }
        }
    }

    // 确保页面显示时封面获得焦点
    LaunchedEffect(videoDetailViewModel.videoDetail, fromSeason, showUGCVideoInfo, fromPlayer, forceShowDetail) {
        if (videoDetailViewModel.videoDetail != null &&
            !videoDetailViewModel.videoDetail!!.redirectToEp &&
            !fromSeason &&
            (showUGCVideoInfo || forceShowDetail) &&
            !(fromPlayer && !forceShowDetail)
        ) {
            // 延迟一小段时间确保UI完全渲染
            delay(300)
            defaultFocusRequester.requestFocus(scope)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                paused = true
            } else if (event == Lifecycle.Event.ON_RESUME) {
                // 如果 pause==true 那可能是从播放页返回回来的，此时更新历史记录
                if (paused) updateHistory()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (videoDetailViewModel.videoDetail == null || videoDetailViewModel.videoDetail?.redirectToEp == true || fromSeason || (!showUGCVideoInfo && !forceShowDetail) || (fromPlayer && !forceShowDetail)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .ifElse(!showUGCVideoInfo, Modifier.background(Color.Black)),
            contentAlignment = Alignment.Center
        ) {
            if (tip == "Loading") {
                LoadingTip()
            } else {
                TvText(
                    text = tip,
                    fontSize = 20.sp
                )
            }
        }
    } else {
        Scaffold(
            modifier = modifier
        ) { innerPadding ->
            Box(
                Modifier.padding(innerPadding)
            ) {
                val bgLoaded = remember { mutableStateOf(false) }
                val animatedAlpha by animateFloatAsState(
                    targetValue = if (bgLoaded.value) 0.6f else 0f,
                    animationSpec = tween(durationMillis = 300)
                )
                val coverUrl = videoDetailViewModel.videoDetail?.cover
                val context = LocalContext.current
                val bgImageRequest = remember(coverUrl) {
                    coverUrl?.let { url ->
                        ImageRequest.Builder(context)
                            .data(url.resizedImageUrl(ImageSize.SmallVideoCardCover))
                            .transformations(BlurTransformation(context, 16f, 4f))
                            .build()
                    }
                }
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = bgImageRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = animatedAlpha,
                    onSuccess = { bgLoaded.value = true },
                    onError = { bgLoaded.value = false }
                )

                LazyColumn(
                    modifier = Modifier
                        .onKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown) {
                                when (event.key) {
                                    Key.DirectionUp -> {
                                        scope.launch {
                                            lazyListState.animateScrollBy(-200f)
                                        }
                                    }
                                    Key.DirectionDown -> {
                                        scope.launch {
                                            lazyListState.animateScrollBy(200f)
                                        }
                                    }
                                }
                            }
                            return@onKeyEvent false
                        },
                    state = lazyListState,
                    contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (containsVerticalScreenVideo) {
                                ArgueTip(text = stringResource(R.string.video_info_argue_tip_vertical_screen))
                            }
                            if (videoDetailViewModel.videoDetail?.argueTip != null) {
                                ArgueTip(text = videoDetailViewModel.videoDetail!!.argueTip!!)
                            }
                        }
                    }
                    item {
                        VideoInfoData(
                            defaultFocusRequester = defaultFocusRequester,
                            videoDetail = videoDetailViewModel.videoDetail!!,
                            showFollowButton = showFollowButton,
                            isFollowing = isFollowing,
                            tags = videoDetailViewModel.videoDetail!!.tags,
                            isFavorite = sharedState.favorited,
                            favoriteFolderIds = sharedState.favoriteFolderIds,
                            onClickCover = {
                                logger.fInfo { "Click video cover" }
                                val detail = videoDetailViewModel.videoDetail!!
                                val pages = detail.pages
                                val playPage = pages.firstOrNull { it.cid == intentCid }
                                    ?: pages.firstOrNull { it.cid == lastPlayedCid }
                                    ?: pages.first()
                                var title = ""
                                var partTitle = ""
                                //set video list
                                if (detail.ugcSeason != null) {
                                    // 合集
                                    if (detail.ugcSeason!!.sections.size == 1) {
                                        // 只有一个分组
                                        updateUgcSeasonSectionVideoList(0)
                                    } else {
                                        // 多个组，找默认播放哪个组的
                                        val cid = playPage.cid
                                        val sectionIndex =
                                            detail.ugcSeason!!.sections
                                                .indexOfFirst { section -> section.episodes.any { it.cid == cid || it.pages.any { it.cid == cid } } }
                                        val section =
                                            detail.ugcSeason!!.sections.getOrNull(sectionIndex)
                                        val episode = section?.episodes?.firstOrNull {
                                            it.cid == cid || it.pages.any { page -> page.cid == cid }
                                        }
                                        title =
                                            if (section?.title == "正片") episode?.title ?: "" else section?.title
                                                ?: ""
                                        partTitle =
                                            if (section?.title == "正片") "" else episode?.title ?: ""
                                        if (sectionIndex >= 0) updateUgcSeasonSectionVideoList(sectionIndex)
                                    }
                                } else {
                                    // 分 p
                                    val partVideoList =
                                        pages.mapIndexed { index, videoPage ->
                                            VideoListPart(
                                                aid = detail.aid,
                                                cid = videoPage.cid,
                                                title = detail.title,
                                                partTitle = if (pages.size == 1) "" else videoPage.title,
                                                index = index,
                                                cover = if (pages.size <= 1) {
                                                    detail.cover
                                                } else {
                                                    videoPage.cover.ifBlank { detail.cover }
                                                },
                                                duration = videoPage.duration,
                                                pubDate = detail.publishDate.time / 1000L,
                                            )
                                        }
                                    videoInfoRepository.videoList.clear()
                                    videoInfoRepository.videoList.addAll(partVideoList)
                                }

                                val played = when {
                                    playPage.cid == lastPlayedCid && lastPlayedTime > 0 -> lastPlayedTime * 1000
                                    playPage.cid == intentCid && intentPlayed > 0 -> intentPlayed.toInt()
                                    else -> 0
                                }

                                launchPlayerActivity(
                                    context = context,
                                    avid = detail.aid,
                                    cid = playPage.cid,
                                    title = if (title.isNotEmpty()) title else detail.title,
                                    partTitle = if (partTitle.isNotEmpty()) partTitle else if (pages.size == 1) "" else playPage.title,
                                    played = played,
                                    fromSeason = false,
                                    isVerticalVideo = playPage.dimension.isVertical,
                                    playerIconIdle = detail.playerIcon?.idle
                                        ?: "",
                                    playerIconMoving = detail.playerIcon?.moving
                                        ?: "",
                                    play = detail.stat.view,
                                    danmaku = detail.stat.danmaku,
                                    like = detail.stat.like,
                                    coin = detail.stat.coin,
                                    favorite = detail.stat.favorite,
                                    upName = detail.author.name,
                                    upId = detail.author.mid,
                                    upFace = detail.author.face,
                                    pubTime = detail.publishDate.formatPubTimeString()
                                )
                            },
                            onClickUp = {
                                UpInfoActivity.actionStart(
                                    context,
                                    mid = videoDetailViewModel.videoDetail!!.author.mid,
                                    name = videoDetailViewModel.videoDetail!!.author.name,
                                    face = videoDetailViewModel.videoDetail!!.author.face
                                )
                            },
                            onAddFollow = {
                                addFollow { success ->
                                    screenScope.launch(Dispatchers.Main) {
                                        if (success) {
                                            "关注成功".toast(context)
                                        } else {
                                            "关注失败".toast(context)
                                        }
                                    }
                                }
                            },
                            onDelFollow = {
                                delFollow { success ->
                                    screenScope.launch(Dispatchers.Main) {
                                        if (success) {
                                            "已取消关注".toast(context)
                                        } else {
                                            "取消关注失败".toast(context)
                                        }
                                    }
                                }
                            },
                            onClickTip = { tag ->
                                TagActivity.actionStart(
                                    context = context,
                                    tagId = tag.id,
                                    tagName = tag.name
                                )
                            },
                            onAddToDefaultFavoriteFolder = {
                                addVideoToDefaultFavoriteFolder()
                                "已添加到默认收藏夹".toast(context)
                            },
                            onUpdateFavoriteFolders = {
                                updateVideoFavoriteData(it)
                                if (it.isNotEmpty()) {
                                    "收藏成功".toast(context)
                                } else {
                                    "已取消收藏".toast(context)
                                }
                            },
                            isLike = sharedState.liked,
                            onAddLike = {
                                screenScope.launch {
                                    if (!sharedState.liked) {
                                        if (addVideoLike()) {
                                            "点赞成功".toast(context)
                                        } else {
                                            "点赞失败".toast(context)
                                        }
                                    }
                                }
                            },
                            onDelLike = {
                                screenScope.launch {
                                    if (sharedState.liked) {
                                        if (delVideoLike()) {
                                            "已取消点赞".toast(context)
                                        } else {
                                            "取消点赞失败".toast(context)
                                        }
                                    }
                                }
                            },
                            isCoin = sharedState.coin,
                            onAddCoin = {
                                screenScope.launch {
                                    if (!sharedState.coin) {
                                        if (addVideoCoin()) {
                                            "投币成功".toast(context)
                                        } else {
                                            "投币失败".toast(context)
                                        }
                                    }
                                }
                            },
                            onShowDescription = {
                                showDescriptionDialog = true
                            },
                            onShowComment = {
                                showCommentPanel = true
                            },
                            commentButtonFocusRequester = commentButtonFocusRequester
                        )
                    }
                    if (videoDetailViewModel.videoDetail?.interactiveNodes?.isNotEmpty() == true) {
                        item {
                            val interactivePages = remember(
                                videoDetailViewModel.videoDetail?.interactiveNodes,
                                videoDetailViewModel.videoDetail?.pages
                            ) {
                                val fallbackDimension = videoDetailViewModel.videoDetail?.pages?.firstOrNull()?.dimension
                                    ?: Dimension(0, 0)
                                videoDetailViewModel.videoDetail?.interactiveNodes
                                    ?.mapIndexed { index, node ->
                                        VideoPage(
                                            cid = node.cid,
                                            index = index + 1,
                                            title = node.title.ifBlank { "未命名分支" },
                                            duration = 0,
                                            dimension = fallbackDimension
                                        )
                                    }
                                    ?: emptyList()
                            }
                            VideoPartRow(
                                pages = interactivePages,
                                lastPlayedCid = lastPlayedCid,
                                lastPlayedTime = lastPlayedTime,
                                enablePartListDialog = interactivePages.size > 5,
                                titleText = "互动分支",
                                dialogTitle = "互动分支列表",
                                onClick = { cid ->
                                    val videoDetail = videoDetailViewModel.videoDetail ?: return@VideoPartRow
                                    val selectedNode = videoDetail.interactiveNodes.firstOrNull { it.cid == cid }
                                    logger.fInfo { "Click interactive branch: [av:${videoDetail.aid}, bv:${videoDetail.bvid}, cid:$cid]" }
                                    launchPlayerActivity(
                                        context = context,
                                        avid = videoDetail.aid,
                                        cid = cid,
                                        title = videoDetail.title,
                                        partTitle = interactivePages.find { it.cid == cid }?.title.orEmpty(),
                                        played = if (cid == lastPlayedCid) {
                                            lastPlayedTime * 1000
                                        } else {
                                            selectedNode?.startPos?.times(1000) ?: 0
                                        },
                                        fromSeason = false,
                                        isVerticalVideo = videoDetail.pages.firstOrNull { it.cid == cid }?.dimension?.isVertical
                                            ?: videoDetail.pages.firstOrNull()?.dimension?.isVertical
                                            ?: false,
                                        playerIconIdle = videoDetail.playerIcon?.idle ?: "",
                                        playerIconMoving = videoDetail.playerIcon?.moving ?: "",
                                        play = videoDetail.stat.view,
                                        danmaku = videoDetail.stat.danmaku,
                                        like = videoDetail.stat.like,
                                        coin = videoDetail.stat.coin,
                                        favorite = videoDetail.stat.favorite,
                                        upName = videoDetail.author.name,
                                        upId = videoDetail.author.mid,
                                        upFace = videoDetail.author.face,
                                        pubTime = videoDetail.publishDate.formatPubTimeString()
                                    )
                                }
                            )
                        }
                    }
                    if (videoDetailViewModel.videoDetail?.ugcSeason == null) {
                        item {
                            VideoPartRow(
                                pages = videoDetailViewModel.videoDetail?.pages ?: emptyList(),
                                lastPlayedCid = lastPlayedCid,
                                lastPlayedTime = lastPlayedTime,
                                enablePartListDialog =
                                    (videoDetailViewModel.videoDetail?.pages?.size ?: 0) > 5,
                                onClick = { cid ->
                                    logger.fInfo { "Click video part: [av:${videoDetailViewModel.videoDetail?.aid}, bv:${videoDetailViewModel.videoDetail?.bvid}, cid:$cid]" }
                                    launchPlayerActivity(
                                        context = context,
                                        avid = videoDetailViewModel.videoDetail!!.aid,
                                        cid = cid,
                                        title = videoDetailViewModel.videoDetail!!.title,
                                        partTitle = videoDetailViewModel.videoDetail!!.pages.find { it.cid == cid }!!.title,
                                        played = if (cid == lastPlayedCid) lastPlayedTime * 1000 else 0,
                                        fromSeason = false,
                                        isVerticalVideo = videoDetailViewModel.videoDetail!!.pages.find { it.cid == cid }!!.dimension.isVertical,
                                        playerIconIdle = videoDetailViewModel.videoDetail!!.playerIcon?.idle
                                            ?: "",
                                        playerIconMoving = videoDetailViewModel.videoDetail!!.playerIcon?.moving
                                            ?: "",
                                        play = videoDetailViewModel.videoDetail!!.stat.view,
                                        danmaku = videoDetailViewModel.videoDetail!!.stat.danmaku,
                                        like = videoDetailViewModel.videoDetail!!.stat.like,
                                        coin = videoDetailViewModel.videoDetail!!.stat.coin,
                                        favorite = videoDetailViewModel.videoDetail!!.stat.favorite,
                                        upName = videoDetailViewModel.videoDetail!!.author.name,
                                        upId = videoDetailViewModel.videoDetail!!.author.mid,
                                        upFace = videoDetailViewModel.videoDetail!!.author.face,
                                        pubTime = videoDetailViewModel.videoDetail!!.publishDate.formatPubTimeString()
                                    )
                                }
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = videoDetailViewModel.videoDetail?.ugcSeason!!.sections,
                            key = { index, section -> "$index-section-${section.title}-${section.episodes.firstOrNull()?.aid ?: index}-${section.episodes.firstOrNull()?.cid ?: 0}" }
                        ) { index, section ->
                            VideoUgcSeasonRow(
                                title = section.title,
                                episodes = section.episodes,
                                lastPlayedCid = lastPlayedCid,
                                lastPlayedTime = lastPlayedTime,
                                intentAid = intentAid,
                                enableUgcListDialog = section.episodes.size > 5,
                                onClickEp = { aid, cid ->
                                    logger.fInfo { "Click ugc season episode: [av:${videoDetailViewModel.videoDetail?.aid}, bv:${videoDetailViewModel.videoDetail?.bvid}, cid:$cid]" }
                                    updateUgcSeasonSectionVideoList(index)
                                    val sectionTitle =
                                        videoDetailViewModel.videoDetail?.ugcSeason?.sections?.getOrNull(
                                            index
                                        )?.title
                                    val episode = section.episodes.find { it.cid == cid }
                                    launchPlayerActivity(
                                        context = context,
                                        avid = aid,
                                        cid = cid,
                                        title = if (sectionTitle == "正片") episode!!.title else sectionTitle
                                            ?: videoDetailViewModel.videoDetail?.ugcSeason?.title
                                            ?: "",
                                        partTitle = if (sectionTitle == "正片") if (episode!!.pages.size > 1) episode.pages.first().title else "" else episode!!.title,
                                        played = if (cid == lastPlayedCid) lastPlayedTime * 1000 else 0,
                                        fromSeason = false,
                                        epid = episode?.epid,
                                        isVerticalVideo = if (sectionTitle == "正片" && episode!!.pages.size > 1) episode.pages.first().dimension.isVertical else videoDetailViewModel.videoDetail!!.pages.first().dimension.isVertical,
                                        playerIconIdle = videoDetailViewModel.videoDetail!!.playerIcon?.idle
                                            ?: "",
                                        playerIconMoving = videoDetailViewModel.videoDetail!!.playerIcon?.moving
                                            ?: "",
                                        play = videoDetailViewModel.videoDetail!!.stat.view,
                                        danmaku = videoDetailViewModel.videoDetail!!.stat.danmaku,
                                        like = videoDetailViewModel.videoDetail!!.stat.like,
                                        coin = videoDetailViewModel.videoDetail!!.stat.coin,
                                        favorite = videoDetailViewModel.videoDetail!!.stat.favorite,
                                        upName = videoDetailViewModel.videoDetail!!.author.name,
                                        upId = videoDetailViewModel.videoDetail!!.author.mid,
                                        upFace = videoDetailViewModel.videoDetail!!.author.face,
                                        pubTime = videoDetailViewModel.videoDetail!!.publishDate.formatPubTimeString()
                                    )
                                },
                                onClickEpPart = { episode, cid ->
                                    logger.fInfo { "Click ugc season episode part: [av:${videoDetailViewModel.videoDetail?.aid}, bv:${videoDetailViewModel.videoDetail?.bvid}, cid:$cid]" }
                                    val sectionTitle =
                                        videoDetailViewModel.videoDetail?.ugcSeason?.sections?.getOrNull(
                                            index
                                        )?.title
                                    launchPlayerActivity(
                                        context = context,
                                        avid = episode.aid,
                                        cid = cid,
                                        title = if (!sectionTitle.isNullOrEmpty()) episode.title else videoDetailViewModel.videoDetail!!.title,
                                        partTitle = episode.pages.find { it.cid == cid }!!.title,
                                        played = if (cid == lastPlayedCid) lastPlayedTime * 1000 else 0,
                                        fromSeason = false,
                                        isVerticalVideo = if (!sectionTitle.isNullOrEmpty()) episode.pages.find { it.cid == cid }!!.dimension.isVertical else videoDetailViewModel.videoDetail!!.pages.find { it.cid == cid }!!.dimension.isVertical,
                                        playerIconIdle = videoDetailViewModel.videoDetail!!.playerIcon?.idle
                                            ?: "",
                                        playerIconMoving = videoDetailViewModel.videoDetail!!.playerIcon?.moving
                                            ?: "",
                                        play = videoDetailViewModel.videoDetail!!.stat.view,
                                        danmaku = videoDetailViewModel.videoDetail!!.stat.danmaku,
                                        like = videoDetailViewModel.videoDetail!!.stat.like,
                                        coin = videoDetailViewModel.videoDetail!!.stat.coin,
                                        favorite = videoDetailViewModel.videoDetail!!.stat.favorite,
                                        upName = videoDetailViewModel.videoDetail!!.author.name,
                                        upId = videoDetailViewModel.videoDetail!!.author.mid,
                                        upFace = videoDetailViewModel.videoDetail!!.author.face,
                                        pubTime = videoDetailViewModel.videoDetail!!.publishDate.formatPubTimeString()
                                    )
                                }
                            )
                        }
                    }
                    if (videoDetailViewModel.relatedVideos.isNotEmpty()) {
                        item {
                            VideosRow(
                                header = stringResource(R.string.video_info_related_video_title),
                                videos = videoDetailViewModel.relatedVideos,
                                showMore = {},
                                onOpenSeasonInfo = { videoData ->
                                    SeasonInfoActivity.actionStart(
                                        context = context,
                                        epId = videoData.epId!!,
                                        proxyArea = ProxyArea.checkProxyArea(videoData.title)
                                    )
                                },
                                onOpenVideoInfo = { videoData ->
                                    VideoInfoActivity.actionStart(context, videoData.avid)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    VideoDescriptionDialog(
        show = showDescriptionDialog,
        onHideDialog = { showDescriptionDialog = false },
        description = videoDetailViewModel.videoDetail?.description ?: ""
    )

    // 计算评论面板的初始 episode id（用于 UGC 合集）
    val commentInitialEpisodeId = remember(lastPlayedCid, intentAid, videoDetailViewModel.videoDetail?.ugcSeason) {
        val sections = videoDetailViewModel.videoDetail?.ugcSeason?.sections ?: return@remember -1
        val allEpisodes = sections.flatMap { it.episodes }

        // 优先使用历史记录对应的 episode
        if (lastPlayedCid != 0L) {
            allEpisodes.find { ep ->
                ep.cid == lastPlayedCid || ep.pages.any { it.cid == lastPlayedCid }
            }?.id?.let { return@remember it }
        }

        // 没有历史记录时，使用与 intentAid 匹配的 episode
        if (intentAid != 0L) {
            allEpisodes.find { it.aid == intentAid }?.id?.let { return@remember it }
        }

        -1
    }

    CommentPanel(
        show = showCommentPanel,
        oid = videoDetailViewModel.videoDetail?.aid ?: 0L,
        onHide = { showCommentPanel = false },
        sections = videoDetailViewModel.videoDetail?.ugcSeason?.sections ?: emptyList(),
        initialEpisodeId = commentInitialEpisodeId
    )

    // 浮层关闭后，焦点返回评论按钮
    LaunchedEffect(showCommentPanel) {
        if (!showCommentPanel) {
            commentButtonFocusRequester.requestFocus()
        }
    }

    // 风控验证弹窗（TV 遥控器十字光标 + 内嵌 B 站官方风控 SDK）：有凭证就弹，用哪种验证由本屏幕决定
    videoDetailViewModel.riskCaptchaVoucher?.let { voucher ->
        // WebView 只在首次组合时创建，v_voucher 变化时必须重建，否则用户解的是旧题
        key(voucher) {
            GeetestTvVerifyDialog(
                vVoucher = voucher,
                onVerified = videoDetailViewModel::onRiskCaptchaVerified,
                onFailed = videoDetailViewModel::onRiskCaptchaFailed,
                onDismiss = videoDetailViewModel::onRiskCaptchaCancelled,
            )
        }
    }

    // 详情加载失败（含风控申请失败/取消）时，同步错误信息到 tip
    LaunchedEffect(videoDetailViewModel.state, videoDetailViewModel.errorMessage) {
        if (videoDetailViewModel.state == VideoInfoState.Error && tip == "Loading") {
            tip = videoDetailViewModel.errorMessage ?: "未知错误"
        }
    }
}

@Composable
fun ArgueTip(
    modifier: Modifier = Modifier,
    text: String
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp),
        colors = SurfaceDefaults.colors(
            containerColor = Color.Yellow.copy(alpha = 0.2f),
            contentColor = Color.Yellow
        ),
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = Color.Yellow
            )
            TvText(text = text)
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun VideoInfoData(
    modifier: Modifier = Modifier,
    defaultFocusRequester: FocusRequester,
    videoDetail: VideoDetail,
    showFollowButton: Boolean,
    isFollowing: Boolean,
    tags: List<Tag>,
    isFavorite: Boolean,
    favoriteFolderIds: List<Long> = emptyList(),
    onClickCover: () -> Unit,
    onClickUp: () -> Unit,
    onAddFollow: () -> Unit,
    onDelFollow: () -> Unit,
    onClickTip: (Tag) -> Unit,
    onAddToDefaultFavoriteFolder: () -> Unit,
    onUpdateFavoriteFolders: (List<Long>) -> Unit,
    isLike: Boolean,
    onAddLike: () -> Unit = {},
    onDelLike: () -> Unit = {},
    isCoin: Boolean = false,
    onAddCoin: () -> Unit = {},
    onShowDescription: () -> Unit = {},
    onShowComment: () -> Unit = {},
    commentButtonFocusRequester: FocusRequester
) {
//    val localDensity = LocalDensity.current
//    var heightIs by remember { mutableStateOf(0.dp) }
    val isLogin by remember { mutableStateOf(Prefs.isLogin) }
//    var coverHasFocus by remember { mutableStateOf(false) }
    val videoDuration =
        videoDetail.pages.sumOf { it.duration }.takeIf { videoDetail.pages.isNotEmpty() } ?: 0

    Row(
        modifier = modifier
            .padding(start = 36.dp, end = 36.dp, top = 12.dp, bottom = 18.dp),
    ) {
        Surface(
            modifier = Modifier
                .focusRequester(defaultFocusRequester)
                .width(260.dp)
                .aspectRatio(1.6f)
//                .onGloballyPositioned { coordinates ->
//                    heightIs = with(localDensity) { coordinates.size.height.toDp() }
//                }
//                .onFocusChanged { coverHasFocus = it.hasFocus }
                .padding(4.dp),
            onClick = onClickCover,
            shape = ClickableSurfaceDefaults.shape(
                shape = MaterialTheme.shapes.medium,
            ),
            scale = ClickableSurfaceDefaults.scale(scale = 1f, focusedScale = 1.05f),
            border = ClickableSurfaceDefaults.border(
                focusedBorder = Border(
                    border = BorderStroke(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.border
                    ),
                    shape = MaterialTheme.shapes.medium,
                    inset = 2.dp
                )
            )
        ) {
            AsyncImage(
                modifier = Modifier
                    .fillMaxSize(),
                // model = if (videoDetail.ugcSeason != null) videoDetail.ugcSeason!!.cover else videoDetail.cover,
                model = videoDetail.cover,
                contentDescription = null,
                contentScale = ContentScale.Crop
            )
            val coverBadges = listOfNotNull(
                "互动视频".takeIf { videoDetail.isInteractive },
                when {
                    videoDetail.isChargingArc && videoDetail.chargingArcBadge.isNotBlank() -> "⚡${videoDetail.chargingArcBadge}"
                    videoDetail.isChargingArc -> "⚡充电专属"
                    else -> null
                }
            )
            if (coverBadges.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .padding(6.dp)
                        .align(Alignment.TopEnd),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    coverBadges.forEach { badge ->
                        if (badge == "互动视频") {
                            Row(
                                modifier = Modifier
                                    .background(
                                        color = Color.Black.copy(0.3f),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(vertical = 1.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                TvText(
                                    text = badge,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        } else {
                            TvText(
                                modifier = Modifier
                                    .background(
                                        color = Color.Black.copy(0.3f),
                                        shape = MaterialTheme.shapes.extraSmall
                                    )
                                    .padding(all = 2.dp),
                                text = badge,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 0.dp,
                            bottomStart = 12.dp,
                            bottomEnd = 12.dp
                        )
                    )
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.8f)
                            )
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        modifier = Modifier,
                        painter = painterResource(id = R.drawable.ic_play_count),
                        contentDescription = null,
                        tint = Color.White
                    )
                    TvText(
                        text = with(videoDetail.stat.view) { if (this >= 10000) "${this / 10000}万" else "$this" },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        modifier = Modifier,
                        painter = painterResource(id = R.drawable.ic_danmaku_count),
                        contentDescription = null,
                        tint = Color.White
                    )
                    TvText(
                        text = with(videoDetail.stat.danmaku) { if (this >= 10000) "${this / 10000}万" else "$this" },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                    Spacer(Modifier.weight(1f))
                    TvText(
                        text = (videoDuration * 1000L).formatHourMinSec(),
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(24.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth(),
//                .height(heightIs),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 基本信息
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TvText(
                    text = videoDetail.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    CompositionLocalProvider(
                        LocalTextStyle provides MaterialTheme.typography.labelMedium
                    ) {
                        TvText(text = "${videoDetail.stat.like} 点赞")
                        TvText(text = "·")
                        TvText(text = "${videoDetail.stat.coin} 投币")
                        TvText(text = "·")
                        TvText(text = "${videoDetail.stat.favorite} 收藏")
                        TvText(text = "·")
                        TvText(text = videoDetail.publishDate.formatPubTimeString())
                    }
                }
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(x = (-3).dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    if (isLogin) {
                        item {
                            LikeButton(
                                modifier = Modifier
                                    .height(32.dp), // 设置高度
                                isLike = isLike,
                                onToggleLike = {
                                    if (isLike) {
                                        onDelLike()
                                    } else {
                                        onAddLike()
                                    }
                                }
                            )
                        }
                        item {
                            FavoriteButton(
                                modifier = Modifier
                                    .height(32.dp), // 设置高度
                                isFavorite = isFavorite,
                                favoriteFolderIds = favoriteFolderIds,
                                onAddToDefaultFavoriteFolder = onAddToDefaultFavoriteFolder,
                                onUpdateFavoriteFolders = onUpdateFavoriteFolders
                            )
                        }
                        item {
                            CoinButton(
                                modifier = Modifier
                                    .height(32.dp), // 设置高度
                                isCoin = isCoin,
                                onAddCoin = {
                                    if (!isCoin) {
                                        onAddCoin()
                                    }
                                }
                            )
                        }
                    }
                    item {
                        UpButton(
                            name = videoDetail.author.name,
                            followed = isFollowing,
                            showFollowButton = showFollowButton,
                            onClickUp = onClickUp,
                            onAddFollow = onAddFollow,
                            onDelFollow = onDelFollow
                        )
                    }

                    // 简介按钮
                    if (videoDetail.description.isNotBlank()) {
                        item {
                            Row(
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.small)
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .focusedBorder(MaterialTheme.shapes.small)
                                    .padding(horizontal = 4.dp)
                                    .clickable { onShowDescription() }
                                    .height(30.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TvText(
                                    text = "简介>>",
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // 评论按钮
                    item {
                        Row(
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .background(Color.White.copy(alpha = 0.2f))
                                .focusedBorder(MaterialTheme.shapes.small)
                                .padding(horizontal = 4.dp)
                                .focusRequester(commentButtonFocusRequester)
                                .clickable { onShowComment() }
                                .height(30.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TvText(
                                text = "评论>>",
                                color = Color.White
                            )
                        }
                    }
                }
            }
            // 标签列表
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(x = (-2).dp, y = (-2).dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(
                    items = tags,
                    key = { index, tag -> "$index-tag-${tag.name}" }
                ) { _, tag ->
                    SuggestionChip(onClick = {
                        onClickTip(tag)
                    }) {
                        TvText(text = tag.name)
                    }
                }
            }
        }
    }
}

@Composable
private fun UpButton(
    modifier: Modifier = Modifier,
    name: String,
    followed: Boolean,
    showFollowButton: Boolean = false,
    onClickUp: () -> Unit,
    onAddFollow: () -> Unit,
    onDelFollow: () -> Unit
) {
    val view = LocalView.current
    val isLogin by remember { mutableStateOf(if (!view.isInEditMode) Prefs.isLogin else true) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .background(Color.White.copy(alpha = 0.2f))
                .focusedBorder(MaterialTheme.shapes.small)
                .padding(4.dp)
                .clickable { onClickUp() },
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UpIcon(color = Color.White)
            TvText(text = name, color = Color.White)
        }
        if (isLogin && showFollowButton) {
            Row(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .background(Color.White.copy(alpha = 0.2f))
                    .focusedBorder(MaterialTheme.shapes.small)
                    .padding(horizontal = 4.dp, vertical = 3.dp)
                    .clickable { if (followed) onDelFollow() else onAddFollow() }
                    .animateContentSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (followed) {
                    Icon(
                        imageVector = Icons.Rounded.Done,
                        contentDescription = null,
                        tint = Color.White
                    )
                    TvText(
                        text = stringResource(R.string.video_info_followed),
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White
                    )
                    TvText(text = stringResource(R.string.video_info_follow), color = Color.White)
                }
            }
        }
    }
}

@Composable
fun VideoDescriptionDialog(
    modifier: Modifier = Modifier,
    show: Boolean,
    onHideDialog: () -> Unit,
    description: String
) {
    val state = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(show) {
        if (show) {
            focusRequester.requestFocus()
        }
    }

    if (show) {
        TvAlertDialog(
            modifier = modifier
                .fillMaxWidth(0.8f),
            onDismissRequest = { onHideDialog() },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            title = {
                TvText(
                    text = stringResource(R.string.video_info_description_title),
                    color = Color.White
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .heightIn(max = 320.dp)
                        .focusable()
                        .focusRequester(focusRequester)
                        .onKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown) {
                                when (event.key) {
                                    Key.DirectionUp -> {
                                        scope.launch { state.animateScrollBy(-state.layoutInfo.viewportSize.height / 3f) }
                                        true
                                    }

                                    Key.DirectionDown -> {
                                        scope.launch { state.animateScrollBy(state.layoutInfo.viewportSize.height / 3f) }
                                        true
                                    }

                                    else -> false
                                }
                            } else {
                                false
                            }
                        },
                    state = state
                ) {
                    item {
                        TvText(text = description)
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun VideoPartButton(
    modifier: Modifier = Modifier,
    index: Int,
    title: String,
    duration: Int,
    cover: String? = null,
    pubDate: Long = 0L,
    played: Int = 0,
    isLastPlayed: Boolean = false,
    isCurrentIntent: Boolean = false,
    type: VideoPartType = VideoPartType.Part,
    onClick: () -> Unit
) {
    val hasCover = !cover.isNullOrBlank()

    Surface(
        modifier = modifier,
        colors = ClickableSurfaceDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
            focusedContainerColor = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.9f),
            focusedContentColor = MaterialTheme.colorScheme.background
        ),
        scale = ClickableSurfaceDefaults.scale(scale = 1f, focusedScale = 1f),
        shape = ClickableSurfaceDefaults.shape(shape = MaterialTheme.shapes.medium),
        border = ClickableSurfaceDefaults.border(
            border = if (isCurrentIntent) {
                Border(
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    shape = MaterialTheme.shapes.medium,
                    inset = 2.dp
                )
            } else Border.None,
            focusedBorder = Border(
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.border),
                shape = MaterialTheme.shapes.medium,
                inset = 2.dp
            ),
            pressedBorder = Border(
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.border),
                shape = MaterialTheme.shapes.medium,
                inset = 2.dp
            )
        ),
        onClick = { onClick() }
    ) {
        Row(
            modifier = Modifier
                .height(72.dp)
                .width(if (hasCover) 240.dp else 200.dp)
                .drawWithContent {
                    drawContent()
                    if (played != 0) {
                        val progressFraction = if (played < 0) 1f else (played / duration.toFloat()).coerceIn(0f, 1f)
                        val progressHeight = 5.dp.toPx()
                        drawRect(
                            color = Color(0xFFE39B17),
                            topLeft = Offset(0f, size.height - progressHeight),
                            size = Size(size.width * progressFraction, progressHeight)
                        )
                    }
                }
        ) {
            if (hasCover) {
                AsyncImage(
                    model = cover.resizedImageUrl(ImageSize.UgcEpisodeCover),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                TvText(
                    text = buildAnnotatedString {
                        if (isLastPlayed) {
                            withStyle(style = SpanStyle(color = Color(0xFFE39B17))) {
                                append("继续播放 ")
                            }
                        }
                        append(when (type) {
                            VideoPartType.Episode -> "EP"
                            VideoPartType.Part -> "P"
                        } + "$index $title")
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 19.sp
                    )
                )
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvText(
                        text = (duration * 1000L).formatHourMinSec(),
                        fontSize = 11.sp,
                        color = LocalContentColor.current.copy(alpha = 0.9f),
                        maxLines = 1
                    )
                    if (pubDate > 0L) {
                        TvText(
                            text = Date(pubDate * 1000L).formatPubTimeString(),
                            fontSize = 11.sp,
                            color = LocalContentColor.current.copy(alpha = 0.9f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private enum class VideoPartType {
    Episode, Part
}

@Composable
private fun VideoPartRowButton(
    modifier: Modifier = Modifier,
    hasFocus: Boolean = true,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (hasFocus) 1f else 0.4f,
        label = "button scale",
        animationSpec = tween(
            durationMillis = 120
        )
    )

    Surface(
        modifier = modifier,
        colors = ClickableSurfaceDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.inverseSurface,
            pressedContainerColor = MaterialTheme.colorScheme.inverseSurface
        ),
        shape = ClickableSurfaceDefaults.shape(shape = MaterialTheme.shapes.small),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.border),
                shape = MaterialTheme.shapes.small
            )
        ),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(width = (40 * scale).dp, height = (42 * scale).dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier
                    .size(32.dp)
                    .rotate(90f),
                imageVector = Icons.Rounded.ViewModule,
                contentDescription = null
            )
        }
    }
}

@Composable
fun VideoPartRow(
    modifier: Modifier = Modifier,
    pages: List<VideoPage>,
    lastPlayedCid: Long = 0,
    lastPlayedTime: Int = 0,
    enablePartListDialog: Boolean = false,
    nested: Boolean = false,
    titleText: String = "",
    dialogTitle: String = "分 P 列表",
    subtitle: String = "",
    onClick: (cid: Long) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var hasFocus by remember { mutableStateOf(false) }
    var showPartListDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val titleFontSize by animateFloatAsState(
        targetValue = if (hasFocus) 30f else 14f,
        label = "title font size",
        animationSpec = tween(
            durationMillis = 120
        )
    )

    // 滚动到有历史记录的那一集
    LaunchedEffect(lastPlayedCid, pages) {
        if (lastPlayedCid != 0L && pages.isNotEmpty()) {
            val index = pages.indexOfFirst { it.cid == lastPlayedCid }
            if (index > 0) {
                listState.scrollToItem(index)
            }
        }
    }

    Column(
        modifier = modifier
            .ifElse(!nested, Modifier.padding(start = 26.dp))
            .onFocusChanged { hasFocus = it.hasFocus },
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TvText(
                text = titleText.ifBlank {
                    stringResource(R.string.video_info_part_row_title) +
                        (" - $subtitle".takeIf { subtitle.isNotBlank() } ?: "")
                },
                fontSize = titleFontSize.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (enablePartListDialog) {
                VideoPartRowButton(
                    hasFocus = hasFocus,
                    onClick = { showPartListDialog = true }
                )
            }
        }

        LazyRow(
            modifier = Modifier
                .padding(top = 4.dp),
            state = listState,
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(items = pages, key = { index, page -> "$index-page-${page.cid}" }) { index, page ->
                VideoPartButton(
                    modifier = Modifier
                        .ifElse(index == 0, Modifier.focusRequester(focusRequester)),
                    index = index + 1,
                    title = page.title,
                    played = if (page.cid == lastPlayedCid) lastPlayedTime else 0,
                    isLastPlayed = page.cid == lastPlayedCid,
                    duration = page.duration,
                    onClick = { onClick(page.cid) }
                )
            }
        }
    }

    VideoPartListDialog(
        show = showPartListDialog,
        onHideDialog = { showPartListDialog = false },
        pages = pages,
        lastPlayedCid = lastPlayedCid,
        lastPlayedTime = lastPlayedTime,
        title = dialogTitle,
        onClick = onClick
    )
}

@Composable
fun VideoUgcSeasonRow(
    modifier: Modifier = Modifier,
    title: String,
    episodes: List<Episode>,
    lastPlayedCid: Long = 0,
    lastPlayedTime: Int = 0,
    intentAid: Long = 0,
    enableUgcListDialog: Boolean = false,
    onClickEp: (avid: Long, cid: Long) -> Unit,
    onClickEpPart: (episode: Episode, cid: Long) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var hasFocus by remember { mutableStateOf(false) }
    var showUgcListDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val titleFontSize by animateFloatAsState(
        targetValue = if (hasFocus) 30f else 14f,
        label = "title font size",
        animationSpec = tween(
            durationMillis = 120
        )
    )
    var focusingEpisode by remember { mutableStateOf<Episode?>(null) }

    // 滚动到有历史记录的那一集，如果没有历史记录则滚动到与 intentAid 相同的视频
    LaunchedEffect(lastPlayedCid, intentAid, episodes) {
        if (episodes.isEmpty()) return@LaunchedEffect

        val index = if (lastPlayedCid != 0L) {
            // 优先使用历史记录
            episodes.indexOfFirst { it.cid == lastPlayedCid || it.pages.any { page -> page.cid == lastPlayedCid } }
        } else if (intentAid != 0L) {
            // 没有历史记录时，滚动到与 intentAid 相同的视频
            episodes.indexOfFirst { it.aid == intentAid }
        } else {
            -1
        }

        if (index > 0) {
            listState.scrollToItem(index)
        }
    }

    Column(
        modifier = modifier
            .padding(start = 26.dp)
            .onFocusChanged { hasFocus = it.hasFocus },
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TvText(
                text = title,
                fontSize = titleFontSize.sp
            )
            if (enableUgcListDialog) {
                VideoPartRowButton(
                    hasFocus = hasFocus,
                    onClick = { showUgcListDialog = true }
                )
            }
        }

        LazyRow(
            modifier = Modifier
                .padding(top = 4.dp),
            state = listState,
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(
                items = episodes,
                key = { index, episode -> "$index-episode-${episode.aid}-${episode.cid}" }
            ) { index, episode ->
                VideoPartButton(
                    modifier = Modifier
                        .ifElse(index == 0, Modifier.focusRequester(focusRequester))
                        .onFocusChanged { if (it.hasFocus) focusingEpisode = episode },
                    index = index + 1,
                    title = episode.title,
                    cover = episode.cover,
                    pubDate = episode.pubDate,
                    played = if (episode.cid == lastPlayedCid) lastPlayedTime else 0,
                    isLastPlayed = episode.cid == lastPlayedCid || episode.pages.any { it.cid == lastPlayedCid },
                    isCurrentIntent = episode.aid == intentAid,
                    duration = episode.duration,
                    type = VideoPartType.Episode,
                    onClick = { onClickEp(episode.aid, episode.cid) }
                )
            }
        }

        AnimatedVisibility((focusingEpisode?.pages?.size ?: 0) > 1) {
            VideoPartRow(
                modifier = Modifier.padding(top = 8.dp),
                pages = focusingEpisode!!.pages,
                lastPlayedCid = lastPlayedCid,
                lastPlayedTime = lastPlayedTime,
                enablePartListDialog = (focusingEpisode?.pages?.size ?: 0) > 5,
                nested = true,
                onClick = { onClickEpPart(focusingEpisode!!, it) },
                subtitle = focusingEpisode!!.title
            )
        }
    }

    VideoUgcListDialog(
        show = showUgcListDialog,
        onHideDialog = { showUgcListDialog = false },
        episodes = episodes,
        lastPlayedCid = lastPlayedCid,
        lastPlayedTime = lastPlayedTime,
        intentAid = intentAid,
        title = "合集列表",
        onClick = onClickEp
    )
}

@Composable
private fun VideoPartListDialog(
    modifier: Modifier = Modifier,
    show: Boolean,
    title: String,
    pages: List<VideoPage>,
    lastPlayedCid: Long = 0,
    lastPlayedTime: Int = 0,
    onHideDialog: () -> Unit,
    onClick: (cid: Long) -> Unit
) {
    val scope = rememberCoroutineScope()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabCount by remember { mutableIntStateOf(ceil(pages.size / 20.0).toInt()) }
    val selectedVideoPart = remember { mutableStateListOf<VideoPage>() }

    val tabFocusRequester = remember { FocusRequester() }
    val tabRowFocusRequester = remember { FocusRequester() }
    val videoListFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyGridState()

    LaunchedEffect(selectedTabIndex) {
        val fromIndex = selectedTabIndex * 20
        var toIndex = (selectedTabIndex + 1) * 20
        if (toIndex >= pages.size) {
            toIndex = pages.size
        }
        selectedVideoPart.swapListWithMainContext(pages.subList(fromIndex, toIndex))
    }

    LaunchedEffect(show) {
        if (show && tabCount > 1) tabFocusRequester.requestFocus(scope)
        if (show && tabCount == 1) videoListFocusRequester.requestFocus(scope)
    }

    if (show) {
        TvAlertDialog(
            modifier = modifier,
            title = { TvText(text = title) },
            onDismissRequest = { onHideDialog() },
            confirmButton = {},
            properties = DialogProperties(usePlatformDefaultWidth = false),
            text = {
                Column(
                    modifier = Modifier.size(600.dp, 330.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TabRow(
                        modifier = Modifier
                            .onFocusChanged {
                                if (it.hasFocus) {
                                    scope.launch(Dispatchers.Main) {
                                        listState.scrollToItem(0)
                                    }
                                }
                            }
                            .focusRestorer()
                            .focusRequester(tabRowFocusRequester),
                        selectedTabIndex = selectedTabIndex,
                        separator = { Spacer(modifier = Modifier.width(12.dp)) },
                    ) {
                        for (i in 0 until tabCount) {
                            Tab(
                                modifier = if (i == 0) Modifier.focusRequester(
                                    tabFocusRequester
                                ) else Modifier,
                                selected = i == selectedTabIndex,
                                onFocus = { selectedTabIndex = i },
                            ) {
                                TvText(
                                    text = "P${i * 20 + 1}-${(i + 1) * 20}",
                                    fontSize = 12.sp,
                                    color = LocalContentColor.current,
                                    modifier = Modifier.padding(
                                        horizontal = 16.dp,
                                        vertical = 6.dp
                                    )
                                )
                            }
                        }
                    }

                    LazyVerticalGrid(
                        modifier = Modifier
                            .onBackPressed {
                                if (tabCount > 1) tabRowFocusRequester.requestFocus() else onHideDialog()
                            },
                        state = listState,
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = selectedVideoPart,
                            key = { index, video -> "$index-video-${video.cid}" }
                        ) { index, page ->
                            val buttonModifier =
                                if (index == 0) Modifier.focusRequester(videoListFocusRequester) else Modifier

                            VideoPartButton(
                                modifier = buttonModifier,
                                index = page.index,
                                title = page.title,
                                played = if (page.cid == lastPlayedCid) lastPlayedTime else 0,
                                isLastPlayed = page.cid == lastPlayedCid,
                                duration = page.duration,
                                onClick = { onClick(page.cid) }
                            )
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun VideoUgcListDialog(
    modifier: Modifier = Modifier,
    show: Boolean,
    title: String,
    episodes: List<Episode>,
    lastPlayedCid: Long = 0,
    lastPlayedTime: Int = 0,
    intentAid: Long = 0,
    onHideDialog: () -> Unit,
    onClick: (avid: Long, cid: Long) -> Unit
) {
    val scope = rememberCoroutineScope()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabCount by remember { mutableIntStateOf(ceil(episodes.size / 20.0).toInt()) }
    val selectedVideoPart = remember { mutableStateListOf<Episode>() }

    val tabFocusRequester = remember { FocusRequester() }
    val tabRowFocusRequester = remember { FocusRequester() }
    val videoListFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyGridState()

    LaunchedEffect(selectedTabIndex) {
        val fromIndex = selectedTabIndex * 20
        var toIndex = (selectedTabIndex + 1) * 20
        if (toIndex >= episodes.size) {
            toIndex = episodes.size
        }
        selectedVideoPart.swapListWithMainContext(episodes.subList(fromIndex, toIndex))
    }

    LaunchedEffect(show) {
        if (show && tabCount > 1) tabFocusRequester.requestFocus(scope)
        if (show && tabCount == 1) videoListFocusRequester.requestFocus(scope)
    }

    if (show) {
        TvAlertDialog(
            modifier = modifier,
            title = { TvText(text = title) },
            onDismissRequest = { onHideDialog() },
            confirmButton = {},
            properties = DialogProperties(usePlatformDefaultWidth = false),
            text = {
                Column(
                    modifier = Modifier.size(640.dp, 330.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TabRow(
                        modifier = Modifier
                            .onFocusChanged {
                                if (it.hasFocus) {
                                    scope.launch(Dispatchers.Main) {
                                        listState.scrollToItem(0)
                                    }
                                }
                            }
                            .focusRestorer()
                            .focusRequester(tabRowFocusRequester),
                        selectedTabIndex = selectedTabIndex,
                        separator = { Spacer(modifier = Modifier.width(12.dp)) },
                    ) {
                        for (i in 0 until tabCount) {
                            Tab(
                                modifier = if (i == 0) Modifier.focusRequester(
                                    tabFocusRequester
                                ) else Modifier,
                                selected = i == selectedTabIndex,
                                onFocus = { selectedTabIndex = i },
                            ) {
                                TvText(
                                    text = "EP${i * 20 + 1}-${(i + 1) * 20}",
                                    fontSize = 12.sp,
                                    color = LocalContentColor.current,
                                    modifier = Modifier.padding(
                                        horizontal = 16.dp,
                                        vertical = 6.dp
                                    )
                                )
                            }
                        }
                    }

                    LazyVerticalGrid(
                        modifier = Modifier
                            .onBackPressed {
                                if (tabCount > 1) tabRowFocusRequester.requestFocus() else onHideDialog()
                            },
                        state = listState,
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = selectedVideoPart,
                            key = { index, video -> "$index-video-${video.cid}" }
                        ) { index, episode ->
                            val buttonModifier =
                                if (index == 0) Modifier.focusRequester(videoListFocusRequester) else Modifier

                            VideoPartButton(
                                modifier = buttonModifier,
                                index = selectedTabIndex * 20 + index + 1,
                                type = VideoPartType.Episode,
                                title = episode.title,
                                cover = episode.cover,
                                pubDate = episode.pubDate,
                                played = if (episode.cid == lastPlayedCid) lastPlayedTime else 0,
                                isLastPlayed = episode.cid == lastPlayedCid || episode.pages.any { it.cid == lastPlayedCid },
                                isCurrentIntent = episode.aid == intentAid,
                                duration = episode.duration,
                                onClick = { onClick(episode.aid, episode.cid) }
                            )
                        }
                    }
                }
            }
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun VideoPartButtonShortTextPreview() {
    BVTheme {
        VideoPartButton(
            index = 2,
            title = "这是一段短文字",
            duration = 100,
            onClick = {}
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun VideoPartButtonLongTextPreview() {
    BVTheme {
        VideoPartButton(
            index = 2,
            title = "这可能是我这辈子距离梅西最近的一次",
            played = 23333,
            duration = 100,
            onClick = {}
        )
    }
}


@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun VideoPartRowPreview() {
    val pages = remember { mutableStateListOf<VideoPage>() }
    for (i in 0..10) {
        pages.add(
            VideoPage(
                cid = 1000L + i,
                index = i,
                title = "这可能是我这辈子距离梅西最近的一次",
                duration = 10,
                dimension = Dimension(0, 0)
            )
        )
    }
    BVTheme {
        VideoPartRow(pages = pages, onClick = {})
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun UpButtonPreview() {
    var followed by remember { mutableStateOf(false) }
    BVTheme {
        UpButton(
            name = "12435678",
            followed = followed,
            onClickUp = { followed = !followed },
            onAddFollow = {},
            onDelFollow = {}
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CoverPreview() {
    Box {
        AsyncImage(
            modifier = Modifier
                .fillMaxSize(),
            // model = if (videoDetail.ugcSeason != null) videoDetail.ugcSeason!!.cover else videoDetail.cover,
            model = "http://i2.hdslb.com/bfs/archive/af17fc07b8f735e822563cc45b7b5607a491dfff.jpg",
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(48.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 0.dp,
                        topEnd = 0.dp,
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp
                    )
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.8f)
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    modifier = Modifier,
                    painter = painterResource(id = R.drawable.ic_play_count),
                    contentDescription = null,
                    tint = Color.White
                )
                TvText(
                    text = "3009",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    modifier = Modifier,
                    painter = painterResource(id = R.drawable.ic_danmaku_count),
                    contentDescription = null,
                    tint = Color.White
                )
                TvText(
                    text = "1099",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                )

                Spacer(Modifier.weight(1f))
                TvText(
                    text = "12:34",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}