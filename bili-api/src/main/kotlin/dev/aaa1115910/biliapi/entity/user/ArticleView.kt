package dev.aaa1115910.biliapi.entity.user

import dev.aaa1115910.biliapi.entity.Picture
import dev.aaa1115910.biliapi.http.entity.user.OpusDetailData
import dev.aaa1115910.biliapi.http.entity.user.OpusDetailText
import dev.aaa1115910.biliapi.http.entity.user.OpusDetailUgc
import dev.aaa1115910.biliapi.util.extractArchiveId
import dev.aaa1115910.biliapi.util.toHttpsUrl

/**
 * 图文/动态详情页的展示模型。
 *
 * 图文详情只有一个数据源：`/x/polymer/web-dynamic/v1/opus/detail`（正文、图片、附带视频、
 * 互动数**含收藏**、评论 id 都在里面），见
 * [dev.aaa1115910.biliapi.repositories.UserRepository.getSpaceArticle]。
 *
 * 动态详情页与转发引用仍走 `/x/polymer/web-dynamic/v1/detail`：那个接口的 `module_stat`
 * 没有 `favorite`，但动态卡片本来就不展示收藏数。
 */
data class ArticleViewData(
    val id: String,
    val title: String,
    val paragraphs: List<ArticleParagraph>,
    val authorName: String = "",
    val authorMid: Long = 0,
    val publishTime: String = "",
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val favoriteCount: Int = 0,
    val liked: Boolean = false,
    val favorited: Boolean = false,
    val commentId: Long = 0L,
    val commentType: Long = 0L,
    val jumpUrl: String = "",
    val video: ArticleVideo? = null,
    /**
     * 充电专属等未解锁时的锁定面板，只有未充电时服务端才会下发；为空表示内容可看。
     */
    val blocked: DynamicItem.DynamicBlockedModule? = null
) {
    val displayJumpUrl: String
        get() = jumpUrl.toHttpsUrl().ifBlank {
            if (id.isNotBlank()) "https://www.bilibili.com/opus/$id" else ""
        }

    /** 正文完整内容（不做任何截断或与标题去重） */
    val bodyText: String
        get() = paragraphs
            .filter { it.text.isNotBlank() }
            .joinToString(separator = "\n") { it.text.trim() }

    companion object {
        fun fromDynamic(dynamic: DynamicItem): ArticleViewData {
            val draw = dynamic.draw
            val images = draw?.images.orEmpty()
                .ifEmpty {
                    dynamic.article?.covers.orEmpty()
                        .map { Picture(url = it, width = 0, height = 0, key = "") }
                }
            val text = listOf(
                draw?.text,
                dynamic.word?.text,
                dynamic.article?.text,
                dynamic.bodyText,
                dynamic.blocked?.hintMessage
            ).firstOrNull { !it.isNullOrBlank() }.orEmpty().trim()
            val paragraphs = buildDynamicParagraphs(text, images)

            return ArticleViewData(
                id = dynamic.id.orEmpty(),
                // opus 详情里的「{用户}的动态 - 哔哩哔哩」是自动生成的，不当作标题
                title = draw?.title.orEmpty()
                    .ifBlank { dynamic.article?.title.orEmpty() }
                    .trim()
                    .takeUnless { it.isAutoOpusTitle() }
                    .orEmpty(),
                paragraphs = paragraphs,
                authorName = dynamic.author.author,
                authorMid = dynamic.author.mid,
                publishTime = dynamic.author.pubTime,
                likeCount = dynamic.footer?.like ?: 0,
                commentCount = dynamic.footer?.comment ?: 0,
                favoriteCount = dynamic.footer?.favorite ?: 0,
                liked = dynamic.footer?.liked == true,
                favorited = dynamic.footer?.favorited == true,
                commentId = dynamic.commentId,
                commentType = dynamic.commentType,
                jumpUrl = dynamic.jumpUrl.orEmpty(),
                video = dynamic.video?.toArticleVideo()
            )
        }

        /**
         * 图文详情（`/web-dynamic/v1/opus/detail`）。
         *
         * 收藏数与「我已收藏」只在 `module_stat.favorite` 里，动态详情接口没有这个字段。
         */
        fun fromOpusDetail(data: OpusDetailData): ArticleViewData {
            val item = requireNotNull(data.item) { "图文详情缺失" }
            val modules = item.modules
            val author = modules.firstNotNullOfOrNull { it.author }
            val stat = modules.firstNotNullOfOrNull { it.stat }
            val content = modules.firstNotNullOfOrNull { it.content }
            // basic.title 是网页 <title>（「{用户}的动态 - 哔哩哔哩」），真实标题在 MODULE_TYPE_TITLE
            val moduleTitle = modules.firstNotNullOfOrNull {
                it.title?.text?.takeIf { title -> title.isNotBlank() }
            }
            // 纯图集帖的图片只在 MODULE_TYPE_TOP 的 album 里，paragraphs 只有文字。
            // display.type == 2 是视频（album 里放的是视频封面），视频本身由正文里的视频卡展示，
            // 封面不能再混进图片宫格 / 大图查看器。
            val albumPics = modules.firstNotNullOfOrNull { module ->
                module.top?.display?.takeIf { it.type != 2 }?.album?.pics
            }.orEmpty()
            val albumImages = albumPics.filter { it.url.isNotBlank() }.distinctBy { it.url }
            val albumImageUrls = albumImages.map { it.url }

            val paragraphs = buildList {
                // MODULE_TYPE_TOP 的图集排在 MODULE_TYPE_CONTENT 前面（与网页一致），自成图片组
                albumImages.forEach {
                    add(
                        ArticleParagraph(
                            imageUrl = it.url,
                            imageGroup = 0,
                            imageWidth = it.width,
                            imageHeight = it.height
                        )
                    )
                }
                // 组号 0 已被 TOP 图集占用
                var imageGroup = 1
                content?.paragraphs.orEmpty().forEach { paragraph ->
                    paragraph.text?.toPlainText()?.takeIf { it.isNotBlank() }
                        ?.let { add(ArticleParagraph(text = it)) }
                    // TOP 图集里已经展示过的图不再重复
                    val pics = paragraph.pic?.pics.orEmpty()
                        .filter { it.url.isNotBlank() && it.url !in albumImageUrls }
                    if (pics.isNotEmpty()) {
                        // 同一段落下发的多张图是一个图集，共用一个图片组
                        pics.forEach {
                            add(
                                ArticleParagraph(
                                    imageUrl = it.url,
                                    imageGroup = imageGroup,
                                    imageWidth = it.width,
                                    imageHeight = it.height
                                )
                            )
                        }
                        imageGroup++
                    }
                }
            }

            return ArticleViewData(
                id = item.id,
                title = (moduleTitle ?: item.basic.title).toOpusTitle(),
                paragraphs = paragraphs,
                authorName = author?.name.orEmpty(),
                authorMid = author?.mid ?: 0,
                publishTime = author?.pubTime.orEmpty(),
                likeCount = stat?.like?.count ?: 0,
                commentCount = stat?.comment?.count ?: 0,
                favoriteCount = stat?.favorite?.count ?: 0,
                liked = stat?.like?.status == true,
                favorited = stat?.favorite?.status == true,
                commentId = item.basic.commentId.toLongOrNull() ?: 0L,
                commentType = item.basic.commentType,
                video = content?.paragraphs.orEmpty()
                    .firstNotNullOfOrNull { it.linkCard?.card?.ugc }
                    ?.toArticleVideo(),
                blocked = modules.firstNotNullOfOrNull { it.blocked }
                    ?.let(DynamicItem.DynamicBlockedModule::fromOpusBlocked)
            )
        }
    }
}

