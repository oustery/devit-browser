package com.opensource.devsurf.web

import android.graphics.Bitmap
import android.net.http.SslError
import android.webkit.ClientCertRequest
import android.webkit.HttpAuthHandler
import android.webkit.RenderProcessGoneDetail
import android.webkit.SafeBrowsingResponse
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.opensource.devsurf.adfilter.AdFilter
import com.opensource.devsurf.core.WebViewUrlResolver
import com.opensource.devsurf.data.BrowserRepository
import com.opensource.devsurf.settings.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class WVClient(private val wv: WV, private val settings: AppSettings, private val bus: BrowserBus, private val proxy: ProxyInterceptor, private val adFilter: AdFilter, private val repository: BrowserRepository, private val rendererGone: (WebView, Boolean) -> Unit) : WebViewClient() {
    private var pendingIcon: Bitmap? = null
    private var pendingUrl = ""
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main + kotlinx.coroutines.CoroutineExceptionHandler { _, e -> android.util.Log.w("DevSurf", "WebView client task failed", e) })
    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? = runCatching { proxy.intercept(request, view.url, wv.tagId) }.onFailure { android.util.Log.w("DevSurf", "shouldInterceptRequest failed", it) }.getOrNull()
    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean { val url = request.url.toString(); if (url.startsWith("http://", true) || url.startsWith("https://", true) || url.startsWith("file://", true) || url.startsWith("content://", true) || url.startsWith("data:", true) || url.startsWith("javascript:", true) || url.startsWith("about:", true)) return false; bus.emit(BrowserEvent.Dialog(wv.tagId, "external", message = url, accept = { runCatching { view.context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) } })); return true }
    override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon); if (wv.disposed) return; pendingUrl = url; pendingIcon = null; bus.emit(BrowserEvent.Favicon(wv.tagId, url, null)); bus.emit(BrowserEvent.Certificate(wv.tagId, url, null)); bus.emit(BrowserEvent.PageStarted(wv.tagId, url)); if (settings.isDevToolsNetworkEnabled) wv.evaluate(JsProvider.getNetworkInterceptor()); if (settings.isAdBlockEnabledForUrl(url)) adFilter.performScript(wv, url)
        if (settings.isJavaScriptEnabled && settings.isDevToolsJsInjectorEnabled) scope.launch { delay(50); runCatching { repository.autoScripts(true).forEach { val f = repository.scriptFile(it.fileName); if (f.exists()) wv.evaluate(f.readText()) } } }
    }
    override fun onPageFinished(view: WebView, url: String) {
        super.onPageFinished(view, url); if (wv.disposed) return; if (settings.isDevToolsConsoleEnabled) wv.evaluate(JsProvider.getConsoleInterceptor()); if (settings.isDevToolsNetworkEnabled) wv.evaluate(JsProvider.getNetworkInterceptor()); if (settings.isAdBlockEnabledForUrl(url)) adFilter.performScript(wv, url); if (settings.isErudaInject || wv.erudaOn) wv.evaluate(proxy.erudaScript()); if (settings.isBypassCopyRestrictions) wv.evaluate(JsProvider.bypassCopy()); if (settings.isDevToolsJsInjectorEnabled && settings.isJavaScriptEnabled) scope.launch { runCatching { repository.autoScripts(false).forEach { val f = repository.scriptFile(it.fileName); if (f.exists()) wv.evaluate(f.readText()) } } }
        if (WebViewUrlResolver.needsCanonicalLookup(url)) wv.evaluate(JsProvider.canonical()) { result -> val canonical = wv.jsResult(result); if (canonical.startsWith("http") && canonical != url) { bus.emit(BrowserEvent.PageFinished(wv.tagId, canonical)); if (pendingIcon != null) bus.emit(BrowserEvent.Favicon(wv.tagId, canonical, pendingIcon)) } else bus.emit(BrowserEvent.PageFinished(wv.tagId, url)) } else bus.emit(BrowserEvent.PageFinished(wv.tagId, url))
        if (view.certificate != null) bus.emit(BrowserEvent.Certificate(wv.tagId, url, view.certificate))
    }
    override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) { if (!WebViewUrlResolver.needsCanonicalLookup(url)) bus.emit(BrowserEvent.History(wv.tagId, url)) }
    fun receivedIcon(view: WebView, icon: Bitmap) { if (WebViewUrlResolver.needsCanonicalLookup(pendingUrl)) pendingIcon = icon else bus.emit(BrowserEvent.Favicon(wv.tagId, WebViewUrlResolver.resolveDisplayUrl(pendingUrl.ifBlank { view.url ?: "" }), icon)) }
    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
        if (!request.isForMainFrame) return
        val description = error.description?.toString().orEmpty()
        // A superseded or cancelled load (new loadUrl/reload while the previous one is in flight) reports
        // net::ERR_ABORTED (Chromium -3) for the main frame; showing the error screen here would discard a page that loads fine.
        if (error.errorCode == -3 || description.contains("ERR_ABORTED", true) || description.contains("QUIC_PROTOCOL_ERROR", true)) return
        bus.emit(BrowserEvent.Error(wv.tagId, request.url.toString(), description.takeIf { it.isNotBlank() } ?: "common_page_error"))
    }
    override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) { val reason = when (error.primaryError) { SslError.SSL_EXPIRED -> "common_ssl_expired"; SslError.SSL_NOTYETVALID -> "common_ssl_not_yet_valid"; SslError.SSL_UNTRUSTED -> "common_ssl_untrusted"; SslError.SSL_IDMISMATCH -> "common_ssl_id_mismatch"; SslError.SSL_DATE_INVALID -> "common_ssl_date_invalid"; SslError.SSL_INVALID -> "common_ssl_invalid"; else -> "common_ssl_unknown" }; bus.emit(BrowserEvent.Dialog(wv.tagId, "ssl", message = reason, accept = { handler.proceed() }, reject = { handler.cancel() })) }
    override fun onSafeBrowsingHit(view: WebView, request: WebResourceRequest, threatType: Int, callback: SafeBrowsingResponse) { val reason = when (threatType) { WebViewClient.SAFE_BROWSING_THREAT_MALWARE -> "common_safe_malware"; WebViewClient.SAFE_BROWSING_THREAT_PHISHING -> "common_safe_phishing"; WebViewClient.SAFE_BROWSING_THREAT_UNWANTED_SOFTWARE -> "common_safe_unwanted"; WebViewClient.SAFE_BROWSING_THREAT_BILLING -> "common_safe_billing"; else -> "common_safe_unknown" }; bus.emit(BrowserEvent.Dialog(wv.tagId, "safe", message = reason, accept = { callback.proceed(false) }, reject = { callback.backToSafety(true) })) }
    override fun onReceivedHttpAuthRequest(view: WebView, handler: HttpAuthHandler, host: String, realm: String) { bus.emit(BrowserEvent.Auth(wv.tagId, host, realm, handler)) }
    override fun onReceivedClientCertRequest(view: WebView, request: ClientCertRequest) { bus.emit(BrowserEvent.ClientCert(wv.tagId, request.host, request)) }
    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean { if (!wv.disposed) rendererGone(view, detail.didCrash()); return true }
}
