package dev.aaa1115910.bv.tv.manager

import dev.aaa1115910.biliapi.entity.user.DynamicItem
import dev.aaa1115910.biliapi.entity.user.DynamicType
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DynamicUserActionManagerTest {
    private fun dynamic(
        id: String? = "126188518503022600",
        type: DynamicType,
        blocked: DynamicItem.DynamicBlockedModule? = null
    ) = DynamicItem(
        id = id,
        type = type,
        author = DynamicItem.DynamicAuthorModule("up", "avatar", 1, "1澶╁墠", ""),
        blocked = blocked
    )

    @Test
    fun `draw dynamic can be favorited`() {
        assertTrue(DynamicUserActionManager.isOpus(dynamic(type = DynamicType.Draw)))
    }

    @Test
    fun `blocked draw dynamic has no favorite`() {
        val blocked = DynamicItem.DynamicBlockedModule(
            title = "鍏呯數涓撳睘",
            hintMessage = "",
            iconUrl = ""
        )
        assertFalse(
            DynamicUserActionManager.isOpus(
                dynamic(type = DynamicType.Draw, blocked = blocked)
            )
        )
    }

    @Test
    fun `non opus id cannot be favorited`() {
        assertFalse(
            DynamicUserActionManager.isOpus(
                dynamic(id = "dyn-id-not-a-number", type = DynamicType.Draw)
            )
        )
    }

    @Test
    fun `opus article dynamic can be favorited`() {
        val item = dynamic(type = DynamicType.Article).apply {
            draw = DynamicItem.DynamicDrawModule(title = "标题", text = "正文", images = emptyList())
        }

        assertTrue(DynamicUserActionManager.isOpus(item))
    }

    @Test
    fun `only opus dynamics are favoritable`() {
        assertFalse(DynamicUserActionManager.isOpus(dynamic(type = DynamicType.Forward)))
        assertFalse(DynamicUserActionManager.isOpus(dynamic(type = DynamicType.Article)))
        assertFalse(DynamicUserActionManager.isOpus(dynamic(type = DynamicType.Word)))
    }
}

