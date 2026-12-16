package dev.aaa1115910.biliapi.repositories

import bilibili.main.community.reply.v1.Mode
import bilibili.main.community.reply.v1.ReplyGrpcKt
import bilibili.main.community.reply.v1.detailListReq
import bilibili.main.community.reply.v1.mainListReq
import bilibili.pagination.feedPagination
import dev.aaa1115910.biliapi.entity.ApiType
import dev.aaa1115910.biliapi.entity.reply.Comment
import dev.aaa1115910.biliapi.entity.reply.CommentPage
import dev.aaa1115910.biliapi.entity.reply.CommentRepliesData
import dev.aaa1115910.biliapi.entity.reply.CommentReplyPage
import dev.aaa1115910.biliapi.entity.reply.CommentSort
import dev.aaa1115910.biliapi.entity.reply.CommentsData
import dev.aaa1115910.biliapi.grpc.utils.handleGrpcException
import dev.aaa1115910.biliapi.http.BiliHttpApi
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

@Single
class CommentRepository(
    private val authRepository: AuthRepository,
    private val channelRepository: ChannelRepository
) {
    private val replyStub
        get() = runCatching {
            ReplyGrpcKt.ReplyCoroutineStub(channelRepository.defaultChannel!!)
        }.getOrNull()

    suspend fun getComments(
        id: Long,
        type: Long,
        sort: CommentSort = CommentSort.Hot,
        page: CommentPage = CommentPage(),
        preferApiType: ApiType = ApiType.Web
    ): CommentsData {
        when (preferApiType) {
            ApiType.Web -> {
                val webComments = BiliHttpApi.getComments(
                    oid = id,
                    type = type,
                    mode = sort.param,
                    paginationStr = Json.encodeToString(mapOf("offset" to page.nextWebPage)),
                    sessData = authRepository.sessionData ?: "",
                    dedeUserID = authRepository.mid,
                    buvid3 = authRepository.buvid3 ?: ""
                ).getResponseData()
                return CommentsData.fromCommentData(webComments)
            }

            ApiType.App -> {
                runCatching {
                    val appComments = replyStub?.mainList(
                        mainListReq {
                            this.oid = id.toLong()
                            this.type = type.toLong()
                            mode = when (sort) {
                                CommentSort.Hot -> Mode.MAIN_LIST_HOT
                                CommentSort.HotAndTime -> Mode.DEFAULT
                                CommentSort.Time -> Mode.MAIN_LIST_TIME
                            }
                            pagination = feedPagination {
                                offset = page.nextAppPage
                            }
                        }
                    ) ?: throw IllegalStateException("Reply stub is not initialized")
                    return CommentsData.fromMainListReply(appComments)
                }.onFailure {
                    handleGrpcException(it)
                }.getOrThrow()
            }
        }
    }

    suspend fun getCommentReplies(
        rpid: Long,
        type: Long,
        commentId: Long,
        page: CommentReplyPage = CommentReplyPage(),
        sort: CommentSort = CommentSort.Hot,
        preferApiType: ApiType = ApiType.Web
    ): CommentRepliesData {
        when (preferApiType) {
            ApiType.Web -> {
                val webReplies = BiliHttpApi.getCommentReplies(
                    oid = commentId,
                    type = type,
                    root = rpid,
                    pageNumber = page.nextWebPage,
                    sessData = authRepository.sessionData ?: "",
                    dedeUserID = authRepository.mid,
                    buvid3 = authRepository.buvid3 ?: ""
                ).getResponseData()
                return CommentRepliesData.fromCommentReplyData(webReplies)
            }

            ApiType.App -> {
                val appReplies = replyStub?.detailList(
                    detailListReq {
                        this.oid = commentId
                        this.type = type
                        root = rpid
                        mode = when (sort) {
                            CommentSort.Hot -> Mode.MAIN_LIST_HOT
                            CommentSort.HotAndTime -> Mode.DEFAULT
                            CommentSort.Time -> Mode.MAIN_LIST_TIME
                        }
                        pagination = feedPagination {
                            offset = page.nextAppPage
                        }
                    }
                ) ?: throw IllegalStateException("Reply stub is not initialized")
                return CommentRepliesData.fromCommentReplyList(appReplies)
            }
        }
    }

    /**
     * 点赞或取消点赞评论
     *
     * @param oid 评论区 id（视频为 aid）
     * @param type 评论区类型，视频为 1
     * @param rpid 目标评论 rpid
     * @param like true 点赞，false 取消点赞
     */
    suspend fun likeComment(
        oid: Long,
        type: Long,
        rpid: Long,
        like: Boolean
    ) {
        val (success, message) = BiliHttpApi.sendCommentLike(
            oid = oid,
            type = type,
            rpid = rpid,
            like = like,
            csrf = requireCsrf(),
            sessData = authRepository.sessionData
        )
        if (!success) throw IllegalStateException(message)
    }

    /**
     * 删除自己的评论（或以 UP 主身份删除自己评论区的评论）
     */
    suspend fun deleteComment(
        oid: Long,
        type: Long,
        rpid: Long
    ) {
        val (success, message) = BiliHttpApi.delComment(
            oid = oid,
            type = type,
            rpid = rpid,
            csrf = requireCsrf(),
            sessData = authRepository.sessionData
        )
        if (!success) throw IllegalStateException(message)
    }

    /**
     * 发表评论或回复
     *
     * @param root 根评论 rpid，回复一级评论时与被回复评论相同
     * @param parent 被回复评论的 rpid；回复一级评论时与 root 相同
     */
    suspend fun addComment(
        oid: Long,
        type: Long,
        message: String,
        root: Long = 0,
        parent: Long = 0
    ): Comment? {
        val response = BiliHttpApi.addComment(
            oid = oid,
            type = type,
            message = message,
            root = root,
            parent = parent,
            csrf = requireCsrf(),
            sessData = authRepository.sessionData
        )
        if (response.code != 0) throw IllegalStateException(response.message)
        val data = response.data ?: return null
        return data.reply?.let { Comment.fromAddedReply(it, data.rpid) }
    }

    private fun requireCsrf(): String =
        authRepository.biliJct?.takeIf { it.isNotBlank() }
            ?: error("登录信息缺少 csrf，请重新登录")
}
