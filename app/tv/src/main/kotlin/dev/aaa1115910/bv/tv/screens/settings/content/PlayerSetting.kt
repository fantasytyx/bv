package dev.aaa1115910.bv.tv.screens.settings.content

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ListItem
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.RadioButton
import dev.aaa1115910.bv.player.component.TvText
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.player.entity.Audio
import dev.aaa1115910.bv.player.entity.AudioBalanceLevel
import dev.aaa1115910.bv.player.entity.PortraitVideoFixMode
import dev.aaa1115910.bv.player.entity.PlayerLoadNextAction
import dev.aaa1115910.bv.player.entity.PlayerDefaultStartPosition
import dev.aaa1115910.bv.player.entity.NextVideoStrategy
import dev.aaa1115910.bv.player.entity.NextVideoStrategyConfig
import dev.aaa1115910.bv.player.entity.Resolution
import dev.aaa1115910.bv.player.entity.VideoCodec
import dev.aaa1115910.bv.player.entity.ControllerButtonConfig
import dev.aaa1115910.bv.player.entity.DefaultSubtitle
import dev.aaa1115910.bv.player.entity.LiveCodec
import dev.aaa1115910.bv.player.entity.getControllerButtonConfigsForEditing
import dev.aaa1115910.bv.player.entity.getControllerButtonDisplayName
import dev.aaa1115910.bv.player.entity.serializeControllerButtonsOrder
import dev.aaa1115910.bv.tv.component.TvAlertDialog
import dev.aaa1115910.bv.tv.component.settings.SettingListItem
import dev.aaa1115910.bv.util.requestFocus
import dev.aaa1115910.bv.tv.component.settings.SettingListItemWithDialog
import dev.aaa1115910.bv.tv.component.settings.SettingSwitchListItem
import dev.aaa1115910.bv.tv.component.settings.SettingNumberListItem
import dev.aaa1115910.bv.tv.screens.settings.SettingsMenuNavItem
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.collectAsStateLazily

