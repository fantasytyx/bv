package dev.aaa1115910.bv.player.tv.controller

import android.os.CountDownTimer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Comment
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowDropUp
import androidx.compose.material.icons.twotone.ScreenRotation
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.biliapi.entity.video.Subtitle
import dev.aaa1115910.bv.player.entity.Audio
import dev.aaa1115910.bv.player.entity.LiveStreamLine
import dev.aaa1115910.bv.player.entity.PlayerKeyEventSuppressor
import dev.aaa1115910.bv.player.entity.LocalVideoPlayerClockState
import dev.aaa1115910.bv.player.entity.LocalVideoPlayerConfigData
import dev.aaa1115910.bv.player.entity.PlayMode
import dev.aaa1115910.bv.player.entity.parseControllerButtonsOrder
import dev.aaa1115910.bv.player.entity.LocalVideoPlayerSeekState
import dev.aaa1115910.bv.player.entity.LocalVideoPlayerSeekThumbData
import dev.aaa1115910.bv.player.entity.LocalVideoPlayerStateData
import dev.aaa1115910.bv.player.entity.LocalVideoPlayerVideoInfoData
import dev.aaa1115910.bv.player.entity.Resolution
import dev.aaa1115910.bv.player.entity.VideoPlayerClockState
import dev.aaa1115910.bv.player.entity.VideoPlayerSeekState
import dev.aaa1115910.bv.player.entity.VideoPlayerSeekThumbData
import dev.aaa1115910.bv.player.entity.VideoPlayerStateData
import dev.aaa1115910.bv.player.entity.VideoPlayerVideoInfoData
import dev.aaa1115910.bv.player.entity.VideoRotation
import dev.aaa1115910.bv.player.seekbar.SeekMoveState
import dev.aaa1115910.bv.player.shared.R
import dev.aaa1115910.bv.player.tv.VideoSeekBar
import dev.aaa1115910.bv.util.formatHourMinSec
import dev.aaa1115910.bv.util.ifElse
import dev.aaa1115910.bv.util.invalidateDrawOnRecompose
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import dev.aaa1115910.bv.util.requestFocus
import kotlinx.coroutines.Job
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalLocale

private fun formatSpeed(speed: Float): String {
    return "${(speed * 100).roundToInt() / 100f}x"
}

private fun Modifier.consumeSuppressedShortcutRelease(): Modifier = onPreviewKeyEvent { event ->
    PlayerKeyEventSuppressor.consumeIfSuppressed(
        event.nativeKeyEvent.keyCode,
        event.nativeKeyEvent.action,
        event.nativeKeyEvent.repeatCount
    )
}

enum class VideoPlayerInfoPanel {
    PlaySpeed,
    Rotation,
    Subtitle,
    Resolution,
    Audio,
    PlayMode,
    LiveLine
}

@Composable
fun ControllerVideoInfo(
    modifier: Modifier = Modifier,
    show: Boolean,
    playSpeed: Float = 1f,
    onHideInfo: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onPlaySpeedChange: (Float) -> Unit,
    onOpenUpSpace: () -> Unit,
    onRefreshVideo: () -> Unit,
    onOpenDanmaku: () -> Unit,
    onHideDanmaku: () -> Unit,
    onOpenPlayList: () -> Unit,
    onOpenRelatedVideo: () -> Unit,
    onOpenSetting: () -> Unit,
    onPlayModeChange: (PlayMode) -> Unit,
    onRotationChange: (VideoRotation) -> Unit,
    userActionContent: UserActionContent = EmptyUserActionContent,
    onSeekBack: () -> Unit,
    onSeekForward: () -> Unit,
    onSubtitleChange: (Subtitle) -> Unit,
    onLoadNextVideo: (Boolean) -> Unit,
    onShowComment: () -> Unit = {},
    onShowDescription: () -> Unit = {},
    onShowVideoDetail: () -> Unit = {},
    onResolutionChange: (Resolution) -> Unit = {},
    onAudioChange: (Audio) -> Unit = {},
    onLiveQualityChange: (Int) -> Unit = {},
    onLiveLineChange: (Int) -> Unit = {},
    viewerCountText: String = "",
    requestedPanel: VideoPlayerInfoPanel? = null,
    onPanelRequestHandled: () -> Unit = {},
) {
    val context = LocalContext.current
    val videoPlayerClockState = LocalVideoPlayerClockState.current
    val videoPlayerSeekState = LocalVideoPlayerSeekState.current
    val videoPlayerSeekThumbData = LocalVideoPlayerSeekThumbData.current
    val videoPlayerVideoInfoData = LocalVideoPlayerVideoInfoData.current
    val videoPlayerStateData = LocalVideoPlayerStateData.current
    val videoPlayerConfigData = LocalVideoPlayerConfigData.current

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        AnimatedVisibility(
            modifier = Modifier.align(Alignment.TopEnd),
            visible = show,
            enter = expandVertically(),
            exit = shrinkVertically(),
            label = "ControllerTopVideoInfo"
        ) {
            ControllerVideoInfoTop(
                clock = Triple(
                    videoPlayerClockState.hour,
                    videoPlayerClockState.minute,
                    videoPlayerClockState.second
                )
            )
        }
        AnimatedVisibility(
            modifier = Modifier.align(Alignment.BottomCenter),
            visible = show,
            enter = expandVertically(),
            exit = shrinkVertically(),
            label = "ControllerBottomVideoInfo"
        ) {
            ControllerVideoInfoBottom(
                show = show,
                onHideInfo = onHideInfo,
                seekData = videoPlayerSeekState,
                stateData = videoPlayerStateData,
                title = videoPlayerVideoInfoData.title,
                partTitle = videoPlayerVideoInfoData.partTitle,
                playSpeed = playSpeed,
                rotation = videoPlayerConfigData.currentVideoRotation,
                idleIcon = videoPlayerSeekThumbData.idleIcon,
                movingIcon = videoPlayerSeekThumbData.movingIcon,
                play = videoPlayerVideoInfoData.play,
                danmaku = videoPlayerVideoInfoData.danmaku,
                like = videoPlayerVideoInfoData.like,
                coin = videoPlayerVideoInfoData.coin,
                favorite = videoPlayerVideoInfoData.favorite,
                upName = videoPlayerVideoInfoData.upName,
                pubTime = videoPlayerVideoInfoData.pubTime,
                isPlaying = videoPlayerStateData.isPlaying || videoPlayerStateData.isBuffering,
                currentPlayMode = videoPlayerConfigData.currentPlayMode,
                hasPreloadedVideoList = videoPlayerConfigData.hasPreloadedVideoList,
                hasRelatedVideos = videoPlayerConfigData.hasRelatedVideos,
                showDanmaku = videoPlayerConfigData.showDanmaku,
                onPlay = onPlay,
                onPause = onPause,
                onPlaySpeedChange = onPlaySpeedChange,
                onOpenUpSpace = onOpenUpSpace,
                onRefreshVideo = onRefreshVideo,
                onOpenDanmaku = onOpenDanmaku,
                onHideDanmaku = onHideDanmaku,
                onOpenPlayList = onOpenPlayList,
                onOpenRelatedVideo = onOpenRelatedVideo,
                onOpenSetting = onOpenSetting,
                onPlayModeChange = onPlayModeChange,
                onRotationChange = onRotationChange,
                fromSeason = videoPlayerVideoInfoData.fromSeason,
                isLive = videoPlayerConfigData.isLive,
                userActionContent = userActionContent,
                onSeekBack = onSeekBack,
                onSeekForward = onSeekForward,
                availableSubtitleTracks = videoPlayerConfigData.availableSubtitleTracks,
                currentSubtitleId = videoPlayerConfigData.currentSubtitleId,
                onSubtitleChange = { id ->
                    val track = videoPlayerConfigData.availableSubtitleTracks.firstOrNull { it.id == id }
                    track?.let { onSubtitleChange(it) }
                },
                isFollowingUp = videoPlayerVideoInfoData.isFollowingUp,
                showNextVideoBtn = videoPlayerConfigData.showNextVideoBtn,
                onLoadNextVideo = onLoadNextVideo,
                onShowComment = onShowComment,
                onShowDescription = onShowDescription,
                onShowVideoDetail = onShowVideoDetail,
                availableResolutions = videoPlayerConfigData.availableResolutions,
                currentResolution = videoPlayerConfigData.currentResolution,
                onResolutionChange = onResolutionChange,
                availableAudio = videoPlayerConfigData.availableAudio,
                currentAudio = videoPlayerConfigData.currentAudio,
                onAudioChange = onAudioChange,
                availableLiveQualities = videoPlayerConfigData.availableLiveQualities,
                currentLiveQn = videoPlayerConfigData.currentLiveQn,
                currentLiveQualityDescription = videoPlayerConfigData.currentLiveQualityDescription,
                onLiveQualityChange = onLiveQualityChange,
                onLiveLineChange = onLiveLineChange,
                controllerButtonsOrder = videoPlayerConfigData.controllerButtonsOrder,
                viewerCountText = viewerCountText,
                liveTime = videoPlayerVideoInfoData.liveTime,
                availableLiveLines = videoPlayerConfigData.availableLiveLines,
                currentLiveLineIndex = videoPlayerConfigData.currentLiveLineIndex,
                requestedPanel = requestedPanel,
                onPanelRequestHandled = onPanelRequestHandled
            )
        }
    }
}

