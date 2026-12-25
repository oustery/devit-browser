package com.opensource.devsurf.core

import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.Locale

object BrowserConstants {
    const val HOME = "file:///android_asset/home.html"
    const val MAX_BODY_BYTES = 200_000
    const val MAX_BODY_CHARS = 200_000
    const val LARGE_HTML = 2_000_000
    const val EDITOR_LIMIT = 2 * 1024 * 1024
    val schemes = setOf("http", "https", "file", "content", "data", "about", "javascript")
}

object WebViewUrlResolver {
    private val google = Regex("(^|\\.)google\\.[^/]+$")
    private val embedded = Regex("https?://[^\\s\"'<>\\x00-\\x1f]+", RegexOption.IGNORE_CASE)
    fun isHome(url: String) = url == BrowserConstants.HOME || url == "about:blank" || url.isBlank()
    fun normalize(input: String, search: (String) -> String): String {
        val s = input.trim(); if (s.isEmpty()) return BrowserConstants.HOME
        if (s.equals("home", true) || s.equals("devsurf:home", true)) return BrowserConstants.HOME
        if (s.startsWith("http://", true) || s.startsWith("https://", true) || s.startsWith("file://", true) || s.startsWith("content://", true) || s.startsWith("data:", true) || s.startsWith("about:", true) || s.startsWith("javascript:", true)) return s
        if (s.contains("://")) return s
        if (s.contains(' ') || (!s.contains('.') && !s.contains(':'))) return search(s)
        return "https://$s"
    }
    fun host(url: String): String = runCatching { URI(url).host?.lowercase(Locale.ROOT) ?: "" }.getOrDefault("")
    fun clipboardUrl(value: String?): String? {
        val text = value?.trim()?.takeIf { it.isNotEmpty() && it.none(Char::isWhitespace) } ?: return null
        val candidate = if (text.startsWith("www.", true)) "https://$text" else text
        val uri = runCatching { URI(candidate) }.getOrNull() ?: return null
        return if (uri.scheme.equals("http", true) || uri.scheme.equals("https", true)) candidate.takeIf { !uri.host.isNullOrBlank() } else null
    }
    fun origin(url: String): String = runCatching { val u = URI(url); if (u.host.isNullOrBlank()) "" else "${u.scheme}://${u.host}${if (u.port > 0 && u.port != (if (u.scheme == "https") 443 else 80)) ":${u.port}" else ""}" }.getOrDefault("")
    fun resolveDisplayUrl(url: String): String = extractFinalUrl(url) ?: url
    fun extractFinalUrl(url: String): String? {
        val u = runCatching { URI(url) }.getOrNull() ?: return null; val h = u.host?.lowercase(Locale.ROOT) ?: return null; val p = u.path ?: ""; val params = query(u.rawQuery ?: "")
        val key = when {
            google.containsMatchIn(h) && p == "/url" -> listOf("url", "q", "u")
            google.containsMatchIn(h) && p == "/imgres" -> listOf("imgurl", "url", "q")
            google.containsMatchIn(h) && p == "/goto" -> listOf("url", "u", "q")
            h.endsWith("bing.com") && (p == "/ck/a" || p == "/aclick") -> listOf("u", "url")
            h.endsWith("duckduckgo.com") && p.startsWith("/l/") -> listOf("uddg", "url")
            (h.endsWith("facebook.com") || h.endsWith("fb.com")) && p == "/l.php" -> listOf("u", "url")
            (h.endsWith("youtube.com") || h.endsWith("youtu.be")) && (p == "/redirect" || p == "/watch") -> listOf("q", "url")
            else -> emptyList()
        }
        if (key.isEmpty()) return null
        for (k in key) { val raw = params[k] ?: continue; val decoded = decode(raw); val direct = valid(decoded); if (direct != null) return direct; if (h.endsWith("google.com") && p == "/goto") { val blob = decodeBase64(decoded) ?: continue; val found = embedded.find(blob)?.value; val clean = found?.trimEnd('.', ',', ')', ']', '}'); if (clean != null && valid(clean) != null) return clean }; if (h.endsWith("bing.com")) { val b = decodeBase64(decoded.removePrefix("a1")); if (b != null && valid(b) != null) return b } }
        return null
    }
    fun needsCanonicalLookup(url: String): Boolean { val u = runCatching { URI(url) }.getOrNull() ?: return false; val h = u.host?.lowercase(Locale.ROOT) ?: return false; val p = u.path ?: ""; return (google.containsMatchIn(h) && p.startsWith("/goto")) || (isRedirect(url) && extractFinalUrl(url) == null) }
    fun isRedirect(url: String): Boolean { val u = runCatching { URI(url) }.getOrNull() ?: return false; val h = u.host?.lowercase(Locale.ROOT) ?: return false; val p = u.path ?: ""; return (google.containsMatchIn(h) && p in setOf("/url", "/goto", "/imgres")) || (h.endsWith("bing.com") && p in setOf("/ck/a", "/aclick")) || (h.endsWith("duckduckgo.com") && p.startsWith("/l/")) || ((h.endsWith("facebook.com") || h.endsWith("fb.com")) && p == "/l.php") || ((h.endsWith("youtube.com") || h.endsWith("youtu.be")) && p == "/redirect") }
    fun query(raw: String): Map<String, String> = raw.split('&').mapNotNull { if (it.isBlank()) null else it.substringBefore('=') to it.substringAfter('=', "") }.toMap()
    fun decode(value: String): String = runCatching { URLDecoder.decode(value, StandardCharsets.UTF_8.name()) }.getOrDefault(value)
    fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")
    fun decodeBase64(value: String): String? = runCatching { String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8) }.getOrNull()
    private fun valid(value: String): String? = if (value.startsWith("http://", true) || value.startsWith("https://", true)) value else null
}