/** 动态详情把图文里的图片压进正文时用的占位符（如 `...[图片]`） */
private const val DynamicImagePlaceholder = "[图片]"

/**
 * 把动态正文与图片还原成可混排的段落。
 *
 * 动态详情接口不提供图片在正文里的真实段落顺序，但正文会用 `[图片]` 占位符标出图片位置；
 * 按占位符把正文切开、把动态自带的图片依次填回对应位置，不额外请求 opus 详情也能图文混排。
 * 没有占位符（或接口没下发图片）时保持旧结构：正文一段 + 全部图片共用一个图片组。
 */
private fun buildDynamicParagraphs(text: String, images: List<Picture>): List<ArticleParagraph> {
    val pictures = images.filter { it.url.isNotBlank() }
    if (pictures.isEmpty()) {
        return if (text.isBlank()) emptyList() else listOf(ArticleParagraph(text = text))
    }
    val placeholderCount = text.split(DynamicImagePlaceholder).size - 1
    if (placeholderCount == 0) {
        return buildList {
            if (text.isNotBlank()) add(ArticleParagraph(text = text))
            // 动态的图片是同一个图集，共用一个图片组（详情页按宫格展示）
            pictures.forEach { add(it.toArticleParagraph(imageGroup = 0)) }
        }
    }

    val paragraphs = mutableListOf<ArticleParagraph>()
    var imageCursor = 0
    var imageGroup = 0
    var placeholderIndex = 0
    var textStart = 0
    var placeholderStart = text.indexOf(DynamicImagePlaceholder)
    while (placeholderStart >= 0) {
        val segment = text.substring(textStart, placeholderStart).trim()
        if (segment.isNotEmpty()) paragraphs += ArticleParagraph(text = segment)
        val remainingPlaceholders = placeholderCount - placeholderIndex - 1
        val remainingImages = pictures.size - imageCursor
        val take = when {
            remainingImages <= 0 -> 0
            // 图片比占位符多：前面的占位符各放一张，剩余图片归最后一个占位符（同一图集按宫格展示）
            remainingPlaceholders == 0 -> remainingImages
            else -> 1
        }
        repeat(take) { offset ->
            paragraphs += pictures[imageCursor + offset].toArticleParagraph(imageGroup = imageGroup)
        }
        if (take > 0) {
            imageCursor += take
            imageGroup++
        }
        placeholderIndex++
        textStart = placeholderStart + DynamicImagePlaceholder.length
        placeholderStart = text.indexOf(DynamicImagePlaceholder, textStart)
    }
    val tail = text.substring(textStart).trim()
    if (tail.isNotEmpty()) paragraphs += ArticleParagraph(text = tail)
    return paragraphs
}

