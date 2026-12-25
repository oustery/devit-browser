package com.opensource.devsurf.core

import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.Base64

/** Pure request model, also used by Network Lab import and API history. */
data class ApiRequest(val method: String = "GET", val url: String = "", val headers: Map<String, String> = emptyMap(), val body: String? = null, val params: Map<String, String> = emptyMap(), val auth: String? = null, val bodyType: String = "none", val file: String? = null)
data class NetworkRequest(val id: Long, val timestamp: Long = System.currentTimeMillis(), val url: String, val method: String = "GET", val status: Int = 0, val statusText: String = "", val type: String = "other", val initiator: String = "webview", val size: Long = 0, val duration: Long = 0, val reqHeaders: Map<String, String> = emptyMap(), val respHeaders: Map<String, String> = emptyMap(), val reqBody: String? = null, val respBody: String? = null, val respBodyBase64: Boolean = false, val truncated: Boolean = false, val fromCache: Boolean = false, val failed: Boolean = false, val errorMessage: String? = null, val tab: String = "", val ws: Boolean = false)

object CurlCodec {
    fun parse(command: String): ApiRequest {
        val tokens = tokenize(command.trim().removePrefix("$").trim()); if (tokens.isEmpty() || !tokens.first().substringAfterLast('/').equals("curl", true)) throw IllegalArgumentException("Not a cURL command")
        var method: String? = null; var url = ""; val headers = linkedMapOf<String, String>(); val data = mutableListOf<String>(); var auth: String? = null; var i = 1
        while (i < tokens.size) { val t = tokens[i]; when {
            t == "-X" || t == "--request" -> method = tokens.getOrNull(++i)
            t.startsWith("-X") && t.length > 2 -> method = t.drop(2)
            t == "-H" || t == "--header" -> { val v = tokens.getOrNull(++i) ?: ""; val k = v.substringBefore(':').trim(); if (k.isNotBlank()) headers[k] = v.substringAfter(':').trim() }
            t.startsWith("-H") && t.length > 2 -> { val v = t.drop(2); headers[v.substringBefore(':').trim()] = v.substringAfter(':').trim() }
            t == "-d" || t == "--data" || t == "--data-raw" || t == "--data-binary" || t == "--data-urlencode" -> { data += tokens.getOrNull(++i) ?: ""; if (method == null) method = "POST" }
            t == "-u" || t == "--user" -> auth = tokens.getOrNull(++i)
            t == "-b" || t == "--cookie" -> headers["Cookie"] = tokens.getOrNull(++i) ?: ""
            t == "-A" || t == "--user-agent" -> headers["User-Agent"] = tokens.getOrNull(++i) ?: ""
            t == "-e" || t == "--referer" -> headers["Referer"] = tokens.getOrNull(++i) ?: ""
            t == "--url" -> url = tokens.getOrNull(++i) ?: ""
            t == "-I" || t == "--head" -> method = "HEAD"
            t == "-G" || t == "--get" -> method = "GET"
            t == "--compressed" || t == "-L" || t == "--location" || t == "-s" || t == "--silent" || t == "-k" || t == "--insecure" -> Unit
            t.startsWith("http://", true) || t.startsWith("https://", true) -> url = t
            t.startsWith("--") || t.startsWith('-') -> Unit
            else -> if (url.isBlank()) url = t
        }; i++ }
        if (url.isBlank()) throw IllegalArgumentException("URL missing")
        if (auth != null) headers["Authorization"] = "Basic " + Base64.getEncoder().encodeToString(auth.toByteArray(StandardCharsets.UTF_8))
        val body = if (data.isEmpty()) null else data.joinToString("&")
        val authorization = headers.entries.firstOrNull { it.key.equals("Authorization", true) }?.value?.takeIf { it.startsWith("Basic ", true) || it.startsWith("Bearer ", true) }
        return ApiRequest(method?.uppercase() ?: "GET", url, headers, body, auth = authorization, bodyType = if (body == null) "none" else "raw")
    }
    fun toCurl(request: ApiRequest): String {
        val fragment = request.url.substringAfter('#', ""); val base = request.url.substringBefore('#')
        val query = request.params.filter { it.key.isNotBlank() }.entries.joinToString("&") { (k, v) -> java.net.URLEncoder.encode(k, "UTF-8") + "=" + java.net.URLEncoder.encode(v, "UTF-8") }
        val target = base + (if (query.isBlank()) "" else (if ('?' in base) "&" else "?") + query) + (if ('#' in request.url) "#$fragment" else "")
        val parts = mutableListOf("curl", "-X", shell(request.method), shell(target))
        for ((k,v) in request.headers) parts += listOf("-H", shell("$k: $v"))
        if (!request.auth.isNullOrBlank() && request.headers.keys.none { it.equals("Authorization", true) }) parts += listOf("-H", shell("Authorization: ${request.auth}"))
        if (request.bodyType == "file" && !request.file.isNullOrBlank()) parts += listOf("--data-binary", shell("@${request.file}")) else if (!request.body.isNullOrEmpty()) parts += listOf("--data-raw", shell(request.body))
        return parts.joinToString(" ")
    }
    private fun shell(value: String) = "'" + value.replace("'", "'\\''") + "'"
    private fun tokenize(input: String): List<String> { val out = mutableListOf<String>(); val b = StringBuilder(); var quote: Char? = null; var escape = false; var i = 0; while (i < input.length) { val c = input[i++]; if (escape) { if (c != '\n') b.append(c); escape = false; continue }; if (c == '\\') { escape = true; continue }; if (quote != null) { if (c == quote) quote = null else b.append(c); continue }; if (c == '\'' || c == '"') { quote = c; continue }; if (c.isWhitespace()) { if (b.isNotEmpty()) { out += b.toString(); b.clear() } } else b.append(c) }; if (escape) b.append('\\'); if (b.isNotEmpty()) out += b.toString(); return out }
}

