package com.opensource.devsurf.adfilter

import org.junit.Assert.*
import org.junit.Test

class FilterParserTest {
    @Test fun networkRules() {
        val cases = listOf(
            "||example.com^" to ("https://example.com/x" to true),
            "||example.com^" to ("https://sub.example.com/x" to true),
            "||example.com^" to ("https://example.com:443/x" to true),
            "||example.com^" to ("https://notexample.com/x" to false),
            "|https://a.test/" to ("https://a.test/x" to true),
            "/banner/*" to ("https://a.test/banner/x.png" to true),
            "tracker^" to ("https://a.test/tracker?x=1" to true),
            "end|" to ("https://a.test/end" to true),
            "end|" to ("https://a.test/end/x" to false)
        )
        for ((rule, pair) in cases) { val parsed = FilterParser.parse(rule); assertTrue(parsed.warnings.toString(), parsed.warnings.isEmpty()); assertEquals(rule, pair.second, parsed.rules.single().matches(pair.first, "https://a.test/", RequestType.IMAGE)) }
    }
    @Test fun exceptionsAndOptions() {
        val r = FilterParser.parse("||ads.test^\n@@||ads.test^\$image\n||other.test^\$third-party").rules
        assertTrue(r[0].matches("https://ads.test/a", "https://site.test", RequestType.IMAGE))
        assertTrue(r[1].exception); assertFalse(r[2].matches("https://other.test/a", "https://other.test/", RequestType.IMAGE)); assertTrue(r[2].matches("https://other.test/a", "https://site.test/", RequestType.IMAGE))
    }
    @Test fun domainsAndInvalidLines() {
        val p = FilterParser.parse("||ads.test^\$domain=example.com,~sub.example.com\ninvalid\$unknown\n##.banner\n#?#div:has-text(foo)")
        assertEquals(1, p.warnings.size); assertEquals(2, p.rules.size); assertTrue(p.rules[0].domainApplies("https://example.com")); assertFalse(p.rules[0].domainApplies("https://sub.example.com"))
    }
    @Test fun cosmeticAndScriptlets() {
        val p = FilterParser.parse("example.com##.ad\nexample.com#@#.keep\nexample.com##+js(setConstant, foo, true)")
        assertEquals(3, p.rules.size); assertEquals(".ad", p.rules[0].selector); assertTrue(p.rules[1].exception); assertEquals("setConstant", p.rules[2].scriptlet?.name)
    }
    @Test fun customToggleDoesNotDisableSubscriptions() {
        val metadata = mutableMapOf<String, String>()
        val context = object : FilterContext {
            override val filesDir = java.io.File(System.getProperty("java.io.tmpdir"))
            override fun readMetadata(key: String) = metadata[key]
            override fun writeMetadata(key: String, value: String) { metadata[key] = value }
            override fun enqueueDownload(id: String, url: String) = Unit
        }
        val filter = AdFilter(context)
        try {
            filter.setSubscriptions(listOf("||subscription.test^"))
            filter.setCustom("||custom.test^\nexample.com##.ad\nexample.com##+js(setConstant, foo, true)")
            filter.setCustomEnabled(true)
            assertTrue(filter.shouldBlock("https://custom.test/a", "https://example.com"))
            assertEquals(listOf(".ad"), filter.selectors("https://example.com"))
            assertEquals(1, filter.scriptlets("https://example.com").size)
            filter.setCustomEnabled(false)
            assertFalse(filter.shouldBlock("https://custom.test/a", "https://example.com"))
            assertTrue(filter.shouldBlock("https://subscription.test/a", "https://example.com"))
            assertTrue(filter.selectors("https://example.com").isEmpty())
            assertTrue(filter.scriptlets("https://example.com").isEmpty())
        } finally { filter.setCustom(""); filter.setSubscriptions(emptyList()); filter.setCustomEnabled(true) }
    }
}
