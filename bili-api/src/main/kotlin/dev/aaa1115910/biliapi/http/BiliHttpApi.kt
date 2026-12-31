package dev.aaa1115910.biliapi.http

import dev.aaa1115910.biliapi.entity.pgc.PgcType
import dev.aaa1115910.biliapi.http.BiliHttpApi.getRegionDynamic
import dev.aaa1115910.biliapi.BiliApiConstants.USER_AGENT_WEB
import dev.aaa1115910.biliapi.http.entity.BiliResponse
import dev.aaa1115910.biliapi.http.entity.BiliResponseWithoutData
import dev.aaa1115910.biliapi.http.entity.VVoucherException
import dev.aaa1115910.biliapi.http.entity.danmaku.DanmakuData
import dev.aaa1115910.biliapi.http.entity.danmaku.DanmakuResponse
import dev.aaa1115910.biliapi.http.entity.dynamic.DynamicData
import dev.aaa1115910.biliapi.http.entity.dynamic.DynamicDetailData
import dev.aaa1115910.biliapi.http.entity.history.HistoryData
import dev.aaa1115910.biliapi.http.entity.home.RcmdIndexData
import dev.aaa1115910.biliapi.http.entity.home.RcmdTopData
import dev.aaa1115910.biliapi.http.entity.index.IndexResultData
import dev.aaa1115910.biliapi.entity.pgc.index.PgcIndexConditionData
import dev.aaa1115910.biliapi.http.entity.pgc.PgcFeedData
import dev.aaa1115910.biliapi.http.entity.pgc.PgcFeedV3Data
import dev.aaa1115910.biliapi.http.entity.pgc.PgcWebInitialStateData
import dev.aaa1115910.biliapi.http.entity.region.RegionBanner
import dev.aaa1115910.biliapi.http.entity.region.RegionDynamic
import dev.aaa1115910.biliapi.http.entity.region.RegionDynamicList
import dev.aaa1115910.biliapi.http.entity.region.RegionFeedRcmd
import dev.aaa1115910.biliapi.http.entity.region.RegionLocs
import dev.aaa1115910.biliapi.http.entity.reply.CommentAddData
import dev.aaa1115910.biliapi.http.entity.reply.CommentData
import dev.aaa1115910.biliapi.http.entity.reply.CommentReplyData
import dev.aaa1115910.biliapi.http.entity.search.AppSearchSquareData
import dev.aaa1115910.biliapi.http.entity.search.KeywordSuggest
import dev.aaa1115910.biliapi.http.entity.search.SearchResultData
import dev.aaa1115910.biliapi.http.entity.search.SearchTendingData
import dev.aaa1115910.biliapi.http.entity.search.WebSearchSquareData
import dev.aaa1115910.biliapi.http.entity.season.AppSeasonData
import dev.aaa1115910.biliapi.http.entity.season.FollowingSeasonAppData
import dev.aaa1115910.biliapi.http.entity.season.FollowingSeasonWebData
import dev.aaa1115910.biliapi.http.entity.season.SeasonFollowData
import dev.aaa1115910.biliapi.http.entity.season.WebSeasonData
import dev.aaa1115910.biliapi.http.entity.toview.ToViewData
import dev.aaa1115910.biliapi.http.entity.user.AppSpaceVideoData
import dev.aaa1115910.biliapi.http.entity.user.FollowAction
import dev.aaa1115910.biliapi.http.entity.user.FollowActionSource
import dev.aaa1115910.biliapi.http.entity.user.MyInfoData
import dev.aaa1115910.biliapi.http.entity.user.OpusDetailData
import dev.aaa1115910.biliapi.http.entity.user.RelationData
import dev.aaa1115910.biliapi.http.entity.user.RelationStat
import dev.aaa1115910.biliapi.http.entity.user.SpaceArticleData
import dev.aaa1115910.biliapi.http.entity.user.SpaceSeasonArchivesData
import dev.aaa1115910.biliapi.http.entity.user.SpaceSeasonSeriesData
import dev.aaa1115910.biliapi.http.entity.user.SpaceSeriesArchivesData
import dev.aaa1115910.biliapi.http.entity.user.UserCardData
import dev.aaa1115910.biliapi.http.entity.user.UserFollowData
import dev.aaa1115910.biliapi.http.entity.user.UserInfoData
import dev.aaa1115910.biliapi.http.entity.user.WebSpaceVideoData
import dev.aaa1115910.biliapi.http.entity.user.favorite.CollectedFavoriteListData
import dev.aaa1115910.biliapi.http.entity.user.favorite.FavoriteFolderInfo
import dev.aaa1115910.biliapi.http.entity.user.favorite.FavoriteFolderInfoListData
import dev.aaa1115910.biliapi.http.entity.user.favorite.FavoriteItemIdListResponse
import dev.aaa1115910.biliapi.http.entity.user.favorite.UserFavoriteFoldersData
import dev.aaa1115910.biliapi.http.entity.user.garb.Equip
import dev.aaa1115910.biliapi.http.entity.user.garb.EquipPart
import dev.aaa1115910.biliapi.http.entity.video.AddCoin
import dev.aaa1115910.biliapi.http.entity.video.ArchiveRelation
import dev.aaa1115910.biliapi.http.entity.video.CheckSentCoin
import dev.aaa1115910.biliapi.http.entity.video.CheckVideoFavoured
import dev.aaa1115910.biliapi.http.entity.video.GaiaVgateRegisterData
import dev.aaa1115910.biliapi.http.entity.video.GaiaVgateValidateData
import dev.aaa1115910.biliapi.http.entity.video.InteractiveEdgeInfo
import dev.aaa1115910.biliapi.http.entity.video.OgvPlayViewData
import dev.aaa1115910.biliapi.http.entity.video.PlayUrlData
import dev.aaa1115910.biliapi.http.entity.video.PlayUrlV2Data
import dev.aaa1115910.biliapi.http.entity.video.PopularVideoData
import dev.aaa1115910.biliapi.http.entity.video.RelatedVideosResponse
import dev.aaa1115910.biliapi.http.entity.video.SetVideoFavorite
import dev.aaa1115910.biliapi.http.entity.video.Tag
import dev.aaa1115910.biliapi.http.entity.video.TagDetail
import dev.aaa1115910.biliapi.http.entity.video.TagTopVideosResponse
import dev.aaa1115910.biliapi.http.entity.video.Timeline
import dev.aaa1115910.biliapi.http.entity.video.TimelineAppData
import dev.aaa1115910.biliapi.http.entity.video.VideoDetail
import dev.aaa1115910.biliapi.http.entity.video.VideoInfo
import dev.aaa1115910.biliapi.http.entity.video.VideoMoreInfo
import dev.aaa1115910.biliapi.http.entity.video.VideoOnlineTotal
import dev.aaa1115910.biliapi.http.entity.video.VideoPlayerInfo
import dev.aaa1115910.biliapi.http.entity.video.VideoShot
import dev.aaa1115910.biliapi.http.entity.web.NavResponseData
import dev.aaa1115910.biliapi.http.util.BiliAppConf
import dev.aaa1115910.biliapi.http.util.skipAddBuvid3Cookie
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.readRawBytes
import io.ktor.http.ContentType
import io.ktor.http.Parameters
import io.ktor.http.content.TextContent
import io.ktor.utils.io.InternalAPI
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.CoroutineScope
import bilibili.community.service.dm.v1.DmSegMobileReply
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import org.jsoup.nodes.Document
import java.util.concurrent.ConcurrentHashMap
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.io.encoding.Base64
import kotlin.random.Random

@Suppress("SpellCheckingInspection")
object BiliHttpApi {
    private var endPoint: String = "api.bilibili.com"
    private lateinit var client: HttpClient

    // 用于获取 sessData 的提供者，由应用层设置
    var sessDataProvider: () -> String = { "" }
    // 用于获取 buvid3 的提供者，由应用层设置
    var buvid3Provider: () -> String? = { null }
    // 自定义 User-Agent 提供者（优先于插件默认 Web/App UA），由应用层设置
    var userAgentProvider: () -> String? = { null }

    private val json = BiliHttpClient.json

    var wbiImgKey: String? = null
    var wbiSubKey: String? = null
    private var wbiLastRefreshDate = 0L

    // 缓存相关变量
    private data class CacheEntry<T>(
        val data: T,
        var expireTime: Long
    )

    private val videoMoreInfoCache = ConcurrentHashMap<String, CacheEntry<BiliResponse<VideoMoreInfo>>>()
    private const val VIDEO_MORE_INFO_CACHE_TTL_MILLIS = 30_000L
    private const val WBI_REFRESH_INTERVAL_MILLIS = 2 * 60 * 60 * 1000L

    /**
     * UP 空间动态端点。
     *
     * 不能用 `/feed/all`：那是「关注的人」的动态流，带 `host_mid` 也只会返回关注列表内的
     * 内容，未关注的 UP 会拿到空列表。空间页固定走 `/feed/space`。
     */
    internal const val UpSpaceDynamicFeedPath = "/x/polymer/web-dynamic/v1/feed/space"

    /**
     * 图文（opus）详情端点。
     *
     * 不能用 `/web-dynamic/v1/detail` 代替：那个接口的 `module_stat` 只有转发/评论/点赞，
     * 没有 `favorite`，图文详情页的收藏数会一直是 0。
     */
    internal const val OpusDetailPath = "/x/polymer/web-dynamic/v1/opus/detail"

    init {
        createClient()
    }

    /**
     * 预热 WBI keys。
     *
     * 必须由应用层在 [sessDataProvider]/[buvid3Provider] 注入完成之后再调用：这两个 provider
     * 的默认值是空实现，如果在 init 里自行触发，冷启动时可能读到空 provider 而发出匿名 nav 请求。
     */
    fun preloadWbi() {
        CoroutineScope(Dispatchers.IO).launch {
            updateWbi()
        }
    }

    private fun createClient() {
        client = BiliHttpClient.create(
            host = endPoint,
            addApiSign = true,
            addJsoup = true,
            retryOnException = 2,
        )
    }

    private fun HttpRequestBuilder.appendWebCookie(
        sessData: String? = null,
        dedeUserID: Long? = null,
        buvid3: String? = null,
        dedeUserIDCkMd5: String? = null,
        biliJct: String? = null,
        sid: String? = null,
        gaiaVtoken: String? = null
    ) {
        val cookieParts = mutableListOf<String>()
        sessData?.takeIf { it.isNotBlank() }?.let { cookieParts.add("SESSDATA=$it") }
        dedeUserID?.let { cookieParts.add("DedeUserID=$it") }
        dedeUserIDCkMd5?.takeIf { it.isNotBlank() }?.let { cookieParts.add("DedeUserID__ckMd5=$it") }
        biliJct?.takeIf { it.isNotBlank() }?.let { cookieParts.add("bili_jct=$it") }
        sid?.takeIf { it.isNotBlank() }?.let { cookieParts.add("sid=$it") }
        buvid3?.takeIf { it.isNotBlank() }?.let { cookieParts.add("buvid3=$it") }
        gaiaVtoken?.takeIf { it.isNotBlank() }?.let { cookieParts.add("x-bili-gaia-vtoken=$it") }
        if (cookieParts.isNotEmpty()) {
            header("Cookie", cookieParts.joinToString("; "))
        }
    }

    internal fun HttpRequestBuilder.configureDynamicFeedRequest(
        timezoneOffset: Int,
        type: String,
        page: Int,
        offset: String?,
        sessData: String,
        hostMid: Long?,
        dedeUserID: Long?,
        dedeUserIDCkMd5: String?,
        features: String? = null
    ) {
        parameter("timezone_offset", timezoneOffset)
        parameter("type", type)
        parameter("page", page)
        offset?.let { parameter("offset", it) }
        // 与网页端一致：带 features 后图文会以 opus 形态返回，充电专属动态才会带上 blocked 载荷
        features?.let { parameter("features", it) }
        if (hostMid != null) {
            parameter("host_mid", hostMid)
            appendWebCookie(
                sessData = sessData,
                dedeUserID = dedeUserID,
                dedeUserIDCkMd5 = dedeUserIDCkMd5
            )
        } else {
            header("Cookie", "SESSDATA=$sessData;")
        }
    }

    /**
     * 空间动态请求（`/feed/space`）。
     *
     * 与 `/feed/all` 的区别：`/feed/all` 是「关注的人」的动态流，带 `host_mid` 也只会返回
     * 关注列表内的内容；空间页必须走 `/feed/space` 才会返回该 UP 自己的全部动态。
     * 该端点只接受 offset 翻页，不接受 `page` / `type`。
     */
    internal fun HttpRequestBuilder.configureSpaceDynamicFeedRequest(
        timezoneOffset: Int,
        offset: String?,
        sessData: String,
        hostMid: Long,
        dedeUserID: Long?,
        dedeUserIDCkMd5: String?,
        features: String? = null,
        spaceLoginGroup: Int? = 2,
        platform: String? = "web"
    ) {
        timezoneOffset.let { parameter("timezone_offset", it) }
        parameter("host_mid", hostMid)
        // 网页端首屏也会带一个空的 offset（`...&offset=&host_mid=...`），保持一致
        parameter("offset", offset.orEmpty())
        spaceLoginGroup?.let { parameter("space_login_group", it) }
        platform?.let { parameter("platform", it) }
        features?.let { parameter("features", it) }
        appendWebCookie(
            sessData = sessData,
            dedeUserID = dedeUserID,
            dedeUserIDCkMd5 = dedeUserIDCkMd5
        )
    }

