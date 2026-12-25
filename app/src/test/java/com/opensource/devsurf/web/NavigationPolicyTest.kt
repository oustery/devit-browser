package com.opensource.devsurf.web

import com.opensource.devsurf.core.WebViewUrlResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationPolicyTest {
    @Test fun rendererRetriesOncePerTabWithinWindow() {
        val recovery = RendererRecovery(10_000)
        assertTrue(recovery.shouldRetry("a", 100))
        assertFalse(recovery.shouldRetry("a", 200))
        assertTrue(recovery.shouldRetry("b", 200))
        assertTrue(recovery.shouldRetry("a", 10_200))
    }

    @Test fun manualRetryAndSuccessfulNavigationResetRecovery() {
        val recovery = RendererRecovery(10_000)
        assertTrue(recovery.shouldRetry("a", 100))
        assertFalse(recovery.shouldRetry("a", 200))
        recovery.clear("a")
        assertTrue(recovery.shouldRetry("a", 300))
    }

    @Test fun mainRedirectsAndCacheResponsesAreLeftToChromium() {
        for (status in listOf(204, 205, 300, 301, 302, 303, 304, 307, 308)) {
            assertTrue("$status", WebResponsePolicy.useNativeResponse(status, true))
            assertFalse("$status", WebResponsePolicy.useNativeResponse(status, false))
        }
        for (status in listOf(200, 206, 400, 404, 500)) assertFalse("$status", WebResponsePolicy.useNativeResponse(status, true))
    }

    @Test fun syntheticResponsesRemoveUnsafeHeadersWithoutLosingSiteHeaders() {
        val headers = linkedMapOf("Content-Type" to "text/html", "Content-Length" to "100", "ETag" to "abc", "Set-Cookie" to "session=1; HttpOnly", "set-cookie2" to "legacy=1", "Transfer-Encoding" to "chunked", "X-Site" to "yes")
        val unchanged = WebResponsePolicy.webHeaders(headers)
        assertEquals("100", unchanged["Content-Length"])
        assertEquals("yes", unchanged["X-Site"])
        assertFalse(unchanged.containsKey("Set-Cookie"))
        assertFalse(unchanged.containsKey("set-cookie2"))
        assertFalse(unchanged.containsKey("Transfer-Encoding"))
        val rewritten = WebResponsePolicy.webHeaders(headers, rewritten = true)
        assertFalse(rewritten.containsKey("Content-Length"))
        assertFalse(rewritten.containsKey("ETag"))
        assertEquals("text/html", rewritten["Content-Type"])
        assertEquals("100", headers["Content-Length"])
    }

    @Test fun fallbackStatusMessagesAreNeverBlank() {
        assertEquals("Custom", WebResponsePolicy.reason(200, "Custom"))
        assertEquals("Not Found", WebResponsePolicy.reason(404, ""))
        assertEquals("HTTP 599", WebResponsePolicy.reason(599, ""))
    }

    @Test fun clipboardOnlyOffersSingleHttpLinks() {
        assertEquals("https://www.instagram.com/share/example", WebViewUrlResolver.clipboardUrl(" https://www.instagram.com/share/example "))
        assertEquals("https://www.example.com", WebViewUrlResolver.clipboardUrl("www.example.com"))
        assertEquals("http://example.com/path?q=1", WebViewUrlResolver.clipboardUrl("http://example.com/path?q=1"))
        assertNull(WebViewUrlResolver.clipboardUrl("javascript:alert(1)"))
        assertNull(WebViewUrlResolver.clipboardUrl("file:///android_asset/home.html"))
        assertNull(WebViewUrlResolver.clipboardUrl("https://example.com\nother"))
        assertNull(WebViewUrlResolver.clipboardUrl("ordinary text"))
    }
}
