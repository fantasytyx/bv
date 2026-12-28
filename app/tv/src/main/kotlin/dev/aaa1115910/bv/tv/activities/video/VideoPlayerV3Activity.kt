package dev.aaa1115910.bv.tv.activities.video

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import java.lang.ref.WeakReference
import java.util.LinkedList
import dev.aaa1115910.biliapi.entity.ApiType
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.entity.PlayerType
import dev.aaa1115910.bv.entity.proxy.ProxyArea
import dev.aaa1115910.bv.player.VideoPlayerOptions
import dev.aaa1115910.bv.player.impl.exo.ExoPlayerFactory
import dev.aaa1115910.bv.tv.screens.VideoPlayerV3Screen
import dev.aaa1115910.bv.ui.theme.BVTheme
import dev.aaa1115910.bv.util.CdnSpeedStore
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.fInfo
import dev.aaa1115910.bv.viewmodel.VideoPlayerV3ViewModel
import io.github.oshai.kotlinlogging.KotlinLogging
import org.koin.androidx.viewmodel.ext.android.viewModel

class VideoPlayerV3Activity : ComponentActivity() {
    companion object {
        private val logger = KotlinLogging.logger { }
        // 使用WeakReference防止内存泄漏，避免持有已销毁Activity的强引用
        private val activityQueue = LinkedList<WeakReference<VideoPlayerV3Activity>>()
        
        /**
         * 启动直播播放
         */
        fun actionStartLive(
            context: Context,
            roomId: Int,
            title: String,
            upName: String = "",
            watchedText: String = "",
            upId: Long = 0L,
            upFace: String = ""
        ) {
            val runtime = Runtime.getRuntime()
            val usedMemory = runtime.totalMemory() - runtime.freeMemory()
            val maxMemory = runtime.maxMemory()
            logger.info { "Current memory usage VideoPlayerV3Activity.actionStartLive: ${usedMemory / 1024 / 1024} MB / ${maxMemory / 1024 / 1024} MB" }

            context.startActivity(
                Intent(
                    context,
                    VideoPlayerV3Activity::class.java
                ).apply {
                    putExtra("isLive", true)
                    putExtra("liveRoomId", roomId)
                    putExtra("title", title)
                    putExtra("upName", upName)
                    putExtra("liveWatchedText", watchedText)
                    putExtra("upId", upId)
                    putExtra("upFace", upFace)
                }
            )
        }
        
        fun actionStart(
            context: Context,
            avid: Long,
            cid: Long,
            title: String,
            partTitle: String,
            played: Int,
            fromSeason: Boolean,
            subType: Int? = null,
            epid: Int? = null,
            seasonId: Int? = null,
            isVerticalVideo: Boolean = false,
            proxyArea: ProxyArea = ProxyArea.MainLand,
            playerIconIdle: String = "",
            playerIconMoving: String = "",
            play: Long = 0,
            danmaku: Int = 0,
            like: Int = 0,
            coin: Int = 0,
            favorite: Int = 0,
            upName: String = "",
            upId: Long = 0L,
            upFace: String = "",
            pubTime: String = ""
        ) {
            // 获取当前内存信息并打印到控制台
            val runtime = Runtime.getRuntime()
            val usedMemory = runtime.totalMemory() - runtime.freeMemory()
            val maxMemory = runtime.maxMemory()
            logger.info { "Current memory usage VideoPlayerV3Activity.actionStart: ${usedMemory / 1024 / 1024} MB / ${maxMemory / 1024 / 1024} MB" }

            context.startActivity(
                Intent(
                    context,
                    dev.aaa1115910.bv.tv.activities.video.VideoPlayerV3Activity::class.java
                ).apply {
                    putExtra("avid", avid)
                    putExtra("cid", cid)
                    putExtra("title", title)
                    putExtra("partTitle", partTitle)
                    putExtra("played", played)
                    putExtra("fromSeason", fromSeason)
                    putExtra("subType", subType)
                    putExtra("epid", epid)
                    putExtra("seasonId", seasonId)
                    putExtra("isVerticalVideo", isVerticalVideo)
                    putExtra("proxy_area", proxyArea.ordinal)
                    putExtra("playerIconIdle", playerIconIdle)
                    putExtra("playerIconMoving", playerIconMoving)
                    putExtra("play", play)
                    putExtra("danmaku", danmaku)
                    putExtra("like", like)
                    putExtra("coin", coin)
                    putExtra("favorite", favorite)
                    putExtra("upName", upName)
                    putExtra("upId", upId)
                    putExtra("upFace", upFace)
                    putExtra("pubTime", pubTime)
                }
            )
        }
    }