    /**
     * 图文（opus）详情请求。
     *
     * `features` 必须与网页端一致（`htmlNewStyle`），否则 `module_content` 里的段落结构
     * 不是富文本形态；Cookie 带上登录态才能拿到 `module_stat.favorite.status`。
     */
    internal fun HttpRequestBuilder.configureOpusDetailRequest(
        timezoneOffset: Int,
        opusId: String,
        sessData: String,
        dedeUserID: Long?,
        dedeUserIDCkMd5: String?
    ) {
        parameter("timezone_offset", timezoneOffset)
        parameter("id", opusId)
        parameter("features", "htmlNewStyle")
        appendWebCookie(
            sessData = sessData,
            dedeUserID = dedeUserID,
            dedeUserIDCkMd5 = dedeUserIDCkMd5
        )
        header("referer", "https://www.bilibili.com/")
    }

    /**
     * 检查响应体是否包含风控 v_voucher。
     *
     * 当 API 返回 `{"code":0,"data":{"v_voucher":"voucher_xxx"}}` 或
     * `{"code":-352,"data":{"v_voucher":"voucher_xxx"}}` 时，
     * 表示触发了风控，需要通过 Geetest 验证，此方法会抛出 [VVoucherException]。
     */
    private fun checkForVVoucher(bodyText: String) {
        runCatching {
            val root = Json.parseToJsonElement(bodyText).jsonObject
            val data = root["data"]?.jsonObject ?: root["result"]?.jsonObject ?: return
            val vVoucher = data["v_voucher"]?.jsonPrimitive?.contentOrNull
            if (!vVoucher.isNullOrBlank()) {
                throw VVoucherException(vVoucher)
            }
        }.onFailure {
            if (it is VVoucherException) throw it
            // JSON 解析失败不影响正常流程
        }
    }

