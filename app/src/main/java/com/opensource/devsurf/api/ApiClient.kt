package com.opensource.devsurf.api

import android.content.Context
import com.opensource.devsurf.core.ApiRequest
import com.opensource.devsurf.core.Json
import com.opensource.devsurf.data.ToolsRepository
import com.opensource.devsurf.security.SecretStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.Buffer
import okio.BufferedSink
import java.io.File
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

 data class ApiOptions(val followRedirects: Boolean = true, val verifyTls: Boolean = true, val connect: Int = 15, val read: Int = 30, val write: Int = 30, val overall: Int = 0, val responseLimitMiB: Int = 0, val decompress: Boolean = true, val useCookies: Boolean = true)
 data class FormPart(val key: String, val value: String = "", val file: String? = null, val enabled: Boolean = true)
 data class ApiResponse(val status: Int = 0, val statusText: String = "", val headers: Map<String, String> = emptyMap(), val size: Long = 0, val duration: Long = 0, val bodyFile: String? = null, val mime: String = "", val filename: String = "", val truncated: Boolean = false, val error: String? = null, val exchange: List<String> = emptyList())

class ApiCookieJar(private val secrets: SecretStore) : CookieJar {
    private val cookies = mutableMapOf<String, MutableList<Cookie>>()
    init { runCatching { Json.obj(secrets.load("api_cookies") ?: "{}").forEach { (host, value) -> val list = value as? List<*> ?: return@forEach; val url = runCatching { HttpUrl.Builder().scheme("https").host(host.removePrefix(".")).build() }.getOrNull() ?: return@forEach; list.forEach { raw -> val cookie = runCatching { Cookie.parse(url, raw.toString()) }.getOrNull() ?: return@forEach; if (cookie.expiresAt > System.currentTimeMillis()) cookies.getOrPut(cookie.domain) { mutableListOf() }.add(cookie) } } } }
    @Synchronized override fun loadForRequest(url: HttpUrl): List<Cookie> { val now = System.currentTimeMillis(); return cookies.filterKeys { hostMatches(url.host, it) }.values.flatten().filter { it.expiresAt > now && it.matches(url) } }
    @Synchronized override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) { val now = System.currentTimeMillis(); cookies.forEach { cookie -> val stored = this.cookies.getOrPut(cookie.domain) { mutableListOf() }; stored.removeAll { it.name == cookie.name && it.path == cookie.path }; if (!cookie.persistent || cookie.expiresAt > now) stored += cookie }; persist() }
    private fun hostMatches(host: String, key: String): Boolean { val k = key.removePrefix("."); return host == k || host.endsWith(".$k") }
    private fun persist() { secrets.save("api_cookies", Json.stringify(cookies.mapValues { it.value.map { c -> c.toString() } })) }
    @Synchronized fun clear() { cookies.clear(); secrets.remove("api_cookies") }
    @Synchronized fun list(): List<Cookie> = cookies.values.flatten().filter { it.expiresAt > System.currentTimeMillis() }
}