    private val playerViewModel: VideoPlayerV3ViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 将当前活动加入队列
        synchronized(activityQueue) {
            val maxVideoPlayerScreens = if (Prefs.showUGCVideoInfo) {
                1
            } else {
                Prefs.ugcVideoPlayerHistoryCount.coerceAtLeast(1)
            }

            // 清理队列中的无效引用
            val iterator = activityQueue.iterator()
            while (iterator.hasNext()) {
                val activityRef = iterator.next()
                val activity = activityRef.get()
                if (activity == null || activity.isFinishing) {
                    iterator.remove()
                }
            }

            // 添加当前活动到队列
            activityQueue.add(WeakReference(this))

            // 如果队列超过了最大限制，关闭最早的活动
            if (activityQueue.size > maxVideoPlayerScreens) {
                val oldestActivityRef = activityQueue.removeFirst()
                val oldestActivity = oldestActivityRef.get()
                oldestActivity?.runOnUiThread {
                    oldestActivity.finish()
                }
            }
        }

        initVideoPlayer()
        //initDanmakuPlayer()
        getParamsFromIntent()
        setContent {
            BVTheme(
                forceDark = true
            ) {
                VideoPlayerV3Screen()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // 显式释放播放器资源，避免依赖 ViewModel.onCleared() 的延迟回调
        if (isFinishing) {
            playerViewModel.releasePlayerResources("onDestroy")
        }

        // 当活动被销毁时，从队列中移除该Activity的引用
        synchronized(activityQueue) {
            val iterator = activityQueue.iterator()
            while (iterator.hasNext()) {
                val ref = iterator.next()
                if (ref.get() == this || ref.get() == null) {
                    iterator.remove()
                }
            }
        }

        // 获取当前内存信息并打印到控制台
        val runtime = Runtime.getRuntime()
        val usedMemory = runtime.totalMemory() - runtime.freeMemory()
        val maxMemory = runtime.maxMemory()
        logger.info { "Current memory usage VideoPlayerV3Activity.onDestroy: ${usedMemory / 1024 / 1024} MB / ${maxMemory / 1024 / 1024} MB" }
    }

    override fun onPause() {
        playerViewModel.videoPlayer?.isInBackground = true
        playerViewModel.videoPlayer?.pause()
        
        // 暂停直播弹幕
        if (playerViewModel.isLive) {
            playerViewModel.stopLiveDanmaku()
        }

        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        // 直播从后台恢复时重新获取直播流，避免画面停留在之前的时间点
        if (playerViewModel.isLive && playerViewModel.liveRoomId > 0) {
            logger.info { "Resume live stream for room ${playerViewModel.liveRoomId}" }
            playerViewModel.loadLiveStreamWithQuality(
                playerViewModel.liveRoomId,
                playerViewModel.currentLiveQn
            )
        }
    }

    private fun initVideoPlayer() {
        dev.aaa1115910.bv.tv.activities.video.VideoPlayerV3Activity.Companion.logger.info { "Init video player: ${Prefs.playerType.name}" }
        val options = VideoPlayerOptions(
            userAgent = Prefs.customUserAgent.takeIf { it.isNotBlank() }
                ?: when (Prefs.apiType) {
                    ApiType.Web -> dev.aaa1115910.biliapi.BiliApiConstants.USER_AGENT_WEB
                    ApiType.App -> dev.aaa1115910.biliapi.BiliApiConstants.USER_AGENT_APP
                },
            referer = when (Prefs.apiType) {
                ApiType.Web -> getString(R.string.video_player_referer)
                ApiType.App -> null
            },
            enableFfmpegAudioRenderer = Prefs.enableFfmpegAudioRenderer,
            enableAsyncQueueing = Prefs.enableAsyncQueueing,
            enableScreenRefreshRateMatching = Prefs.enableScreenRefreshRateMatching,
            enableSkipSilence = Prefs.playerSkipSilence,
            enableSwitchCdnOnBuffering = Prefs.playerSwitchCdnOnBuffering,
            timeStretchEngine = Prefs.playerTimeStretchEngine,
            audioBalanceLevel = Prefs.playerAudioBalanceLevel,
            cdnSpeedRecorder = CdnSpeedStore
        )
        val videoPlayer = when (Prefs.playerType) {
            PlayerType.Media3 -> ExoPlayerFactory().create(this, options)
        }
        playerViewModel.videoPlayer = videoPlayer
        
        videoPlayer.onPlayStateChanged = { isPlaying ->
            if (isPlaying) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    /*private fun initDanmakuPlayer() {
        logger.info { "Init danamku player" }
        runBlocking { playerViewModel.initDanmakuPlayer() }
    }*/

    private fun getParamsFromIntent() {
        // 检查是否为直播模式
        if (intent.getBooleanExtra("isLive", false)) {
            val roomId = intent.getIntExtra("liveRoomId", 0)
            val title = intent.getStringExtra("title") ?: "Unknown Title"
            val upName = intent.getStringExtra("upName") ?: ""
            val watchedText = intent.getStringExtra("liveWatchedText") ?: ""
            val upId = intent.getLongExtra("upId", 0L)
            val upFace = intent.getStringExtra("upFace") ?: ""

            logger.fInfo { "Launch live parameter: [roomId=$roomId, watchedText=$watchedText]" }
            
            playerViewModel.apply {
                this.title = title
                this.upName = upName
                this.upId = upId
                this.upFace = upFace
                this.isLive = true
                this.watchedText = watchedText
                
                // 通过 ViewModel 加载直播流（带画质选择，加载成功后自动启动弹幕）
                loadLiveStreamWithQuality(roomId)
            }
            return
        }
        
        if (intent.hasExtra("avid")) {
            val aid = intent.getLongExtra("avid", 170001)
            val cid = intent.getLongExtra("cid", 170001)
            val title = intent.getStringExtra("title") ?: "Unknown Title"
            val partTitle = intent.getStringExtra("partTitle") ?: "Unknown Part Title"
            val played = intent.getIntExtra("played", 0)
            val fromSeason = intent.getBooleanExtra("fromSeason", false)
            val subType = intent.getIntExtra("subType", 0)
            val epid = intent.getIntExtra("epid", 0)
            val seasonId = intent.getIntExtra("seasonId", 0)
            val isVerticalVideo = intent.getBooleanExtra("isVerticalVideo", false)
            val proxyArea = ProxyArea.entries[intent.getIntExtra("proxy_area", 0)]
            val playerIconIdle = intent.getStringExtra("playerIconIdle") ?: ""
            val playerIconMoving = intent.getStringExtra("playerIconMoving") ?: ""
            val play = intent.getLongExtra("play", 0)
            val danmaku = intent.getIntExtra("danmaku", 0)
            val like = intent.getIntExtra("like", 0)
            val coin = intent.getIntExtra("coin", 0)
            val favorite = intent.getIntExtra("favorite", 0)
            val upName = intent.getStringExtra("upName") ?: ""
            val upId = intent.getLongExtra("upId", 0)
            val upFace = intent.getStringExtra("upFace") ?: ""
            val pubTime = intent.getStringExtra("pubTime") ?: ""
            dev.aaa1115910.bv.tv.activities.video.VideoPlayerV3Activity.Companion.logger.fInfo { "Launch parameter: [aid=$aid, cid=$cid]" }
            playerViewModel.apply {
                // 风控验证由屏幕组合的弹窗负责，ViewModel 只发布待验证凭证
                // lastPlayed 需要在 loadPlayUrl 之前设置，以便 prepare() 时能正确设置初始跳转位置
                this.lastPlayed = played
                this.fromSeason = fromSeason
                loadPlayUrl(
                    avid = aid,
                    cid = cid,
                    epid = epid.takeIf { it != 0 },
                    seasonId = seasonId.takeIf { it > 0 }
                )
                this.title = title
                this.partTitle = partTitle
                this.subType = subType
                this.epid = epid
                this.seasonId = seasonId
                this.isVerticalVideo = isVerticalVideo
                this.proxyArea = proxyArea
                this.playerIconIdle = playerIconIdle
                this.playerIconMoving = playerIconMoving
                this.play = play
                this.danmaku = danmaku
                this.like = like
                this.coin = coin
                this.favorite = favorite
                this.upName = upName
                this.upId = upId
                this.upFace = upFace
                this.pubTime = pubTime
            }
        } else {
            dev.aaa1115910.bv.tv.activities.video.VideoPlayerV3Activity.Companion.logger.fInfo { "Null launch parameter" }
        }
    }
}
