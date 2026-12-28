package dev.aaa1115910.bv.player.tv.controller

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.biliapi.entity.video.Subtitle
import dev.aaa1115910.bv.player.AbstractVideoPlayer
import dev.aaa1115910.bv.player.entity.Audio
import dev.aaa1115910.bv.player.entity.AudioBalanceLevel
import dev.aaa1115910.bv.player.danmaku.DanmakuLaneDensity
import dev.aaa1115910.bv.player.entity.DanmakuType
import dev.aaa1115910.bv.player.entity.LiveCodec
import dev.aaa1115910.bv.player.entity.LocalVideoPlayerConfigData
import dev.aaa1115910.bv.player.entity.LocalVideoPlayerDebugInfoData
import dev.aaa1115910.bv.player.entity.LocalVideoPlayerSeekState
import dev.aaa1115910.bv.player.entity.LocalVideoPlayerStateData
import dev.aaa1115910.bv.player.entity.LocalVideoPlayerVideoInfoData
import dev.aaa1115910.bv.player.entity.PlayMode
import dev.aaa1115910.bv.player.entity.PlayerKeyBindings
import dev.aaa1115910.bv.player.entity.PlayerKeyGesture
import dev.aaa1115910.bv.player.entity.PlayerKeyEventSuppressor
import dev.aaa1115910.bv.player.entity.PlayerShortcutAction
import dev.aaa1115910.bv.player.entity.Resolution
import dev.aaa1115910.bv.player.entity.VideoAspectRatio
import dev.aaa1115910.bv.player.entity.VideoCodec
import dev.aaa1115910.bv.player.entity.VideoListItem
import dev.aaa1115910.bv.player.entity.VideoRotation
import dev.aaa1115910.bv.player.entity.canonicalPlayerKeyCode
import dev.aaa1115910.bv.player.entity.KEYCODE_CENTER_LONG
import dev.aaa1115910.bv.player.entity.isBackPlayerKey
import dev.aaa1115910.bv.player.entity.isConfirmPlayerKey
import dev.aaa1115910.bv.player.seekbar.SeekMoveState
import dev.aaa1115910.bv.player.shared.R
import dev.aaa1115910.bv.util.fInfo
import dev.aaa1115910.bv.util.toast
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun VideoPlayerController(
    modifier: Modifier = Modifier,
    videoPlayer: AbstractVideoPlayer,
    playerSeekForwardStep: Int = 10,
    playerSeekBackwardStep: Int = 5,
    showBottomProgressBar: Boolean = false,
    doubleBackToExit: Boolean = true,

    isShowSkipTip: Boolean = false,
    showRelatedVideos: Boolean = false,
    onToggleRelatedVideos: (Boolean) -> Unit,
    showRelatedRooms: Boolean = false,
    onToggleRelatedRooms: (Boolean) -> Unit = {},
    onSwitchNextRoom: () -> Unit = {},
    registerShowInfoProvider: ((() -> Boolean) -> Unit) = {},
    registerShowVideoListProvider: ((() -> Boolean) -> Unit) = {},
    onViewerCountTipCanShowChanged: (Boolean) -> Unit = {},
    viewerCountText: String = "",

    //player events
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onExit: () -> Unit,
    onGoTime: (time: Long) -> Unit,
    onSeekToVideoEnd: () -> Unit,
    onBackToHistory: () -> Unit,
    onPlayNewVideo: (VideoListItem) -> Unit,

    onOpenUpSpace: () -> Unit,
    onRefreshVideo: () -> Unit,
    onOpenDanmaku: () -> Unit,
    onHideDanmaku: () -> Unit,
    onPlayModeChange: (PlayMode) -> Unit,
    userActionContent: UserActionContent,

    //menu events
    onResolutionChange: (Resolution) -> Unit,
    onCodecChange: (VideoCodec) -> Unit,
    onAspectRatioChange: (VideoAspectRatio) -> Unit,
    onRotationChange: (VideoRotation) -> Unit,
    onPlaySpeedChange: (Float) -> Unit,
    onAudioChange: (Audio) -> Unit,
    onLiveQualityChange: (Int) -> Unit = {},
    onLiveCodecChange: (LiveCodec) -> Unit = {},
    onLiveLineChange: (Int) -> Unit = {},
    onDanmakuSwitchChange: (List<DanmakuType>) -> Unit,
    onDanmakuSizeChange: (Float) -> Unit,
    onDanmakuOpacityChange: (Float) -> Unit,
    onDanmakuAreaChange: (Float) -> Unit,
    onDanmakuMaskChange: (Boolean) -> Unit,
    onDanmakuLaneDensityChange: (DanmakuLaneDensity) -> Unit,
    onDanmakuRollingDurationFactorChange: (Float) -> Unit,
    onDanmakuFilterLevelChange: (Int) -> Unit = {},
    onSubtitleChange: (Subtitle) -> Unit,
    onSubtitleSizeChange: (TextUnit) -> Unit,
    onSubtitleBackgroundOpacityChange: (Float) -> Unit,
    onSubtitleBottomPadding: (Dp) -> Unit,
    onLoadNextVideo: (Boolean) -> Unit,
    openPlayListRequestToken: Long = 0L,
    onDebugInfoChange: (Boolean) -> Unit = {},
    onAudioBalanceLevelChange: (AudioBalanceLevel) -> Unit = {},

    onRequestFocus: () -> Unit,
    onShowComment: () -> Unit = {},
    onShowDescription: () -> Unit = {},
    onShowVideoDetail: () -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val videoPlayerConfigData = LocalVideoPlayerConfigData.current
    val videoPlayerSeekState = LocalVideoPlayerSeekState.current
    val videoPlayerStateData = LocalVideoPlayerStateData.current
    val videoPlayerDebugInfoData = LocalVideoPlayerDebugInfoData.current
    val videoPlayerVideoInfoData = LocalVideoPlayerVideoInfoData.current
    val logger = KotlinLogging.logger {}
    val scope = rememberCoroutineScope()

    var showListController by remember { mutableStateOf(false) }
    var showMenuController by remember { mutableStateOf(false) }
    var showSeekController by remember { mutableStateOf(false) }
    var showInfo by remember { mutableStateOf(false) }
    val showClickableControllers by remember { derivedStateOf { showInfo || showListController || showMenuController } }

    var lastPressBack by remember { mutableLongStateOf(0L) }
    var hasFocus by remember { mutableStateOf(false) }
    // 长按加速播放状态
    var isLongPressSpeedUp by remember { mutableStateOf(false) }
    var savedSpeedBeforeLongPress by remember { mutableStateOf(1f) }
    var panelRequest by remember { mutableStateOf<VideoPlayerInfoPanel?>(null) }

    val playerKeyBindings = remember(videoPlayerConfigData.playerKeyBindings) {
        PlayerKeyBindings.parse(videoPlayerConfigData.playerKeyBindings)
    }
    var shortcutLongPressedKey by remember { mutableIntStateOf(0) }
    var shortcutAwaitingDoubleKey by remember { mutableIntStateOf(0) }
    var shortcutAwaitingDoubleTime by remember { mutableLongStateOf(0L) }
    var shortcutPendingShortJob by remember { mutableStateOf<Job?>(null) }
    var shortcutDeferredBuiltInKey by remember { mutableIntStateOf(0) }

    var goTime by remember { mutableLongStateOf(0L) }
    var seekChangeCount by remember { mutableIntStateOf(0) }
    var lastSeekChangeTime by remember { mutableLongStateOf(0L) }
    var moveState by remember { mutableStateOf(SeekMoveState.Idle) }

    // 使用协程Job来替代CountDownTimer以确保线程安全
    var hideVideoInfoJob by remember { mutableStateOf<Job?>(null) }
    var autoSeekConfirmJob by remember { mutableStateOf<Job?>(null) }
    val isSeekToVideoEnd = {
        val duration = videoPlayerSeekState.duration
        duration > 0L && goTime >= (duration - 1000L).coerceAtLeast(0L)
    }

    val openSeekController = {
        if (!videoPlayerConfigData.isLive) {
            if (!showSeekController) goTime = videoPlayerSeekState.position
            showSeekController = true
            showInfo = false
        }
    }

    val resetAutoSeekConfirmTimer = {
        autoSeekConfirmJob?.cancel()
        if (showSeekController) {
            autoSeekConfirmJob = scope.launch {
                delay(1000)
                if (showSeekController) {
                    if (isSeekToVideoEnd()) {
                        onSeekToVideoEnd()
                    } else {
                        onGoTime(goTime)
                        if (!videoPlayer.isPlaying) onPlay()
                    }
                    withContext(Dispatchers.Main) {
                        moveState = SeekMoveState.Idle
                        showSeekController = false
                    }
                }
            }
        }
    }

    val calCoefficient = {
        if (System.currentTimeMillis() - lastSeekChangeTime < 200) {
            seekChangeCount++
            seekChangeCount / 5
        } else {
            seekChangeCount = 0
            0
        }
    }

    val onTimeForward = {
        if (!videoPlayerConfigData.isLive) {
            val baseTime = playerSeekForwardStep * 1000L // 转换为毫秒
            val targetTime = goTime + (baseTime + calCoefficient() * 5000)
            val duration = videoPlayerSeekState.duration
            goTime = if (targetTime > duration) duration else targetTime
            lastSeekChangeTime = System.currentTimeMillis()
            moveState = SeekMoveState.Forward
            resetAutoSeekConfirmTimer()
            logger.info { "onTimeForward: [current=${videoPlayer.currentPosition}, goTime=$goTime]" }
        }
    }
    val onTimeBack = {
        if (!videoPlayerConfigData.isLive) {
            val baseTime = playerSeekBackwardStep * 1000L // 转换为毫秒
            val targetTime = goTime - (baseTime + calCoefficient() * 5000)
            goTime = if (targetTime < 0) 0 else targetTime
            lastSeekChangeTime = System.currentTimeMillis()
            moveState = SeekMoveState.Backward
            resetAutoSeekConfirmTimer()
            logger.info { "onTimeBack: [current=${videoPlayer.currentPosition}, goTime=$goTime]" }
        }
    }

    val startSpeedUp = {
        if (!isLongPressSpeedUp) {
            savedSpeedBeforeLongPress = videoPlayer.speed
            videoPlayer.speed = videoPlayerConfigData.longPressSpeed
            isLongPressSpeedUp = true
            logger.fInfo { "Speed up: ${videoPlayerConfigData.longPressSpeed}x" }
        }
    }
    val stopSpeedUp = {
        if (isLongPressSpeedUp) {
            videoPlayer.speed = savedSpeedBeforeLongPress
            isLongPressSpeedUp = false
            logger.fInfo { "Speed restored: ${savedSpeedBeforeLongPress}x" }
        }
    }
    val openInfoPanel = { panel: VideoPlayerInfoPanel ->
        showListController = false
        showSeekController = false
        showMenuController = false
        showInfo = true
        panelRequest = panel
    }
    val performPlayerShortcut = { action: PlayerShortcutAction, fromLongPress: Boolean ->
        logger.fInfo { "Shortcut action: $action (longPress=$fromLongPress)" }
        when (action) {
            PlayerShortcutAction.ShowPlayList -> {
                if (!videoPlayerConfigData.isLive) {
                    showInfo = false
                    showMenuController = false
                    showSeekController = false
                    showListController = true
                }
            }

            PlayerShortcutAction.ShowControlBar -> {
                showListController = false
                showMenuController = false
                showSeekController = false
                showInfo = true
            }

            PlayerShortcutAction.ShowRelated -> {
                showInfo = false
                if (videoPlayerConfigData.isLive) {
                    if (!showRelatedRooms) onToggleRelatedRooms(true)
                } else {
                    if (!showRelatedVideos) onToggleRelatedVideos(true)
                }
            }

            PlayerShortcutAction.ShowPlayerSettings -> {
                showInfo = false
                showListController = false
                showSeekController = false
                showMenuController = true
            }

            PlayerShortcutAction.SpeedUp -> {
                if (fromLongPress) startSpeedUp()
                else if (isLongPressSpeedUp) stopSpeedUp()
                else startSpeedUp()
            }

            PlayerShortcutAction.NextVideo -> {
                if (videoPlayerConfigData.isLive) onSwitchNextRoom() else onLoadNextVideo(false)
            }

            PlayerShortcutAction.Refresh -> onRefreshVideo()
            PlayerShortcutAction.PlaySpeed -> {
                if (!videoPlayerConfigData.isLive) openInfoPanel(VideoPlayerInfoPanel.PlaySpeed)
            }

            PlayerShortcutAction.LiveLine -> {
                if (videoPlayerConfigData.isLive && videoPlayerConfigData.availableLiveLines.isNotEmpty()) {
                    openInfoPanel(VideoPlayerInfoPanel.LiveLine)
                }
            }

            PlayerShortcutAction.OpenUpSpace -> onOpenUpSpace()
            PlayerShortcutAction.Rotation -> openInfoPanel(VideoPlayerInfoPanel.Rotation)
            PlayerShortcutAction.Comment -> {
                if (!videoPlayerConfigData.isLive) {
                    showInfo = false
                    onShowComment()
                }
            }

            PlayerShortcutAction.Subtitle -> {
                if (!videoPlayerConfigData.isLive && videoPlayerConfigData.availableSubtitleTracks.isNotEmpty()) {
                    openInfoPanel(VideoPlayerInfoPanel.Subtitle)
                }
            }

            PlayerShortcutAction.ToggleDanmaku -> {
                if (videoPlayerConfigData.showDanmaku) onHideDanmaku() else onOpenDanmaku()
            }

            PlayerShortcutAction.PlayMode -> {
                if (!videoPlayerConfigData.isLive) openInfoPanel(VideoPlayerInfoPanel.PlayMode)
            }

            PlayerShortcutAction.VideoDetail -> {
                if (!videoPlayerConfigData.isLive && !videoPlayerConfigData.fromSeason) {
                    showInfo = false
                    onShowVideoDetail()
                }
            }

            PlayerShortcutAction.Description -> {
                if (!videoPlayerConfigData.isLive) {
                    showInfo = false
                    onShowDescription()
                }
            }

            PlayerShortcutAction.Resolution -> {
                val available = if (videoPlayerConfigData.isLive) {
                    videoPlayerConfigData.availableLiveQualities.isNotEmpty()
                } else {
                    videoPlayerConfigData.availableResolutions.isNotEmpty()
                }
                if (available) openInfoPanel(VideoPlayerInfoPanel.Resolution)
            }

            PlayerShortcutAction.AudioCodec -> {
                if (!videoPlayerConfigData.isLive && videoPlayerConfigData.availableAudio.isNotEmpty()) {
                    openInfoPanel(VideoPlayerInfoPanel.Audio)
                }
            }
        }
    }
    val performBackPress = {
        // 有任何控制器显示中，先隐藏控制器
        if (showSeekController || showListController || showMenuController || showInfo || showRelatedVideos || showRelatedRooms) {
            logger.fInfo { "隐藏控制器" }
            scope.launch(Dispatchers.Main) {
                showSeekController = false
                showListController = false
                showMenuController = false
                showInfo = false
                onToggleRelatedVideos(false)
                onToggleRelatedRooms(false)
                hideVideoInfoJob?.cancel()
            }
        } else if (!videoPlayer.isPlaying || !doubleBackToExit) {
            logger.fInfo { "Exiting video player" }
            onExit()
        } else {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastPressBack < 1000 * 3) {
                logger.fInfo { "Exiting video player" }
                onExit()
            } else {
                lastPressBack = currentTime
                R.string.video_player_press_back_again_to_exit.toast(context)
            }
        }
    }
    val performConfirmShortPress = {
        @Suppress("KotlinConstantConditions")
        if (!showClickableControllers && videoPlayerStateData.showBackToHistory) {
            onBackToHistory()
        } else if (showSeekController) {
            if (isSeekToVideoEnd()) {
                onSeekToVideoEnd()
            } else {
                onGoTime(goTime)
                if (!videoPlayer.isPlaying) onPlay()
            }
            scope.launch(Dispatchers.Main) {
                moveState = SeekMoveState.Idle
                showSeekController = false
            }
        } else {
            if (videoPlayer.isPlaying)
                onPause()
            else if (videoPlayer.currentPosition >= videoPlayer.duration) {
                goTime = 0
                onGoTime(0)
            } else
                onPlay()
        }
    }
    val performSingleTapFallback = { keyCode: Int, shortAction: PlayerShortcutAction? ->
        when {
            shortAction != null -> performPlayerShortcut(shortAction, false)
            isBackPlayerKey(keyCode) -> performBackPress()
            keyCode == android.view.KeyEvent.KEYCODE_DPAD_CENTER ||
                keyCode == android.view.KeyEvent.KEYCODE_SPACE -> performConfirmShortPress()
            keyCode == android.view.KeyEvent.KEYCODE_DPAD_LEFT -> {
                openSeekController()
                onTimeBack()
            }

            keyCode == android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> {
                openSeekController()
                onTimeForward()
            }

            keyCode == android.view.KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                openSeekController()
                onTimeForward()
            }

            keyCode == android.view.KeyEvent.KEYCODE_MEDIA_REWIND -> {
                openSeekController()
                onTimeBack()
            }

            keyCode == android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                if (videoPlayer.isPlaying) onPause() else onPlay()
            }

            keyCode == android.view.KeyEvent.KEYCODE_MEDIA_PLAY -> {
                if (!videoPlayer.isPlaying) onPlay()
            }

            keyCode == android.view.KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                if (videoPlayer.isPlaying) onPause()
            }
        }
    }

    fun handleShortcutKeyEvent(event: androidx.compose.ui.input.key.KeyEvent): Boolean {
        val native = event.nativeKeyEvent
        val rawKey = native.keyCode
        val isDown = event.type == KeyEventType.KeyDown
        val isUp = event.type == KeyEventType.KeyUp
        if (!isDown && !isUp) return false

        // 上一次长按的 KeyUp 可能已被新界面消费，这里是全新按下时清理残留状态
        if (isDown && native.repeatCount == 0) {
            shortcutLongPressedKey = 0
        }
        if (PlayerKeyEventSuppressor.consumeIfSuppressed(rawKey, native.action, native.repeatCount)) return true

        val canonicalKey = canonicalPlayerKeyCode(rawKey)
        // 等待双击判定的期间按下了其他按键：取消延迟的短按动作，避免之后误弹出界面
        if (shortcutAwaitingDoubleKey != 0 && shortcutAwaitingDoubleKey != canonicalKey) {
            shortcutPendingShortJob?.cancel()
            shortcutPendingShortJob = null
            shortcutAwaitingDoubleKey = 0
        }
        val shortAction = playerKeyBindings.actionOf(canonicalKey, PlayerKeyGesture.Short)
        val longAction = playerKeyBindings.actionOf(canonicalKey, PlayerKeyGesture.Long)
        val doubleAction = playerKeyBindings.actionOf(canonicalKey, PlayerKeyGesture.Double)
        val managed = shortAction != null || longAction != null || doubleAction != null
        val isConfirm = isConfirmPlayerKey(rawKey)
        val isPlayPauseBuiltIn = isConfirm || rawKey == android.view.KeyEvent.KEYCODE_SPACE
        val isRepeatBuiltIn = rawKey == android.view.KeyEvent.KEYCODE_DPAD_LEFT ||
            rawKey == android.view.KeyEvent.KEYCODE_DPAD_RIGHT ||
            rawKey == android.view.KeyEvent.KEYCODE_MEDIA_FAST_FORWARD ||
            rawKey == android.view.KeyEvent.KEYCODE_MEDIA_REWIND

        if (isDown) {
            // 长按动作在识别到长按的 KeyDown 立即执行（保证界面即时响应），
            // 同时登记吞掉这次按下剩余的 KeyDown 重复和 KeyUp，避免焦点已移到新界面时误触发
            // KEYCODE_CENTER_LONG：部分设备长按确认键时下发的事件
            if (rawKey == KEYCODE_CENTER_LONG) {
                if (shortcutLongPressedKey != canonicalKey) {
                    shortcutLongPressedKey = canonicalKey
                    shortcutDeferredBuiltInKey = 0
                    shortcutPendingShortJob?.cancel()
                    shortcutAwaitingDoubleKey = 0
                    if (longAction != null) {
                        if (longAction != PlayerShortcutAction.SpeedUp) {
                            PlayerKeyEventSuppressor.suppressRelease(rawKey)
                        }
                        performPlayerShortcut(longAction, true)
                    }
                }
                return true
            }
            if (native.isLongPress) {
                if (shortcutLongPressedKey == canonicalKey) {
                    // 长按未绑定操作时，左/右键等持续按键的交由内置快退/快进处理
                    if (isRepeatBuiltIn && longAction == null) return false
                    return longAction != null || managed || isPlayPauseBuiltIn
                }
                shortcutLongPressedKey = canonicalKey
                shortcutDeferredBuiltInKey = 0
                shortcutPendingShortJob?.cancel()
                shortcutAwaitingDoubleKey = 0
                if (longAction != null) {
                    if (longAction != PlayerShortcutAction.SpeedUp) {
                        PlayerKeyEventSuppressor.suppressRelease(rawKey)
                    }
                    performPlayerShortcut(longAction, true)
                    return true
                }
                if (isRepeatBuiltIn) return false
                return isPlayPauseBuiltIn || shortAction != null || doubleAction != null
            }
            // 首次按下：短按/双击绑定的按键直接吞掉；仅长按绑定且原本在按下时触发动作的按键
            // （左/右键快退快进等）先吞掉按下，短按行为延迟到 KeyUp 执行，避免长按动作附带触发一次原动作
            if (shortAction != null || doubleAction != null) return true
            if (longAction != null && isRepeatBuiltIn) {
                shortcutDeferredBuiltInKey = canonicalKey
                return true
            }
            return false
        }

        // KeyUp
        if (shortcutLongPressedKey == canonicalKey) {
            shortcutLongPressedKey = 0
            shortcutDeferredBuiltInKey = 0
            if (longAction == PlayerShortcutAction.SpeedUp) stopSpeedUp()
            return longAction != null || managed || isPlayPauseBuiltIn || isRepeatBuiltIn
        }
        if (shortcutDeferredBuiltInKey == canonicalKey) {
            shortcutDeferredBuiltInKey = 0
            if (shortAction == null && doubleAction == null) {
                performSingleTapFallback(canonicalKey, null)
                return true
            }
        }
        if (shortAction == null && doubleAction == null) return false

        if (doubleAction != null) {
            val now = System.currentTimeMillis()
            if (shortcutAwaitingDoubleKey == canonicalKey && now - shortcutAwaitingDoubleTime < 300) {
                shortcutPendingShortJob?.cancel()
                shortcutPendingShortJob = null
                shortcutAwaitingDoubleKey = 0
                performPlayerShortcut(doubleAction, false)
                return true
            }
            if (shortcutAwaitingDoubleKey != 0 && shortcutAwaitingDoubleKey != canonicalKey) {
                val pendingKey = shortcutAwaitingDoubleKey
                val pendingShortAction = playerKeyBindings.actionOf(pendingKey, PlayerKeyGesture.Short)
                shortcutPendingShortJob?.cancel()
                shortcutAwaitingDoubleKey = 0
                performSingleTapFallback(pendingKey, pendingShortAction)
            }
            shortcutAwaitingDoubleKey = canonicalKey
            shortcutAwaitingDoubleTime = now
            shortcutPendingShortJob = scope.launch {
                delay(300)
                if (shortcutAwaitingDoubleKey == canonicalKey) {
                    shortcutAwaitingDoubleKey = 0
                    performSingleTapFallback(canonicalKey, shortAction)
                }
            }
            return true
        }

        performPlayerShortcut(shortAction ?: return false, false)
        return true
    }

    // 对外暴露 showInfo / showVideoList
    LaunchedEffect(Unit) {
        registerShowInfoProvider { showInfo }
        registerShowVideoListProvider { showListController }
    }
    LaunchedEffect(openPlayListRequestToken) {
        if (openPlayListRequestToken != 0L) {
            showInfo = false
            showMenuController = false
            showSeekController = false
            showListController = true
        }
    }
    LaunchedEffect(showInfo, showSeekController, showListController) {
        onViewerCountTipCanShowChanged(!showInfo && !showSeekController && !showListController)
    }

    Box(
        modifier = modifier
            .background(Color.Black)
            .onFocusChanged { hasFocus = it.hasFocus }
            .focusable()
            //.ifElse(hasFocus, Modifier.border(2.dp, Color.Yellow))
            .onPreviewKeyEvent {

                if (showClickableControllers || showRelatedVideos || showRelatedRooms) {
                    if (listOf(Key.Back, Key.Menu).contains(it.key)) {
                        if (it.type == KeyEventType.KeyUp) {
                            logger.fInfo { "[${it.key}] hide all controllers" }
                            scope.launch(Dispatchers.Main) {
                                showInfo = false
                                showMenuController = false
                                showListController = false
                                showSeekController = false
                                onToggleRelatedVideos(false)
                                onToggleRelatedRooms(false)
                            }
                        }
                        onRequestFocus()
                        return@onPreviewKeyEvent true
                    }
                    return@onPreviewKeyEvent false
                }

                if (showSeekController) {
                    if (listOf(
                            Key.Back,
                            Key.Menu,
                            Key.DirectionDown,
                            Key.DirectionUp
                        ).contains(it.key)
                    ) {
                        if (it.type != KeyEventType.KeyDown) {
                            scope.launch(Dispatchers.Main) {
                                showSeekController = false
                            }
                        }
                        onRequestFocus()
                        return@onPreviewKeyEvent true
                    }
                }

                // 控制条/播放列表/播放器设置/推荐列表显示时已在上方直接放行给界面自身；
                // SeekController 显示期间同样忽略快捷键绑定，避免占用左右键等操作
                if (!showSeekController && handleShortcutKeyEvent(it)) return@onPreviewKeyEvent true

                when (it.key) {
                    Key.DirectionCenter, Key.Enter, Key.Spacebar -> {
                        if (it.type == KeyEventType.KeyDown) return@onPreviewKeyEvent true
                        logger.fInfo { "[${it.key}] short press" }
                        performConfirmShortPress()
                        return@onPreviewKeyEvent false
                    }

                    Key.Back -> {
                        if (it.type == KeyEventType.KeyDown) return@onPreviewKeyEvent true
                        logger.info { "[${it.key} press]" }
                        performBackPress()
                        return@onPreviewKeyEvent true
                    }

                    Key.MediaPlayPause -> {
                        if (it.type == KeyEventType.KeyDown) return@onPreviewKeyEvent true
                        logger.info { "[${it.key} press]" }
                        if (videoPlayer.isPlaying) onPause() else onPlay()
                        return@onPreviewKeyEvent true
                    }

                    Key.MediaPlay -> {
                        if (it.type == KeyEventType.KeyDown) return@onPreviewKeyEvent true
                        logger.info { "[${it.key} press]" }
                        if (!videoPlayer.isPlaying) onPlay()
                        return@onPreviewKeyEvent true
                    }

                    Key.MediaPause -> {
                        if (it.type == KeyEventType.KeyDown) return@onPreviewKeyEvent true
                        logger.info { "[${it.key} press]" }
                        if (videoPlayer.isPlaying) onPause()
                        return@onPreviewKeyEvent true
                    }

                    Key.MediaFastForward -> {
                        if (it.type == KeyEventType.KeyUp) return@onPreviewKeyEvent true
                        logger.info { "[${it.key} press]" }
                        openSeekController()
                        onTimeForward()
                    }

                    Key.MediaRewind -> {
                        if (it.type == KeyEventType.KeyUp) return@onPreviewKeyEvent true
                        logger.info { "[${it.key} press]" }
                        openSeekController()
                        onTimeBack()
                    }

                    Key.DirectionLeft -> {
                        if (it.type == KeyEventType.KeyUp) return@onPreviewKeyEvent true
                        logger.info { "[${it.key} press]" }
                        openSeekController()
                        onTimeBack()
                    }

                    Key.DirectionRight -> {
                        if (it.type == KeyEventType.KeyUp) return@onPreviewKeyEvent true
                        logger.info { "[${it.key} press]" }
                        openSeekController()
                        onTimeForward()
                    }
                }

                false
            }
    ) {
        content()
        if (videoPlayerConfigData.showDebugInfo) {
            val debugInfo by produceState(videoPlayerDebugInfoData.debugInfo) {
                while (true) {
                    value = videoPlayer.debugInfo
                    delay(1000)
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(Color.Black.copy(alpha = 0.35f))
            ) {
                TvText(
                    modifier = Modifier.padding(8.dp),
                    text = debugInfo,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        BottomSubtitle()
        SkipTips()
        PlayStateTips(
            canShowPause = !showInfo && !showSeekController && !isShowSkipTip
        )
        // 长按加速播放提示
        if (isLongPressSpeedUp) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 28.dp, end = 20.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(Color.Black.copy(alpha = 0.25f))
            ) {
                TvText(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    text = "${videoPlayerConfigData.longPressSpeed}x 加速播放中",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
        }
        ControllerVideoInfo(
            show = showInfo,
            playSpeed = videoPlayer.speed,
            onHideInfo = { showInfo = false },
            onPlay = {
                if (videoPlayer.currentPosition >= videoPlayer.duration) {
                    goTime = 0
                    onGoTime(0)
                } else {
                    onPlay()
                }
            },
            onPause = onPause,
            onPlaySpeedChange = onPlaySpeedChange,
            onOpenUpSpace = onOpenUpSpace,
            onRefreshVideo = {
                if (videoPlayer.duration > 0 && videoPlayer.currentPosition >= videoPlayer.duration) {
                    goTime = 0
                    onGoTime(0)
                } else {
                    onRefreshVideo()
                }
            },
            onOpenDanmaku = onOpenDanmaku,
            onHideDanmaku = onHideDanmaku,
            onOpenPlayList = {
                showInfo = false
                showListController = true
            },
            onOpenRelatedVideo = {
                if (videoPlayerConfigData.isLive)
                    onToggleRelatedRooms(true)
                else 
                    onToggleRelatedVideos(true)

                scope.launch(Dispatchers.Main) {
                    delay(50)
                    showInfo = false
                }
            },
            onOpenSetting = {
                showInfo = false
                showMenuController = true
            },
            onPlayModeChange = onPlayModeChange,
            onRotationChange = onRotationChange,
            userActionContent = userActionContent,
            onSeekBack = {
                scope.launch(Dispatchers.Main) {
                    delay(100)
                    openSeekController()
                    onTimeBack()
                }
            },
            onSeekForward = {
                scope.launch(Dispatchers.Main) {
                    delay(100)
                    openSeekController()
                    onTimeForward()
                }
            },
            onSubtitleChange = onSubtitleChange,
            onLoadNextVideo = {
                if (videoPlayerConfigData.isLive) {
                    onSwitchNextRoom()
                } else {
                    onLoadNextVideo(false)
                }
            },
            onShowComment = onShowComment,
            onShowDescription = onShowDescription,
            onShowVideoDetail = onShowVideoDetail,
            onResolutionChange = onResolutionChange,
            onAudioChange = onAudioChange,
            onLiveQualityChange = onLiveQualityChange,
            onLiveLineChange = onLiveLineChange,
            viewerCountText = viewerCountText,
            requestedPanel = panelRequest,
            onPanelRequestHandled = { panelRequest = null }
        )
        SeekController(
            show = showSeekController,
            goTime = goTime,
            moveState = moveState
        )
        VideoListController(
            show = showListController,
            onPlayNewVideo = onPlayNewVideo
        )
        MenuController(
            show = showMenuController,
            onResolutionChange = onResolutionChange,
            onCodecChange = onCodecChange,
            onAspectRatioChange = onAspectRatioChange,
            onRotationChange = onRotationChange,
            onPlaySpeedChange = onPlaySpeedChange,
            onAudioChange = onAudioChange,
            onLiveQualityChange = onLiveQualityChange,
            onLiveCodecChange = onLiveCodecChange,
            onLiveLineChange = onLiveLineChange,
            onDanmakuEnableChange = { if (it) onOpenDanmaku() else onHideDanmaku() },
            onDanmakuSwitchChange = onDanmakuSwitchChange,
            onDanmakuSizeChange = onDanmakuSizeChange,
            onDanmakuOpacityChange = onDanmakuOpacityChange,
            onDanmakuAreaChange = onDanmakuAreaChange,
            onDanmakuMaskChange = onDanmakuMaskChange,
            onDanmakuLaneDensityChange = onDanmakuLaneDensityChange,
            onDanmakuRollingDurationFactorChange = onDanmakuRollingDurationFactorChange,
            onDanmakuFilterLevelChange = onDanmakuFilterLevelChange,
            onSubtitleChange = onSubtitleChange,
            onSubtitleSizeChange = onSubtitleSizeChange,
            onSubtitleBackgroundOpacityChange = onSubtitleBackgroundOpacityChange,
            onSubtitleBottomPadding = onSubtitleBottomPadding,
            onPlayModeChange = onPlayModeChange,
            onDebugInfoChange = onDebugInfoChange,
            onAudioBalanceLevelChange = onAudioBalanceLevelChange
        )
        // 缓存底部进度条显示条件，避免频繁计算
        val shouldShowBottomProgressBar by remember { 
            derivedStateOf { 
                showBottomProgressBar && !showInfo && !showSeekController  && !videoPlayerConfigData.isLive
            } 
        }
        
        // 底部常驻进度条组件
        if (shouldShowBottomProgressBar) {
            var throttledProgress by remember { mutableStateOf(0f) }
            LaunchedEffect(shouldShowBottomProgressBar) {
                while (isActive) {
                    val duration = videoPlayerSeekState.duration
                    throttledProgress = if (duration > 0) {
                        videoPlayerSeekState.position.toFloat() / duration.toFloat()
                    } else {
                        0f
                    }
                    delay(1000)
                }
            }
            
            LinearProgressIndicator(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.3.dp),
                progress = { throttledProgress },
                color = SliderDefaults.colors().activeTrackColor,
                trackColor = Color.Black.copy(alpha = 0.4f),
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
        }
        // 推荐视频组件（在连按两次下键时显示）, UI实现在VideoPlayerV3Screen.kt中
    }
}
