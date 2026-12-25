package com.opensource.devsurf.web

import android.content.Context
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import com.opensource.devsurf.adfilter.AdFilter
import com.opensource.devsurf.adfilter.FilterRequest
import com.opensource.devsurf.adfilter.RequestType
import com.opensource.devsurf.core.BrowserConstants
import com.opensource.devsurf.core.GlobMatcher
import com.opensource.devsurf.core.Json
import com.opensource.devsurf.core.NetworkRequest
import com.opensource.devsurf.core.WebViewUrlResolver
import com.opensource.devsurf.data.ToolsRepository
import com.opensource.devsurf.settings.AppSettings
import kotlinx.coroutines.runBlocking
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.io.SequenceInputStream
import java.security.cert.X509Certificate
import java.util.concurrent.atomic.AtomicLong

class ProxyInterceptor(private val context: Context, private val settings: AppSettings, private val client: OkHttpClient, private val tools: ToolsRepository, private val bus: BrowserBus, private val adFilter: AdFilter) {
    private val ids = AtomicLong(-1)
    private val htmlCache = object : LinkedHashMap<String, String>(8, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean = size > 8
    }
    private val cookieJar = object : CookieJar {
        override fun loadForRequest(url: HttpUrl): List<Cookie> { if (!settings.isCookiesEnabled) return emptyList(); val cm = runCatching { CookieManager.getInstance() }.getOrNull() ?: return emptyList(); val raw = runCatching { cm.getCookie(url.toString()) }.getOrNull() ?: return emptyList(); return raw.split(';').mapNotNull { val p = it.trim(); val n = p.substringBefore('='); if (n.isBlank()) null else Cookie.parse(url, p) } }
        // Raw Set-Cookie headers are saved by the network interceptor; Cookie.toString() loses attributes.
        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) = Unit
    }
    private val browserClient = client.newBuilder().cookieJar(cookieJar).followRedirects(false).followSslRedirects(false).addNetworkInterceptor { chain ->
        val response = chain.proceed(chain.request())
        if (settings.isCookiesEnabled) {
            val raw = response.headers("Set-Cookie")
            if (raw.isNotEmpty()) runCatching { val cm = CookieManager.getInstance(); raw.forEach { value -> runCatching { cm.setCookie(response.request.url.toString(), value) } }; cm.flush() }
        }
        response
    }.build()
    private val detailClient = browserClient.newBuilder().followRedirects(true).followSslRedirects(true).build()
    // Override rules change rarely; a short cache avoids a blocking Room query for every subresource.
    @Volatile private var overridesCache: Pair<Long, List<com.opensource.devsurf.data.OverrideRuleEntity>>? = null
    private fun activeOverridesCached(): List<com.opensource.devsurf.data.OverrideRuleEntity> {
        overridesCache?.takeIf { System.currentTimeMillis() - it.first < 5000 }?.let { return it.second }
        val loaded = runBlocking { tools.activeOverrides() }
        overridesCache = System.currentTimeMillis() to loaded
        return loaded
    }
    fun html(url: String): String? = synchronized(htmlCache) { htmlCache[url] }
    private fun cacheHtml(url: String, source: String?) { synchronized(htmlCache) { if (source == null) htmlCache.remove(url) else htmlCache[url] = source.take(BrowserConstants.MAX_BODY_CHARS) } }
    /** Runs on a WebView thread: any uncaught exception here kills the whole process,
     *  so the entire body is guarded and fails open (WebView loads the resource natively). */
    fun intercept(request: WebResourceRequest, documentUrl: String?, tab: String): WebResourceResponse? = try {
        interceptBody(request, documentUrl, tab)
    } catch (e: Throwable) { android.util.Log.w("DevSurf", "Request interception failed for ${request.url}", e); null }
    private fun interceptBody(request: WebResourceRequest, documentUrl: String?, tab: String): WebResourceResponse? {
        adFilter.setCustomEnabled(settings.isCustomFilterEnabled); val url = request.url.toString(); val main = request.isForMainFrame; val type = if (main) RequestType.DOCUMENT else type(request.requestHeaders["Sec-Fetch-Dest"] ?: request.requestHeaders["sec-fetch-dest"], url); val method = request.method.uppercase(java.util.Locale.ROOT); val document = if (main) url else documentUrl ?: url
        if (settings.isAdBlockEnabledForUrl(document) && adFilter.shouldIntercept(FilterRequest(url, method, request.requestHeaders), document, type)) { bus.emit(BrowserEvent.Network(tab, NetworkRequest(ids.getAndDecrement(), url = url, method = method, type = type.name.lowercase(), status = 0, failed = true, errorMessage = "blocked", tab = tab))); return empty() }
        if (!url.startsWith("http://", true) && !url.startsWith("https://", true)) return null
        if (!main && method == "GET") { val override = activeOverridesCached().firstOrNull { it.enabled && (it.sitePattern.isBlank() || GlobMatcher.matches(it.sitePattern, WebViewUrlResolver.origin(document))) && GlobMatcher.matches(it.urlGlob, url) }; if (override != null) { val file = override.bodyFile?.let(::File); val headers = Json.obj(override.headersJson).mapValues { it.value.toString() }; val mime = headers.entries.firstOrNull { it.key.equals("Content-Type", true) }?.value ?: "text/plain"; val stream = if (file?.exists() == true) file.inputStream() else ByteArrayInputStream(ByteArray(0)); bus.emit(BrowserEvent.Network(tab, NetworkRequest(ids.getAndDecrement(), url = url, method = method, status = override.mockStatus, type = type.name.lowercase(), initiator = "override", respHeaders = headers, tab = tab))); return WebResourceResponse(mime.substringBefore(';'), "UTF-8", override.mockStatus, WebResponsePolicy.reason(override.mockStatus, ""), WebResponsePolicy.webHeaders(headers), stream) } }
        if (!main && !(settings.isDevToolsNetworkEnabled && settings.isDevToolsNetworkProxyAllResources)) { if (settings.isDevToolsNetworkEnabled) bus.emit(BrowserEvent.Network(tab, NetworkRequest(ids.getAndDecrement(), url = url, method = method, type = type.name.lowercase(), initiator = "webview", tab = tab))); return null }
        if (request.requestHeaders.entries.any { it.key.equals("Sec-Fetch-Dest", true) && it.value.equals("empty", true) }) return null
        if (method != "GET" && method != "HEAD") return null
        val started = System.currentTimeMillis(); val id = ids.getAndDecrement(); val requestHeaders = linkedMapOf<String, String>(); request.requestHeaders.forEach { (k,v) -> if (k.lowercase() !in hop && !k.equals("Host", true) && !k.equals("Content-Length", true) && !k.equals("Accept-Encoding", true)) requestHeaders[k] = v }
        if (settings.isCookiesEnabled) { val cookie = runCatching { CookieManager.getInstance().getCookie(url) }.getOrNull(); if (!cookie.isNullOrBlank()) { requestHeaders.entries.removeAll { it.key.equals("Cookie", true) }; requestHeaders["Cookie"] = cookie } } else requestHeaders.entries.removeAll { it.key.equals("Cookie", true) }
        if (settings.isDoNotTrack) requestHeaders["DNT"] = "1"
        settings.customHeaders.forEach { (k,v) -> requestHeaders.entries.removeAll { it.key.equals(k, true) }; requestHeaders[k] = v }
        val builder = Request.Builder().url(url).method(method, null); requestHeaders.forEach { (k,v) -> runCatching { builder.header(k,v) } }
        return try {
            val response = (if (main) browserClient else detailClient).newCall(builder.build()).execute(); val headers = response.headers.toMultimap().mapValues { it.value.joinToString(", ") }.toMutableMap(); if (headers.entries.any { it.key.equals("Content-Encoding", true) && it.value.equals("gzip", true) }) { headers.entries.removeAll { it.key.equals("Content-Encoding", true) || it.key.equals("Content-Length", true) } }
            if (WebResponsePolicy.useNativeResponse(response.code, main)) { if (main) cacheHtml(url, null); emit(response, id, started, url, method, type, tab, requestHeaders, headers, null, null, false, headers.entries.firstOrNull { it.key.equals("Content-Type", true) }?.value ?: ""); response.close(); return null }
            val mime = response.body?.contentType()?.toString() ?: headers.entries.firstOrNull { it.key.equals("Content-Type", true) }?.value ?: "application/octet-stream"; val charset = response.body?.contentType()?.charset()?.name() ?: "UTF-8"; val body = response.body?.byteStream() ?: ByteArrayInputStream(ByteArray(0)); val html = mime.contains("text/html", true) || mime.contains("application/xhtml", true); val limit = if (main && html) BrowserConstants.LARGE_HTML else BrowserConstants.MAX_BODY_BYTES
            val captured = capture(body, limit); val raw = captured.bytes; val text = if (isText(mime)) String(raw, charset(charset)).take(BrowserConstants.MAX_BODY_CHARS) else null; val base64 = if (text == null) android.util.Base64.encodeToString(raw, android.util.Base64.NO_WRAP) else null
            if (main && html && !captured.overflow) { val source = String(raw, charset(charset)); cacheHtml(url, source); if (settings.isErudaInject) { val injected = injectEruda(source); val bytes = injected.toByteArray(charset(charset)); emit(response, id, started, url, method, type, tab, requestHeaders, headers, text, base64, captured.overflow, mime); if (main && response.handshake != null) certificate(tab, url, response); response.close(); return WebResourceResponse(mime.substringBefore(';'), charset, response.code, WebResponsePolicy.reason(response.code, response.message), WebResponsePolicy.webHeaders(headers, injected != source), ByteArrayInputStream(bytes)) } }
            if (main && html && captured.overflow) cacheHtml(url, null)
            emit(response, id, started, url, method, type, tab, requestHeaders, headers, text, base64, captured.overflow, mime)
            if (main && response.handshake != null) certificate(tab, url, response)
            val stream = if (captured.overflow) SequenceInputStream(ByteArrayInputStream(raw), SequenceInputStream(ByteArrayInputStream(byteArrayOf(captured.next.toByte())), body)) else ByteArrayInputStream(raw)
            if (!captured.overflow) response.close()
            WebResourceResponse(mime.substringBefore(';'), charset, response.code, WebResponsePolicy.reason(response.code, response.message), WebResponsePolicy.webHeaders(headers), stream)
        } catch (e: Exception) { if (settings.isDevToolsNetworkEnabled) bus.emit(BrowserEvent.Network(tab, NetworkRequest(id, started, url, method, failed = true, errorMessage = e.message, duration = System.currentTimeMillis() - started, type = type.name.lowercase(), initiator = "proxy", tab = tab))); null }
    }
    private fun certificate(tab: String, url: String, response: Response) { val x = response.handshake?.peerCertificates?.firstOrNull() as? X509Certificate; if (x != null) bus.emit(BrowserEvent.Certificate(tab, url, CertificateTools.fromX509(x), x)) }
    private fun emit(r: Response, id: Long, started: Long, url: String, method: String, type: RequestType, tab: String, req: Map<String,String>, resp: Map<String,String>, text: String?, base64: String?, truncated: Boolean, mime: String) { if (!settings.isDevToolsNetworkEnabled) return; bus.emit(BrowserEvent.Network(tab, NetworkRequest(id, started, url, method, r.code, r.message, type.name.lowercase(), "proxy", r.body?.contentLength()?.takeIf { it >= 0 } ?: (text?.length ?: base64?.length ?: 0).toLong(), System.currentTimeMillis() - started, req, resp, null, text ?: base64, text == null && base64 != null, truncated, r.cacheResponse != null, r.code >= 400, if (r.code >= 400) r.message else null, tab))) }
    private fun capture(body: InputStream, limit: Int): Captured { val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(8192); var total = 0; while (total < limit) { val n = body.read(buffer, 0, minOf(buffer.size, limit - total)); if (n < 0) { body.close(); return Captured(out.toByteArray(), false) }; out.write(buffer, 0, n); total += n }; val next = body.read(); if (next < 0) { body.close(); return Captured(out.toByteArray(), false) }; return Captured(out.toByteArray(), true, next) }
    private data class Captured(val bytes: ByteArray, val overflow: Boolean, val next: Int = -1)
    private fun charset(name: String) = runCatching { java.nio.charset.Charset.forName(name) }.getOrDefault(Charsets.UTF_8)
    private fun empty() = WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
    private fun type(dest: String?, url: String): RequestType = when (dest?.lowercase()) { "document" -> RequestType.DOCUMENT; "image" -> RequestType.IMAGE; "script" -> RequestType.SCRIPT; "style" -> RequestType.STYLESHEET; "video", "audio", "media" -> RequestType.MEDIA; "iframe", "frame", "subdocument" -> RequestType.SUBDOCUMENT; "empty" -> RequestType.XMLHTTPREQUEST; "ping" -> RequestType.PING; "websocket" -> RequestType.WEBSOCKET; else -> when (url.substringBefore('?').substringAfterLast('.', "").lowercase()) { "png", "jpg", "jpeg", "gif", "svg", "webp", "ico" -> RequestType.IMAGE; "js" -> RequestType.SCRIPT; "css" -> RequestType.STYLESHEET; "mp4", "mp3", "webm", "ogg" -> RequestType.MEDIA; else -> RequestType.OTHER } }
    fun injectEruda(html: String): String { val asset = runCatching { context.assets.open("eruda.js").bufferedReader().use { it.readText() } }.getOrDefault(""); if (asset.isBlank()) return html; val script = "<script>" + asset.replace("</script", "<\\/script") + ";if(window.eruda&&!window.__devsurfEruda){window.eruda.init();window.__devsurfEruda=true}</script>"; val i = html.indexOf("</head>", ignoreCase = true); return if (i >= 0) html.substring(0, i) + script + html.substring(i) else script + html }
    fun erudaScript(): String = runCatching { context.assets.open("eruda.js").bufferedReader().use { it.readText() } }.getOrDefault("") + ";if(window.eruda){if(!window.__devsurfEruda){window.eruda.init();window.__devsurfEruda=true}else window.eruda.show()}"
    fun fetchDetails(request: NetworkRequest): NetworkRequest = try { val builder = Request.Builder().url(request.url).get(); request.reqHeaders.forEach { (k,v) -> if (k.lowercase() !in hop) runCatching { builder.header(k,v) } }; val start = System.currentTimeMillis(); val r = detailClient.newCall(builder.build()).execute(); val bytes = r.body?.byteStream()?.let { capture(it, BrowserConstants.MAX_BODY_BYTES + 1).bytes } ?: ByteArray(0); r.body?.close(); val mime = r.body?.contentType()?.toString() ?: ""; val text = if (isText(mime)) String(bytes.take(BrowserConstants.MAX_BODY_BYTES).toByteArray(), Charsets.UTF_8).take(BrowserConstants.MAX_BODY_CHARS) else null; request.copy(status = r.code, statusText = r.message, respHeaders = r.headers.toMultimap().mapValues { it.value.joinToString(", ") }, respBody = text ?: android.util.Base64.encodeToString(bytes.take(BrowserConstants.MAX_BODY_BYTES).toByteArray(), android.util.Base64.NO_WRAP), respBodyBase64 = text == null, truncated = bytes.size > BrowserConstants.MAX_BODY_BYTES, size = r.body?.contentLength()?.takeIf { it >= 0 } ?: bytes.size.toLong(), duration = System.currentTimeMillis() - start, initiator = "proxy") } catch (e: Exception) { request.copy(failed = true, errorMessage = e.message) }
    companion object { private val hop = setOf("connection", "keep-alive", "proxy-authenticate", "proxy-authorization", "te", "trailer", "transfer-encoding", "upgrade"); fun isText(mime: String) = mime.contains("text/", true) || mime.contains("json", true) || mime.contains("xml", true) || mime.contains("javascript", true) || mime.contains("svg", true) }
}
