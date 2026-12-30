package io.github.denis201git.tgspyglass.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlValidationTest {

    @Test
    fun externalLinksAllowOnlySafeSchemes() {
        assertTrue(isAllowedExternalUrl("https://t.me/durov"))
        assertTrue(isAllowedExternalUrl("http://example.com/path"))
        assertTrue(isAllowedExternalUrl("tg://resolve?domain=durov"))
        assertTrue(isAllowedExternalUrl("mailto:test@example.com"))
        assertTrue(isAllowedExternalUrl("//cdn.example.com/file.jpg"))

        assertFalse(isAllowedExternalUrl(""))
        assertFalse(isAllowedExternalUrl("javascript:alert(1)"))
        assertFalse(isAllowedExternalUrl("intent://scan/#Intent;scheme=zxing;end"))
        assertFalse(isAllowedExternalUrl("file:///data/data/test"))
        assertFalse(isAllowedExternalUrl("content://com.example.provider/secret"))
        assertFalse(isAllowedExternalUrl("durov"))
    }

    @Test
    fun mediaDownloadsAllowOnlyHttpAndHttpsWithHost() {
        assertTrue(isHttpMediaUrl("https://cdn.example.com/a.jpg"))
        assertTrue(isHttpMediaUrl("http://cdn.example.com/video.mp4"))
        assertTrue(isHttpMediaUrl("  https://cdn.example.com/a.jpg  "))

        assertFalse(isHttpMediaUrl(""))
        assertFalse(isHttpMediaUrl("file:///etc/passwd"))
        assertFalse(isHttpMediaUrl("content://com.example/a.jpg"))
        assertFalse(isHttpMediaUrl("javascript:alert(1)"))
        assertFalse(isHttpMediaUrl("https://"))
        assertFalse(isHttpMediaUrl("/relative/path.jpg"))
    }
}