    /**
     * 获取热门视频列表
     */
    suspend fun getPopularVideoData(
        pageNumber: Int = 1,
        pageSize: Int = 20,
        sessData: String = ""
    ): BiliResponse<PopularVideoData> = client.get("/x/web-interface/popular") {
        parameter("pn", pageNumber)
        parameter("ps", pageSize)
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 获取视频详细信息
     */
    suspend fun getVideoInfo(
        av: Int? = null,
        bv: String? = null,
        sessData: String? = null
    ): BiliResponse<VideoInfo> = client.get("/x/web-interface/view") {
        parameter("aid", av)
        parameter("bvid", bv)
        sessData?.let { header("Cookie", "SESSDATA=$sessData;") }
    }.body()

    suspend fun getVideoPlayerInfo(
        av: Long? = null,
        bv: String? = null,
        cid: Long,
        sessData: String? = null,
    ): BiliResponse<VideoPlayerInfo> = client.get("/x/player/v2") {
        parameter("aid", av)
        parameter("bvid", bv)
        parameter("cid", cid)
        sessData?.let { header("Cookie", "SESSDATA=$sessData;") }
    }.body()

    suspend fun getInteractiveEdgeInfo(
        bvid: String,
        graphVersion: Int,
        edgeId: Long? = null,
        sessData: String? = null,
    ): BiliResponse<InteractiveEdgeInfo> = client.get("/x/stein/edgeinfo_v2") {
        parameter("bvid", bvid)
        parameter("graph_version", graphVersion)
        parameter("edge_id", edgeId)
        sessData?.let { header("Cookie", "SESSDATA=$sessData;") }
        header("referer", "https://www.bilibili.com")
    }.body()

    /**
     * 获取视频超详细信息
     */
    suspend fun getVideoDetail(
        av: Long? = null,
        bv: String? = null,
        sessData: String? = null,
        gaiaVtoken: String? = null
    ): BiliResponse<VideoDetail> {
        val response = client.get("/x/web-interface/wbi/view/detail") {
            av?.let { parameter("aid", av) }
            bv?.let { parameter("bvid", bv) }
            gaiaVtoken?.let { parameter("gaia_vtoken", it) }

            val cookieParts = mutableListOf<String>()
            sessData?.let { cookieParts.add("SESSDATA=$it") }
            gaiaVtoken?.let { cookieParts.add("x-bili-gaia-vtoken=$it") }
            if (cookieParts.isNotEmpty()) header("Cookie", cookieParts.joinToString(";"))
            header("Referer", "https://www.bilibili.com/")
        }
        val bodyText = response.bodyAsText()
        checkForVVoucher(bodyText)
        return json.decodeFromString(bodyText)
    }

    /**
     * 获取视频流
     */
    suspend fun getVideoPlayUrl(
        av: Long? = null,
        bv: String? = null,
        cid: Long,
        qn: Int? = 80,
        fnval: Int? = 1,
        fnver: Int? = 0,
        fourk: Int? = 1,
        session: String? = null,
        otype: String = "json",
        type: String = "",
        platform: String = "oc",
        sessData: String? = null,
        dedeUserID: Long? = null,
        gaiaVtoken: String? = null,
        tryLook: Boolean = false
    ): BiliResponse<PlayUrlData> {
        // try_look 只在非 wbi 端点生效，所以仅"试看兜底"这类显式请求才走老端点；
        // 普通游客播放保持官方 web 播放器的 wbi 端点，避免每次未登录播放都带上绕过参数。
        val response = client.get(if (tryLook) "/x/player/playurl" else "/x/player/wbi/playurl") {
            require(av != null || bv != null) { "av and bv cannot be null at the same time" }
            parameter("avid", av)
            parameter("bvid", bv)
            parameter("cid", cid)
            parameter("qn", qn)
            parameter("fnval", fnval)
            parameter("fnver", fnver)
            parameter("fourk", fourk)
            parameter("session", session)
            parameter("otype", otype)
            parameter("type", type)
            parameter("platform", platform)
            // 官方 web 播放器固定带的环境参数，缺了这几项更容易被判定成非 web 播放器
            // 只有 1 才会让服务端随响应下发响度均衡元数据（volume），是否应用由本地挡位决定
            parameter("voice_balance", 1)
            parameter("gaia_source", "pre-load")
            parameter("isGaiaAvoided", "true")
            parameter("web_location", "1315873")
            parameter("dm_img_list", "[]")
            parameter("dm_img_str", randomWbiDmString(minLength = 16, maxLength = 64))
            parameter("dm_cover_img_str", randomWbiDmString(minLength = 32, maxLength = 128))
            parameter("dm_img_inter", """{"ds":[],"wh":[0,0,0],"of":[0,0,0]}""")
            if (tryLook) {
                // 试看兜底：按游客视角请求，不注入账号态与风控 token
                parameter("try_look", "1")
            } else {
                gaiaVtoken?.let { parameter("gaia_vtoken", it) }
            }
            val cookieParts = mutableListOf<String>()
            if (!tryLook) {
                sessData?.let { cookieParts.add("SESSDATA=$it") }
                dedeUserID?.let { cookieParts.add("DedeUserID=$it") }
                gaiaVtoken?.let { cookieParts.add("x-bili-gaia-vtoken=$it") }
            }
            if (cookieParts.isNotEmpty()) header("Cookie", cookieParts.joinToString(";"))
        }
        val bodyText = response.bodyAsText()
        // println(bodyText)
        checkForVVoucher(bodyText)
        return json.decodeFromString(bodyText)
    }

    private fun randomWbiDmString(minLength: Int, maxLength: Int): String {
        val length = Random.nextInt(from = minLength, until = maxLength + 1)
        val bytes = ByteArray(length) { (0x26 + Random.nextInt(0x59)).toByte() }
        return Base64.encode(bytes).dropLast(2)
    }

    /**
     * 获取剧集视频流
     */
    suspend fun getPgcVideoPlayUrl(
        av: Long? = null,
        bv: String? = null,
        epid: Int? = null,
        cid: Long? = null,
        qn: Int? = null,
        fnval: Int? = null,
        fnver: Int? = null,
        fourk: Int? = null,
        session: String? = null,
        supportMultiAudio: Boolean? = null,
        drmTechType: Int? = null,
        fromClient: String? = null,
        sessData: String? = null,
        dedeUserID: Long? = null,
        buvid3: String? = null,
        gaiaVtoken: String? = null,
        tryLook: Boolean = false
    ): BiliResponse<PlayUrlData> {
        val response = client.get("/pgc/player/web/playurl") {
            require(av != null || bv != null) { "av and bv cannot be null at the same time" }
            require(epid != null || cid != null) { "epid and cid cannot be null at the same time" }
            av?.let { parameter("avid", it) }
            bv?.let { parameter("bvid", it) }
            epid?.let { parameter("ep_id", it) }
            cid?.let { parameter("cid", it) }
            qn?.let { parameter("qn", it) }
            fnval?.let { parameter("fnval", it) }
            fnver?.let { parameter("fnver", it) }
            fourk?.let { parameter("fourk", it) }
            session?.let { parameter("session", it) }
            supportMultiAudio?.let { parameter("support_multi_audio", it) }
            drmTechType?.let { parameter("drm_tech_type", it) }
            fromClient?.let { parameter("from_client", it) }
            if (tryLook) {
                // 试看兜底：按游客视角请求，不注入账号态与风控 token
                parameter("try_look", "1")
            } else {
                gaiaVtoken?.let { parameter("gaia_vtoken", it) }
            }
            val cookieParts = mutableListOf<String>()
            if (!tryLook) {
                sessData?.let { cookieParts.add("SESSDATA=$it") }
                dedeUserID?.let { cookieParts.add("DedeUserID=$it") }
                buvid3?.let { cookieParts.add("buvid3=$it") }
                gaiaVtoken?.let { cookieParts.add("x-bili-gaia-vtoken=$it") }
            }
            if (cookieParts.isNotEmpty()) header("Cookie", cookieParts.joinToString(";"))
            //必须得加上 referer 才能通过账号身份验证
            header("referer", "https://www.bilibili.com")
        }
        val bodyText = response.bodyAsText()
        checkForVVoucher(bodyText)
        return json.decodeFromString(bodyText)
    }

    /**
     * 获取剧集视频流 v2
     */
    suspend fun getPgcVideoPlayUrlV2(
        av: Long? = null,
        bv: String? = null,
        epid: Int? = null,
        cid: Long? = null,
        qn: Int? = null,
        fnval: Int? = null,
        fnver: Int? = null,
        fourk: Int? = null,
        session: String? = null,
        supportMultiAudio: Boolean? = null,
        drmTechType: Int? = null,
        fromClient: String? = null,
        sessData: String? = null,
        buvid3: String? = null,
        gaiaVtoken: String? = null,
        tryLook: Boolean = false
    ): BiliResponse<PlayUrlV2Data> {
        val response = client.get("/pgc/player/web/v2/playurl") {
            av?.let { parameter("avid", it) }
            bv?.let { parameter("bvid", it) }
            epid?.let { parameter("ep_id", it) }
            cid?.let { parameter("cid", it) }
            qn?.let { parameter("qn", it) }
            fnval?.let { parameter("fnval", it) }
            fnver?.let { parameter("fnver", it) }
            fourk?.let { parameter("fourk", it) }
            session?.let { parameter("session", it) }
            supportMultiAudio?.let { parameter("support_multi_audio", it) }
            drmTechType?.let { parameter("drm_tech_type", it) }
            fromClient?.let { parameter("from_client", it) }
            if (tryLook) {
                // 试看兜底：按游客视角请求，不注入账号态与风控 token
                parameter("try_look", "1")
            } else {
                gaiaVtoken?.let { parameter("gaia_vtoken", it) }
            }
            val cookieParts = mutableListOf<String>()
            if (!tryLook) {
                sessData?.let { cookieParts.add("SESSDATA=$it") }
                buvid3?.let { cookieParts.add("buvid3=$it") }
                gaiaVtoken?.let { cookieParts.add("x-bili-gaia-vtoken=$it") }
            }
            if (cookieParts.isNotEmpty()) {
                val cookieString = cookieParts.joinToString(";")
                println("PGC v2 Cookie: $cookieString")
                header("Cookie", cookieString)
            } else {
                println("PGC v2 Cookie is empty! sessData=$sessData, buvid3=$buvid3")
            }
            //必须得加上 referer 才能通过账号身份验证
            header("referer", "https://www.bilibili.com")
        }
        val bodyText = response.bodyAsText()
        checkForVVoucher(bodyText)
        return json.decodeFromString(bodyText)
    }

    /**
     * 获取剧集视频流（OGV playview），[seasonId] 可选，缺省时服务端按 [epid] 解析
     */
    suspend fun getOgvVideoPlayUrl(
        epid: Int,
        seasonId: Int? = null,
        qn: Int? = null,
        fnval: Int? = null,
        fnver: Int? = null,
        sessData: String? = null,
        gaiaVtoken: String? = null,
        tryLook: Boolean = false
    ): BiliResponse<OgvPlayViewData> {
        val response = client.get("/ogv/player/playview") {
            parameter("biz_type", "ogv")
            parameter("scene", "normal")
            parameter("version_name", "4.10.2")
            parameter("app_id", 100)
            parameter("ep_id", epid)
            seasonId?.takeIf { it > 0 }?.let { parameter("season_id", it) }
            qn?.let { parameter("qn", it) }
            fnval?.let { parameter("fnval", it) }
            fnver?.let { parameter("fnver", it) }
            if (tryLook) {
                // 试看兜底：按游客视角请求，不注入账号态与风控 token
                parameter("try_look", "1")
            } else {
                gaiaVtoken?.let { parameter("gaia_vtoken", it) }
            }
            val cookieParts = mutableListOf<String>()
            if (!tryLook) {
                sessData?.let { cookieParts.add("SESSDATA=$it") }
                gaiaVtoken?.let { cookieParts.add("x-bili-gaia-vtoken=$it") }
            }
            if (cookieParts.isNotEmpty()) header("Cookie", cookieParts.joinToString(";"))
            //必须得加上 referer 才能通过账号身份验证
            header("referer", "https://www.bilibili.com")
        }
        val bodyText = response.bodyAsText()
        checkForVVoucher(bodyText)
        return json.decodeFromString(bodyText)
    }

    /**
     * 通过[cid]获取视频弹幕
     */
    suspend fun getDanmakuXml(
        cid: Long,
        sessData: String = ""
    ): DanmakuResponse {
        val xmlChannel = client.get("/x/v1/dm/list.so") {
            parameter("oid", cid)
            header("Cookie", "SESSDATA=$sessData;")
        }.bodyAsChannel()

        val dbFactory = DocumentBuilderFactory.newInstance()
        val dBuilder = dbFactory.newDocumentBuilder()
        val doc = withContext(Dispatchers.IO) {
            dBuilder.parse(xmlChannel.toInputStream())
        }
        doc.documentElement.normalize()

        val chatServer = doc.getElementsByTagName("chatserver").item(0).textContent
        val chatId = doc.getElementsByTagName("chatid").item(0).textContent.toLong()
        val maxLimit = doc.getElementsByTagName("maxlimit").item(0).textContent.toInt()
        val state = doc.getElementsByTagName("state").item(0).textContent.toInt()
        val realName = doc.getElementsByTagName("real_name").item(0).textContent.toInt()
        val source = runCatching {
            doc.getElementsByTagName("source").item(0).textContent
        }.getOrDefault("")

        val data = mutableListOf<DanmakuData>()
        val danmakuNodes = doc.getElementsByTagName("d")

        for (i in 0 until danmakuNodes.length) {
            val danmakuNode = danmakuNodes.item(i)
            val p = danmakuNode.attributes.item(0).textContent
            val text = danmakuNode.textContent
            data.add(DanmakuData.fromString(p, text))
        }

        return DanmakuResponse(chatServer, chatId, maxLimit, state, realName, source, data)
    }

    /**
     * 通过[cid]和[avid]获取视频弹幕
     * 支持分段获取
     *
     * @param cid 视频 cid
     * @param avid 视频 avid
     * @param segmentIndex 分段索引，从 1 开始。每 6min 一包
     * @param sessData 用户认证 cookie
     * @return 弹幕数据列表
     */
    suspend fun getDanmakuSeg(
        cid: Long,
        avid: Long,
        segmentIndex: Int = 1,
        sessData: String = ""
    ): List<DanmakuData> {
        val responseBytes = client.get("/x/v2/dm/wbi/web/seg.so") {
            parameter("type", 1) // 1:视频
            parameter("oid", cid)
            parameter("pid", avid)
            parameter("segment_index", segmentIndex)
            header("Cookie", "SESSDATA=$sessData;")
        }.readRawBytes()

        val reply = bilibili.community.service.dm.v1.DmSegMobileReply.parseFrom(responseBytes)

        return reply.elemsList.map { elem ->
            DanmakuData(
                time = elem.progress / 1000f, // ms -> s
                type = elem.mode,
                size = elem.fontsize,
                color = elem.color,
                timestamp = (elem.ctime / 1000).toInt(), // ms -> s
                pool = elem.pool,
                midHash = elem.midHash,
                dmid = elem.id,
                level = elem.weight, // weight 用于屏蔽等级
                text = elem.content
            )
        }
    }

    /**
     * 获取动态列表
     *
     * @param type 返回数据额类型 all:全部 video:视频投稿 pgc:追番追剧 article：专栏
     * @param offset 请求第2页及其之后时填写，填写上一次请求获得的offset
     */
    suspend fun getDynamicList(
        timezoneOffset: Int = -480,
        type: String = "all",
        page: Int = 1,
        offset: String? = null,
        sessData: String = "",
        hostMid: Long? = null,
        dedeUserID: Long? = null,
        dedeUserIDCkMd5: String? = null,
        features: String? = null
    ): BiliResponse<DynamicData> = client.get("/x/polymer/web-dynamic/v1/feed/all") {
        configureDynamicFeedRequest(
            timezoneOffset = timezoneOffset,
            type = type,
            page = page,
            offset = offset,
            sessData = sessData,
            hostMid = hostMid,
            dedeUserID = dedeUserID,
            dedeUserIDCkMd5 = dedeUserIDCkMd5,
            features = features
        )
    }.body()

    /** 获取某个 UP 的空间动态（该 UP 自己的全部动态，而不是「我关注的人」的动态流） */
    suspend fun getUpSpaceDynamicList(
        mid: Long,
        offset: String = "",
        timezoneOffset: Int = -480,
        sessData: String = "",
        dedeUserID: Long? = null,
        dedeUserIDCkMd5: String? = null,
        features: String? = null
    ): BiliResponse<DynamicData> = client.get(UpSpaceDynamicFeedPath) {
        configureSpaceDynamicFeedRequest(
            timezoneOffset = timezoneOffset,
            offset = offset,
            sessData = sessData,
            hostMid = mid,
            dedeUserID = dedeUserID,
            dedeUserIDCkMd5 = dedeUserIDCkMd5,
            features = features
        )
    }.body()

    suspend fun getWebUserSpaceArticles(
        mid: Long,
        pageNumber: Int,
        offset: String,
        sessData: String,
        dedeUserID: Long? = null,
        dedeUserIDCkMd5: String? = null
    ): BiliResponse<SpaceArticleData> = client.get("/x/polymer/web-dynamic/v1/opus/feed/space") {
        parameter("host_mid", mid)
        parameter("page", pageNumber)
        parameter("offset", offset)
        parameter("type", "all")
        parameter("web_location", "333.1387")
        appendWebCookie(
            sessData = sessData,
            dedeUserID = dedeUserID,
            dedeUserIDCkMd5 = dedeUserIDCkMd5
        )
        header("referer", "https://space.bilibili.com/$mid/upload/opus")
    }.body()

    /**
     * 图文收藏列表（网页端空间页「其他收藏 › 图文收藏夹」）。
     *
     * 响应结构与 UP 空间图文列表一致（`items` / `has_more`，没有游标），所以直接复用 [SpaceArticleData]。
     * 未登录返回 `-101`。
     *
     * @param page 页码，从 1 开始
     * @param pageSize 每页项数
     */
    suspend fun getOpusFavoriteFeed(
        page: Int,
        pageSize: Int = 20,
        timezoneOffset: Int = -480,
        sessData: String = "",
        dedeUserID: Long? = null,
        dedeUserIDCkMd5: String? = null
    ): BiliResponse<SpaceArticleData> = client.get("/x/polymer/web-dynamic/v1/opus/feed/fav") {
        parameter("page", page)
        parameter("page_size", pageSize)
        parameter("timezone_offset", timezoneOffset)
        appendWebCookie(
            sessData = sessData,
            dedeUserID = dedeUserID,
            dedeUserIDCkMd5 = dedeUserIDCkMd5
        )
        header("referer", "https://space.bilibili.com/")
    }.body()

    /**
     * 获取图文（opus）详情。
     *
     * 图文详情页只用这一个接口：正文/图片、附带视频、互动数（含**收藏**）与评论 id
     * 都在同一份响应里，不需要再配一次 `/web-dynamic/v1/detail`。
     *
     * @param opusId 图文 id（动态 id）
     */
    suspend fun getOpusDetail(
        timezoneOffset: Int = -480,
        opusId: String,
        sessData: String = "",
        dedeUserID: Long? = null,
        dedeUserIDCkMd5: String? = null
    ): BiliResponse<OpusDetailData> = client.get(OpusDetailPath) {
        configureOpusDetailRequest(
            timezoneOffset = timezoneOffset,
            opusId = opusId,
            sessData = sessData,
            dedeUserID = dedeUserID,
            dedeUserIDCkMd5 = dedeUserIDCkMd5
        )
    }.body()

    suspend fun getSpaceSeasonSeries(
        mid: Long,
        pageNumber: Int,
        pageSize: Int,
        sessData: String,
        dedeUserID: Long? = null,
        dedeUserIDCkMd5: String? = null
    ): BiliResponse<SpaceSeasonSeriesData> = client.get("/x/polymer/web-space/seasons_series_list") {
        parameter("mid", mid)
        parameter("page_size", pageSize)
        parameter("page_num", pageNumber)
        parameter("web_location", "333.1387")
        appendWebCookie(
            sessData = sessData,
            dedeUserID = dedeUserID,
            dedeUserIDCkMd5 = dedeUserIDCkMd5
        )
    }.body()

    suspend fun getSeasonArchives(
        mid: Long,
        seasonId: Long,
        pageNumber: Int,
        pageSize: Int,
        sessData: String,
        dedeUserID: Long? = null,
        dedeUserIDCkMd5: String? = null
    ): BiliResponse<SpaceSeasonArchivesData> =
        client.get("/x/polymer/web-space/seasons_archives_list") {
            parameter("mid", mid)
            parameter("season_id", seasonId)
            parameter("sort_reverse", "false")
            parameter("page_size", pageSize)
            parameter("page_num", pageNumber)
            parameter("web_location", "333.1387")
            appendWebCookie(
                sessData = sessData,
                dedeUserID = dedeUserID,
                dedeUserIDCkMd5 = dedeUserIDCkMd5
            )
        }.body()

    suspend fun getSeriesArchives(
        mid: Long,
        currentMid: Long,
        seriesId: Long,
        pageNumber: Int,
        pageSize: Int,
        sessData: String,
        dedeUserID: Long? = null,
        dedeUserIDCkMd5: String? = null
    ): BiliResponse<SpaceSeriesArchivesData> = client.get("/x/series/archives") {
        parameter("mid", mid)
        parameter("current_mid", currentMid)
        parameter("series_id", seriesId)
        parameter("only_normal", "true")
        parameter("sort", "desc")
        parameter("ps", pageSize)
        parameter("pn", pageNumber)
        parameter("web_location", "333.1387")
        appendWebCookie(
            sessData = sessData,
            dedeUserID = dedeUserID,
            dedeUserIDCkMd5 = dedeUserIDCkMd5
        )
    }.body()

    /**
     * 获取动态详情
     *
     * @param id 动态id
     */
    suspend fun getDynamicDetail(
        timezoneOffset: Int = -480,
        id: String,
        features: String? = null,
        sessData: String = ""
    ): BiliResponse<DynamicDetailData> = client.get("/x/polymer/web-dynamic/v1/detail") {
        parameter("timezone_offset", timezoneOffset)
        parameter("id", id)
        features?.let { parameter("features", it) }
        header("Cookie", "SESSDATA=$sessData;")
        header("referer", "https://www.bilibili.com/")
    }.body()

    /**
     * 获取用户[uid]的详细信息
     */
    suspend fun getUserInfo(
        uid: Long,
        sessData: String = ""
    ): BiliResponse<UserInfoData> = client.get("/x/space/wbi/acc/info") {
        parameter("mid", uid)
        header("Cookie", "SESSDATA=$sessData;")

        // 风控
        parameter("dm_img_list", "[]")
        parameter("dm_img_str", "V2ViR0wgMS4wIChPcGVuR0wgRVMgMi4wIENocm9taXVtKQ")
        parameter(
            "dm_cover_img_str",
            "QU5HTEUgKEFNRCwgQU1EIFJhZGVvbiA3ODBNIEdyYXBoaWNzICgweDAwMDAxNUJGKSBEaXJlY3QzRDExIHZzXzVfMCBwc181XzAsIEQzRDExKUdvb2dsZSBJbmMuIChBTU"
        )
        parameter("dm_img_inter", "{\"ds\":[],\"wh\":[4769,2793,43],\"of\":[285,570,285]}")
        header("referer", "https://space.bilibili.com")
    }.body()


    /**
     * 获取用户[uid]的卡片信息
     *
     * @param uid 用户id
     * @param photo 是否请求用户主页头图
     */
    suspend fun getUserCardInfo(
        mid: Long,
        photo: Boolean = false,
        sessData: String = ""
    ): BiliResponse<UserCardData> = client.get("/x/web-interface/card") {
        parameter("mid", mid)
        parameter("photo", photo)
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 通过[sessData]获取用户个人信息
     */
    suspend fun getUserSelfInfo(
        buvid3: String? = null,
        sessData: String = ""
    ): BiliResponse<MyInfoData> = client.get("/x/space/myinfo") {
        if (buvid3 != null && sessData.isNotEmpty()) {
            header("Cookie", "buvid3=$buvid3; SESSDATA=$sessData;")
        } else {
            header("Cookie", "SESSDATA=$sessData;")
        }
    }.body()

    /**
     * 获取截止至目标id[max]和目标时间[viewAt]历史记录
     *
     * @param business 分类 貌似无效
     * @param pageSize 页面大小
     */
    suspend fun getHistories(
        max: Long = 0,
        business: String = "",
        viewAt: Long = 0,
        pageSize: Int = 20,
        sessData: String = ""
    ): BiliResponse<HistoryData> = client.get("/x/web-interface/history/cursor") {
        parameter("max", max)
        parameter("business", business)
        parameter("view_at", viewAt)
        parameter("ps", pageSize)
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 获取稍后再看列表
     */

    suspend fun getToView(
        // max: Long = 0,
        // business: String = "",
        // viewAt: Long = 0,
        // pageSize: Int = 20,
        sessData: String = ""
    ): BiliResponse<ToViewData> = client.get("/x/v2/history/toview/web") {
        // parameter("max", max)
        // parameter("business", business)
        // parameter("view_at", viewAt)
        // parameter("ps", pageSize)
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 删除历史记录[kid]
     */
    suspend fun deleteHistory(
        kid: String,
        csrf: String,
        sessData: String
    ): BiliResponseWithoutData = client.post("/x/v2/history/delete") {
        setBody(
            FormDataContent(
                Parameters.build {
                    append("kid", kid)
                    append("csrf", csrf)
                }
            )
        )
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 清空历史记录
     */
    suspend fun clearHistory(
        csrf: String,
        sessData: String
    ): BiliResponseWithoutData = client.post("/x/v2/history/clear") {
        setBody(
            FormDataContent(
                Parameters.build {
                    append("csrf", csrf)
                }
            )
        )
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 从稍后再看列表中删除视频[avid]
     */
    suspend fun deleteToView(
        avid: Long,
        csrf: String,
        sessData: String
    ): BiliResponseWithoutData = client.post("/x/v2/history/toview/del") {
        setBody(
            FormDataContent(
                Parameters.build {
                    append("aid", "$avid")
                    append("csrf", csrf)
                }
            )
        )
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 清空稍后再看列表中的视频[avid]
     */
    suspend fun clearToView(
        csrf: String,
        sessData: String
    ): BiliResponseWithoutData = client.post("/x/v2/history/toview/clear") {
        setBody(
            FormDataContent(
                Parameters.build {
                    append("csrf", csrf)
                }
            )
        )
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 添加视频到稍后再看列表中[avid]
     */
    suspend fun addToView(
        avid: Long? = null,
        bvid: String? = null,
        csrf: String,
        sessData: String
    ): BiliResponseWithoutData = client.post("/x/v2/history/toview/add") {
        require(avid != null || bvid != null) { "avid and bvid cannot be null at the same time" }
        setBody(
            FormDataContent(
                Parameters.build {
                    avid?.let {
                        append("aid", "$avid")
                    }
                    bvid?.let {
                        append("bvid", bvid)
                    }
                    append("csrf", csrf)
                }
            )
        )
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 获取与视频[avid]或[bvid]有关的相关推荐视频
     */
    suspend fun getRelatedVideos(
        avid: Long? = null,
        bvid: String? = null
    ): RelatedVideosResponse = client.get("/x/web-interface/archive/related") {
        require(avid != null || bvid != null) { "avid and bvid cannot be null at the same time" }
        parameter("aid", avid)
        parameter("bvid", bvid)
    }.body()

    /**
     * 获取收藏夹[mediaId]的元数据
     */
    suspend fun getFavoriteFolderInfo(
        mediaId: Long,
        accessKey: String? = null,
        sessData: String? = null
    ): BiliResponse<FavoriteFolderInfo> = client.get("/x/v3/fav/folder/info") {
        checkToken(accessKey, sessData)
        parameter("media_id", mediaId)
        accessKey?.let { parameter("access_key", it) }
        sessData?.let { header("Cookie", "SESSDATA=$it;") }
    }.body()

    /**
     * 获取用户[mid]的所有收藏夹信息
     *
     * @param type 目标内容属性 默认为全部 0：全部 2：视频稿件
     * @param rid 目标内容id 视频稿件：视频稿件avid
     */
    suspend fun getAllFavoriteFoldersInfo(
        mid: Long,
        type: Int = 0,
        rid: Long? = null,
        accessKey: String? = null,
        sessData: String? = null
    ): BiliResponse<UserFavoriteFoldersData> = client.get("/x/v3/fav/folder/created/list-all") {
        checkToken(accessKey, sessData)
        parameter("up_mid", mid)
        parameter("type", type)
        parameter("rid", rid)
        accessKey?.let { parameter("access_key", it) }
        sessData?.let { header("Cookie", "SESSDATA=$it;") }
    }.body()

    /**
     * 获取用户收藏的合集/收藏夹
     *
     * `platform=web` 时合集（type=21）与收藏夹（type=11）混排在同一个 list 里，
     * 不带 `platform` 时只返回收藏夹。`state != 0` 表示该项已失效。
     *
     * @param upMid 目标用户 mid（就是自己）
     * @param pageSize 每页项数
     * @param pageNumber 页码 默认为1
     */
    suspend fun getCollectedFavoriteFolders(
        upMid: Long,
        pageSize: Int = 50,
        pageNumber: Int = 1,
        sessData: String = "",
        dedeUserID: Long? = null,
        dedeUserIDCkMd5: String? = null
    ): BiliResponse<CollectedFavoriteListData> =
        client.get("/x/v3/fav/folder/collected/list") {
            parameter("up_mid", upMid)
            parameter("ps", pageSize)
            parameter("pn", pageNumber)
            parameter("platform", "web")
            parameter("space_login_group", 2)
            appendWebCookie(
                sessData = sessData,
                dedeUserID = dedeUserID,
                dedeUserIDCkMd5 = dedeUserIDCkMd5
            )
            header("referer", "https://space.bilibili.com/$upMid/favlist")
        }.body()

    /**
     * 获取收藏夹[mediaId]的详细内容
     *
     * @param tid 分区tid 默认为全部分区 0：全部分区
     * @param keyword 搜索关键字
     * @param order 排序方式 按收藏时间:mtime 按播放量: view 按投稿时间：pubtime
     * @param type 查询范围 0：当前收藏夹（对应media_id） 1：全部收藏夹
     * @param pageSize 每页数量 定义域：1-20
     * @param pageNumber 页码 默认为1
     * @param platform 平台标识 可为web（影响内容列表类型）
     */
    suspend fun getFavoriteList(
        mediaId: Long,
        tid: Int = 0,
        keyword: String? = null,
        order: String? = null,
        type: Int = 0,
        pageSize: Int = 20,
        pageNumber: Int = 1,
        platform: String? = null,
        accessKey: String? = null,
        sessData: String? = null
    ): BiliResponse<FavoriteFolderInfoListData> = client.get("/x/v3/fav/resource/list") {
        checkToken(accessKey, sessData)
        parameter("media_id", mediaId)
        parameter("tid", tid)
        parameter("keyword", keyword)
        parameter("order", order)
        parameter("type", type)
        parameter("ps", pageSize)
        parameter("pn", pageNumber)
        parameter("platform", platform)
        accessKey?.let { parameter("access_key", it) }
        sessData?.let { header("Cookie", "SESSDATA=$it;") }
    }.body()

    /**
     * 清除收藏夹[mediaId]内的所有失效内容
     */
    suspend fun cleanFavoriteFolder(
        mediaId: Long,
        csrf: String,
        sessData: String
    ): BiliResponseWithoutData = client.post("/x/v3/fav/resource/clean") {
        setBody(
            FormDataContent(
                Parameters.build {
                    append("media_id", mediaId.toString())
                    append("platform", "web")
                    append("csrf", csrf)
                }
            )
        )
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 获取收藏夹[mediaId]的全部内容id
     */
    suspend fun getFavoriteIdList(
        mediaId: Long,
        platform: String? = null,
        accessKey: String? = null,
        sessData: String? = null
    ): FavoriteItemIdListResponse = client.get("/x/v3/fav/resource/ids") {
        checkToken(accessKey, sessData)
        parameter("media_id", mediaId)
        parameter("platform", platform)
        accessKey?.let { parameter("access_key", it) }
        sessData?.let { header("Cookie", "SESSDATA=$it;") }
    }.body()

    /**
     * 上报视频播放心跳
     *
     * @param avid 稿件avid avid与bvid任选一个
     * @param bvid 稿件bvid avid与bvid任选一个
     * @param cid 视频cid 用于识别分P
     * @param epid 番剧epid
     * @param sid 番剧ssid
     * @param mid 当前用户mid
     * @param playedTime 视频播放进度 单位为秒 默认为0
     * @param realtime 总计播放时间 单位为秒
     * @param startTs 开始播放时刻 时间戳
     * @param type 视频类型 3：投稿视频 4：剧集 10：课程
     * @param subType 剧集副类型 当type=4时本参数有效 1：番剧 2：电影 3：纪录片 4：国创 5：电视剧 7：综艺
     * @param dt 2
     * @param playType 播放动作 0：播放中 1：开始播放 2：暂停 3：继续播放
     * @param csrf bili_jct
     * @param sessData SESSDATA
     */
    suspend fun sendHeartbeat(
        avid: Long? = null,
        bvid: String? = null,
        cid: Long? = null,
        epid: Int? = null,
        sid: Int? = null,
        mid: Long? = null,
        playedTime: Int? = null,
        realtime: Int? = null,
        startTs: Long? = null,
        type: Int? = null,
        subType: Int? = null,
        dt: Int? = null,
        playType: Int? = null,
        csrf: String? = null,
        sessData: String
    ): String = client.post("/x/click-interface/web/heartbeat") {
        require(avid != null || bvid != null) { "avid and bvid cannot be null at the same time" }
        setBody(
            FormDataContent(
                Parameters.build {
                    avid?.let { append("aid", "$it") }
                    bvid?.let { append("bvid", it) }
                    cid?.let { append("cid", "$it") }
                    epid?.let { append("epid", "$it") }
                    sid?.let { append("sid", "$it") }
                    mid?.let { append("mid", "$it") }
                    playedTime?.let { append("played_time", "$it") }
                    realtime?.let { append("realtime", "$it") }
                    startTs?.let { append("start_ts", "$it") }
                    type?.let { append("type", "$it") }
                    subType?.let { append("sub_type", "$it") }
                    dt?.let { append("dt", "$it") }
                    playType?.let { append("play_type", "$it") }
                    csrf?.let { append("csrf", it) }
                }
            ))
        header("Cookie", "SESSDATA=$sessData;")
    }.bodyAsText()

    suspend fun sendHeartbeat(
        avid: Long? = null,
        bvid: String? = null,
        cid: Long? = null,
        epid: Int? = null,
        sid: Int? = null,
        mid: Long? = null,
        playedTime: Int? = null,
        realtime: Int? = null,
        startTs: Long? = null,
        type: Int? = null,
        subType: Int? = null,
        dt: Int? = null,
        playType: Int? = null,
        accessKey: String? = null
    ): String = client.post("/x/v2/history/report") {
        require(avid != null || bvid != null) { "avid and bvid cannot be null at the same time" }
        setBody(
            FormDataContent(
                Parameters.build {
                    avid?.let { append("aid", "$it") }
                    bvid?.let { append("bvid", it) }
                    cid?.let { append("cid", "$it") }
                    epid?.let { append("epid", "$it") }
                    sid?.let { append("sid", "$it") }
                    mid?.let { append("mid", "$it") }
                    playedTime?.let { append("progress", "$it") }
                    realtime?.let { append("realtime", "$it") }
                    startTs?.let { append("start_ts", "$it") }
                    type?.let { append("type", "$it") }
                    subType?.let { append("sub_type", "$it") }
                    dt?.let { append("dt", "$it") }
                    playType?.let { append("play_type", "$it") }
                    accessKey?.let { append("access_key", it) }
                }
            ))
    }.bodyAsText()

    /**
     * 获取视频[bvid]的[cid]视频更多信息，例如播放进度
     */
    suspend fun getVideoMoreInfo(
        bvid: String,
        cid: Long,
        sessData: String,
        buvid3: String,
        forceRefresh: Boolean = false
    ): BiliResponse<VideoMoreInfo> {
        val cacheKey = "$bvid-$cid-$sessData"
        val currentTime = System.currentTimeMillis()

        // 清理所有过期的缓存数据
        val iterator = videoMoreInfoCache.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (currentTime > entry.value.expireTime) {
                iterator.remove()
            }
        }

        if (!forceRefresh) {
            videoMoreInfoCache[cacheKey]?.let { cacheEntry ->
                // 缓存存在且有效，重置TTL并返回缓存结果
                cacheEntry.expireTime = currentTime + VIDEO_MORE_INFO_CACHE_TTL_MILLIS
                return cacheEntry.data
            }
        }

        // 发起请求
        val response: BiliResponse<VideoMoreInfo> = client.get("/x/player/wbi/v2") {
            parameter("bvid", bvid)
            parameter("cid", cid)
            header("Cookie", "buvid3=$buvid3; SESSDATA=$sessData;")
        }.body()

        // 缓存结果
        videoMoreInfoCache[cacheKey] = CacheEntry(
            response,
            currentTime + VIDEO_MORE_INFO_CACHE_TTL_MILLIS
        )

        return response
    }

    /**
     * 获取视频在线观看人数
     */
    suspend fun getVideoOnlineTotal(
        cid: Long,
        bvid: String? = null,
        aid: Long? = null
    ): BiliResponse<VideoOnlineTotal> = client.get("/x/player/online/total") {
        require(bvid != null || aid != null) { "bvid and aid cannot be null at the same time" }
        parameter("cid", cid)
        bvid?.let { parameter("bvid", it) }
        aid?.let { parameter("aid", it) }
    }.body()

    /**
     * 检查视频[avid]或[bvid]是否已点赞&收藏&投币
     */
    suspend fun getArchiveRelation(
        avid: Long? = null,
        bvid: String? = null,
        accessKey: String? = null,
        sessData: String? = null
    ): BiliResponse<ArchiveRelation> {
        checkToken(accessKey, sessData)
        val response = client.get("/x/web-interface/archive/relation") {
            require(avid != null || bvid != null) { "avid and bvid cannot be null at the same time" }
            avid?.let { parameter("aid", it) }
            bvid?.let { parameter("bvid", it) }
            accessKey?.let { parameter("access_key", it) }
            sessData?.let { header("Cookie", "SESSDATA=$it;") }
        }
        return response.body()
    }
    /**
     * 为视频[avid]或[bvid]点赞或取消赞
     *
     * @param like 是否点赞
     * @param csrf bili_jct
     * @param sessData SESSDATA
     */
    suspend fun sendVideoLike(
        avid: Long? = null,
        bvid: String? = null,
        like: Boolean = true,
        accessKey: String? = null,
        csrf: String? = null,
        sessData: String? = null
    ): Pair<Boolean, String> {
        checkToken(accessKey, sessData)
        val response = client.post("/x/web-interface/archive/like") {
            require(avid != null || bvid != null) { "avid and bvid cannot be null at the same time" }
            setBody(
                FormDataContent(
                    Parameters.build {
                        avid?.let { append("aid", "$it") }
                        bvid?.let { append("bvid", it) }
                        append("like", "${if (like) 1 else 2}")
                        csrf?.let { append("csrf", it) }
                        accessKey?.let { append("access_key", it) }
                    }
                ))
            sessData?.let { header("Cookie", "SESSDATA=$it;") }
        }.body<BiliResponseWithoutData>()
        return Pair(response.code == 0, response.message)
    }

    /**
     * 检查视频[avid]或[bvid]是否已点赞
     */
    suspend fun checkVideoLiked(
        avid: Long? = null,
        bvid: String? = null,
        accessKey: String? = null,
        sessData: String? = null
    ): Boolean {
        checkToken(accessKey, sessData)
        val response = client.get("/x/web-interface/archive/has/like") {
            require(avid != null || bvid != null) { "avid and bvid cannot be null at the same time" }
            avid?.let { parameter("aid", it) }
            bvid?.let { parameter("bvid", it) }
            accessKey?.let { parameter("access_key", it) }
            sessData?.let { header("Cookie", "SESSDATA=$it;") }
        }
        return runCatching {
            json.decodeFromString<BiliResponse<Int>>(response.bodyAsText()).getResponseData() == 1

            /*
                response.body<BiliResponse<Int>>()会找不到序列化器而报错
                需要在初始化Json时显示注册序列化器，下面是注册的代码
                引入依赖
                import kotlinx.serialization.builtins.serializer
                import kotlinx.serialization.modules.SerializersModule
                import kotlinx.serialization.modules.contextual
                给Json增加serializersModule：
                Json {
                    serializersModule = SerializersModule {
                        // register serializer for BiliResponse<Int> directly using reified contextual API
                        contextual<BiliResponse<Int>>(BiliResponse.serializer(Int.serializer()))
                    }
                }
            */
            // response.body<BiliResponse<Int>>().getResponseData() == 1
        }.getOrDefault(false)
    }

    /**
     * 为视频[avid]或[bvid]点赞或取消赞
     *
     * @param like 是否顺便点赞
     * @param multiply 投币数量
     * @param csrf bili_jct
     * @param sessData SESSDATA
     */
    suspend fun sendVideoCoin(
        avid: Long? = null,
        bvid: String? = null,
        multiply: Int = 1,
        like: Boolean = false,
        accessKey: String? = null,
        csrf: String? = null,
        sessData: String? = null,
        buvid3: String? = null
    ): Pair<Boolean, String> {
        checkToken(accessKey, sessData)
        require(avid != null || bvid != null) { "avid and bvid cannot be null at the same time" }
//        val response = client.post("/x/web-interface/coin/add") {
        val response = client.post("https://app.bilibili.com/x/v2/view/coin/add") {
            setBody(FormDataContent(
                Parameters.build {
                    avid?.let { append("aid", "$it") }
                    bvid?.let { append("bvid", it) }
                    append("multiply", "$multiply")
                    append("select_like", "${if (like) 1 else 0}")
//                    csrf?.let { append("csrf", it) }
                    accessKey?.let { append("access_key", it) }
                }
            ))
//            if (sessData != null && buvid3 != null) {
//                header("Cookie", "SESSDATA=$sessData;buvid3=$buvid3")
//            }
        }.body<BiliResponse<AddCoin>>()
        return Pair(response.code == 0, response.message)
    }

    /**
     * 检查视频[avid]或[bvid]是否已投币
     */
    suspend fun checkVideoSentCoin(
        avid: Long? = null,
        bvid: String? = null,
        accessKey: String? = null,
        sessData: String? = null
    ): Boolean {
        checkToken(accessKey, sessData)
        val response = client.get("/x/web-interface/archive/coins") {
            require(avid != null || bvid != null) { "avid and bvid cannot be null at the same time" }
            avid?.let { parameter("aid", it) }
            bvid?.let { parameter("bvid", it) }
            accessKey?.let { parameter("access_key", it) }
            sessData?.let { header("Cookie", "SESSDATA=$it;") }
        }.body<BiliResponse<CheckSentCoin>>()
        return runCatching {
            response.getResponseData().multiply != 0
        }.getOrDefault(false)
    }

    /**
     * 为视频[avid]添加到[addMediaIds]或从[delMediaIds]移除
     */
    suspend fun setVideoToFavorite(
        avid: Long,
        type: Int = 2,
        addMediaIds: List<Long> = listOf(),
        delMediaIds: List<Long> = listOf(),
        accessKey: String? = null,
        csrf: String? = null,
        sessData: String? = null
    ) {
        checkToken(accessKey, sessData)
        val response = client.post("/x/v3/fav/resource/deal") {
            require(addMediaIds.isNotEmpty() || delMediaIds.isNotEmpty()) {
                "addMediaIds and delMediaIds cannot be empty at the same time"
            }
            setBody(
                FormDataContent(
                    Parameters.build {
                        append("rid", "$avid")
                        append("type", "$type")
                        append("add_media_ids", addMediaIds.joinToString(separator = ","))
                        append("del_media_ids", delMediaIds.joinToString(separator = ","))
                        csrf?.let { append("csrf", it) }
                        accessKey?.let { append("access_key", it) }
                    }
                ))
            sessData?.let { header("Cookie", "SESSDATA=$it;") }
        }.body<BiliResponse<SetVideoFavorite>>()
        check(response.code == 0) { response.message }
    }

    /**
     * 为动态/图文[dynId]点赞或取消赞
     */
    suspend fun likeDynamic(
        dynId: String,
        like: Boolean,
        csrf: String,
        sessData: String
    ): Pair<Boolean, String> {
        val response = client.post("/x/dynamic/feed/dyn/thumb") {
            parameter("csrf", csrf)
            setBody(
                TextContent(
                    """{"dyn_id_str":"$dynId","up":${if (like) 1 else 2}}""",
                    ContentType.Application.Json
                )
            )
            header("Cookie", "SESSDATA=$sessData;")
            header("referer", "https://www.bilibili.com/")
        }.body<BiliResponseWithoutData>()
        return Pair(response.code == 0, response.message)
    }

    /**
     * 组装 cosmo `simple_action` 的 JSON body。
     *
     * 三段结构（`meta` / `entity` / `action`）与网页端一致。必须走序列化而不是字符串拼接：
     * 手拼极易漏 key，服务端只会回一个笼统的 code，表现为「收藏失败」。
     */
    internal fun buildOpusActionBody(
        opusId: String,
        favorite: Boolean,
        spmid: String = "333.1369.0.0",
        fromSpmid: String = "333.1387.0.0"
    ): String = json.encodeToString(
        JsonObject.serializer(),
        buildJsonObject {
            putJsonObject("meta") {
                put("spmid", spmid)
                put("from_spmid", fromSpmid)
                put("from", "unknown")
            }
            putJsonObject("entity") {
                put("object_id_str", opusId)
                putJsonObject("type") { put("biz", 2) }
            }
            put("action", if (favorite) 3 else 4)
        }
    )

    /**
     * 收藏或取消收藏图文[opusId]。
     *
     * 图文收藏只能走这个端点（网页端同款）。服务端把图文放进**独立的「图文收藏」**，
     * 而不是用户创建的收藏夹：网页端空间页在「其他收藏 › 图文收藏夹」里单列，
     * 条目列表对应 `/x/polymer/web-dynamic/v1/opus/feed/fav`，与收藏夹列表接口互不相通。
     * 收藏夹接口 `/x/v3/fav/resource/deal` 对图文不生效（不会入库）。
     *
     * @param favorite true：收藏（action=3），false：取消收藏（action=4）
     * @param csrf bili_jct，与网页端一致以 query 参数携带（`chainProxy` 的 `BUILT_IN_CSRF` 把 csrf 放 query 而非 body）
     */
    suspend fun setOpusFavorite(
        opusId: String,
        favorite: Boolean,
        csrf: String,
        sessData: String,
        dedeUserID: Long? = null,
        dedeUserIDCkMd5: String? = null,
        spmid: String = "333.1369.0.0",
        fromSpmid: String = "333.1387.0.0"
    ) {
        val body = buildOpusActionBody(
            opusId = opusId,
            favorite = favorite,
            spmid = spmid,
            fromSpmid = fromSpmid
        )
        val response = client.post("/x/community/cosmo/interface/simple_action") {
            parameter("csrf", csrf)
            setBody(TextContent(body, ContentType.Application.Json))
            header("referer", "https://www.bilibili.com/opus/$opusId")
            appendWebCookie(
                sessData = sessData,
                dedeUserID = dedeUserID,
                dedeUserIDCkMd5 = dedeUserIDCkMd5,
                biliJct = csrf
            )
        }.body<BiliResponseWithoutData>()
        check(response.code == 0) { "图文收藏失败: ${response.message} (code: ${response.code})" }
    }

    /**
     * 订阅或取消订阅合集[seasonId]
     *
     * 合集订阅没有收藏夹选择参数，由服务端放进默认收藏夹。
     */
    suspend fun subscribeSeason(
        seasonId: Long,
        subscribe: Boolean,
        csrf: String,
        sessData: String
    ) {
        val response = client.post(
            if (subscribe) "/x/v3/fav/season/fav" else "/x/v3/fav/season/unfav"
        ) {
            setBody(
                FormDataContent(
                    Parameters.build {
                        append("platform", "web")
                        append("season_id", "$seasonId")
                        append("csrf", csrf)
                    }
                )
            )
            header("Cookie", "SESSDATA=$sessData;")
        }.body<BiliResponseWithoutData>()
        check(response.code == 0) { response.message }
    }

    /**
     * 检查视频[avid]是否已收藏
     */
    suspend fun checkVideoFavoured(
        avid: Long,
        accessKey: String? = null,
        sessData: String? = null
    ): Boolean {
        checkToken(accessKey, sessData)
        val response = client.get("/x/v2/fav/video/favoured") {
            parameter("aid", avid)
            accessKey?.let { parameter("access_key", it) }
            sessData?.let { header("Cookie", "SESSDATA=$it;") }
        }.body<BiliResponse<CheckVideoFavoured>>()
        return runCatching {
            response.getResponseData().favoured
        }.getOrDefault(false)
    }

    /**
     * 获取用户[mid]投稿视频
     *
     * @param order 排序方式 默认为pubdate 最新发布：pubdate 最多播放：click 最多收藏：stow
     * @param tid 筛选目标分区 默认为0 0：不进行分区筛选 分区tid为所筛选的分区
     * @param keyword 关键词筛选 用于使用关键词搜索该UP主视频稿件
     * @param pageNumber 页码
     * @param pageSize 每页项数 最小1，最大50
     */
    suspend fun getWebUserSpaceVideos(
        mid: Long,
        order: String = "pubdate",
        tid: Int = 0,
        keyword: String? = null,
        pageNumber: Int = 1,
        pageSize: Int = 30,
        sessData: String,
        dedeUserID: Long? = null
    ): BiliResponse<WebSpaceVideoData> = client.get("/x/space/wbi/arc/search") {
        parameter("mid", mid)
        parameter("order", order)
        parameter("tid", tid)
        keyword?.let { parameter("keyword", it) }
        parameter("pn", pageNumber)
        parameter("ps", pageSize)
        // 风控
        parameter("dm_img_list", "[]")
        parameter("dm_img_str", "V2ViR0wgMS4wIChPcGVuR0wgRVMgMi4wIENocm9taXVtKQ")
        parameter("dm_cover_img_str", "QU5HTEUgKEFNRCwgQU1EIFJhZGVvbiA3ODBNIEdyYXBoaWNzICgweDAwMDAxNUJGKSBEaXJlY3QzRDExIHZzXzVfMCBwc181XzAsIEQzRDExKUdvb2dsZSBJbmMuIChBTU")
        parameter("dm_img_inter", "{\"ds\":[],\"wh\":[4769,2793,43],\"of\":[285,570,285]}")
        header("Cookie", "SESSDATA=$sessData;DedeUserID=$dedeUserID;")
        header("referer", "https://space.bilibili.com")
    }.body()

    suspend fun getAppUserSpaceVideos(
        mid: Long,
        lastAvid: Long,
        order: String = "pubdate",
        ts: Long,
        accessKey: String
    ): BiliResponse<AppSpaceVideoData> =
        client.get("https://app.bilibili.com/x/v2/space/archive/cursor") {
            parameter("vmid", mid)
            parameter("aid", lastAvid)
            parameter("order", order)
            parameter("ts", ts)
            parameter("access_key", accessKey)
        }.body()

    /**
     * 获取剧集[seasonId]或[epId]的详细信息 (Web)，例如 ss24439 ep234533，传参仅需数字
     */
    suspend fun getWebSeasonInfo(
        seasonId: Int? = null,
        epId: Int? = null,
        sessData: String = ""
    ): BiliResponse<WebSeasonData> = client.get("/pgc/view/web/season") {
        require(seasonId != null || epId != null) { "seasonId and epId cannot be null at the same time" }
        seasonId?.let { parameter("season_id", it) }
        epId?.let { parameter("ep_id", it) }
        header("Cookie", "SESSDATA=$sessData;")
        //必须得加上 referer 才能通过账号身份验证
        header("referer", "https://www.bilibili.com")
    }.body()

    /**
     * 获取剧集[seasonId]或[epId]的详细信息 (App)，例如 ss24439 ep234533，传参仅需数字
     */
    suspend fun getAppSeasonInfo(
        seasonId: Int? = null,
        epId: Int? = null,
        mobiApp: String,
        adExtra: String? = null,
        autoPlay: Int? = null,
        build: Int? = null,
        cLocale: String? = null,
        channel: String? = null,
        disableRcmd: Int? = null,
        fromAv: String? = null,
        fromSpmid: String? = null,
        isShowAllSeries: Int? = null,
        platform: String? = null,
        sLocale: String? = null,
        spmid: String? = null,
        statistics: String? = null,
        trackPath: String? = null,
        trackid: String? = null,
        ts: Int? = null,
        accessKey: String? = ""
    ): BiliResponse<AppSeasonData> = client.get("/pgc/view/v2/app/season") {
        require(seasonId != null || epId != null) { "seasonId and epId cannot be null at the same time" }
        seasonId?.let { parameter("season_id", it) }
        epId?.let { parameter("ep_id", it) }
        parameter("mobi_app", mobiApp)
        adExtra?.let { parameter("ad_extra", it) }
        autoPlay?.let { parameter("auto_play", it) }
        build?.let { parameter("build", it) }
        cLocale?.let { parameter("c_locale", it) }
        channel?.let { parameter("channel", it) }
        disableRcmd?.let { parameter("disable_rcmd", it) }
        fromAv?.let { parameter("from_av", it) }
        fromSpmid?.let { parameter("from_spmid", it) }
        isShowAllSeries?.let { parameter("is_show_all_series", it) }
        platform?.let { parameter("platform", it) }
        sLocale?.let { parameter("s_locale", it) }
        spmid?.let { parameter("spmid", it) }
        statistics?.let { parameter("statistics", it) }
        trackPath?.let { parameter("track_path", it) }
        trackid?.let { parameter("trackid", it) }
        ts?.let { parameter("ts", it) }
        accessKey?.let { parameter("access_key", accessKey) }
    }.body()

    /**
     * 添加番剧[seasonId]的追番
     */
    suspend fun addSeasonFollow(
        seasonId: Int,
        csrf: String,
        sessData: String
    ): BiliResponse<SeasonFollowData> = client.post("/pgc/web/follow/add") {
        setBody(
            FormDataContent(
                Parameters.build {
                    append("season_id", "$seasonId")
                    append("csrf", csrf)
                }
            ))
        header("Cookie", "SESSDATA=$sessData;")
        //必须得加上 referer 才能通过账号身份验证
        header("referer", "https://www.bilibili.com")
    }.body()

    /**
     * 添加番剧[seasonId]的追番
     */
    suspend fun addSeasonFollow(
        seasonId: Int,
        accessKey: String
    ): BiliResponse<SeasonFollowData> = client.post("/pgc/app/follow/add") {
        setBody(
            FormDataContent(
                Parameters.build {
                    append("season_id", "$seasonId")
                    append("access_key", accessKey)
                }
            ))
    }.body()

    /**
     * 取消番剧[seasonId]的追番
     */
    suspend fun delSeasonFollow(
        seasonId: Int,
        csrf: String,
        sessData: String
    ): BiliResponse<SeasonFollowData> = client.post("/pgc/web/follow/del") {
        setBody(
            FormDataContent(
                Parameters.build {
                    append("season_id", "$seasonId")
                    append("csrf", csrf)
                }
            ))
        header("Cookie", "SESSDATA=$sessData;")
        //必须得加上 referer 才能通过账号身份验证
        header("referer", "https://www.bilibili.com")
    }.body()

    /**
     * 取消番剧[seasonId]的追番
     */
    suspend fun delSeasonFollow(
        seasonId: Int,
        accessKey: String
    ): BiliResponse<SeasonFollowData> = client.post("/pgc/app/follow/del") {
        setBody(
            FormDataContent(
                Parameters.build {
                    append("season_id", "$seasonId")
                    append("access_key", accessKey)
                }
            ))
    }.body()

    /**
     * 单独获取剧集[seasonId]的用户信息[WebSeasonData.UserStatus]
     */
    suspend fun getSeasonUserStatus(
        seasonId: Int,
        sessData: String
    ): BiliResponse<WebSeasonData.UserStatus> = client.get("/pgc/view/web/season/user/status") {
        parameter("season_id", seasonId)
        header("Cookie", "SESSDATA=$sessData;")
        //必须得加上 referer 才能通过账号身份验证
        header("referer", "https://www.bilibili.com")
    }.body()

    /**
     * 获取视频[avid]/[bvid]的视频标签[Tag]
     */
    suspend fun getVideoTags(
        avid: Long? = null,
        bvid: String? = null,
        sessData: String = ""
    ): BiliResponse<List<Tag>> = client.get("/x/tag/archive/tags") {
        require(avid != null || bvid != null) { "avid and bvid cannot be null at the same time" }
        avid?.let { parameter("aid", it) }
        bvid?.let { parameter("bvid", it) }
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 获取视频标签[tagId]的详细信息，包含相关标签和最新视频
     */
    suspend fun getTagDetail(
        tagId: Int,
        pageNumber: Int,
        pageSize: Int
    ): BiliResponse<TagDetail> = client.get("/x/tag/detail") {
        parameter("tag_id", tagId)
        parameter("pn", pageNumber)
        parameter("ps", pageSize)
    }.body()

    /**
     * 获取视频标签[tagId]的最热门的视频列表
     */
    suspend fun getTagTopVideos(
        tagId: Int,
        pageNumber: Int,
        pageSize: Int
    ): TagTopVideosResponse = client.get("/x/web-interface/tag/top") {
        parameter("tid", tagId)
        parameter("pn", pageNumber)
        parameter("ps", pageSize)
    }.body()

    /**
     * 获取剧集更新时间表
     *
     * @param type 番剧: 1 影视（貌似只有少数几个纪录片）: 3, 国创: 4
     */
    suspend fun getTimeline(
        type: Int,
        before: Int,
        after: Int
    ): BiliResponse<List<Timeline>> {
        val response = client.get("/pgc/web/timeline") {
            require(before in 0..7) { "before must in [0,7]" }
            require(after in 0..7) { "after must in [0,7]" }
            parameter("types", type)
            parameter("before", before)
            parameter("after", after)
        }
        return runCatching {
            json.decodeFromString<BiliResponse<List<Timeline>>>(response.bodyAsText())
        }.getOrNull() ?: throw IllegalStateException("parse timeline data failed")
    }

    /**
     * 获取剧集更新时间表
     *
     * @param filterType 全部: 0 番剧: 1 我的追番: 2 国创: 3
     */
    suspend fun getTimeline(
        filterType: Int,
    ): BiliResponse<TimelineAppData> = client.get("/pgc/app/timeline") {
        parameter("filter_type", filterType)
        parameter("access_key", "")
    }.body()

    /**
     * 获取用户[mid]的关注列表，对于其他用户只能访问前5页
     */
    suspend fun getUserFollow(
        mid: Long,
        orderType: String? = null,
        pageSize: Int = 50,
        pageNumber: Int = 1,
        accessKey: String? = null,
        sessData: String? = null
    ): BiliResponse<UserFollowData> = client.get("/x/relation/followings") {
        checkToken(accessKey, sessData)
        parameter("vmid", mid)
        orderType?.let { parameter("order_type", orderType) }
        parameter("ps", pageSize)
        parameter("pn", pageNumber)
        sessData?.let { header("Cookie", "SESSDATA=$sessData;") }
        accessKey?.let { parameter("access_key", accessKey) }
    }.body()

    /**
     * 更改与用户[mid]之间的相互关系[action]
     */
    suspend fun modifyFollow(
        mid: Long,
        action: FollowAction,
        actionSource: FollowActionSource,
        accessKey: String? = null,
        csrf: String? = null,
        sessData: String? = null
    ): BiliResponseWithoutData = client.post("/x/relation/modify") {
        checkToken(accessKey, sessData)
        setBody(
            FormDataContent(
                Parameters.build {
                    append("fid", "$mid")
                    append("act", "${action.id}")
                    append("re_src", "${actionSource.id}")
                    accessKey?.let { append("access_key", accessKey) }
                    csrf?.let { append("csrf", csrf) }
                }
            ))
        sessData?.let { header("Cookie", "SESSDATA=$sessData;") }
    }.body()

    /**
     * 获取与用户[mid]的相互关系[RelationData]
     *
     * 有两个api，响应相同
     * - https://api.bilibili.com/x/space/acc/relation
     * - https://api.bilibili.com/x/web-interface/relation
     */
    suspend fun getRelations(
        mid: Long,
        accessKey: String? = null,
        sessData: String? = null
    ): BiliResponse<RelationData> = client.get("/x/space/wbi/acc/relation") {
        checkToken(accessKey, sessData)
        parameter("mid", mid)
        accessKey?.let { parameter("access_key", accessKey) }
        sessData?.let { header("Cookie", "SESSDATA=$sessData;") }
    }.body()

    /**
     * 获取用户[mid]的关系统计（关注数，粉丝数，黑名单数）
     */
    suspend fun getRelationStat(
        mid: Long,
        accessKey: String? = null,
        sessData: String? = null
    ): BiliResponse<RelationStat> = client.get("x/relation/stat") {
        parameter("vmid", mid)
        accessKey?.let { parameter("access_key", accessKey) }
        sessData?.let { header("Cookie", "SESSDATA=$sessData;") }
    }.body()

    /**
     * 获取搜索提示（Web）
     *
     * @param limit 返回数量
     * @param platform 平台标识
     */
    suspend fun getWebSearchSquare(
        limit: Int = 10,
        platform: String? = null
    ): BiliResponse<WebSearchSquareData> =
        client.get("/x/web-interface/wbi/search/square") {
            parameter("limit", limit)
            platform?.let { parameter("platform", platform) }
        }.body()

    /**
     * 获取搜索提示（App）
     *
     * @param limit 返回数量，上限仅为 10
     * @param platform 平台标识
     */
    suspend fun getAppSearchSquare(
        limit: Int = 10,
        platform: String? = null,
        //accessKey: String = ""
    ): BiliResponse<List<AppSearchSquareData>> =
        client.get("https://app.bilibili.com/x/v2/search/square") {
            parameter("limit", limit)
            platform?.let { parameter("platform", platform) }
            parameter("build", BiliAppConf.APP_BUILD_CODE)
            //parameter("access_key", accessKey)
        }.body()

    /**
     * 获取搜索趋势（App）
     *
     * @param limit 返回数量
     */
    suspend fun getSearchTrendRank(
        limit: Int = 10
    ): BiliResponse<SearchTendingData> =
        client.get("https://app.bilibili.com/x/v2/search/trending/ranking") {
            parameter("limit", limit)
            //platform?.let { parameter("platform", platform) }
            //parameter("build", BiliAppConf.APP_BUILD_CODE)
        }.body()

    /**
     * 获取搜索关键词建议
     *
     * 如果请求不带 [mainVer]，那返回的响应将只会包含 result，但不便于数据处理
     *
     * 如果请求中包含了 [highlight]，在返回的结果中 [KeywordSuggest.Result.tag] 的 name 会包含高亮的 html 标签
     */
    @OptIn(InternalAPI::class)
    suspend fun getKeywordSuggest(
        term: String,
        mainVer: String = "v1",
        highlight: String? = null,
        buvid: String
    ): KeywordSuggest {
        // 需手动解析 json，因为返回的 Content-Type 为 null，会导致 Ktor 抛出异常
        // io.ktor.client.call.NoTransformationFoundException: Expected response body of the type 'class dev.aaa1115910.biliapi.http.entity.search.KeywordSuggest (Kotlin reflection is not available)' but was 'class io.ktor.utils.io.ByteBufferChannel (Kotlin reflection is not available)'
        // In response from `https://s.search.bilibili.com/main/suggest?term=xxx`
        // Response status `200 `
        // Response header `ContentType: null`
        // Request header `Accept: application/json`
        val responseText = client.get("https://s.search.bilibili.com/main/suggest") {
            parameter("term", term)
            parameter("main_ver", mainVer)
            highlight?.let { parameter("highlight", it) }
            parameter("buvid", buvid)
        }.readRawBytes().toString(Charsets.UTF_8)
        val keywordSuggest = json.decodeFromString<KeywordSuggest>(responseText)
        val result = json.decodeFromJsonElement<KeywordSuggest.Result>(keywordSuggest.result!!)
        keywordSuggest.suggests.addAll(result.tag)
        return keywordSuggest
    }

    /**
     * 综合搜索与[keyword]相关的结果
     */
    suspend fun searchAll(
        keyword: String,
        page: Int = 1,
        tid: Int? = null,
        order: String? = null,
        duration: Int? = null,
        sessData: String? = null,
        buvid3: String? = null,
        gaiaVtoken: String? = null
    ): BiliResponse<JsonObject> {
        val response = client.get("/x/web-interface/wbi/search/all/v2") {
            parameter("keyword", keyword)
            gaiaVtoken?.takeIf { it.isNotBlank() }?.let { parameter("gaia_vtoken", it) }
            parameter("page", page)
            parameter("page_size", 20)
            parameter("platform", "pc")
            parameter("web_location", 1430654)
            tid?.let { parameter("tids", it) }
            order?.let { parameter("order", it) }
            duration?.let { parameter("duration", it) }
            appendWebCookie(sessData = sessData, buvid3 = buvid3, gaiaVtoken = gaiaVtoken)
            header("Origin", "https://search.bilibili.com")
            header("Referer", "https://search.bilibili.com/")
        }
        val text = response.bodyAsText()
        checkForVVoucher(text)
        return json.decodeFromString(text)
    }

    /**
     * 分类搜索与[keyword]相关的[type]类型的相关结果
     * 必须串行，要等前一个请求完成才能发起下一个请求，否则取不到数据
     */
    suspend fun searchType(
        keyword: String,
        type: String,
        page: Int = 1,
        tid: Int? = null,
        order: String? = null,
        duration: Int? = null,
        sessData: String? = null,
        buvid3: String? = null,
        gaiaVtoken: String? = null
    ): BiliResponse<SearchResultData> {
        val response = client.get("/x/web-interface/wbi/search/type") {
            parameter("keyword", keyword)
            gaiaVtoken?.takeIf { it.isNotBlank() }?.let { parameter("gaia_vtoken", it) }
            parameter("search_type", type)
            parameter("page", page)
            parameter("web_location", "1430654")
            tid?.let { parameter("tids", it) }
            order?.let { parameter("order", it) }
            duration?.let { parameter("duration", it) }
            val cookieParts = mutableListOf<String>()
            sessData?.takeIf { it.isNotBlank() }?.let { cookieParts.add("SESSDATA=$it") }
            buvid3?.takeIf { it.isNotBlank() }?.let { cookieParts.add("buvid3=$it") }
            gaiaVtoken?.takeIf { it.isNotBlank() }?.let { cookieParts.add("x-bili-gaia-vtoken=$it") }
            if (cookieParts.isNotEmpty()) {
                header("Cookie", cookieParts.joinToString(";"))
            }
            header("referer", "https://search.bilibili.com/")
        }

        val text = response.bodyAsText()
        checkForVVoucher(text)
        return try {
            json.decodeFromString(text)
        } catch (e: Exception) {
            println("searchType 序列化失败，原始响应内容: $text")
            throw e
        }
    }

    /** 获取番剧首页数据 */
    suspend fun getPgcWebInitialStateData(pgcType: PgcType): PgcWebInitialStateData {
        val path = pgcType.name.lowercase()
        val htmlDocuments = client.get("https://www.bilibili.com/$path").body<Document>()

        val dataScriptTagContent = htmlDocuments.body().select("script").find {
            it.html().contains("__INITIAL_STATE__")
        }?.html() ?: throw IllegalStateException("initial state data cannot be null")
        val dataJson =
            dataScriptTagContent.split("__INITIAL_STATE__=", ";(function()")[1]
        val initinalData = runCatching {
            json.decodeFromString<PgcWebInitialStateData>(dataJson)
        }.onFailure {
            println("parse initial state data failed: ${it.stackTraceToString()}")
        }.getOrNull() ?: throw IllegalStateException("parse initial state data failed")
        return initinalData
    }

    /**
     * 获取 PGC 猜你喜欢
     *
     * 返回数据的前几条内包含每小时更新的分类排行榜
     */
    suspend fun getPgcFeedV3(
        name: String = "anime",
        cursor: Int = 0
    ): BiliResponse<PgcFeedV3Data> = client.get("/pgc/page/web/v3/feed") {
        parameter("name", name)
        parameter("coursor", cursor)
        skipAddBuvid3Cookie()
    }.body()

    /**
     * 获取 PGC 猜你喜欢
     */
    suspend fun getPgcFeed(
        name: String = "movie",
        cursor: Int = 0
    ): BiliResponse<PgcFeedData> {
        val response = client.get("/pgc/page/web/feed") {
            parameter("name", name)
            parameter("coursor", cursor)
            parameter("new_cursor_status", true)
            skipAddBuvid3Cookie()
        }
        return response.body()
    }


    /**
     * 获取用户[mid]的追剧列表
     *
     * @param type 追剧类型
     * @param status 追剧状态
     * @param pageNumber 页码
     * @param pageSize 每页数量 [1, 30]
     * @param mid 用户id
     */
    suspend fun getFollowingSeasons(
        type: Int,
        status: Int,
        pageNumber: Int = 1,
        pageSize: Int = 15,
        mid: Long,
        sessData: String? = ""
    ): BiliResponse<FollowingSeasonWebData> = client.get("/x/space/bangumi/follow/list") {
        parameter("type", type)
        parameter("follow_status", status)
        parameter("pn", pageNumber)
        parameter("ps", pageSize)
        parameter("vmid", mid)
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 获取用户的追剧列表
     *
     * @param type 追剧类型
     * @param status 追剧状态
     * @param pageNumber 页码
     * @param pageSize 每页数量 [1, 30]
     * @param build App build code
     */
    suspend fun getFollowingSeasons(
        type: String,
        status: Int,
        pageNumber: Int = 1,
        pageSize: Int = 15,
        build: Int,
        accessKey: String
    ): BiliResponse<FollowingSeasonAppData> = client.get("/pgc/app/follow/v2/$type") {
        parameter("status", status)
        parameter("pn", pageNumber)
        parameter("ps", pageSize)
        parameter("build", build)
        parameter("access_key", accessKey)
    }.body()

    /**
     * 获取导航栏用户信息
     *
     * 内含 wbi keys
     */
    suspend fun getWebInterfaceNav(
        buvid3: String? = null,
        sessData: String = "",
        dedeUserID: Long? = null,
        dedeUserIDCkMd5: String? = null,
        biliJct: String? = null,
        sid: String? = null
    ): BiliResponse<NavResponseData> {
        val response = client.get("/x/web-interface/nav") {
            appendWebCookie(
                sessData = sessData,
                dedeUserID = dedeUserID,
                buvid3 = buvid3,
                dedeUserIDCkMd5 = dedeUserIDCkMd5,
                biliJct = biliJct,
                sid = sid
            )
        }.body<BiliResponse<NavResponseData>>()
        return response
    }

    /**
     * 风控验证注册
     *
     * 使用 v_voucher 向B站申请 Geetest 验证参数。
     *
     * @param vVoucher 风控返回的 v_voucher 字符串
     * @param sessData 用户登录凭证
     * @param csrf bili_jct csrf token
     */
    suspend fun gaiaVgateRegister(
        vVoucher: String,
        sessData: String? = null,
        csrf: String? = null
    ): BiliResponse<GaiaVgateRegisterData> {
        val response = client.post("/x/gaia-vgate/v1/register") {
            csrf?.let { parameter("csrf", it) }
            setBody(
                FormDataContent(
                    Parameters.build {
                        append("v_voucher", vVoucher)
                    }
                )
            )
            sessData?.let { header("Cookie", "SESSDATA=$it;") }
            header("referer", "https://www.bilibili.com")
        }
        return response.body()
    }

    /**
     * 风控验证校验
     *
     * 提交 Geetest 验证结果，获取 grisk_id 用于后续请求的 gaia_vtoken 参数。
     *
     * @param token 由 [gaiaVgateRegister] 返回的 token
     * @param geetestChallenge Geetest challenge
     * @param validate Geetest validate
     * @param seccode Geetest seccode
     * @param sessData 用户登录凭证
     * @param csrf bili_jct csrf token
     */
    suspend fun gaiaVgateValidate(
        token: String,
        geetestChallenge: String,
        validate: String,
        seccode: String,
        sessData: String? = null,
        csrf: String? = null
    ): BiliResponse<GaiaVgateValidateData> {
        val response = client.post("/x/gaia-vgate/v1/validate") {
            csrf?.let { parameter("csrf", it) }
            setBody(
                FormDataContent(
                    Parameters.build {
                        append("token", token)
                        append("challenge", geetestChallenge)
                        append("validate", validate)
                        append("seccode", seccode)
                    }
                )
            )
            sessData?.let { header("Cookie", "SESSDATA=$it;") }
            header("referer", "https://www.bilibili.com")
        }
        return response.body()
    }

    /**
     * 更新 wbi keys
     * @param sessData 用户登录凭证，默认使用 sessDataProvider 获取
     * @param buvid3 设备标识，默认使用 buvid3Provider 获取
     */
    suspend fun updateWbi(
        sessData: String = sessDataProvider(),
        buvid3: String? = buvid3Provider()
    ) {
        val needToUpdate =
            wbiImgKey == null || wbiSubKey == null ||
                System.currentTimeMillis() - wbiLastRefreshDate > WBI_REFRESH_INTERVAL_MILLIS
        if (!needToUpdate) {
            println("Skip update wbi keys")
            return
        }

        println("Updating wbi keys...")
        runCatching {
            val wbiData = getWebInterfaceNav(buvid3 = buvid3, sessData = sessData).data!!.wbiImg
            wbiImgKey = wbiData.getImgKey()
            wbiSubKey = wbiData.getSubKey()
            wbiLastRefreshDate = System.currentTimeMillis()
        }.onSuccess {
            println("Update wbi data success")
        }.onFailure {
            println("Update wbi data failed: ${it.stackTraceToString()}")
        }
    }

    /**
     * 获取首页视频推荐列表（Web）
     */
    suspend fun getFeedRcmd(
        freshType: Int = 4,
        pageSize: Int = 30,
        idx: Int = 1,
        buvid3: String? = null,
        sessData: String? = null
    ): BiliResponse<RcmdTopData> = client.get("/x/web-interface/wbi/index/top/feed/rcmd") {
        parameter("fresh_type", freshType)
        parameter("ps", pageSize)
        parameter("fresh_idx", idx)
        parameter("fresh_idx_1h", idx)
        if (sessData != null && buvid3 != null) {
            header("Cookie", "buvid3=$buvid3; SESSDATA=$sessData;")
        } else {
            sessData?.let { header("Cookie", "SESSDATA=$it;") }
        }
    }.body()

    /**
     * 获取首页视频推荐列表（App）
     */
    suspend fun getFeedIndex(
        idx: Int = 0,
        accessKey: String? = null,
    ): BiliResponse<RcmdIndexData> =
        client.get("https://app.bilibili.com/x/v2/feed/index") {
            parameter("idx", idx)
            accessKey?.let { parameter("access_key", it) }
        }.body()

    private suspend fun seasonIndexResult(
        seasonIndexType: SeasonIndexType,
        order: Int? = null,
        seasonVersion: Int? = null,
        spokenLanguageType: Int? = null,
        area: Int? = null,
        isFinish: Int? = null,
        copyright: Int? = null,
        seasonStatus: Int? = null,
        seasonMonth: Int? = null,
        year: String? = null,
        releaseDate: String? = null,
        styleId: Int? = null,
        producerId: Int? = null,
        sort: Int? = null,
        page: Int? = null,
        pagesize: Int? = null,
        type: Int? = null
    ): BiliResponse<IndexResultData> = client.get("/pgc/season/index/result") {
        parameter("st", seasonIndexType.id)
        order?.let { parameter("order", it) }
        seasonVersion?.let { parameter("season_version", it) }
        spokenLanguageType?.let { parameter("spoken_language_type", it) }
        area?.let { parameter("area", it) }
        isFinish?.let { parameter("is_finish", it) }
        copyright?.let { parameter("copyright", it) }
        seasonStatus?.let { parameter("season_status", it) }
        seasonMonth?.let { parameter("season_month", it) }
        year?.let { parameter("year", it) }
        releaseDate?.let { parameter("release_date", it) }
        styleId?.let { parameter("style_id", it) }
        producerId?.let { parameter("producer_id", it) }
        sort?.let { parameter("sort", it) }
        page?.let { parameter("page", it) }
        parameter("season_type", seasonIndexType.id)
        pagesize?.let { parameter("pagesize", it) }
        type?.let { parameter("type", it) }
    }.body()

    suspend fun seasonIndexCondition(
        seasonIndexType: SeasonIndexType,
        type: Int = 0
    ): BiliResponse<PgcIndexConditionData> = client.get("/pgc/season/index/condition") {
        parameter("season_type", seasonIndexType.id)
        parameter("type", type)
    }.body()

    suspend fun seasonIndexDynamicResult(
        seasonIndexType: SeasonIndexType,
        order: String,
        sort: String,
        filters: Map<String, String>,
        page: Int = 1,
        pagesize: Int = 20,
        type: Int = 0
    ): BiliResponse<IndexResultData> = client.get("/pgc/season/index/result") {
        parameter("st", seasonIndexType.id)
        parameter("order", order)
        parameter("sort", sort)
        filters.forEach { (field, keyword) ->
            parameter(field, keyword)
        }
        parameter("season_type", seasonIndexType.id)
        parameter("page", page)
        parameter("pagesize", pagesize)
        parameter("type", type)
    }.body()

    suspend fun seasonIndexAnimeResult(
        order: Int = 0,
        seasonVersion: Int = -1,
        spokenLanguageType: Int = -1,
        area: Int = -1,
        isFinish: Int = -1,
        copyright: Int = -1,
        seasonStatus: Int = -1,
        seasonMonth: Int = -1,
        year: String = "-1",
        styleId: Int = -1,
        sort: Int = 0,
        page: Int = 1,
        pagesize: Int = 20,
        type: Int = 1
    ) = seasonIndexResult(
        seasonIndexType = SeasonIndexType.Anime,
        order = order,
        seasonVersion = seasonVersion,
        spokenLanguageType = spokenLanguageType,
        area = area,
        isFinish = isFinish,
        copyright = copyright,
        seasonStatus = seasonStatus,
        seasonMonth = seasonMonth,
        year = year,
        styleId = styleId,
        sort = sort,
        page = page,
        pagesize = pagesize,
        type = type
    )

    suspend fun seasonIndexGuochuangResult(
        order: Int = 0,
        seasonVersion: Int = -1,
        isFinish: Int = -1,
        copyright: Int = -1,
        seasonStatus: Int = -1,
        year: String = "-1",
        styleId: Int = -1,
        sort: Int = 0,
        page: Int = 1,
        pagesize: Int = 20,
        type: Int = 1
    ) = seasonIndexResult(
        seasonIndexType = SeasonIndexType.Guochuang,
        order = order,
        seasonVersion = seasonVersion,
        isFinish = isFinish,
        copyright = copyright,
        seasonStatus = seasonStatus,
        year = year,
        styleId = styleId,
        sort = sort,
        page = page,
        pagesize = pagesize,
        type = type
    )

    suspend fun seasonIndexVarietyResult(
        order: Int = 0,
        seasonStatus: Int = -1,
        styleId: Int = -1,
        sort: Int = 0,
        page: Int = 1,
        pagesize: Int = 20,
        type: Int = 1
    ) = seasonIndexResult(
        seasonIndexType = SeasonIndexType.Variety,
        order = order,
        seasonStatus = seasonStatus,
        styleId = styleId,
        sort = sort,
        page = page,
        pagesize = pagesize,
        type = type
    )

    suspend fun seasonIndexMovieResult(
        order: Int = 0,
        area: Int = -1,
        styleId: Int = -1,
        releaseDate: String = "-1",
        seasonStatus: Int = -1,
        sort: Int = 0,
        page: Int = 1,
        pagesize: Int = 20,
        type: Int = 1
    ) = seasonIndexResult(
        seasonIndexType = SeasonIndexType.Movie,
        order = order,
        area = area,
        styleId = styleId,
        releaseDate = releaseDate,
        seasonStatus = seasonStatus,
        sort = sort,
        page = page,
        pagesize = pagesize,
        type = type
    )

    suspend fun seasonIndexTvResult(
        order: Int = 0,
        area: Int = -1,
        styleId: Int = -1,
        releaseDate: String = "-1",
        seasonStatus: Int = -1,
        sort: Int = 0,
        page: Int = 1,
        pagesize: Int = 20,
        type: Int = 1
    ) = seasonIndexResult(
        seasonIndexType = SeasonIndexType.Tv,
        order = order,
        area = area,
        styleId = styleId,
        releaseDate = releaseDate,
        seasonStatus = seasonStatus,
        sort = sort,
        page = page,
        pagesize = pagesize,
        type = type
    )

    suspend fun seasonIndexDocumentaryResult(
        order: Int = 0,
        area: Int = -1,
        styleId: Int = -1,
        producerId: Int = -1,
        releaseDate: String = "-1",
        seasonStatus: Int = -1,
        sort: Int = 0,
        page: Int = 1,
        pagesize: Int = 20,
        type: Int = 1
    ) = seasonIndexResult(
        seasonIndexType = SeasonIndexType.Documentary,
        order = order,
        area = area,
        styleId = styleId,
        producerId = producerId,
        releaseDate = releaseDate,
        seasonStatus = seasonStatus,
        sort = sort,
        page = page,
        pagesize = pagesize,
        type = type
    )

    suspend fun download(url: String): ByteArray {
        return client.get(url).readRawBytes()
    }

    suspend fun getWebVideoShot(
        aid: Long? = null,
        bvid: String? = null,
        cid: Long? = null,
        needJsonArrayIndex: Boolean = false
    ): BiliResponse<VideoShot> = client.get("/x/player/videoshot") {
        require(aid != null || bvid != null) { "av and bv cannot be null at the same time" }
        aid?.let { parameter("aid", it) }
        bvid?.let { parameter("bvid", it) }
        cid?.let { parameter("cid", it) }
        parameter("index", if (needJsonArrayIndex) 1 else 0)
    }.body()

    suspend fun getAppVideoShot(
        aid: Long,
        cid: Long
    ): BiliResponse<VideoShot> = client.get("https://app.bilibili.com/x/v2/view/video/shot") {
        parameter("aid", aid)
        parameter("cid", cid)
        parameter("ts", 0)
    }.body()

    suspend fun getUserEquippedGarb(
        part: EquipPart,
        sessData: String
    ): BiliResponse<Equip> = client.get("/x/garb/user/equip") {
        parameter("part", part.value)
        header("Cookie", "SESSDATA=$sessData;")
    }.body()

    /**
     * 获取分区动态（App），包含顶部轮播图，大卡片活动推广位，和视频列表第一页
     */
    suspend fun getRegionDynamic(
        rid: Int,
        accessKey: String
    ): BiliResponse<RegionDynamic> = client.get("https://app.bilibili.com/x/v2/region/dynamic") {
        parameter("access_key", accessKey)
        parameter("build", BiliAppConf.APP_BUILD_CODE)
        parameter("rid", rid)
    }.body()

    /**
     * 获取分区视频列表（App）,用于[getRegionDynamic]加载数据后下滑加载更多数据
     */
    suspend fun getRegionDynamicList(
        rid: Int,
        ctime: Long = 0,
        accessKey: String
    ): BiliResponse<RegionDynamicList> =
        client.get("https://app.bilibili.com/x/v2/region/dynamic/list") {
            parameter("access_key", accessKey)
            parameter("build", BiliAppConf.APP_BUILD_CODE)
            parameter("rid", rid)
            parameter("ctime", ctime)
            parameter("pull", "false")
        }.body()

    //

    /**
     * 获取分区内各种插入的banner，例如顶部轮播图，还有插入的广告横幅（Web）
     *
     * id:
     * 4973  动画  douga
     * 4991  游戏  game
     * 5004  鬼畜  kichiku
     * 4979  音乐  music
     * 4985  舞蹈  dance
     * 5008  影视  cinephile
     * 5007  娱乐  ent
     * 4997  知识  knowledge
     * 4998  科技  tech
     * 5005  资讯  information
     * 5002  美食  food
     * 5001  生活  life
     * 5000  汽车  car
     * 5006  时尚  fashion
     * 4999  运动  sports
     * 5003  动物圈 animal
     */
    suspend fun getLocs(
        ids: List<Int>,
        sessData: String? = null
    ): RegionLocs = client.get("/x/web-show/res/locs") {
        parameter("ids", ids.joinToString(","))
        sessData?.let { header("Cookie", "SESSDATA=$it;") }
    }.body()

    /**
     * 获取评论
     *
     * @param type 评论类型
     * @param oid 评论区id
     * @param mode 评论排序方式 默认为 3， 0 3：仅按热度 1：按热度+按时间 2：仅按时间
     * @param paginationStr 分页参数
     */
    suspend fun getComments(
        type: Long,
        oid: Long,
        mode: Int = 3,
        paginationStr: String = """{"offset":""}""",
        //webLocation: Int = 1815875,
        sessData: String? = null,
        dedeUserID: Long? = null,
        buvid3: String? = null
    ): BiliResponse<CommentData> =
        client.get("/x/v2/reply/wbi/main") {
            parameter("type", type)
            parameter("oid", oid)
            parameter("mode", mode)
            parameter("pagination_str", paginationStr)
            //parameter("web_location", webLocation)

            val cookieParts = mutableListOf<String>()
            sessData?.takeIf { it.isNotBlank() }?.let { cookieParts.add("SESSDATA=$it") }
            dedeUserID?.let { cookieParts.add("DedeUserID=$it") }
            buvid3?.takeIf { it.isNotBlank() }?.let { cookieParts.add("buvid3=$it") }
            if (cookieParts.isNotEmpty()) {
                header("Cookie", cookieParts.joinToString(";"))
            }
        }.body()

    suspend fun getCommentReplies(
        oid: Long,
        type: Long,
        root: Long,
        pageSize: Int = 20,
        pageNumber: Int = 1,
        sessData: String? = null,
        dedeUserID: Long? = null,
        buvid3: String? = null
    ): BiliResponse<CommentReplyData> {
        var response = client.get("/x/v2/reply/reply") {
            parameter("oid", oid)
            parameter("type", type)
            parameter("root", root)
            parameter("ps", pageSize)
            parameter("pn", pageNumber)

            val cookieParts = mutableListOf<String>()
            sessData?.takeIf { it.isNotBlank() }?.let { cookieParts.add("SESSDATA=$it") }
            dedeUserID?.let { cookieParts.add("DedeUserID=$it") }
            buvid3?.takeIf { it.isNotBlank() }?.let { cookieParts.add("buvid3=$it") }
            if (cookieParts.isNotEmpty()) {
                header("Cookie", cookieParts.joinToString(";"))
            }
        }
        // println(response.bodyAsText())
        return response.body()
    }

    /**
     * 点赞或取消点赞评论
     *
     * @param type 评论区类型，视频为 1
     * @param oid 评论区 id（视频为 aid）
     * @param rpid 目标评论 rpid
     * @param like true 点赞，false 取消点赞
     * @param csrf bili_jct
     */
    suspend fun sendCommentLike(
        oid: Long,
        type: Long,
        rpid: Long,
        like: Boolean,
        csrf: String,
        sessData: String? = null
    ): Pair<Boolean, String> {
        val response = client.post("/x/v2/reply/action") {
            setBody(
                FormDataContent(
                    Parameters.build {
                        append("oid", "$oid")
                        append("type", "$type")
                        append("rpid", "$rpid")
                        append("action", if (like) "1" else "0")
                        append("csrf", csrf)
                    }
                )
            )
            appendWebCookie(sessData = sessData, biliJct = csrf)
        }.body<BiliResponseWithoutData>()
        return Pair(response.code == 0, response.message)
    }

    /**
     * 删除评论，只能删除自己的评论（或以 UP 主身份删除自己评论区的评论）
     *
     * @param type 评论区类型，视频为 1
     * @param oid 评论区 id（视频为 aid）
     * @param rpid 目标评论 rpid
     * @param csrf bili_jct
     */
    suspend fun delComment(
        oid: Long,
        type: Long,
        rpid: Long,
        csrf: String,
        sessData: String? = null
    ): Pair<Boolean, String> {
        val response = client.post("/x/v2/reply/del") {
            setBody(
                FormDataContent(
                    Parameters.build {
                        append("oid", "$oid")
                        append("type", "$type")
                        append("rpid", "$rpid")
                        append("csrf", csrf)
                    }
                )
            )
            appendWebCookie(sessData = sessData, biliJct = csrf)
        }.body<BiliResponseWithoutData>()
        return Pair(response.code == 0, response.message)
    }

    /**
     * 发表评论或回复
     *
     * @param type 评论区类型，视频为 1
     * @param oid 评论区 id（视频为 aid）
     * @param message 评论内容，最多 1000 字符
     * @param root 根评论 rpid，回复时使用；回复一级评论时与被回复评论的 rpid 相同
     * @param parent 父评论 rpid，回复时使用；回复一级评论时与被回复评论的 rpid 相同
     * @param csrf bili_jct
     */
    suspend fun addComment(
        oid: Long,
        type: Long,
        message: String,
        csrf: String,
        root: Long = 0,
        parent: Long = 0,
        sessData: String? = null
    ): BiliResponse<CommentAddData> {
        return client.post("/x/v2/reply/add") {
            setBody(
                FormDataContent(
                    Parameters.build {
                        append("oid", "$oid")
                        append("type", "$type")
                        append("message", message)
                        append("plat", "1")
                        if (root > 0) append("root", "$root")
                        if (parent > 0) append("parent", "$parent")
                        append("csrf", csrf)
                    }
                )
            )
            appendWebCookie(sessData = sessData, biliJct = csrf)
        }.body()
    }

    suspend fun getSeasonIdByAvid(
        avid: Long
    ): Int? {
        return runCatching {
            val data = getPgcVideoPlayUrlV2(av = avid).getResponseData()
            data.playViewBusinessInfo.seasonInfo.seasonId
        }.getOrNull()
    }

    suspend fun getAidCidByEpid(
        epid: Int
    ): Pair<Long, Long>? {
        return runCatching {
            val data = getPgcVideoPlayUrlV2(epid = epid).getResponseData()
            data.playViewBusinessInfo.episodeInfo.aid to data.playViewBusinessInfo.episodeInfo.cid
        }.getOrNull()
    }

    /**
     * 获取 UGC 分区轮播图
     */
    suspend fun getRegionBanner(
        regionId: Int
    ): BiliResponse<RegionBanner> = client.get("/x/web-show/region/banner") {
        parameter("region_id", regionId)
    }.body()

    /**
     * 获取 UGC 分区推荐视频
     *
     * @param displayId 页数
     * @param requestCnt 每页数量
     * @param fromRegion 分区id
     */
    suspend fun getRegionFeedRcmd(
        displayId: Int,
        requestCnt: Int = 15,
        fromRegion: Int,
        device: String = "web",
        plat: Int = 30,
        sessData: String? = null
    ): BiliResponse<RegionFeedRcmd> = client.get("/x/web-interface/region/feed/rcmd") {
        parameter("display_id", displayId)
        parameter("request_cnt", requestCnt)
        parameter("from_region", fromRegion)
        parameter("device", device)
        parameter("plat", plat)
        sessData?.let { header("Cookie", "SESSDATA=$it;") }
    }.body()

    /**
     * 一键三连
     */
    suspend fun tripleLike(
        avid: Long? = null,
        bvid: String? = null,
        csrf: String? = null,
        sessData: String? = null,
        accessKey: String? = null
    ): Pair<Boolean, String> {
        checkToken(accessKey, sessData)
        require(avid != null || bvid != null) { "avid and bvid cannot be null at the same time" }

        // 使用 App API（当只有 accessKey 时）
        val useAppApi = accessKey != null && sessData == null
        val url = if (useAppApi) {
            "https://app.bilibili.com/x/v2/view/like/triple"
        } else {
            "/x/web-interface/archive/like/triple"
        }

        val response = client.post(url) {
            setBody(
                FormDataContent(
                    Parameters.build {
                        avid?.let { append("aid", "$it") }
                        bvid?.let { append("bvid", it) }
                        if (!useAppApi) {
                            csrf?.let { append("csrf", it) }
                        }
                        accessKey?.let { append("access_key", it) }
                    }
                ))
            sessData?.let { header("Cookie", "SESSDATA=$it;") }
        }.body<BiliResponseWithoutData>()
        return Pair(response.code == 0, response.message)
    }
}

enum class SeasonIndexType(val id: Int) {
    Anime(1), Movie(2), Documentary(3), Guochuang(4), Tv(5), Variety(7);

    companion object {
        fun fromId(id: Int) = entries.first { it.id == id }
    }
}

private fun checkToken(accessKey: String?, sessData: String?) {
    require(accessKey != null || sessData != null) { "accessKey and sessData cannot be null at the same time" }
}