package dev.aaa1115910.bv.tv.component

import dev.aaa1115910.biliapi.entity.reply.Comment
import kotlin.test.Test
import kotlin.test.assertEquals

class CommentCountSyncTest {
    @Test
    fun `like adds one to the matching comment only`() {
        val comments = mutableListOf(comment(rpid = 1, like = 5), comment(rpid = 2, like = 0))

        comments.applyCommentLike(rpid = 1, liked = true)

        assertEquals(6, comments[0].like)
        assertEquals(true, comments[0].liked)
        assertEquals(0, comments[1].like)
        assertEquals(false, comments[1].liked)
    }

    @Test
    fun `cancel like subtracts one`() {
        val comments = mutableListOf(comment(rpid = 1, like = 5, liked = true))

        comments.applyCommentLike(rpid = 1, liked = false)

        assertEquals(4, comments[0].like)
        assertEquals(false, comments[0].liked)
    }

    @Test
    fun `cancel like never goes below zero`() {
        val comments = mutableListOf(comment(rpid = 1, like = 0))

        comments.applyCommentLike(rpid = 1, liked = false)

        assertEquals(0, comments[0].like)
    }

    @Test
    fun `unknown rpid is ignored by like`() {
        val comments = mutableListOf(comment(rpid = 1, like = 5))

        comments.applyCommentLike(rpid = 2, liked = true)

        assertEquals(5, comments[0].like)
    }

    @Test
    fun `replying adds one reply to the matching comment`() {
        val comments = mutableListOf(
            comment(rpid = 1, repliesCount = 0),
            comment(rpid = 2, repliesCount = 3)
        )

        comments.applyCommentReplyDelta(rpid = 1, delta = 1)

        assertEquals(1, comments[0].repliesCount)
        assertEquals(3, comments[1].repliesCount)
    }

    @Test
    fun `deleting a reply subtracts one`() {
        val comments = mutableListOf(comment(rpid = 1, repliesCount = 2))

        comments.applyCommentReplyDelta(rpid = 1, delta = -1)

        assertEquals(1, comments[0].repliesCount)
    }

    @Test
    fun `reply count never goes below zero`() {
        val comments = mutableListOf(comment(rpid = 1, repliesCount = 0))

        comments.applyCommentReplyDelta(rpid = 1, delta = -1)

        assertEquals(0, comments[0].repliesCount)
    }

    @Test
    fun `unknown rpid is ignored by reply delta`() {
        val comments = mutableListOf(comment(rpid = 1, repliesCount = 2))

        comments.applyCommentReplyDelta(rpid = 2, delta = 1)

        assertEquals(2, comments[0].repliesCount)
    }

    private fun comment(
        rpid: Long,
        like: Long = 0,
        liked: Boolean = false,
        repliesCount: Int = 0
    ) = Comment(
        rpid = rpid,
        mid = 0,
        oid = 0,
        type = 1,
        parent = 0,
        content = emptyList(),
        member = Comment.Member(mid = 0, avatar = "", name = ""),
        timeDesc = "",
        emotes = emptyList(),
        pictures = emptyList(),
        replies = emptyList(),
        repliesCount = repliesCount,
        like = like,
        liked = liked
    )
}
