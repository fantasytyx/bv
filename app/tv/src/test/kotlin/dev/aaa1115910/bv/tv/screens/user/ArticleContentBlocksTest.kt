package dev.aaa1115910.bv.tv.screens.user

import dev.aaa1115910.biliapi.entity.user.ArticleParagraph
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArticleContentBlocksTest {
    private fun text(value: String) = ArticleParagraph(text = value)
    private fun image(url: String, group: Int? = null) =
        ArticleParagraph(imageUrl = url, imageGroup = group)

    @Test
    fun `text and images keep the paragraph order`() {
        val blocks = buildDetailContentBlocks(
            listOf(
                text("第一段"),
                image("https://example.com/1.jpg"),
                text("第二段"),
                image("https://example.com/2.jpg")
            )
        )

        assertEquals(
            listOf(
                DetailContentBlock.Text("第一段"),
                DetailContentBlock.Images(startIndex = 0, count = 1),
                DetailContentBlock.Text("第二段"),
                DetailContentBlock.Images(startIndex = 1, count = 1)
            ),
            blocks
        )
    }

    @Test
    fun `images from one paragraph form a gallery block`() {
        val blocks = buildDetailContentBlocks(
            listOf(image("a", group = 0), image("b", group = 0), image("c", group = 0))
        )

        assertEquals(listOf(DetailContentBlock.Images(startIndex = 0, count = 3)), blocks)
    }

    @Test
    fun `images from different paragraphs stay in their own blocks`() {
        // 作者一段一张图的排版：套宫格会把长截图裁成方块
        val blocks = buildDetailContentBlocks(listOf(image("a"), image("b"), image("c")))

        assertEquals(
            listOf(
                DetailContentBlock.Images(startIndex = 0, count = 1),
                DetailContentBlock.Images(startIndex = 1, count = 1),
                DetailContentBlock.Images(startIndex = 2, count = 1)
            ),
            blocks
        )
    }

    @Test
    fun `different image groups are not merged`() {
        val blocks = buildDetailContentBlocks(
            listOf(image("a", group = 0), image("b", group = 0), image("c", group = 1))
        )

        assertEquals(
            listOf(
                DetailContentBlock.Images(startIndex = 0, count = 2),
                DetailContentBlock.Images(startIndex = 2, count = 1)
            ),
            blocks
        )
    }

    @Test
    fun `text above and below an image block stays separate`() {
        val blocks = buildDetailContentBlocks(
            listOf(
                text("前"),
                image("a", group = 0),
                image("b", group = 0),
                text("后"),
                image("c", group = 1),
                image("d", group = 1)
            )
        )

        assertEquals(
            listOf(
                DetailContentBlock.Text("前"),
                DetailContentBlock.Images(startIndex = 0, count = 2),
                DetailContentBlock.Text("后"),
                DetailContentBlock.Images(startIndex = 2, count = 2)
            ),
            blocks
        )
    }

    @Test
    fun `consecutive text paragraphs merge into one block`() {
        val blocks = buildDetailContentBlocks(listOf(text("第一行"), text("第二行"), image("a")))

        assertEquals(DetailContentBlock.Text("第一行\n第二行"), blocks.first())
        assertEquals(DetailContentBlock.Images(startIndex = 0, count = 1), blocks.last())
    }

    @Test
    fun `image indices match the flat image list`() {
        val paragraphs = listOf(
            text("开头"),
            image("a"),
            text("中间"),
            image("b", group = 1),
            image("c", group = 1),
            text("结尾"),
            image("d")
        )
        val flatImages = paragraphs.mapNotNull { it.imageUrl }

        val referenced = buildDetailContentBlocks(paragraphs)
            .filterIsInstance<DetailContentBlock.Images>()
            .flatMap { block -> (block.startIndex..block.lastIndex).toList() }

        assertEquals(flatImages.indices.toList(), referenced)
        assertEquals(flatImages.size, referenced.size)
    }

    @Test
    fun `blank paragraphs do not break image grouping`() {
        val blocks = buildDetailContentBlocks(
            listOf(text("  "), image("a", group = 0), ArticleParagraph(), image("b", group = 0))
        )

        assertEquals(listOf(DetailContentBlock.Images(startIndex = 0, count = 2)), blocks)
    }

    @Test
    fun `paragraph with text and image renders text first`() {
        val blocks = buildDetailContentBlocks(
            listOf(ArticleParagraph(text = "说明", imageUrl = "a"))
        )

        assertEquals(
            listOf(
                DetailContentBlock.Text("说明"),
                DetailContentBlock.Images(startIndex = 0, count = 1)
            ),
            blocks
        )
    }

    @Test
    fun `blank image urls are ignored`() {
        val blocks = buildDetailContentBlocks(listOf(image(""), text("正文")))

        assertEquals(listOf(DetailContentBlock.Text("正文")), blocks)
        assertTrue(buildDetailContentBlocks(emptyList()).isEmpty())
    }
}
