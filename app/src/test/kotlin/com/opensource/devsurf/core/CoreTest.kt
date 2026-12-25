package com.opensource.devsurf.core

import org.junit.Assert.*
import org.junit.Test

class CoreTest {
    @Test fun resolvesRedirectsAndGoogleResults() {
        assertEquals("https://target.test/path?a=1", WebViewUrlResolver.extractFinalUrl("https://www.google.com/url?q=https%3A%2F%2Ftarget.test%2Fpath%3Fa%3D1&sa=t"))
        assertEquals("https://target.test/", WebViewUrlResolver.extractFinalUrl("https://www.google.com/imgres?imgurl=https%3A%2F%2Ftarget.test%2F"))
        assertEquals("https://target.test/", WebViewUrlResolver.extractFinalUrl("https://duckduckgo.com/l/?uddg=https%3A%2F%2Ftarget.test%2F"))
        assertNull(WebViewUrlResolver.extractFinalUrl("https://www.google.com/search?q=test"))
        assertTrue(WebViewUrlResolver.needsCanonicalLookup("https://www.google.com/goto/opaque"))
        assertEquals("https://target.test/", WebViewUrlResolver.extractFinalUrl("https://www.google.com/goto?url=https%3A%2F%2Ftarget.test%2F"))
        val encoded = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString("prefix https://target.test/ suffix".toByteArray())
        assertEquals("https://target.test/", WebViewUrlResolver.extractFinalUrl("https://www.google.com/goto?u=$encoded"))
    }
    @Test fun normalizesAddressAndOrigin() {
        assertEquals("https://example.test", WebViewUrlResolver.normalize("example.test") { "search:$it" })
        assertEquals("search:two words", WebViewUrlResolver.normalize("two words") { "search:$it" })
        assertEquals(BrowserConstants.HOME, WebViewUrlResolver.normalize("home") { "search:$it" })
        assertEquals("https://example.test", WebViewUrlResolver.origin("https://example.test:443/path"))
        assertEquals("https://example.test:8443", WebViewUrlResolver.origin("https://example.test:8443/path"))
    }
    @Test fun uaPresetsAndConstructor() {
        assertEquals(19, UserAgent.presets("current").size)
        assertEquals("current", UserAgent.presets("current").first().second)
        assertTrue(UserAgent.construct("Chrome", "phone", "Android").contains("Android"))
        assertTrue(UserAgent.construct("Chrome", "phone", "Android").contains("Mobile"))
        assertTrue(UserAgent.construct("Firefox", "desktop", "Windows").contains("Firefox"))
        assertTrue(UserAgent.construct("Safari", "tablet", "iOS").contains("iPad"))
    }
    @Test fun curlParseAndRoundTrip() {
        val input = "curl -X POST 'https://example.test/api?q=1' -H 'Content-Type: application/json' --data-raw '{\"key\":\"value\"}'"
        val request = CurlCodec.parse(input)
        assertEquals("POST", request.method)
        assertEquals("https://example.test/api?q=1", request.url)
        assertEquals("application/json", request.headers["Content-Type"])
        assertEquals("{\"key\":\"value\"}", request.body)
        assertEquals(request, CurlCodec.parse(CurlCodec.toCurl(request)))
        assertEquals("HEAD", CurlCodec.parse("curl -I https://example.test").method)
        val authenticated = ApiRequest("GET", "https://example.test/api#fragment", params = mapOf("q" to "two words"), auth = "Bearer token")
        val exported = CurlCodec.toCurl(authenticated)
        assertTrue(exported.contains("q=two+words")); assertTrue(exported.contains("Authorization: Bearer token")); assertTrue(exported.indexOf("?q=") < exported.indexOf("#fragment"))
        assertEquals("Bearer token", CurlCodec.parse(exported).auth)
        assertEquals("session=abc", CurlCodec.parse("curl -b 'session=abc' https://example.test").headers["Cookie"])
    }
    @Test fun harIncludesBodiesOnlyWhenRequestedAndRedactsSecrets() {
        val request = NetworkRequest(1, 0, "https://example.test/?q=a", reqHeaders = mapOf("Authorization" to "Bearer secret", "Cookie" to "session=abc"), respBody = "body")
        val without = Json.obj(HarExporter.generate(listOf(request)))
        val log = without["log"] as Map<*, *>
        assertEquals("1.2", log["version"])
        assertFalse(HarExporter.generate(listOf(request)).contains("Bearer secret"))
        assertFalse(HarExporter.generate(listOf(request)).contains("\"text\":\"body\""))
        val with = HarExporter.generate(listOf(request), includeBodies = true, includeSecrets = true, redact = true)
        assertTrue(with.contains("[REDACTED]"))
        assertTrue(with.contains("body"))
        assertFalse(with.contains("Bearer secret"))
        assertEquals(listOf(mapOf("name" to "q", "value" to "a")), HarExporter.query("https://example.test/?q=a"))
    }
    @Test fun parsesAndSerializesCookieAttributes() {
        val cookie = CookieCodec.parse("session=abc; Path=/app; Domain=.example.test; Secure; HttpOnly; SameSite=Lax")
        assertEquals("session", cookie.name)
        assertEquals("abc", cookie.value)
        assertEquals(".example.test", cookie.domain)
        assertEquals("/app", cookie.path)
        assertTrue(cookie.secure)
        assertTrue(cookie.httpOnly)
        assertFalse(cookie.hostOnly)
        assertTrue(CookieCodec.serialize(cookie).contains("; Secure"))
        assertTrue(CookieCodec.parse("one=1").hostOnly)
        assertNotNull(CookieCodec.parse("one=1; Max-Age=60").expires)
    }
    @Test fun globAndJsonAreDeterministic() {
        assertTrue(GlobMatcher.matches("https://*.test/api/*", "https://a.test/api/v1"))
        assertFalse(GlobMatcher.matches("https://*.test/api/*", "https://a.test/other"))
        assertEquals(mapOf("x" to "one\ntwo"), Json.obj(Json.stringify(mapOf("x" to "one\ntwo"))))
    }
}
