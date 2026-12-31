package dev.aaa1115910.bv.viewmodel.search

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.aaa1115910.biliapi.entity.search.searchKey
import dev.aaa1115910.biliapi.repositories.SearchFilterDuration
import dev.aaa1115910.biliapi.repositories.SearchFilterOrderType
import dev.aaa1115910.biliapi.repositories.SearchRepository
import dev.aaa1115910.biliapi.repositories.SearchType
import dev.aaa1115910.biliapi.repositories.SearchTypePage
import dev.aaa1115910.biliapi.repositories.SearchTypeResult
import dev.aaa1115910.bv.R
import dev.aaa1115910.bv.util.Partition
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.fInfo
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class SearchResultViewModel(
    private val searchRepository: SearchRepository
) : ViewModel() {
    companion object {
        private val logger = KotlinLogging.logger { }
    }

    var keyword by mutableStateOf("")
    var searchType by mutableStateOf(SearchType.All)

    var allSearchResult by mutableStateOf(SearchResult(SearchType.All))
    var videoSearchResult by mutableStateOf(SearchResult(SearchType.Video))
    var mediaBangumiSearchResult by mutableStateOf(SearchResult(SearchType.MediaBangumi))
    var mediaFtSearchResult by mutableStateOf(SearchResult(SearchType.MediaFt))
    var biliUserSearchResult by mutableStateOf(SearchResult(SearchType.BiliUser))
    var liveRoomSearchResult by mutableStateOf(SearchResult(SearchType.LiveRoom))

    var selectedOrder by mutableStateOf(SearchFilterOrderType.ComprehensiveSort)
    var selectedDuration by mutableStateOf(SearchFilterDuration.All)
    var selectedPartition: Partition? by mutableStateOf(null)
    var selectedChildPartition: Partition? by mutableStateOf(null)

    private val updating = mutableMapOf<SearchType, Boolean>().apply {
        SearchType.entries.forEach { put(it, false) }
    }

    private val hasMore = mutableMapOf<SearchType, Boolean>().apply {
        SearchType.entries.forEach { put(it, true) }
    }

    private val pages = mutableMapOf<SearchType, SearchTypePage>().apply {
        SearchType.entries.forEach { put(it, SearchTypePage()) }
    }

    private val initeds = mutableMapOf<SearchType, Boolean>().apply {
        SearchType.entries.forEach { put(it, false) }
    }

    var enableProxySearchResult = false

    fun update() {
        resetPages()
        clearResults()
        SearchType.entries.forEach {
            hasMore[it] = true
            initeds[it] = false
        }
        // 重新筛选后要重新加载，避免之前「当前页数量不足 20 条」把 hasMore 置 false 后不再请求
        viewModelScope.launch {
            loadMore(searchType, true)
        }
    }

    private fun resetPages() {
        // 实际请求用的是 pages，必须一起重置，否则重新筛选会请求到旧页码
        SearchType.entries.forEach { pages[it] = SearchTypePage() }
    }

    private fun clearResults() {
        allSearchResult.clearResult()
        videoSearchResult.clearResult()
        mediaBangumiSearchResult.clearResult()
        mediaFtSearchResult.clearResult()
        biliUserSearchResult.clearResult()
        liveRoomSearchResult.clearResult()
    }

    fun init(searchType: SearchType) {
        if (initeds[searchType] == false) {
            initeds[searchType] = true
            loadMore(searchType)
        }
    }

    fun loadMore(
        searchType: SearchType,
        ignoreUpdating: Boolean = false
    ) {
        if (keyword.isBlank() || hasMore[searchType] != true) return
        if (updating[searchType] == true && !ignoreUpdating) return

        updating[searchType] = true
        initeds[searchType] = true
        viewModelScope.launch(Dispatchers.IO) {
            logger.fInfo { "Load search result: [keyword=$keyword, type=$searchType, page=${pages[searchType]}]" }
            runCatching {
                val searchResultResponse = searchRepository.searchType(
                    keyword = keyword,
                    type = searchType,
                    page = pages[searchType] ?: SearchTypePage(),
                    tid = selectedChildPartition?.tid ?: selectedPartition?.tid,
                    order = selectedOrder,
                    duration = selectedDuration,
                    preferApiType = Prefs.apiType,
                    enableProxy = enableProxySearchResult
                )
                withContext(Dispatchers.Main) {
                    when (searchType) {
                        SearchType.All -> allSearchResult =
                            allSearchResult.appendSearchResultData(searchResultResponse)

                        SearchType.Video -> videoSearchResult =
                            videoSearchResult.appendSearchResultData(searchResultResponse)

                         SearchType.MediaBangumi -> mediaBangumiSearchResult =
                             mediaBangumiSearchResult.appendSearchResultData(searchResultResponse)

                         SearchType.MediaFt -> mediaFtSearchResult =
                             mediaFtSearchResult.appendSearchResultData(searchResultResponse)

                         SearchType.BiliUser -> biliUserSearchResult =
                             biliUserSearchResult.appendSearchResultData(searchResultResponse)

                        SearchType.LiveRoom -> liveRoomSearchResult =
                            liveRoomSearchResult.appendSearchResultData(searchResultResponse)
                    }

                    // 接口明确给出是否还有下一页时以其为准，否则按返回数量判断
                    val returnedCount = when (searchType) {
                        SearchType.All -> searchResultResponse.videos.size +
                            searchResultResponse.pgcs.size +
                            searchResultResponse.users.size +
                            searchResultResponse.liveRooms.size

                        SearchType.Video -> searchResultResponse.videos.size
                        SearchType.MediaBangumi -> searchResultResponse.pgcs.size
                        SearchType.MediaFt -> searchResultResponse.pgcs.size
                        SearchType.BiliUser -> searchResultResponse.users.size
                        SearchType.LiveRoom -> searchResultResponse.liveRooms.size
                    }
                    hasMore[searchType] =
                        searchResultResponse.hasMore ?: (returnedCount >= 20)
                }

                pages[searchType] = searchResultResponse.page
            }
            updating[searchType] = false
        }
    }

    data class SearchResult(
        var type: SearchType,
        var videos: List<SearchTypeResult.Video> = emptyList(),
        var mediaBangumis: List<SearchTypeResult.Pgc> = emptyList(),
        var mediaFts: List<SearchTypeResult.Pgc> = emptyList(),
        var biliUsers: List<SearchTypeResult.User> = emptyList(),
        var liveRooms: List<SearchTypeResult.LiveRoom> = emptyList(),
        var aggregateItems: List<SearchTypeResult.SearchTypeResultItem> = emptyList()
    ) {
        val count get() = if (type == SearchType.All) aggregateItems.size else
            videos.size + mediaBangumis.size + mediaFts.size + biliUsers.size + liveRooms.size

        fun clearResult() {
            videos = emptyList()
            mediaBangumis = emptyList()
            mediaFts = emptyList()
            biliUsers = emptyList()
            liveRooms = emptyList()
            aggregateItems = emptyList()
        }

        fun appendSearchResultData(searchTypeResult: SearchTypeResult): SearchResult {
            return when (type) {
                SearchType.All -> {
                    SearchResult(type).apply {
                        // 「活动」等 bv 不支持的外链卡片不放进综合列表
                        this.aggregateItems = (this@SearchResult.aggregateItems +
                            searchTypeResult.users.flatMap { listOf(it) + it.recentVideos } +
                            searchTypeResult.pgcs +
                            searchTypeResult.liveRooms +
                            searchTypeResult.videos)
                            .distinctBy { it.searchKey() }
                    }
                }

                SearchType.Video -> {
                    SearchResult(type).apply {
                        this.videos = this@SearchResult.videos + searchTypeResult.videos
                    }
                }

                SearchType.MediaBangumi -> {
                    SearchResult(type).apply {
                        this.mediaBangumis = this@SearchResult.mediaBangumis + searchTypeResult.pgcs
                    }
                }

                SearchType.MediaFt -> {
                    SearchResult(type).apply {
                        this.mediaFts = this@SearchResult.mediaFts + searchTypeResult.pgcs
                    }
                }

                SearchType.BiliUser -> {
                    SearchResult(type).apply {
                        this.biliUsers = this@SearchResult.biliUsers + searchTypeResult.users
                    }
                }

                SearchType.LiveRoom -> {
                    SearchResult(type).apply {
                        this.liveRooms = this@SearchResult.liveRooms + searchTypeResult.liveRooms
                    }
                }
            }
        }
    }
}

enum class SearchResultType(
    val type: String,
    private val strRes: Int
) {
    Video(type = "video", strRes = R.string.search_result_type_name_video),
    MediaBangumi(type = "media_bangumi", R.string.search_result_type_name_media_bangumi),
    MediaFt(type = "media_ft", strRes = R.string.search_result_type_name_media_ft),
    BiliUser(type = "bili_user", strRes = R.string.search_result_type_name_bili_user);
    // LiveRoom(type = "live_room", strRes = R.string.search_result_type_name_live_room);

    fun getDisplayName(context: Context) = context.getString(strRes)
}