private fun Picture.toArticleParagraph(imageGroup: Int) = ArticleParagraph(
    imageUrl = url,
    imageGroup = imageGroup,
    imageWidth = width,
    imageHeight = height
)

private fun OpusDetailText.toPlainText(): String = nodes.joinToString(separator = "") { node ->
    node.word?.words?.takeIf { it.isNotEmpty() }
        ?: node.rich?.text?.takeIf { it.isNotEmpty() }
        ?: node.rich?.origText.orEmpty()
}

/** 图文正文里的视频卡：`id_str` 是 avid，`jump_url` 是 BV 链接（取不到 id 时兜底） */
private fun OpusDetailUgc.toArticleVideo(): ArticleVideo? {
    val aid = id.toLongOrNull()?.takeIf { it > 0 }
        ?: extractArchiveId(jumpUrl)
        ?: return null
    return ArticleVideo(
        aid = aid,
        title = title,
        cover = cover,
        duration = duration,
        play = stat?.play.orEmpty(),
        danmaku = stat?.danmaku.orEmpty()
    )
}

data class ArticleParagraph(
    val text: String = "",
    val imageUrl: String? = null,
    /**
     * 图片所属的图片组。
     *
     * 同一次下发的多张图（图文里同一段落的图集、图集帖的图片、动态的一个图集）共用一个组，
     * 详情页把它们排成宫格的缩略图；不同组或没有组信息（null）的图片各自独立按原图比例展示。
     */
    val imageGroup: Int? = null,
    /** 原图宽（像素），0 表示接口没给：版面按内容区宽度展示 */
    val imageWidth: Int = 0,
    /** 原图高（像素），0 表示接口没给 */
    val imageHeight: Int = 0
)

data class ArticleVideo(
    val aid: Long,
    val bvid: String? = null,
    val title: String = "",
    val cover: String = "",
    val duration: String = "",
    val play: String = "",
    val danmaku: String = ""
)

fun DynamicItem.DynamicVideoModule.toArticleVideo() = ArticleVideo(
    aid = aid,
    bvid = bvid,
    title = title,
    cover = cover,
    duration = duration,
    play = play,
    danmaku = danmaku
)

/**
 * 把转发动态引用的原动态转成可内嵌的内容。
 *
 * 没有可展示内容（标题、正文、图片、视频全空）时返回 null。
 */
fun DynamicItem.toQuotedArticle(): ArticleViewData? {
    val article = ArticleViewData.fromDynamic(this)
    val hasContent = article.title.isNotBlank() ||
        article.bodyText.isNotBlank() ||
        article.paragraphs.any { it.imageUrl != null } ||
        article.video != null
    return article.takeIf { hasContent }
}

private fun String.isAutoOpusTitle(): Boolean {
    val title = trim()
    return title.isEmpty() ||
        title.endsWith("的动态") ||
        title.endsWith("的动态 - 哔哩哔哩")
}

/**
 * opus 详情的标题。
 *
 * `basic.title` 是网页 `<title>`：有标题时是「{标题} - 哔哩哔哩」，没有独立标题时是
 * 「{用户}的动态 - 哔哩哔哩」，后者不能当标题展示。
 */
private fun String.toOpusTitle(): String =
    removeSuffix(" - 哔哩哔哩").trim().takeUnless { it.isAutoOpusTitle() }.orEmpty()
