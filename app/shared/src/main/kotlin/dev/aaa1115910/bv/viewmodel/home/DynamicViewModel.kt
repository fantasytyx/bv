package dev.aaa1115910.bv.viewmodel.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.aaa1115910.biliapi.entity.ugc.toSmartDate
import dev.aaa1115910.biliapi.entity.user.DynamicItem
import dev.aaa1115910.biliapi.entity.user.DynamicVideo
import dev.aaa1115910.biliapi.entity.user.SpaceVideo
import dev.aaa1115910.biliapi.entity.user.SpaceVideoPage
import dev.aaa1115910.biliapi.http.entity.AuthFailureException
import dev.aaa1115910.biliapi.repositories.UserRepository
import dev.aaa1115910.bv.BVApp
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.fInfo
import dev.aaa1115910.bv.util.fWarn
import dev.aaa1115910.bv.util.toast
import dev.aaa1115910.bv.viewmodel.user.PageResult
import dev.aaa1115910.bv.viewmodel.user.PagingState
import dev.aaa1115910.bv.viewmodel.user.newItems
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import dev.aaa1115910.bv.repository.UserRepository as BvUserRepository

/**
 * 一个数据源（关注流，或左侧面板选中的某个 UP）在两个 tab 上的列表与分页。
 *
 * 两个 tab 的翻页流程完全一样，区别只在请求本身，所以收在这一个类里；换源
 * （选中/取消 UP、刷新）时 [DynamicViewModel] 直接换一个新实例，调用方以对象身份
 * 判断「数据源变了」，据此重新拉第一页并把列表滚回顶部。
 */
class DynamicFeed(
    private val fetchItems: suspend (page: Int, offset: String) -> PageResult<DynamicItem>,
    private val fetchVideos: suspend (page: Int, offset: String) -> PageResult<DynamicVideo>
) {
    val items = mutableStateListOf<DynamicItem>()
    val itemPaging = PagingState()

    val videos = mutableStateListOf<DynamicVideo>()
    val videoPaging = PagingState()

    /** 翻「全部」下一页 */
    suspend fun loadMoreItems(): Boolean = itemPaging.load(
        fetch = { page, offset ->
            val result = fetchItems(page, offset)
            result.copy(items = result.items.newItems(items.mapNotNullTo(mutableSetOf()) { it.id }) { it.id })
        },
        append = items::addAll
    )

    /** 翻「视频」下一页 */
    suspend fun loadMoreVideos(): Boolean = videoPaging.load(
        fetch = { page, offset ->
            val result = fetchVideos(page, offset)
            val known = videos.mapTo(mutableSetOf()) { it.aid.toString() }
            result.copy(items = result.items.newItems(known) { it.aid.toString() })
        },
        append = videos::addAll
    )
}

