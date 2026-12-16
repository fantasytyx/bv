package dev.aaa1115910.biliapi.http.entity.reply

import kotlinx.serialization.Serializable

/**
 * 发表评论 / 回复的响应，只声明本地立即展示新回复所需的字段
 */
@Serializable
data class CommentAddData(
    val rpid: Long = 0,
    val reply: Reply? = null
) {
    @Serializable
    data class Reply(
        val rpid: Long = 0,
        val mid: Long = 0,
        val oid: Long = 0,
        val type: Long = 1,
        val parent: Long = 0,
        val root: Long = 0,
        val ctime: Long = 0,
        val like: Long = 0,
        val rcount: Int = 0,
        val action: Int = 0,
        val content: Content = Content(),
        val member: Member = Member()
    ) {
        @Serializable
        data class Content(
            val message: String = "",
            val emote: Map<String, CommentData.Reply.Content.Emote> = emptyMap(),
            val pictures: List<CommentData.Reply.Content.Picture> = emptyList()
        )

        @Serializable
        data class Member(
            val uname: String = "",
            val avatar: String = ""
        )
    }
}
