package com.opensource.devsurf.web

import java.util.Locale

/** Only one automatic retry is allowed for a repeatedly failing renderer. */
class RendererRecovery(private val retryWindowMillis: Long = 10_000L) {
    private val failures = mutableMapOf<String, Long>()

    fun shouldRetry(tag: String, now: Long): Boolean {
        val previous = failures[tag]
        failures[tag] = now
        return previous == null || now - previous >= retryWindowMillis
    }

    fun clear(tag: String) { failures.remove(tag) }
}

object WebResponsePolicy {
    private val hopHeaders = setOf("connection", "keep-alive", "proxy-authenticate", "proxy-authorization", "te", "trailer", "transfer-encoding", "upgrade")
    private val cookieHeaders = setOf("set-cookie", "set-cookie2")

    // Let Chromium handle redirects and cache revalidation so that its origin, history and cookies stay correct.
    fun useNativeResponse(status: Int, mainFrame: Boolean): Boolean = mainFrame && (status in 300..399 || status == 204 || status == 205)

    fun webHeaders(headers: Map<String, String>, rewritten: Boolean = false): Map<String, String> = headers.filterKeys { name ->
        val lower = name.lowercase(Locale.ROOT)
        lower !in hopHeaders && lower !in cookieHeaders && (!rewritten || lower !in setOf("content-length", "etag", "last-modified"))
    }

    fun reason(status: Int, message: String): String = if (message.isNotBlank()) message else when (status) {
        200 -> "OK"; 201 -> "Created"; 202 -> "Accepted"; 204 -> "No Content"; 205 -> "Reset Content"
        206 -> "Partial Content"; 301 -> "Moved Permanently"; 302 -> "Found"; 303 -> "See Other"
        304 -> "Not Modified"; 307 -> "Temporary Redirect"; 308 -> "Permanent Redirect"
        400 -> "Bad Request"; 401 -> "Unauthorized"; 403 -> "Forbidden"; 404 -> "Not Found"
        405 -> "Method Not Allowed"; 408 -> "Request Timeout"; 416 -> "Range Not Satisfiable"
        429 -> "Too Many Requests"; 500 -> "Internal Server Error"; 502 -> "Bad Gateway"
        503 -> "Service Unavailable"; 504 -> "Gateway Timeout"; else -> "HTTP $status"
    }
}