@Composable
fun ControllerVideoInfoTop(
    modifier: Modifier = Modifier,
    clock: Triple<Int, Int, Int>
) {
    Clock(
        modifier = modifier
            .padding(horizontal = 32.dp, vertical = 16.dp),
        hour = clock.first,
        minute = clock.second,
        second = clock.third
    )
}

data class ControlButton(
    val id: String,
    val icon: ImageVector? = null,
    val text: String? = null,
    val onClick: () -> Unit,
    val visible: Boolean = true,
    val scale: Float = 1f,
    val painterId: Int? = null,
    val tint: Color = Color.White.copy(alpha = 0.8f),
    val width: Int? = null,
    val fontWeight: FontWeight? = null
)

@Composable
fun ControllerVideoInfoBottom(
    show: Boolean,
    onHideInfo: () -> Unit,
    modifier: Modifier = Modifier,
    playSpeed: Float = 1f,
    rotation: VideoRotation,
    title: String,
    partTitle: String,
    seekData: VideoPlayerSeekState,
    stateData: VideoPlayerStateData,
    idleIcon: String,
    movingIcon: String,
    play: Long,
    danmaku: Int,
    like: Int,
    coin: Int,
    favorite: Int,
    upName: String,
    pubTime: String,
    isPlaying: Boolean,
    currentPlayMode: PlayMode,
    hasPreloadedVideoList: Boolean = false,
    hasRelatedVideos: Boolean = false,
    showDanmaku: Boolean,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onPlaySpeedChange: (Float) -> Unit,
    onOpenUpSpace: () -> Unit,
    onRefreshVideo: () -> Unit,
    onOpenDanmaku: () -> Unit,
    onHideDanmaku: () -> Unit,
    onOpenPlayList: () -> Unit,
    onOpenRelatedVideo: () -> Unit,
    onOpenSetting: () -> Unit,
    onPlayModeChange: (PlayMode) -> Unit,
    onRotationChange: (VideoRotation) -> Unit,
    fromSeason: Boolean = false,
    isLive: Boolean = false,
    isFollowingUp: Boolean = false,
    userActionContent: UserActionContent = EmptyUserActionContent,
    onSeekBack: () -> Unit,
    onSeekForward: () -> Unit,
    availableSubtitleTracks: List<Subtitle> = emptyList(),
    currentSubtitleId: Long,
    onSubtitleChange: (Long) -> Unit,
    showNextVideoBtn: Boolean = false,
    onLoadNextVideo: (Boolean) -> Unit,
    onShowComment: () -> Unit = {},
    onShowDescription: () -> Unit = {},
    onShowVideoDetail: () -> Unit = {},
    availableResolutions: List<Resolution> = emptyList(),
    currentResolution: Resolution = Resolution.R240P,
    onResolutionChange: (Resolution) -> Unit = {},
    availableAudio: List<Audio> = emptyList(),
    currentAudio: Audio = Audio.A192K,
    onAudioChange: (Audio) -> Unit = {},
    availableLiveQualities: List<Pair<Int, String>> = emptyList(),
    currentLiveQn: Int = 0,
    currentLiveQualityDescription: String = "",
    onLiveQualityChange: (Int) -> Unit = {},
    onLiveLineChange: (Int) -> Unit = {},
    controllerButtonsOrder: String = "",
    viewerCountText: String = "",
    liveTime: Long = 0L,
    availableLiveLines: List<LiveStreamLine> = emptyList(),
    currentLiveLineIndex: Int = 0,
    requestedPanel: VideoPlayerInfoPanel? = null,
    onPanelRequestHandled: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var hideVideoInfoJob by remember { mutableStateOf<Job?>(null) }
    var pauseAutoHide by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showRotationDialog by remember { mutableStateOf(false) }
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var showAudioDialog by remember { mutableStateOf(false) }
    var showPlayModeDialog by remember { mutableStateOf(false) }
    var showLiveLineDialog by remember { mutableStateOf(false) }

    LaunchedEffect(requestedPanel) {
        when (requestedPanel) {
            VideoPlayerInfoPanel.PlaySpeed -> showSpeedDialog = true
            VideoPlayerInfoPanel.Rotation -> showRotationDialog = true
            VideoPlayerInfoPanel.Subtitle -> showSubtitleDialog = true
            VideoPlayerInfoPanel.Resolution -> showQualityDialog = true
            VideoPlayerInfoPanel.Audio -> showAudioDialog = true
            VideoPlayerInfoPanel.PlayMode -> showPlayModeDialog = true
            VideoPlayerInfoPanel.LiveLine -> showLiveLineDialog = true
            null -> return@LaunchedEffect
        }
        onPanelRequestHandled()
    }
    var speed by remember { mutableFloatStateOf(playSpeed) }
    val danmakuIconId = if (showDanmaku) R.drawable.ic_danmaku_on else R.drawable.ic_danmaku_hide
    val subtitleIconId = if (currentSubtitleId > -1) R.drawable.ic_subtitle_on else R.drawable.ic_subtitle_off
    val upSpaceIconId = if (isFollowingUp) R.drawable.person_following else R.drawable.person
    val buttonConfigs = remember(controllerButtonsOrder) {
        parseControllerButtonsOrder(controllerButtonsOrder)
    }

    val currentQualityText = if (isLive) currentLiveQualityDescription.ifEmpty { "画质" } else currentResolution.getShortDisplayName(context).ifEmpty { "画质" }
    val currentAudioText = currentAudio.getDisplayName(context).ifEmpty { "音质" }
    val currentLiveLineButtonText = availableLiveLines
        .firstOrNull { it.index == currentLiveLineIndex }
        ?.let { "线路 ${it.index + 1}" }
        ?: "线路"

    val playModeIconId = when (currentPlayMode) {
        PlayMode.SingleVideo -> R.drawable.ic_play_mode_single
        PlayMode.SingleLoop -> R.drawable.ic_play_mode_single_loop
        PlayMode.ListOrder -> R.drawable.ic_play_mode_list_order
        PlayMode.ListOrderReverse -> R.drawable.ic_play_mode_list_order_reverse
        PlayMode.PartAndEpisode -> R.drawable.ic_play_mode_part_and_episode
        PlayMode.PartAndEpisodeReverse -> R.drawable.ic_play_mode_part_and_episode_reverse
        PlayMode.RelatedVideo -> R.drawable.ic_play_mode_related_video
        PlayMode.Custom -> R.drawable.ic_play_mode_custom
    }

    val buttons = remember(isLive, fromSeason, showDanmaku, currentPlayMode, speed, rotation, currentSubtitleId, isFollowingUp, showNextVideoBtn, currentLiveQualityDescription, currentResolution, availableResolutions, currentAudio, availableAudio, availableLiveLines, currentLiveLineButtonText, buttonConfigs) {
        val rawButtons = listOf(
            ControlButton(
                id = "nextVideo",
                painterId = R.drawable.next_play_fill,
                scale = 0.7f,
                onClick = { onHideInfo(); onLoadNextVideo(false) },
                visible = showNextVideoBtn
            ),
            ControlButton(
                id = "refresh",
                icon = Icons.Rounded.Refresh,
                onClick = onRefreshVideo
            ),
            ControlButton(
                id = "liveLine",
                text = currentLiveLineButtonText,
                onClick = { showLiveLineDialog = true },
                width = 50,
                visible = isLive && availableLiveLines.isNotEmpty()
            ),
            ControlButton(
                id = "speed",
                text = formatSpeed(speed),
                onClick = { showSpeedDialog = true },
                width = 46,
                visible = !isLive
            ),
            ControlButton(
                id = "upSpace",
                painterId = upSpaceIconId,
                scale = 0.72f,
                onClick = onOpenUpSpace,
                visible = !fromSeason
            ),
            ControlButton(
                id = "rotation",
                icon = Icons.TwoTone.ScreenRotation,
                onClick = { showRotationDialog = true },
                scale = 0.75f
            ),
            ControlButton(
                id = "subtitle",
                painterId = subtitleIconId,
                scale = 0.97f,
                onClick = { showSubtitleDialog = true },
                visible = availableSubtitleTracks.count() > 1 && !isLive
            ),
            ControlButton(
                id = "comment",
                icon = Icons.Outlined.Comment,
                scale = 0.95f,
                onClick = { onHideInfo(); onShowComment() },
                fontWeight = FontWeight.Bold,
                visible = !isLive
            ),
            ControlButton(
                id = "description",
                icon = Icons.Outlined.Info,
                scale = 0.95f,
                onClick = { onHideInfo(); onShowDescription() },
                visible = !isLive
            ),
            ControlButton(
                id = "videoDetail",
                painterId = R.drawable.ic_video_detail,
                scale = 0.96f,
                onClick = { onHideInfo(); onShowVideoDetail() },
                visible = !isLive && !fromSeason,
                width = 32
            ),
            ControlButton(
                id = "danmaku",
                painterId = danmakuIconId,
                onClick = { if (showDanmaku) onHideDanmaku() else onOpenDanmaku() }
            ),
            ControlButton(
                id = "playMode",
                painterId = playModeIconId,
                onClick = { showPlayModeDialog = true },
                visible = !isLive
            ),
            ControlButton(
                id = "playlist",
                icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                onClick = onOpenPlayList,
                scale = 1.2f,
                visible = !isLive
            ),
            ControlButton(
                id = "related",
                icon = Icons.Rounded.KeyboardDoubleArrowDown,
                onClick = onOpenRelatedVideo,
                visible = !fromSeason && !isLive
            ),
            ControlButton(
                id = "settings",
                icon = Icons.Outlined.Settings,
                onClick = onOpenSetting,
                scale = 0.9f
            ),
            ControlButton(
                id = "resolution",
                text = currentQualityText,
                onClick = { showQualityDialog = true },
                width = 46,
                visible = (isLive && availableLiveQualities.isNotEmpty()) || (!isLive && availableResolutions.isNotEmpty())
            ),
            ControlButton(
                id = "audio",
                text = currentAudioText,
                onClick = { showAudioDialog = true },
                width = 50,
                visible = !isLive && availableAudio.size > 1
            )
        )

        if (buttonConfigs.isEmpty()) {
            rawButtons.filter { it.visible }
        } else {
            val buttonMap = rawButtons.associateBy { it.id }
            val configIds = buttonConfigs.map { it.id }
            val configMap = buttonConfigs.associateBy { it.id }
            val ordered = configIds.mapNotNull { id ->
                buttonMap[id]?.let { button ->
                    if (configMap[id]?.hidden == true) button.copy(visible = false)
                    else button
                }
            }
            val remaining = rawButtons.filter { it.id !in configIds }
            (ordered + remaining).filter { it.visible }
        }
    }

    // 默认焦点按钮：用户设置的默认焦点，如果不可见则使用第一个可见按钮
    val defaultFocusButtonId = remember(buttons, buttonConfigs) {
        val configDefault = buttonConfigs.firstOrNull { it.isDefaultFocus }?.id
        if (configDefault != null && buttons.any { it.id == configDefault }) {
            configDefault
        } else {
            buttons.firstOrNull()?.id
        }
    }

    val focusRequesters = remember(buttons) {
        buttons.associate { button ->
            button.id to FocusRequester()
        }.toMutableMap()
    }

    // user action focus requesters (由 Controller 提供给调用方)。创建默认的四项：like/fav/coin/toview
    val userActionFocusRequesters = remember {
        mutableStateOf(
            mapOf(
                UserActionKey.Like to FocusRequester(),
                UserActionKey.Favorite to FocusRequester(),
                UserActionKey.Coin to FocusRequester(),
                UserActionKey.ToView to FocusRequester()
            )
        )
    }

    val seekbarFocusRequester = remember { FocusRequester() }
    var seekbarHasFocus by remember { mutableStateOf(false) }

    fun formatStat(value: Long): String = if (value >= 10000) String.format("%.1f", value / 10000.0) + " 万" else "$value "

    val liveTimeFormatted = if (isLive && liveTime > 0) {
        SimpleDateFormat("yyyy-MM-dd HH:mm", LocalLocale.current.platformLocale)
            .format(java.util.Date(liveTime * 1000))
    } else ""

    var liveElapsed by remember { mutableLongStateOf(0L) }
    if (isLive && liveTime > 0) {
        LaunchedEffect(Unit) {
            while (true) {
                liveElapsed = (System.currentTimeMillis() - liveTime * 1000).coerceAtLeast(0)
                delay(1000)
            }
        }
    }

    val statString by remember(
        viewerCountText,
        liveTimeFormatted,
        liveElapsed,
        upName,
        pubTime,
        play,
        danmaku,
        like,
        favorite,
        coin,
        fromSeason,
        isLive
    ) {
        mutableStateOf(
            when {
                // PGC 内容没有 UP 主信息，只展示在看人数
                upName.isNotEmpty() && !fromSeason -> {
                    val base = if (isLive) "$upName  ·  已直播 ${liveElapsed.formatHourMinSec()}  ·  $liveTimeFormatted 开播" else {
                        "$upName  ·  ${formatStat(play)}播放  ·  ${formatStat(danmaku.toLong())}弹幕  ·  ${formatStat(like.toLong())}点赞  ·  ${formatStat(favorite.toLong())}收藏  ·  ${formatStat(coin.toLong())}投币  ·  $pubTime 发布"
                    }
                    if (viewerCountText.isNotEmpty()) "$base  ·  $viewerCountText" else base
                }
                viewerCountText.isNotEmpty() -> viewerCountText
                else -> ""
            }
        )
    }

    LaunchedEffect(show, isLive) {
        if (show) {
            if (isLive) {
                // 直播默认聚焦第一个按钮，因为直播进度条没用
                defaultFocusButtonId
                    ?.let { focusRequesters[it] }
                    ?.requestFocus()
            } else {
                // 初始聚焦 进度条
                seekbarFocusRequester.requestFocus()
            }
        }
    }

    fun cancelHideJob() {
        hideVideoInfoJob?.cancel()
        hideVideoInfoJob = null
    }

    fun scheduleHideJob() {
        cancelHideJob()
        if (show && !showSpeedDialog && !showRotationDialog && !showSubtitleDialog && !showQualityDialog && !showAudioDialog && !showPlayModeDialog && !showLiveLineDialog && !pauseAutoHide) {
            hideVideoInfoJob = scope.launch {
                delay(5000)
                withContext(Dispatchers.Main) { onHideInfo() }
            }
        }
    }

    LaunchedEffect(show, showSpeedDialog, showRotationDialog, showSubtitleDialog, showQualityDialog, showAudioDialog, showPlayModeDialog, showLiveLineDialog, pauseAutoHide) {
        scheduleHideJob()
    }

    Column(
        modifier = modifier
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    scheduleHideJob()
                }
                false
            }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.5f)
                    ),
                    endY = 136f
                )
            ),
        verticalArrangement = Arrangement.Bottom
    ) {
        Spacer(
            modifier = Modifier
                .padding(top = 32.dp)
        )
        TvText(
            modifier = Modifier
                .padding(horizontal = 32.dp),
            text = "${if(title.contains(partTitle)) "" else "$partTitle ｜ "}$title",
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.headlineSmall,
        )
        if (statString.isNotEmpty()) {
            TvText(
                modifier = Modifier
                    .padding(start = 32.dp, end = 32.dp, top = 8.dp, bottom = 0.dp)
                    .fillMaxWidth(),
                text = statString,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (!isLive) {
            // 当前注入的是：点赞、收藏、投币、稍后再看
            userActionContent(
                Modifier.focusProperties {
                    down = seekbarFocusRequester
                },
                userActionFocusRequesters.value,
                { id ->
                    // 当用户 action 获得焦点时，设置当前聚焦 id 并重置自动隐藏计时
                    scheduleHideJob()
                },
                { pause ->
                    pauseAutoHide = pause
                    if (pause) cancelHideJob() else scheduleHideJob()
                }
            )

            // 进度条
            VideoSeekBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 30.dp, end = 30.dp, bottom = 2.dp)
                    .focusRequester(seekbarFocusRequester)
                    .onFocusChanged {
                        scheduleHideJob()
                        seekbarHasFocus = it.isFocused
                    }
                    .focusProperties {
                        up = userActionFocusRequesters.value[UserActionKey.Like] ?: FocusRequester()
                        down = defaultFocusButtonId?.let { focusRequesters[it] } ?: FocusRequester()
                    }
                    .focusable()
                    .onPreviewKeyEvent {
                        if (seekbarHasFocus && it.type == KeyEventType.KeyDown) {
                            when (it.key) {
                                Key.DirectionLeft -> onSeekBack()
                                Key.DirectionRight -> onSeekForward()
                                Key.Enter -> if (isPlaying) onPause() else onPlay()
                                Key.DirectionCenter -> if (isPlaying) onPause() else onPlay()
                            }
                        }
                        false
                    },
                duration = seekData.duration,
                position = seekData.position,
                bufferedPercentage = seekData.bufferedPercentage,
                moveState = SeekMoveState.Idle,
                idleIcon = idleIcon,
                movingIcon = movingIcon,
                isFocused = seekbarHasFocus
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 32.dp, end = 32.dp, top = if (isLive) 15.dp else 0.dp, bottom = 10.dp)
                .ifElse(
                    !isLive,
                    Modifier.focusProperties {
                        up = seekbarFocusRequester
                    }
                )
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        if (!fromSeason && event.key == Key.DirectionDown) {
                            onOpenRelatedVideo()
                        }
                    }
                    false
                },
            verticalAlignment = Alignment.Top
        ) {
            buttons.forEachIndexed { index, button ->
                Button(
                    modifier = Modifier
                        .height(30.dp)
                        .width((button.width ?: 30).dp)
                        .focusRequester(focusRequesters[button.id] ?: FocusRequester()),
                    onClick = button.onClick,
                    shape = ButtonDefaults.shape(shape = RoundedCornerShape(8.dp)),
                    contentPadding = PaddingValues(vertical = 2.dp, horizontal = (if(button.text != null) 1 else 2).dp),
                    colors = ButtonDefaults.colors(
                        containerColor = Color.Transparent,
                        focusedContainerColor = Color.White.copy(alpha = 0.3f)
                    ),
                    border = ButtonDefaults.border(
                        border = Border(
                            border = BorderStroke(
                                width = 1.dp,
                                color = Color.Transparent
                            )
                        ),
                        focusedBorder = Border(
                            border = BorderStroke(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.45f)
                            )
                        )
                    )
                ) {
                    if (button.text != null) {
                        TvText(
                            text = button.text,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge,
                            color = button.tint,
                            fontWeight = button.fontWeight,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier
                                .ifElse(
                                    button.scale != 1f,
                                    Modifier.scale(button.scale)
                                )
                        )
                    } else if (button.painterId != null) {
                        Icon(
                            modifier = Modifier
                                .ifElse(button.scale != 1f, Modifier.scale(button.scale)),
                            painter = painterResource(id = button.painterId),
                            contentDescription = null,
                            tint = button.tint
                        )
                    } else {
                        button.icon?.let {
                            Icon(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .ifElse(button.scale != 1f, Modifier.scale(button.scale)),
                                imageVector = it,
                                contentDescription = null,
                                tint = button.tint
                            )
                        }
                    }
                }
                if (index < buttons.size - 1) {
                    Spacer(Modifier.width(12.dp))
                }
            }

            if (!isLive) {
                Spacer(Modifier.weight(1f))

                TvText(
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 0.dp),
                    text = "${seekData.position.formatHourMinSec()} / ${seekData.duration.formatHourMinSec()}",
                    color = Color.White
                )
            }
        }
    }

    if (showSpeedDialog) {
        SpeedDialog(
            onHideDialog = { showSpeedDialog = false },
            speed = speed,
            onSpeedChange = {
                speed = it
                onPlaySpeedChange(it)
            }
        )
    }

    if (showRotationDialog) {
        RotationDialog(
            onHideDialog = { showRotationDialog = false },
            rotation = rotation,
            onRotationChange = onRotationChange
        )
    }

    if (showSubtitleDialog) {
        val currentSubtitle = availableSubtitleTracks.firstOrNull { it.id == currentSubtitleId }
        if (currentSubtitle != null) {
            SubtitleDialog(
                onHideDialog = { showSubtitleDialog = false },
                subtitle = currentSubtitle,
                availableSubtitleTracks = availableSubtitleTracks,
                onSubtitleChange = { subtitle ->
                    onSubtitleChange(subtitle.id)
                }
            )
        }
    }

    if (showQualityDialog) {
        if (isLive && availableLiveQualities.isNotEmpty()) {
            LiveQualityDialog(
                onHideDialog = { showQualityDialog = false },
                availableLiveQualities = availableLiveQualities,
                currentLiveQn = currentLiveQn,
                onLiveQualityChange = onLiveQualityChange
            )
        } else if (!isLive && availableResolutions.isNotEmpty()) {
            ResolutionDialog(
                onHideDialog = { showQualityDialog = false },
                availableResolutions = availableResolutions.sortedByDescending { it.code },
                currentResolution = currentResolution,
                onResolutionChange = onResolutionChange
            )
        }
    }

    if (showAudioDialog && availableAudio.isNotEmpty()) {
        AudioDialog(
            onHideDialog = { showAudioDialog = false },
            availableAudio = availableAudio,
            currentAudio = currentAudio,
            onAudioChange = onAudioChange
        )
    }

    if (showPlayModeDialog) {
        PlayModeDialog(
            onHideDialog = { showPlayModeDialog = false },
            currentPlayMode = currentPlayMode,
            hasPreloadedVideoList = hasPreloadedVideoList,
            hasRelatedVideos = hasRelatedVideos,
            fromSeason = fromSeason,
            onPlayModeChange = onPlayModeChange
        )
    }

    if (showLiveLineDialog && availableLiveLines.isNotEmpty()) {
        LiveLineDialog(
            lines = availableLiveLines,
            currentLineIndex = currentLiveLineIndex,
            onHideDialog = { showLiveLineDialog = false },
            onLineChange = onLiveLineChange
        )
    }
}