@Composable
fun PlayerSetting(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var selectedResolution by remember { mutableStateOf(Prefs.defaultQuality) }
    var selectedVideoCodec by remember { mutableStateOf(Prefs.defaultVideoCodec) }
    var selectedAudio by remember { mutableStateOf(Prefs.defaultAudio) }
    var enableFfmpegAudioRenderer by remember { mutableStateOf(Prefs.enableFfmpegAudioRenderer) }
    var playerShowBottomProgressBar by remember { mutableStateOf(Prefs.playerShowBottomProgressBar) }
    var playerShowDebugInfo by remember { mutableStateOf(Prefs.playerShowDebugInfo) }
    var playerExitWhenAllIsPlayed by remember { mutableStateOf(Prefs.playerExitWhenAllIsPlayed) }
    var showNextVideoStrategyDialog by remember { mutableStateOf(false) }
    var playerDefaultStartPosition by remember { mutableStateOf(Prefs.playerDefaultStartPosition) }
    var defaultPlaybackSpeed by remember { mutableDoubleStateOf(Prefs.defaultPlaySpeed.toDouble()) }
    var playerSeekForwardStep by remember { mutableDoubleStateOf(Prefs.playerSeekForwardStep.toDouble()) }
    var playerSeekBackwardStep by remember { mutableDoubleStateOf(Prefs.playerSeekBackwardStep.toDouble()) }
    var playerNextTipDuration by remember { mutableDoubleStateOf(Prefs.playerNextTipDuration.toDouble()) }
    var portraitVideoFixMode by remember { mutableStateOf(Prefs.portraitVideoFixMode) }
    var showOnlineViewerCountDialog by remember { mutableStateOf(false) }
    val showOnlineViewerCount by Prefs.showOnlineViewerCountFlow.collectAsStateLazily { Prefs.showOnlineViewerCount }
    var showLiveViewerCountTipDialog by remember { mutableStateOf(false) }
    val showLiveViewerCountTip by Prefs.showLiveViewerCountTipFlow.collectAsStateLazily { Prefs.showLiveViewerCountTip }
    var enableAsyncQueueing by remember { mutableStateOf(Prefs.enableAsyncQueueing) }
    var enableScreenRefreshRateMatching by remember { mutableStateOf(Prefs.enableScreenRefreshRateMatching) }
    var playerSkipSilence by remember { mutableStateOf(Prefs.playerSkipSilence) }
    var playerSwitchCdnOnBuffering by remember { mutableStateOf(Prefs.playerSwitchCdnOnBuffering) }
    var playerAudioBalanceLevel by remember { mutableStateOf(Prefs.playerAudioBalanceLevel) }
    var skipPgcIntroOutro by remember { mutableStateOf(Prefs.skipPgcIntroOutro) }
    var showControllerButtonDialog by remember { mutableStateOf(false) }
    var defaultSubtitle by remember { mutableStateOf(Prefs.defaultSubtitle) }
    var defaultLiveCodec by remember { mutableStateOf(Prefs.defaultLiveCodec) }
    var defaultDanmakuFilterLevel by remember { mutableStateOf(Prefs.defaultDanmakuFilterLevel) }
    var defaultLiveDanmakuFilterLevel by remember { mutableStateOf(Prefs.defaultLiveDanmakuFilterLevel) }
    var showLongPressActionDialog by remember { mutableStateOf(false) }
    var playerLongPressAction by remember { mutableIntStateOf(Prefs.playerLongPressAction) }
    var playerLongPressSpeed by remember { mutableDoubleStateOf(Prefs.playerLongPressSpeed.toDouble()) }
    var playerDoubleBackToExit by remember { mutableStateOf(Prefs.playerDoubleBackToExit) }


    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TvText(
            text = SettingsMenuNavItem.Player.getDisplayName(context),
            style = MaterialTheme.typography.displaySmall
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SettingListItemWithDialog(
                    title = stringResource(R.string.settings_item_resolution),
                    supportText = stringResource(R.string.settings_item_resolution),
                    options = Resolution.entries.reversed(),
                    getDisplayName = { item, ctx -> item.getDisplayName(ctx) },
                    value = selectedResolution,
                    onValueChange = {
                        Prefs.defaultQuality = it
                        selectedResolution = it
                    }
                )
            }
            item {
                SettingListItemWithDialog(
                    title = stringResource(R.string.settings_item_codec),
                    supportText = stringResource(R.string.settings_item_codec),
                    options = VideoCodec.entries.filter { it != VideoCodec.DVH1 && it != VideoCodec.HVC1 },
                    getDisplayName = { item, ctx -> item.getDisplayName(ctx) },
                    value = selectedVideoCodec,
                    onValueChange = {
                        Prefs.defaultVideoCodec = it
                        selectedVideoCodec = it
                    }
                )
            }
            item {
                SettingListItemWithDialog(
                    title = stringResource(R.string.settings_item_audio),
                    supportText = stringResource(R.string.settings_item_codec),
                    options = Audio.entries,
                    getDisplayName = { item, ctx -> item.getDisplayName(ctx) },
                    value = selectedAudio,
                    onValueChange = {
                        Prefs.defaultAudio = it
                        selectedAudio = it
                    }
                )
            }
            item {
                SettingListItemWithDialog(
                    title = stringResource(R.string.settings_item_live_codec),
                    supportText = stringResource(R.string.settings_item_live_codec),
                    options = LiveCodec.entries.toList(),
                    getDisplayName = { item, ctx -> item.getDisplayName(ctx) },
                    value = defaultLiveCodec,
                    onValueChange = {
                        defaultLiveCodec = it
                        Prefs.defaultLiveCodec = it
                    }
                )
            }
            item {
                SettingSwitchListItem(
                    title = stringResource(R.string.settings_other_ffmpeg_audio_renderer_title),
                    supportText = stringResource(R.string.settings_other_ffmpeg_audio_renderer_text),
                    checked = enableFfmpegAudioRenderer,
                    onCheckedChange = {
                        enableFfmpegAudioRenderer = it
                        Prefs.enableFfmpegAudioRenderer = it
                    }
                )
            }
            item {
                SettingSwitchListItem(
                    title = "跳过静音",
                    supportText = "自动跳过音频中的静音段，2.5 倍速及以上时减少语音失真；对连续说话或无静音的视频无效",
                    checked = playerSkipSilence,
                    onCheckedChange = {
                        playerSkipSilence = it
                        Prefs.playerSkipSilence = it
                    }
                )
            }
            item {
                SettingListItemWithDialog(
                    title = "音量均衡",
                    supportText = "统一不同视频的响度，只做整体增益与峰值软限制，不改变音调与音色；播放中也可在播放器菜单里调整",
                    options = AudioBalanceLevel.ordered,
                    getDisplayName = { item, ctx -> item.getDisplayName(ctx) },
                    value = playerAudioBalanceLevel,
                    onValueChange = {
                        Prefs.playerAudioBalanceLevel = it
                        playerAudioBalanceLevel = it
                    }
                )
            }
            item {
                SettingSwitchListItem(
                    title = "启用异步缓冲队列",
                    supportText = "减少丢帧和音频欠载，提升高帧率视频播放性能（Android 6.0-11 有效）",
                    checked = enableAsyncQueueing,
                    onCheckedChange = {
                        enableAsyncQueueing = it
                        Prefs.enableAsyncQueueing = it
                    }
                )
            }
            item {
                SettingSwitchListItem(
                    title = "按视频帧率调整屏幕刷新率",
                    supportText = "视频画面掉帧时建议开启；弹幕卡顿因设备而异，开启和关闭哪个流畅选哪个",
                    checked = enableScreenRefreshRateMatching,
                    onCheckedChange = {
                        enableScreenRefreshRateMatching = it
                        Prefs.enableScreenRefreshRateMatching = it
                    }
                )
            }
            item {
                SettingSwitchListItem(
                    title = "频繁缓冲时自动切换线路",
                    supportText = "同一线路 90 秒内缓冲 3 次、或单次缓冲超过 12 秒时，自动换下一个播放地址；" +
                            "仅在拿到多个地址时有效。起播与快进/快退引起的缓冲不计",
                    checked = playerSwitchCdnOnBuffering,
                    onCheckedChange = {
                        playerSwitchCdnOnBuffering = it
                        Prefs.playerSwitchCdnOnBuffering = it
                    }
                )
            }
            item {
                SettingListItemWithDialog(
                    title = stringResource(R.string.settings_portrait_video_fix_mode_title),
                    supportText = stringResource(R.string.settings_portrait_video_fix_mode_text),
                    options = PortraitVideoFixMode.entries,
                    getDisplayName = { item, ctx -> item.displayName(ctx) },
                    value = portraitVideoFixMode,
                    onValueChange = {
                        portraitVideoFixMode = it
                        Prefs.portraitVideoFixMode = it
                    }
                )
            }
            item {
                SettingListItem(
                    title = stringResource(R.string.settings_player_load_next_action_title),
                    supportText = stringResource(R.string.settings_player_load_next_action_text),
                    onClick = { showNextVideoStrategyDialog = true }
                )
            }
            item {
                SettingSwitchListItem(
                    title = stringResource(R.string.settings_player_exit_when_all_is_played_title),
                    supportText = stringResource(R.string.settings_player_exit_when_all_is_played_text),
                    checked = playerExitWhenAllIsPlayed,
                    onCheckedChange = {
                        playerExitWhenAllIsPlayed = it
                        Prefs.playerExitWhenAllIsPlayed = it
                    }
                )
            }
            item {
                SettingSwitchListItem(
                    title = "按两次返回才退出",
                    supportText = "开启后视频播放中需要按两次返回键才能退出播放页面，关闭后按一次即可退出",
                    checked = playerDoubleBackToExit,
                    onCheckedChange = {
                        playerDoubleBackToExit = it
                        Prefs.playerDoubleBackToExit = it
                    }
                )
            }
            item {
                SettingNumberListItem(
                    title = stringResource(R.string.settings_player_next_tip_duration_title),
                    supportText = stringResource(R.string.settings_player_next_tip_duration_text),
                    value = playerNextTipDuration,
                    minValue = 0.0,
                    maxValue = 10.0,
                    isInteger = false,
                    step = 0.1,
                    onValueChange = {
                        playerNextTipDuration = it
                        Prefs.playerNextTipDuration = it.toFloat()
                    }
                )
            }
            item {
                SettingListItem(
                    title = "长按确认键行为",
                    supportText = "设置播放器中长按确认键的行为",
                    valueText = when (playerLongPressAction) {
                        0 -> "打开菜单"
                        1 -> "加速播放"
                        else -> "打开菜单"
                    },
                    onClick = { showLongPressActionDialog = true }
                )
            }
            if (playerLongPressAction == 1) {
                item {
                    SettingNumberListItem(
                        title = "长按加速速度",
                        supportText = "长按确认键时的播放速度",
                        value = playerLongPressSpeed,
                        minValue = 1.25,
                        maxValue = 3.0,
                        isInteger = false,
                        step = 0.25,
                        onValueChange = {
                            playerLongPressSpeed = it
                            Prefs.playerLongPressSpeed = it.toFloat()
                        }
                    )
                }
            }
            item {
                SettingListItemWithDialog(
                    title = stringResource(R.string.settings_player_default_start_position_title),
                    supportText = stringResource(R.string.settings_player_default_start_position_text),
                    options = PlayerDefaultStartPosition.entries,
                    getDisplayName = { item, ctx -> item.displayName(ctx) },
                    value = playerDefaultStartPosition,
                    onValueChange = {
                        playerDefaultStartPosition = it
                        Prefs.playerDefaultStartPosition = it
                    }
                )
            }
            item {
                SettingSwitchListItem(
                    title = "跳过 PGC 片头片尾",
                    supportText = "自动跳过 PGC 片头片尾",
                    checked = skipPgcIntroOutro,
                    onCheckedChange = {
                        skipPgcIntroOutro = it
                        Prefs.skipPgcIntroOutro = it
                    }
                )
            }
            item {
                SettingListItemWithDialog(
                    title = "默认字幕",
                    supportText = "首次播放时自动加载的字幕语言，仅加载非AI生成的字幕",
                    options = DefaultSubtitle.entries,
                    getDisplayName = { item, _ -> item.displayName() },
                    value = defaultSubtitle,
                    onValueChange = {
                        defaultSubtitle = it
                        Prefs.defaultSubtitle = it
                    }
                )
            }
            item {
                SettingNumberListItem(
                    title = stringResource(R.string.settings_player_default_playback_speed_title),
                    supportText = stringResource(R.string.settings_player_default_playback_speed_text),
                    value = defaultPlaybackSpeed,
                    minValue = 0.25,
                    maxValue = 2.5,
                    isInteger = false,
                    step = 0.25,
                    onValueChange = {
                        defaultPlaybackSpeed = it
                        Prefs.defaultPlaySpeed = it.toFloat()
                    }
                )
            }
            item {
                SettingNumberListItem(
                    title = stringResource(R.string.settings_player_seek_forward_step_title),
                    supportText = stringResource(R.string.settings_player_seek_forward_step_text),
                    value = playerSeekForwardStep,
                    minValue = 5.0,
                    maxValue = 30.0,
                    isInteger = true,
                    step = 1.0,
                    onValueChange = {
                        playerSeekForwardStep = it
                        Prefs.playerSeekForwardStep = it.toInt()
                    }
                )
            }
            item {
                SettingNumberListItem(
                    title = stringResource(R.string.settings_player_seek_backward_step_title),
                    supportText = stringResource(R.string.settings_player_seek_backward_step_text),
                    value = playerSeekBackwardStep,
                    minValue = 5.0,
                    maxValue = 30.0,
                    isInteger = true,
                    step = 1.0,
                    onValueChange = {
                        playerSeekBackwardStep = it
                        Prefs.playerSeekBackwardStep = it.toInt()
                    }
                )
            }
            item {
                SettingNumberListItem(
                    title = stringResource(R.string.settings_player_danmaku_filter_level_title),
                    supportText = stringResource(R.string.settings_player_danmaku_filter_level_text),
                    value = defaultDanmakuFilterLevel.toDouble(),
                    minValue = 0.0,
                    maxValue = 10.0,
                    isInteger = true,
                    step = 1.0,
                    onValueChange = {
                        defaultDanmakuFilterLevel = it.toInt()
                        Prefs.defaultDanmakuFilterLevel = it.toInt()
                    }
                )
            }
            item {
                SettingNumberListItem(
                    title = stringResource(R.string.settings_live_danmaku_filter_level_title),
                    supportText = stringResource(R.string.settings_live_danmaku_filter_level_text),
                    value = defaultLiveDanmakuFilterLevel.toDouble(),
                    minValue = 0.0,
                    maxValue = 60.0,
                    isInteger = true,
                    step = 1.0,
                    onValueChange = {
                        defaultLiveDanmakuFilterLevel = it.toInt()
                        Prefs.defaultLiveDanmakuFilterLevel = it.toInt()
                    }
                )
            }
            item {
                SettingSwitchListItem(
                    title = stringResource(R.string.settings_player_show_debug_info_title),
                    supportText = stringResource(R.string.settings_player_show_debug_info_text),
                    checked = playerShowDebugInfo,
                    onCheckedChange = {
                        playerShowDebugInfo = it
                        Prefs.playerShowDebugInfo = it
                    }
                )
            }
            item {
                SettingListItem(
                    title = "视频在线观看人数",
                    supportText = "设置播放器在线人数显示方式",
                    valueText = when (showOnlineViewerCount) {
                        0 -> "不显示"
                        1 -> "30 秒后隐藏"
                        2 -> "始终显示"
                        else -> "30 秒后隐藏"
                    },
                    onClick = { showOnlineViewerCountDialog = true }
                )
            }
            item {
                SettingListItem(
                    title = "直播人气&在线人数",
                    supportText = "设置直播人气和在线人数显示方式",
                    valueText = when (showLiveViewerCountTip) {
                        0 -> "不显示"
                        1 -> "30 秒后隐藏"
                        2 -> "始终显示"
                        else -> "30 秒后隐藏"
                    },
                    onClick = { showLiveViewerCountTipDialog = true }
                )
            }
            item {
                SettingListItem(
                    title = "播放器控制栏按钮",
                    supportText = "自定义控制栏按钮的显示、排序和默认焦点",
                    onClick = { showControllerButtonDialog = true }
                )
            }
            item {
                SettingSwitchListItem(
                    title = stringResource(R.string.settings_player_show_bottom_progress_bar_title),
                    supportText = stringResource(R.string.settings_player_show_bottom_progress_bar_text),
                    checked = playerShowBottomProgressBar,
                    onCheckedChange = {
                        playerShowBottomProgressBar = it
                        Prefs.playerShowBottomProgressBar = it
                    }
                )
            }
        }

        OnlineViewerCountDialog(
            show = showOnlineViewerCountDialog,
            onHideDialog = { showOnlineViewerCountDialog = false },
            showOnlineViewerCount = showOnlineViewerCount,
            onShowOnlineViewerCountChange = { Prefs.showOnlineViewerCount = it }
        )

        LiveViewerCountTipDialog(
            show = showLiveViewerCountTipDialog,
            onHideDialog = { showLiveViewerCountTipDialog = false },
            showLiveViewerCountTip = showLiveViewerCountTip,
            onShowLiveViewerCountTipChange = { Prefs.showLiveViewerCountTip = it }
        )

        PlayerControllerButtonDialog(
            show = showControllerButtonDialog,
            onHideDialog = { showControllerButtonDialog = false },
            initialOrderString = Prefs.playerControllerButtonsOrder
        )

        NextVideoStrategyEditDialog(
            show = showNextVideoStrategyDialog,
            onHideDialog = { showNextVideoStrategyDialog = false }
        )

        LongPressActionDialog(
            show = showLongPressActionDialog,
            onHideDialog = { showLongPressActionDialog = false },
            longPressAction = playerLongPressAction,
            onLongPressActionChange = {
                playerLongPressAction = it
                Prefs.playerLongPressAction = it
            }
        )
    }
}

