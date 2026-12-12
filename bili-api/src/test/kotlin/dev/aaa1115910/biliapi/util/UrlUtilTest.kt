package dev.aaa1115910.biliapi.util

import kotlin.test.Test
import kotlin.test.assertEquals

class UrlUtilTest {
    @Test
    fun `protocol relative url gets https scheme`() {
        assertEquals(
            "https://www.bilibili.com/opus/1262969506060304391",
            "//www.bilibili.com/opus/1262969506060304391".toHttpsUrl()
        )
    }

    @Test
    fun `url without scheme gets https scheme`() {
        assertEquals(
            "https://www.bilibili.com/opus/1262969506060304391",
            "www.bilibili.com/opus/1262969506060304391".toHttpsUrl()
        )
    }

    @Test
    fun `absolute url and blank stay unchanged`() {
        assertEquals(
            "https://www.bilibili.com/video/BV1xx411c7mD",
            "https://www.bilibili.com/video/BV1xx411c7mD".toHttpsUrl()
        )
        assertEquals("http://example.com/a", "http://example.com/a".toHttpsUrl())
        assertEquals("", "".toHttpsUrl())
    }
}