class ApiClient(private val context: Context, private val repository: ToolsRepository, private val secrets: SecretStore) {
    val cookieJar = ApiCookieJar(secrets)
    private val base = OkHttpClient.Builder().build()
    suspend fun send(request: ApiRequest, options: ApiOptions = ApiOptions(), form: List<FormPart> = emptyList(), progress: (String, Int) -> Unit = { _, _ -> }): ApiResponse = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis(); progress("Connecting", 0); val builder = base.newBuilder().followRedirects(options.followRedirects).followSslRedirects(options.followRedirects).connectTimeout(options.connect.toLong(), TimeUnit.SECONDS).readTimeout(options.read.toLong(), TimeUnit.SECONDS).writeTimeout(options.write.toLong(), TimeUnit.SECONDS).callTimeout(options.overall.toLong(), TimeUnit.SECONDS).cookieJar(if (options.useCookies) cookieJar else CookieJar.NO_COOKIES)
        if (!options.verifyTls) { val trust = object : X509TrustManager { override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit; override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) = Unit; override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray() }; val ssl = SSLContext.getInstance("TLS"); ssl.init(null, arrayOf<TrustManager>(trust), SecureRandom()); builder.sslSocketFactory(ssl.socketFactory, trust).hostnameVerifier { _, _ -> true } }
        val client = builder.build(); val url = request.url.toHttpUrlOrNull() ?: return@withContext ApiResponse(error = "Invalid URL")
        val target = url.newBuilder().apply { request.params.filter { it.key.isNotBlank() }.forEach { (k,v) -> addQueryParameter(k,v) } }.build()
        val req = Request.Builder().url(target); request.headers.forEach { (k,v) -> if (k.isNotBlank()) req.header(k,v) }; if (!options.decompress && request.headers.keys.none { it.equals("Accept-Encoding", true) }) req.header("Accept-Encoding", "gzip")
        if (request.auth?.startsWith("Basic ") == true) req.header("Authorization", request.auth); if (request.auth?.startsWith("Bearer ") == true) req.header("Authorization", request.auth)
        val body = when (request.bodyType) { "raw" -> (request.body ?: "").toRequestBody((request.headers.entries.firstOrNull { it.key.equals("Content-Type", true) }?.value ?: "text/plain").toMediaTypeOrNull()); "file" -> { val f = request.file?.let(::File); if (f?.exists() != true) return@withContext ApiResponse(error = "File missing"); f.asRequestBody((request.headers.entries.firstOrNull { it.key.equals("Content-Type", true) }?.value ?: "application/octet-stream").toMediaTypeOrNull()) }; "form" -> { val m = MultipartBody.Builder().setType(MultipartBody.FORM); for (p in form.filter { it.enabled && it.key.isNotBlank() }) { if (p.file.isNullOrBlank()) m.addFormDataPart(p.key, p.value) else { val f = File(p.file); if (!f.exists()) return@withContext ApiResponse(error = "File missing"); m.addFormDataPart(p.key, f.name, f.asRequestBody("application/octet-stream".toMediaTypeOrNull())) } }; m.build() }; else -> null }
        val method = request.method.uppercase(); val wrapped = body?.let { ProgressBody(it) { p -> progress("Sending", p) } }; req.method(method, if (method in setOf("GET", "HEAD")) null else wrapped ?: ByteArray(0).toRequestBody())
        try { val response = client.newCall(req.build()).execute(); val file = repository.bodyFile(); val input = response.body?.byteStream(); var size = 0L; var truncated = false; val limit = if (options.responseLimitMiB <= 0) Long.MAX_VALUE else options.responseLimitMiB * 1024L * 1024L; if (input != null) { val out = file.outputStream(); val buffer = ByteArray(8192); var n: Int; while (input.read(buffer).also { n = it } >= 0) { if (!currentCoroutineContext().isActive) { out.close(); input.close(); return@withContext ApiResponse(status = response.code, statusText = response.message, size = size, bodyFile = file.absolutePath, truncated = true, error = "Cancelled") }; val take = minOf(n.toLong(), limit - size).toInt(); if (take > 0) { out.write(buffer, 0, take); size += take }; if (size >= limit && n > take) { truncated = true; break }; progress("Receiving", if ((response.body?.contentLength() ?: 0) > 0) ((size * 100) / (response.body?.contentLength() ?: 1)).toInt() else 0) }; out.close(); input.close() }; val headers = response.headers.toMultimap().mapValues { it.value.joinToString(", ") }; val filename = response.header("Content-Disposition")?.substringAfter("filename=", "")?.trim('"') ?: "response"; progress(if (truncated) "Partial" else "Complete", 100); ApiResponse(response.code, response.message, headers, size, System.currentTimeMillis() - start, file.absolutePath, response.body?.contentType()?.toString() ?: "", filename, truncated, exchange = response.priorResponse?.let { listOf(it.request.url.toString(), response.request.url.toString()) } ?: emptyList()) } catch (e: Exception) { progress(if (currentCoroutineContext().isActive) "Failed" else "Cancelled", 0); ApiResponse(error = e.message ?: "Failed", duration = System.currentTimeMillis() - start) }
    }
    private class ProgressBody(private val delegate: RequestBody, private val progress: (Int) -> Unit) : RequestBody() { override fun contentType() = delegate.contentType(); override fun contentLength() = delegate.contentLength(); override fun writeTo(sink: BufferedSink) { val length = contentLength(); val buffer = Buffer(); delegate.writeTo(buffer); var total = 0L; val chunk = ByteArray(8192); while (buffer.size > 0) { val n = buffer.read(chunk, 0, minOf(chunk.size.toLong(), buffer.size).toInt()); sink.write(chunk, 0, n); total += n; if (length > 0) progress((total * 100 / length).toInt()) } } }
}