@Composable
private fun OnlineViewerCountDialog(
    modifier: Modifier = Modifier,
    show: Boolean,
    onHideDialog: () -> Unit,
    showOnlineViewerCount: Int,
    onShowOnlineViewerCountChange: (Int) -> Unit
) {
    if (show) {
        TvAlertDialog(
            modifier = modifier,
            onDismissRequest = { onHideDialog() },
            title = { TvText(text = "视频在线观看人数") },
            text = {
                Column {
                    val options = listOf(
                        "不显示" to 0,
                        "30 秒后隐藏" to 1,
                        "始终显示" to 2
                    )
                    options.forEach { (text, value) ->
                        ListItem(
                            selected = showOnlineViewerCount == value,
                            onClick = { onShowOnlineViewerCountChange(value) },
                            headlineContent = { TvText(text = text) },
                            trailingContent = {
                                RadioButton(
                                    selected = showOnlineViewerCount == value,
                                    onClick = null
                                )
                            }
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun LiveViewerCountTipDialog(
    modifier: Modifier = Modifier,
    show: Boolean,
    onHideDialog: () -> Unit,
    showLiveViewerCountTip: Int,
    onShowLiveViewerCountTipChange: (Int) -> Unit
) {
    if (show) {
        TvAlertDialog(
            modifier = modifier,
            onDismissRequest = { onHideDialog() },
            title = { TvText(text = "直播人气&在线人数") },
            text = {
                Column {
                    val options = listOf(
                        "不显示" to 0,
                        "30 秒后隐藏" to 1,
                        "始终显示" to 2
                    )
                    options.forEach { (text, value) ->
                        ListItem(
                            selected = showLiveViewerCountTip == value,
                            onClick = { onShowLiveViewerCountTipChange(value) },
                            headlineContent = { TvText(text = text) },
                            trailingContent = {
                                RadioButton(
                                    selected = showLiveViewerCountTip == value,
                                    onClick = null
                                )
                            }
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun LongPressActionDialog(
    modifier: Modifier = Modifier,
    show: Boolean,
    onHideDialog: () -> Unit,
    longPressAction: Int,
    onLongPressActionChange: (Int) -> Unit
) {
    if (show) {
        TvAlertDialog(
            modifier = modifier,
            onDismissRequest = { onHideDialog() },
            title = { TvText(text = "长按确认键行为") },
            text = {
                Column {
                    val options = listOf(
                        "打开菜单" to 0,
                        "加速播放" to 1
                    )
                    options.forEach { (text, value) ->
                        ListItem(
                            selected = longPressAction == value,
                            onClick = { onLongPressActionChange(value) },
                            headlineContent = { TvText(text = text) },
                            trailingContent = {
                                RadioButton(
                                    selected = longPressAction == value,
                                    onClick = null
                                )
                            }
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun PlayerControllerButtonDialog(
    modifier: Modifier = Modifier,
    show: Boolean,
    onHideDialog: () -> Unit,
    initialOrderString: String
) {
    if (!show) return

    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()

    val initialConfigs = remember(initialOrderString) {
        getControllerButtonConfigsForEditing(initialOrderString)
    }

    var buttonConfigs by remember { mutableStateOf(initialConfigs) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var enterDownTime by remember { mutableStateOf(0L) }
    var longPressHandled by remember { mutableStateOf(false) }

    LaunchedEffect(show) {
        if (show) focusRequester.requestFocus(scope)
    }

    // 自动滚动到选中项
    LaunchedEffect(selectedIndex) {
        listState.animateScrollToItem(
            index = (selectedIndex - 2).coerceAtLeast(0)
        )
    }

    TvAlertDialog(
        modifier = modifier,
        onDismissRequest = {
            Prefs.playerControllerButtonsOrder = serializeControllerButtonsOrder(buttonConfigs)
            onHideDialog()
        },
        title = { TvText(text = "控制栏按钮") },
        text = {
            Column(
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent {
                        if (it.type == KeyEventType.KeyDown) {
                            when (it.key) {
                                Key.DirectionLeft -> {
                                    if (selectedIndex > 0) {
                                        buttonConfigs = buttonConfigs.toMutableList().apply {
                                            val temp = this[selectedIndex]
                                            this[selectedIndex] = this[selectedIndex - 1]
                                            this[selectedIndex - 1] = temp
                                        }
                                        selectedIndex--
                                    }
                                    true
                                }
                                Key.DirectionRight -> {
                                    if (selectedIndex < buttonConfigs.size - 1) {
                                        buttonConfigs = buttonConfigs.toMutableList().apply {
                                            val temp = this[selectedIndex]
                                            this[selectedIndex] = this[selectedIndex + 1]
                                            this[selectedIndex + 1] = temp
                                        }
                                        selectedIndex++
                                    }
                                    true
                                }
                                Key.DirectionUp -> {
                                    if (selectedIndex > 0) selectedIndex--
                                    true
                                }
                                Key.DirectionDown -> {
                                    if (selectedIndex < buttonConfigs.size - 1) selectedIndex++
                                    true
                                }
                                Key.Enter, Key.DirectionCenter -> {
                                    if (enterDownTime == 0L) {
                                        // 首次按下，记录时间
                                        enterDownTime = System.currentTimeMillis()
                                        longPressHandled = false
                                    } else if (!longPressHandled && System.currentTimeMillis() - enterDownTime >= 600) {
                                        // 在重复 KeyDown 期间检测到长按
                                        longPressHandled = true
                                        buttonConfigs = buttonConfigs.toMutableList().apply {
                                            for (i in indices) {
                                                this[i] = this[i].copy(
                                                    isDefaultFocus = i == selectedIndex
                                                )
                                            }
                                        }
                                    }
                                    true
                                }
                                else -> false
                            }
                        } else if (it.type == KeyEventType.KeyUp) {
                            when (it.key) {
                                Key.Enter, Key.DirectionCenter -> {
                                    if (!longPressHandled && enterDownTime > 0L) {
                                        // 短按：切换显示/隐藏
                                        val config = buttonConfigs[selectedIndex]
                                        buttonConfigs = buttonConfigs.toMutableList().apply {
                                            this[selectedIndex] = config.copy(hidden = !config.hidden)
                                        }
                                    }
                                    enterDownTime = 0L
                                    longPressHandled = false
                                    true
                                }
                                else -> false
                            }
                        } else false
                    }
            ) {
                TvText(
                    text = "左右键排序 · 短按确认键显示/隐藏 · 长按确认键设为默认焦点",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    itemsIndexed(
                        items = buttonConfigs,
                        key = { index, config -> "$index-button-${config.id}" }
                    ) { index, config ->
                        ControllerButtonEditRow(
                            title = getControllerButtonDisplayName(config.id),
                            hidden = config.hidden,
                            isDefaultFocus = config.isDefaultFocus,
                            selected = index == selectedIndex
                        )
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun ControllerButtonEditRow(
    title: String,
    hidden: Boolean,
    isDefaultFocus: Boolean,
    selected: Boolean
) {
    val shape = remember { RoundedCornerShape(12.dp) }
    val bgColor = if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgColor, shape = shape)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TvText(
            text = title,
            textDecoration = if (hidden) TextDecoration.LineThrough else null,
            color = if (selected) {
                MaterialTheme.colorScheme.background
            } else if (hidden) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isDefaultFocus) {
                TvText(
                    text = "默认焦点",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.primary
                )
            }
            if (hidden) {
                TvText(
                    text = "隐藏",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.error
                )
            } else {
                TvText(
                    text = "显示",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NextVideoStrategyEditDialog(
    modifier: Modifier = Modifier,
    show: Boolean,
    onHideDialog: () -> Unit
) {
    if (!show) return

    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    var strategyConfigs by remember {
        mutableStateOf(
            run {
                val validOrdinals = NextVideoStrategy.entries.map { it.ordinalValue }.toSet()
                val parsedConfigs = Prefs.playerNextVideoStrategyOrder.split(",").mapNotNull {
                    if (it.isBlank()) return@mapNotNull null
                    val hidden = it.startsWith("-")
                    val id = it.replace("-", "").toIntOrNull() ?: return@mapNotNull null
                    if (id !in validOrdinals) return@mapNotNull null
                    val strategy = NextVideoStrategy.fromOrdinal(id)
                    if (strategy == NextVideoStrategy.SingleVideo) return@mapNotNull null
                    NextVideoStrategyConfig(strategy, hidden, id)
                }.toMutableList()
                val allStrategies = NextVideoStrategy.entries.filter { it != NextVideoStrategy.SingleVideo }
                val existingIds = parsedConfigs.map { it.ordinal }.toSet()
                // 互斥对：启用其中一个时，另一个默认禁用
                val mutualExclusivePairs = mapOf(
                    NextVideoStrategy.PreloadedVideoList.ordinalValue to NextVideoStrategy.PreloadedVideoListReverse.ordinalValue,
                    NextVideoStrategy.PreloadedVideoListReverse.ordinalValue to NextVideoStrategy.PreloadedVideoList.ordinalValue,
                    NextVideoStrategy.PartAndEpisode.ordinalValue to NextVideoStrategy.PartAndEpisodeReverse.ordinalValue,
                    NextVideoStrategy.PartAndEpisodeReverse.ordinalValue to NextVideoStrategy.PartAndEpisode.ordinalValue,
                )
                val enabledIds = parsedConfigs.filter { !it.hidden }.map { it.ordinal }.toSet()
                allStrategies.forEach { strategy ->
                    if (strategy.ordinalValue !in existingIds) {
                        // 如果互斥对中的另一方已启用，则默认禁用
                        val pairOrdinal = mutualExclusivePairs[strategy.ordinalValue]
                        val shouldHide = pairOrdinal != null && pairOrdinal in enabledIds
                        parsedConfigs.add(NextVideoStrategyConfig(strategy, hidden = shouldHide, ordinal = strategy.ordinalValue))
                    }
                }
                parsedConfigs.toList()
            }
        )
    }
    var selectedIndex by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()

    LaunchedEffect(selectedIndex, strategyConfigs.size) {
        if (strategyConfigs.isEmpty()) return@LaunchedEffect

        val layoutInfo = listState.layoutInfo
        val viewportStart = layoutInfo.viewportStartOffset
        val viewportEnd = layoutInfo.viewportEndOffset
        val viewportSize = viewportEnd - viewportStart
        if (viewportSize <= 0) return@LaunchedEffect

        val visibleItems = layoutInfo.visibleItemsInfo
        val visibleCount = visibleItems.size
        if (visibleCount <= 0) return@LaunchedEffect

        val firstVisible = listState.firstVisibleItemIndex
        val selectedItemInfo = visibleItems.firstOrNull { it.index == selectedIndex }

        if (selectedItemInfo != null) {
            val itemStart = selectedItemInfo.offset
            val itemEnd = itemStart + selectedItemInfo.size

            if (itemStart < viewportStart) {
                listState.animateScrollToItem(index = selectedIndex, scrollOffset = 0)
                return@LaunchedEffect
            }

            if (itemEnd > viewportEnd) {
                val bottomAlignedOffset = (viewportSize - selectedItemInfo.size).coerceAtLeast(0)
                listState.animateScrollToItem(index = selectedIndex, scrollOffset = bottomAlignedOffset)
                return@LaunchedEffect
            }

            val middleIndex = firstVisible + visibleCount / 2
            if (selectedIndex > middleIndex) {
                val maxFirstVisible = (strategyConfigs.size - visibleCount).coerceAtLeast(0)
                val targetFirstVisible = (selectedIndex - visibleCount / 2)
                    .coerceIn(0, maxFirstVisible)
                if (targetFirstVisible != firstVisible) {
                    listState.animateScrollToItem(index = targetFirstVisible)
                }
            }
            return@LaunchedEffect
        }

        val maxFirstVisible = (strategyConfigs.size - visibleCount).coerceAtLeast(0)
        val targetFirstVisible = (selectedIndex - visibleCount / 2)
            .coerceIn(0, maxFirstVisible)
        if (targetFirstVisible != firstVisible) {
            listState.animateScrollToItem(index = targetFirstVisible)
        }
    }

    LaunchedEffect(show) {
        if (show) focusRequester.requestFocus(scope)
    }

    TvAlertDialog(
        modifier = modifier,
        onDismissRequest = {
            Prefs.playerNextVideoStrategyOrder = strategyConfigs.joinToString(",") { config ->
                if (config.hidden) "-${config.ordinal}" else "${config.ordinal}"
            }
            onHideDialog()
        },
        title = { TvText(text = stringResource(R.string.settings_player_load_next_action_title)) },
        text = {
            Column(
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent {
                        if (it.type == KeyEventType.KeyDown) {
                            when (it.key) {
                                Key.DirectionLeft -> {
                                    if (selectedIndex > 0) {
                                        strategyConfigs = strategyConfigs.toMutableList().apply {
                                            val temp = this[selectedIndex]
                                            this[selectedIndex] = this[selectedIndex - 1]
                                            this[selectedIndex - 1] = temp
                                        }
                                        selectedIndex--
                                    }
                                    true
                                }
                                Key.DirectionRight -> {
                                    if (selectedIndex < strategyConfigs.size - 1) {
                                        strategyConfigs = strategyConfigs.toMutableList().apply {
                                            val temp = this[selectedIndex]
                                            this[selectedIndex] = this[selectedIndex + 1]
                                            this[selectedIndex + 1] = temp
                                        }
                                        selectedIndex++
                                    }
                                    true
                                }
                                Key.DirectionUp -> {
                                    if (selectedIndex > 0) selectedIndex--
                                    true
                                }
                                Key.DirectionDown -> {
                                    if (selectedIndex < strategyConfigs.size - 1) selectedIndex++
                                    true
                                }
                                Key.Enter, Key.DirectionCenter -> {
                                    val config = strategyConfigs[selectedIndex]
                                    val newHidden = !config.hidden
                                    strategyConfigs = strategyConfigs.toMutableList().apply {
                                        this[selectedIndex] = config.copy(hidden = newHidden)
                                        // 互斥处理：启用时自动禁用对应项
                                        if (!newHidden) {
                                            val mutualExclusiveOrdinal = when (config.strategy) {
                                                NextVideoStrategy.PreloadedVideoList -> NextVideoStrategy.PreloadedVideoListReverse.ordinalValue
                                                NextVideoStrategy.PreloadedVideoListReverse -> NextVideoStrategy.PreloadedVideoList.ordinalValue
                                                NextVideoStrategy.PartAndEpisode -> NextVideoStrategy.PartAndEpisodeReverse.ordinalValue
                                                NextVideoStrategy.PartAndEpisodeReverse -> NextVideoStrategy.PartAndEpisode.ordinalValue
                                                else -> null
                                            }
                                            if (mutualExclusiveOrdinal != null) {
                                                val pairIndex = indexOfFirst { it.ordinal == mutualExclusiveOrdinal }
                                                if (pairIndex >= 0) {
                                                    this[pairIndex] = this[pairIndex].copy(hidden = true)
                                                }
                                            }
                                        }
                                    }
                                    true
                                }
                                else -> false
                            }
                        } else false
                    }
            ) {
                TvText(
                    text = "左右键排序 · 短按确认键禁用/启用",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    itemsIndexed(
                        items = strategyConfigs,
                        key = { index, config -> "${index}-strategy-${config.ordinal}" }
                    ) { index, config ->
                        NextVideoStrategyEditRow(
                            title = config.strategy.displayName(LocalContext.current),
                            hidden = config.hidden,
                            selected = index == selectedIndex
                        )
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun NextVideoStrategyEditRow(
    title: String,
    hidden: Boolean,
    selected: Boolean
) {
    val shape = remember { RoundedCornerShape(12.dp) }
    val bgColor = if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgColor, shape = shape)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TvText(
            text = title,
            textDecoration = if (hidden) TextDecoration.LineThrough else null,
            color = if (selected) {
                MaterialTheme.colorScheme.background
            } else if (hidden) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (hidden) {
                TvText(
                    text = "禁用",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.error
                )
            } else {
                TvText(
                    text = "启用",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