object HarExporter {
    fun generate(requests: List<NetworkRequest>, includeBodies: Boolean = false, includeSecrets: Boolean = false, redact: Boolean = true, knownCredentials: Set<String> = emptySet()): String {
        fun headers(map: Map<String, String>): List<Map<String, String>> = map.filter { includeSecrets || (!it.key.equals("Cookie", true) && !it.key.equals("Authorization", true) && !it.key.equals("Set-Cookie", true)) }.map { (k,v) -> mapOf("name" to k, "value" to if (redact && (k.equals("Authorization", true) || k.equals("Cookie", true) || k.equals("Set-Cookie", true) || knownCredentials.any { s -> s.isNotBlank() && v.contains(s) })) "[REDACTED]" else v) }
        val entries = requests.map { r ->
            val req = linkedMapOf<String, Any?>("method" to r.method, "url" to r.url, "httpVersion" to "HTTP/1.1", "cookies" to emptyList<Any>(), "headers" to headers(r.reqHeaders), "queryString" to query(r.url), "headersSize" to -1, "bodySize" to (r.reqBody?.length ?: 0))
            if (includeBodies && r.reqBody != null) req["postData"] = mapOf("mimeType" to (r.reqHeaders["Content-Type"] ?: "text/plain"), "text" to r.reqBody)
            val content = linkedMapOf<String, Any?>("size" to r.size, "mimeType" to (r.respHeaders["Content-Type"] ?: r.respHeaders["content-type"] ?: "application/octet-stream"))
            if (includeBodies && r.respBody != null) { content["text"] = r.respBody; if (r.respBodyBase64) content["encoding"] = "base64" }
            val response = linkedMapOf<String, Any?>("status" to r.status, "statusText" to r.statusText, "httpVersion" to "HTTP/1.1", "cookies" to emptyList<Any>(), "headers" to headers(r.respHeaders), "content" to content, "redirectURL" to "", "headersSize" to -1, "bodySize" to r.size)
            linkedMapOf<String, Any?>("startedDateTime" to Instant.ofEpochMilli(r.timestamp).toString(), "time" to r.duration, "request" to req, "response" to response, "cache" to emptyMap<String, Any>(), "timings" to mapOf("send" to 0, "wait" to r.duration, "receive" to 0))
        }
        return Json.stringify(mapOf("log" to mapOf("version" to "1.2", "creator" to mapOf("name" to "DevSurf", "version" to "1.0.0"), "entries" to entries)))
    }
    fun query(url: String): List<Map<String, String>> = runCatching { URI(url).rawQuery?.split('&')?.filter { it.isNotBlank() }?.map { mapOf("name" to URLDecoder.decode(it.substringBefore('='), "UTF-8"), "value" to URLDecoder.decode(it.substringAfter('=', ""), "UTF-8")) } ?: emptyList() }.getOrDefault(emptyList())
}

data class CookieAttributes(val name: String, val value: String, val domain: String = "", val path: String = "/", val expires: Long? = null, val secure: Boolean = false, val httpOnly: Boolean = false, val hostOnly: Boolean = false, val attributes: Map<String, String> = emptyMap())
object CookieCodec {
    fun parse(header: String): CookieAttributes { val parts = header.split(';').map { it.trim() }; val first = parts.firstOrNull() ?: ""; val name = first.substringBefore('=').trim(); val value = first.substringAfter('=', ""); val attrs = parts.drop(1).associate { val k = it.substringBefore('=').trim().lowercase(); k to it.substringAfter('=', "") }; val expires = attrs["expires"]?.let { runCatching { java.time.ZonedDateTime.parse(it, java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli() }.getOrNull() }; val max = attrs["max-age"]?.toLongOrNull()?.let { System.currentTimeMillis() + it * 1000 }; val domain = attrs["domain"] ?: ""; return CookieAttributes(name, value, domain, attrs["path"] ?: "/", max ?: expires, "secure" in attrs, "httponly" in attrs, domain.isBlank(), attrs) }
    fun serialize(c: CookieAttributes): String = buildString { append(c.name).append('=').append(c.value); if (c.domain.isNotBlank()) append("; Domain=").append(c.domain); append("; Path=").append(c.path); c.expires?.let { append("; Expires=").append(java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME.format(java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.of("GMT")))) }; if (c.secure) append("; Secure"); if (c.httpOnly) append("; HttpOnly") }
}

object GlobMatcher {
    fun matches(pattern: String, value: String): Boolean { if (pattern.isBlank()) return false; val b = StringBuilder("^"); for (c in pattern) when (c) { '*' -> b.append(".*"); '?' -> b.append('.'); else -> b.append(Regex.escape(c.toString())) }; b.append('$'); return Regex(b.toString(), RegexOption.IGNORE_CASE).matches(value) }
}