@Composable
private fun PlayModeDialog(
    modifier: Modifier = Modifier,
    currentPlayMode: PlayMode,
    hasPreloadedVideoList: Boolean,
    hasRelatedVideos: Boolean,
    fromSeason: Boolean = false,
    onHideDialog: () -> Unit,
    onPlayModeChange: (PlayMode) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val availableModes = remember(hasPreloadedVideoList, hasRelatedVideos, fromSeason) {
        PlayMode.entries.filter { mode ->
            when (mode) {
                PlayMode.ListOrder -> hasPreloadedVideoList && !fromSeason
                PlayMode.ListOrderReverse -> hasPreloadedVideoList && !fromSeason
                PlayMode.RelatedVideo -> hasRelatedVideos && !fromSeason
                else -> true
            }
        }
    }
    val effectivePlayMode = if (currentPlayMode in availableModes) currentPlayMode else PlayMode.PartAndEpisode
    val focusRequesters = remember(availableModes) { availableModes.associateWith { FocusRequester() } }
    var lastInteractionTime by remember { mutableStateOf(System.currentTimeMillis()) }

    fun touch() { lastInteractionTime = System.currentTimeMillis() }

    LaunchedEffect(effectivePlayMode) {
        focusRequesters[effectivePlayMode]?.requestFocus(scope)
    }

    LaunchedEffect(lastInteractionTime) {
        val base = lastInteractionTime
        delay(15000)
        if (base == lastInteractionTime) onHideDialog()
    }

    Dialog(onDismissRequest = { onHideDialog() }) {
        Surface(
            modifier = modifier
                .invalidateDrawOnRecompose()
                .consumeSuppressedShortcutRelease()
                .width(240.dp)
                .heightIn(max = 300.dp),
            color = Color.Black.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                TvText(
                    text = stringResource(R.string.video_player_menu_others_play_mode),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(availableModes) { mode ->
                        val selected = mode == effectivePlayMode
                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                                .focusRequester(focusRequesters[mode]!!),
                            shape = ButtonDefaults.shape(MaterialTheme.shapes.medium),
                            scale = ButtonDefaults.scale(focusedScale = 1f),
                            colors = ButtonDefaults.colors(
                                containerColor = if (selected) MaterialTheme.colorScheme.inverseSurface.copy(
                                    alpha = 0.4f
                                ) else Color.Transparent,
                                contentColor = Color.White,
                                focusedContainerColor = MaterialTheme.colorScheme.inverseSurface,
                                focusedContentColor = Color.Black
                            ),
                            onClick = { touch(); onPlayModeChange(mode); }
                        ) {
                            TvText(
                                modifier = Modifier.fillMaxWidth(),
                                text = mode.getDisplayName(context),
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedDialog(
    modifier: Modifier = Modifier,
    onHideDialog: () -> Unit,
    speed: Float,
    step: Float = 0.25f,
    min: Float = 0.25f,
    max: Float = 3f,
    onSpeedChange: (Float) -> Unit
) {
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    // 记录最后一次交互时间，用于自动关闭
    var lastInteractionTime by remember { mutableStateOf(System.currentTimeMillis()) }

    // 每次速度变化或获得焦点按键交互时更新交互时间
    fun touch() { lastInteractionTime = System.currentTimeMillis() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus(scope)
    }

    // 10 秒无操作自动关闭
    LaunchedEffect(lastInteractionTime) {
        val base = lastInteractionTime
        delay(10000)
        // 如果期间没有新的交互，则关闭
        if (base == lastInteractionTime) onHideDialog()
    }

    Dialog(onDismissRequest = { onHideDialog() }) {
        Surface(
            modifier = modifier
                .invalidateDrawOnRecompose()
                .consumeSuppressedShortcutRelease()
                .width(240.dp),
            color = Color.Black.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                TvText(
                    text = "播放速度",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp
                )

                Column(
                    modifier = Modifier
                        .focusRequester(focusRequester)
                        .focusable()
                        .fillMaxWidth()
                        .onPreviewKeyEvent {
                            if (it.key == Key.DirectionUp || it.key == Key.DirectionDown || it.key == Key.DirectionLeft || it.key == Key.DirectionRight) {
                                if (it.type == KeyEventType.KeyDown) {
                                    touch()
                                    var newValue = if (it.key == Key.DirectionUp || it.key == Key.DirectionRight)
                                        speed + step
                                    else
                                        speed - step
                                    if (newValue < min) newValue = min
                                    if (newValue > max) newValue = max
                                    onSpeedChange(newValue)
                                }
                            }
                            false
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropUp,
                        contentDescription = null,
                        tint = Color.White
                    )
                    TvText(text = "${speed}x", color = Color.White, fontSize = 16.sp)
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun RotationDialog(
    modifier: Modifier = Modifier,
    rotation: VideoRotation,
    onHideDialog: () -> Unit,
    onRotationChange: (VideoRotation) -> Unit
) {
    val scope = rememberCoroutineScope()
    val options = remember { VideoRotation.entries }
    val context = LocalContext.current
    val focusRequesters = remember { options.associateWith { FocusRequester() } }
    var lastInteractionTime by remember { mutableStateOf(System.currentTimeMillis()) }

    fun touch() { lastInteractionTime = System.currentTimeMillis() }

    LaunchedEffect(rotation) {
        focusRequesters[rotation]?.requestFocus(scope)
    }

    // 自动关闭逻辑：15秒无交互
    LaunchedEffect(lastInteractionTime) {
        val base = lastInteractionTime
        delay(15000)
        if (base == lastInteractionTime) onHideDialog()
    }

    Dialog(onDismissRequest = { onHideDialog() }) {
        Surface(
            modifier = modifier
                .invalidateDrawOnRecompose()
                .consumeSuppressedShortcutRelease()
                .width(240.dp),
            color = Color.Black.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                TvText(
                    text = stringResource(R.string.video_player_menu_picture_rotation),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp
                )

                Column {
                    options.forEach { option ->
                        val selected = option == rotation
                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, start = 8.dp, end = 8.dp)
                                .focusRequester(focusRequesters[option]!!),
                            shape = ButtonDefaults.shape(MaterialTheme.shapes.medium),
                            scale = ButtonDefaults.scale(focusedScale = 1f),
                            colors = ButtonDefaults.colors(
                                containerColor = if (selected) MaterialTheme.colorScheme.inverseSurface.copy(
                                    alpha = 0.4f
                                ) else Color.Transparent,
                                contentColor = Color.White,
                                focusedContainerColor = MaterialTheme.colorScheme.inverseSurface,
                                focusedContentColor = Color.Black
                            ),
                            onClick = { touch(); onRotationChange(option); }
                        ) {
                            TvText(
                                modifier = Modifier.fillMaxWidth(),
                                text = option.getDisplayName(context),
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubtitleDialog(
    modifier: Modifier = Modifier,
    subtitle: Subtitle,
    availableSubtitleTracks: List<Subtitle>,
    onHideDialog: () -> Unit,
    onSubtitleChange: (Subtitle) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val focusRequesters = remember { availableSubtitleTracks.map { it.id }.associateWith { FocusRequester() } }
    var lastInteractionTime by remember { mutableStateOf(System.currentTimeMillis()) }

    fun touch() { lastInteractionTime = System.currentTimeMillis() }

    LaunchedEffect(subtitle) {
        focusRequesters[subtitle.id]?.requestFocus(scope)
    }

    LaunchedEffect(lastInteractionTime) {
        val base = lastInteractionTime
        delay(15000)
        if (base == lastInteractionTime) onHideDialog()
    }

    Dialog(onDismissRequest = { onHideDialog() }) {
        Surface(
            modifier = modifier
                .invalidateDrawOnRecompose()
                .consumeSuppressedShortcutRelease()
                .width(240.dp),
            color = Color.Black.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                TvText(
                    text = stringResource(R.string.video_player_menu_subtitle_switch),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp
                )

                Column {
                    availableSubtitleTracks.forEach { option ->
                        val selected = option == subtitle
                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, start = 8.dp, end = 8.dp)
                                .focusRequester(focusRequesters[option.id]!!),
                            shape = ButtonDefaults.shape(MaterialTheme.shapes.medium),
                            scale = ButtonDefaults.scale(focusedScale = 1f),
                            colors = ButtonDefaults.colors(
                                containerColor = if (selected) MaterialTheme.colorScheme.inverseSurface.copy(
                                    alpha = 0.4f
                                ) else Color.Transparent,
                                contentColor = Color.White,
                                focusedContainerColor = MaterialTheme.colorScheme.inverseSurface,
                                focusedContentColor = Color.Black
                            ),
                            onClick = { touch(); onSubtitleChange(option) }
                        ) {
                            TvText(
                                modifier = Modifier.fillMaxWidth(),
                                text = option.langDoc,
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveQualityDialog(
    modifier: Modifier = Modifier,
    availableLiveQualities: List<Pair<Int, String>>,
    currentLiveQn: Int,
    onHideDialog: () -> Unit,
    onLiveQualityChange: (Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    val focusRequesters = remember { availableLiveQualities.associate { it.first to FocusRequester() } }
    var lastInteractionTime by remember { mutableStateOf(System.currentTimeMillis()) }

    fun touch() { lastInteractionTime = System.currentTimeMillis() }

    LaunchedEffect(currentLiveQn) {
        focusRequesters[currentLiveQn]?.requestFocus(scope)
    }

    LaunchedEffect(lastInteractionTime) {
        val base = lastInteractionTime
        delay(15000)
        if (base == lastInteractionTime) onHideDialog()
    }

    Dialog(onDismissRequest = { onHideDialog() }) {
        Surface(
            modifier = modifier
                .invalidateDrawOnRecompose()
                .consumeSuppressedShortcutRelease()
                .width(240.dp),
            color = Color.Black.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                TvText(
                    text = "直播画质",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp
                )

                Column {
                    availableLiveQualities.forEach { (qn, description) ->
                        val selected = qn == currentLiveQn
                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, start = 8.dp, end = 8.dp)
                                .focusRequester(focusRequesters[qn]!!),
                            shape = ButtonDefaults.shape(MaterialTheme.shapes.medium),
                            scale = ButtonDefaults.scale(focusedScale = 1f),
                            colors = ButtonDefaults.colors(
                                containerColor = if (selected) MaterialTheme.colorScheme.inverseSurface.copy(
                                    alpha = 0.4f
                                ) else Color.Transparent,
                                contentColor = Color.White,
                                focusedContainerColor = MaterialTheme.colorScheme.inverseSurface,
                                focusedContentColor = Color.Black
                            ),
                            onClick = { touch(); onLiveQualityChange(qn) }
                        ) {
                            TvText(
                                modifier = Modifier.fillMaxWidth(),
                                text = description,
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResolutionDialog(
    modifier: Modifier = Modifier,
    availableResolutions: List<Resolution>,
    currentResolution: Resolution,
    onHideDialog: () -> Unit,
    onResolutionChange: (Resolution) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val focusRequesters = remember { availableResolutions.associateWith { FocusRequester() } }
    var lastInteractionTime by remember { mutableStateOf(System.currentTimeMillis()) }

    fun touch() { lastInteractionTime = System.currentTimeMillis() }

    LaunchedEffect(currentResolution) {
        focusRequesters[currentResolution]?.requestFocus(scope)
    }

    LaunchedEffect(lastInteractionTime) {
        val base = lastInteractionTime
        delay(15000)
        if (base == lastInteractionTime) onHideDialog()
    }

    Dialog(onDismissRequest = { onHideDialog() }) {
        Surface(
            modifier = modifier
                .invalidateDrawOnRecompose()
                .consumeSuppressedShortcutRelease()
                .width(240.dp),
            color = Color.Black.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                TvText(
                    text = "画质",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp
                )

                Column {
                    availableResolutions.forEach { resolution ->
                        val selected = resolution == currentResolution
                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, start = 8.dp, end = 8.dp)
                                .focusRequester(focusRequesters[resolution]!!),
                            shape = ButtonDefaults.shape(MaterialTheme.shapes.medium),
                            scale = ButtonDefaults.scale(focusedScale = 1f),
                            colors = ButtonDefaults.colors(
                                containerColor = if (selected) MaterialTheme.colorScheme.inverseSurface.copy(
                                    alpha = 0.4f
                                ) else Color.Transparent,
                                contentColor = Color.White,
                                focusedContainerColor = MaterialTheme.colorScheme.inverseSurface,
                                focusedContentColor = Color.Black
                            ),
                            onClick = { touch(); onResolutionChange(resolution) }
                        ) {
                            TvText(
                                modifier = Modifier.fillMaxWidth(),
                                text = resolution.getShortDisplayName(context),
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioDialog(
    modifier: Modifier = Modifier,
    availableAudio: List<Audio>,
    currentAudio: Audio,
    onHideDialog: () -> Unit,
    onAudioChange: (Audio) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val audioList = remember(availableAudio) {
        availableAudio.sortedBy { it.ordinal }
    }
    val focusRequesters = remember { audioList.associateWith { FocusRequester() } }
    val effectiveCurrentAudio = remember(currentAudio, audioList) {
        if (audioList.contains(currentAudio)) currentAudio else audioList.first()
    }
    var lastInteractionTime by remember { mutableStateOf(System.currentTimeMillis()) }

    fun touch() { lastInteractionTime = System.currentTimeMillis() }

    LaunchedEffect(effectiveCurrentAudio) {
        focusRequesters[effectiveCurrentAudio]?.requestFocus(scope)
    }

    LaunchedEffect(lastInteractionTime) {
        val base = lastInteractionTime
        delay(15000)
        if (base == lastInteractionTime) onHideDialog()
    }

    Dialog(onDismissRequest = { onHideDialog() }) {
        Surface(
            modifier = modifier
                .invalidateDrawOnRecompose()
                .consumeSuppressedShortcutRelease()
                .width(240.dp),
            color = Color.Black.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                TvText(
                    text = "音频质量",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp
                )

                Column {
                    audioList.forEach { audio ->
                        val selected = audio == effectiveCurrentAudio
                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, start = 8.dp, end = 8.dp)
                                .focusRequester(focusRequesters[audio]!!),
                            shape = ButtonDefaults.shape(MaterialTheme.shapes.medium),
                            scale = ButtonDefaults.scale(focusedScale = 1f),
                            colors = ButtonDefaults.colors(
                                containerColor = if (selected) MaterialTheme.colorScheme.inverseSurface.copy(
                                    alpha = 0.4f
                                ) else Color.Transparent,
                                contentColor = Color.White,
                                focusedContainerColor = MaterialTheme.colorScheme.inverseSurface,
                                focusedContentColor = Color.Black
                            ),
                            onClick = { touch(); onAudioChange(audio) }
                        ) {
                            TvText(
                                modifier = Modifier.fillMaxWidth(),
                                text = audio.getDisplayName(context),
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveLineDialog(
    modifier: Modifier = Modifier,
    lines: List<LiveStreamLine>,
    currentLineIndex: Int,
    onHideDialog: () -> Unit,
    onLineChange: (Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val focusRequesters = remember(lines) {
        lines.associate { it.index to FocusRequester() }
    }
    var lastInteractionTime by remember { mutableStateOf(System.currentTimeMillis()) }

    fun touch() { lastInteractionTime = System.currentTimeMillis() }

    LaunchedEffect(lines, currentLineIndex) {
        val requester = focusRequesters[currentLineIndex]
            ?: lines.firstOrNull()?.let { focusRequesters[it.index] }
        requester?.requestFocus(scope)
    }

    LaunchedEffect(lastInteractionTime) {
        val base = lastInteractionTime
        delay(15000)
        if (base == lastInteractionTime) onHideDialog()
    }

    Dialog(onDismissRequest = { onHideDialog() }) {
        Surface(
            modifier = modifier.invalidateDrawOnRecompose().width(240.dp).consumeSuppressedShortcutRelease(),
            color = Color.Black.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                TvText(
                    text = "直播线路",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp
                )

                Column {
                    lines.forEach { line ->
                        val selected = line.index == currentLineIndex
                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, start = 8.dp, end = 8.dp)
                                .focusRequester(focusRequesters[line.index]!!),
                            shape = ButtonDefaults.shape(MaterialTheme.shapes.medium),
                            scale = ButtonDefaults.scale(focusedScale = 1f),
                            colors = ButtonDefaults.colors(
                                containerColor = if (selected) MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.4f) else Color.Transparent,
                                contentColor = Color.White,
                                focusedContainerColor = MaterialTheme.colorScheme.inverseSurface,
                                focusedContentColor = Color.Black
                            ),
                            onClick = {
                                touch()
                                onLineChange(line.index)
                                onHideDialog()
                            }
                        ) {
                            TvText(
                                modifier = Modifier.fillMaxWidth(),
                                text = line.displayName,
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Clock(
    modifier: Modifier = Modifier,
    hour: Int,
    minute: Int,
    second: Int
) {
    TvText(
        modifier = modifier,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        style = TextStyle(
            shadow = Shadow(
                color = Color.Black,
                blurRadius = 4f
            )
        ),
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontSize = 32.sp)) {
                append("$hour".padStart(2, '0'))
                append(":")
                append("$minute".padStart(2, '0'))
            }
            withStyle(SpanStyle(fontSize = 18.sp)) {
                append(":")
                append("$second".padStart(2, '0'))
            }
        }
    )
}

@Preview
@Composable
private fun ClockPreview() {
    val clock = Triple(12, 30, 30)
    MaterialTheme {
        Clock(
            hour = clock.first,
            minute = clock.second,
            second = clock.third
        )
    }
}

@Preview(device = "id:tv_1080p")
@Composable
private fun ControllerVideoInfoPreview() {
    var show by remember { mutableStateOf(true) }

    val clockState = VideoPlayerClockState(hour = 12, minute = 30, second = 30)
    CompositionLocalProvider(
        LocalVideoPlayerVideoInfoData provides VideoPlayerVideoInfoData(
            title = "【A320】民航史上最佳逆袭！A320的前世今生！民航史上最佳逆袭！A320的前世今生！",
            partTitle = "2023车队车手介绍分析预测 2023车队车手介绍分析预测 2023车队车手介绍分析预测",
            upName = "upName",
            play = 1,
            danmaku = 1,
            pubTime = "2025-08-05"
        ),
        LocalVideoPlayerClockState provides clockState,
        LocalVideoPlayerSeekThumbData provides VideoPlayerSeekThumbData(
            idleIcon = "",
            movingIcon = ""
        )
    ) {
        MaterialTheme {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Button(onClick = { show = !show }) {
                    TvText(text = "Switch")
                }
            }
            ControllerVideoInfo(
                modifier = Modifier.fillMaxSize(),
                show = show,
                playSpeed = 1.25f,
                onHideInfo = {},
                onPlay = {},
                onPause = {},
                onPlaySpeedChange = {},
                onOpenUpSpace = {},
                onRefreshVideo = {},
                onOpenDanmaku = {},
                onHideDanmaku = {},
                onOpenPlayList = {},
                onOpenRelatedVideo = {},
                onOpenSetting = {},
                onPlayModeChange = {},
                onRotationChange = {},
                userActionContent = { _, _, _, _ ->
                    // User action buttons go here
                },
                onSeekBack = {},
                onSeekForward = {},
                onSubtitleChange = {},
                onLoadNextVideo = {}
            )
        }
    }
}


@Preview
@Composable
private fun SpeedDialogPreview() {
    SpeedDialog(
        speed = 1.25f,
        onHideDialog = {},
        onSpeedChange = {}
    )
}

@Preview
@Composable
private fun RotationDialogPreview() {
    RotationDialog(
        rotation = VideoRotation.Rotate90,
        onHideDialog = {},
        onRotationChange = {}
    )
}