@KoinViewModel
class DynamicViewModel(
    private val bvUserRepository: BvUserRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    companion object {
        private val logger = KotlinLogging.logger {}
    }

    private var videoUpdateBaseline: String? = null
    private var allUpdateBaseline: String? = null

    /** 关注流：没有选中 UP 时两个 tab 的数据源 */
    private var followFeed = createFollowFeed()

    private val upFeeds = mutableMapOf<Long, DynamicFeed>()

    /** 左侧面板选中的 UP；null = 关注流 */
    var selectedUp by mutableStateOf<Long?>(null)
        private set

    /**
     * 当前数据源。换源（选中/取消 UP、刷新）时换成另一个对象，
     * 页面据此重新拉第一页并把列表滚回顶部。
     */
    var feed by mutableStateOf(followFeed)
        private set

    val isLogin get() = bvUserRepository.isLogin

    fun selectUp(mid: Long?) {
        selectedUp = mid
        feed = if (mid == null) followFeed else upFeeds.getOrPut(mid) { createUpFeed(mid) }
    }

    /** 重新进入「动态」（再次点击入口）：丢掉当前数据源已加载的内容，下次组合重新拉第一页 */
    fun refresh() {
        val mid = selectedUp
        feed = if (mid == null) {
            createFollowFeed().also { followFeed = it }
        } else {
            createUpFeed(mid).also { upFeeds[mid] = it }
        }
    }

    /** 翻当前数据源「全部」tab 的下一页 */
    fun loadMoreItems() {
        if (!isLogin) return
        val source = feed
        viewModelScope.launch {
            if (!source.loadMoreItems()) reportLoadFailure(source.itemPaging.lastException)
        }
    }

    /** 翻当前数据源「视频」tab 的下一页 */
    fun loadMoreVideos() {
        if (!isLogin) return
        val source = feed
        viewModelScope.launch {
            if (!source.loadMoreVideos()) reportLoadFailure(source.videoPaging.lastException)
        }
    }

    private fun createFollowFeed(): DynamicFeed {
        // 关注流的翻页要带「上次刷到哪」，换数据源时清空，否则新的第一页会沿用旧游标
        videoUpdateBaseline = null
        allUpdateBaseline = null
        return DynamicFeed(
            fetchItems = { page, offset ->
                logger.fInfo { "Load dynamic all [apiType=${Prefs.apiType}, page=$page, offset=$offset]" }
                val data = userRepository.getDynamics(
                    page = page,
                    offset = offset,
                    updateBaseline = allUpdateBaseline ?: "",
                    preferApiType = Prefs.apiType
                )
                allUpdateBaseline = data.updateBaseline
                PageResult(
                    items = data.dynamics,
                    hasMore = data.hasMore,
                    nextPage = page + 1,
                    nextOffset = data.historyOffset
                )
            },
            fetchVideos = { page, offset ->
                logger.fInfo { "Load dynamic videos [apiType=${Prefs.apiType}, page=$page, offset=$offset]" }
                val data = userRepository.getDynamicVideos(
                    page = page,
                    offset = offset,
                    updateBaseline = videoUpdateBaseline ?: "",
                    preferApiType = Prefs.apiType
                )
                videoUpdateBaseline = data.updateBaseline
                PageResult(
                    items = data.videos,
                    hasMore = data.hasMore,
                    nextPage = page + 1,
                    nextOffset = data.historyOffset
                )
            }
        )
    }

    private fun createUpFeed(mid: Long): DynamicFeed {
        // UP 空间的投稿列表按 SpaceVideoPage 游标翻页，游标只属于这一份 feed（换源即丢弃）
        var videoPage = SpaceVideoPage()
        return DynamicFeed(
            fetchItems = { _, offset ->
                val data = userRepository.getDynamicsByUp(mid, offset)
                PageResult(
                    items = data.dynamics,
                    hasMore = data.hasMore,
                    nextOffset = data.historyOffset
                )
            },
            fetchVideos = { _, _ ->
                // 动态里混着大量合集/图文条目，从 feed 里筛视频往往要翻十几页才凑满一屏，
                // 所以「视频」tab 直接走 UP 空间的投稿接口
                val data = userRepository.getSpaceVideos(
                    mid = mid,
                    page = videoPage,
                    preferApiType = Prefs.apiType
                )
                videoPage = data.page
                PageResult(
                    items = data.videos.map { it.toDynamicVideo() },
                    hasMore = data.page.hasNext
                )
            }
        )
    }

    private fun SpaceVideo.toDynamicVideo() = DynamicVideo(
        aid = aid,
        bvid = bvid,
        cid = 0,
        title = title,
        cover = cover,
        author = author,
        authorId = authorId,
        duration = duration,
        play = play,
        danmaku = danmaku,
        avatar = "",
        time = publishDate.time,
        pubTime = publishDate.time.toSmartDate(),
        isChargingArc = isChargingArc,
        chargingArcBadge = chargingArcBadge
    )

    private fun reportLoadFailure(cause: Throwable?) {
        when (cause) {
            null -> Unit
            // 会话失效的 toast 与登出由 AuthFailureDetection 全局回调统一处理
            is AuthFailureException -> logger.fInfo { "User auth failure" }
            else -> {
                logger.fWarn { "Load dynamic failed: ${cause.stackTraceToString()}" }
                "加载动态失败: ${cause.localizedMessage}".toast(BVApp.context)
            }
        }
    }
}
