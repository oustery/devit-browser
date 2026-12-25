package com.opensource.devsurf.web

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.http.SslCertificate
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.PixelCopy
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.webkit.WebChromeClient
import android.webkit.WebView
import com.opensource.devsurf.adfilter.AdFilter
import com.opensource.devsurf.core.BrowserConstants
import com.opensource.devsurf.core.WebViewUrlResolver
import com.opensource.devsurf.data.BrowserRepository
import com.opensource.devsurf.data.TabEntity
import com.opensource.devsurf.settings.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.security.cert.X509Certificate
import java.util.UUID

class WebViewState(val tag: String, initialUrl: String = BrowserConstants.HOME, val popup: Boolean = false) {
    val observableUrl = MutableStateFlow(initialUrl)
    val title = MutableStateFlow("")
    val loading = MutableStateFlow(false)
    val progress = MutableStateFlow(0)
    val favicon = MutableStateFlow<Bitmap?>(null)
    val thumbnail = MutableStateFlow<Bitmap?>(null)
    val sslCertificate = MutableStateFlow<SslCertificate?>(null)
    val certificateX509 = MutableStateFlow<X509Certificate?>(null)
    val blockedUrls = MutableStateFlow<List<String>>(emptyList())
    val error = MutableStateFlow<String?>(null)
    val rendererGone = MutableStateFlow<Boolean?>(null)
    val generation = MutableStateFlow(0)
    val originalUrl = MutableStateFlow(initialUrl)
    val desktopModeOverride = MutableStateFlow<Boolean?>(null)
    val warningIgnored = MutableStateFlow(false)
    val restoreBundle = MutableStateFlow<Bundle?>(null)
    val lastAccessed = MutableStateFlow(System.currentTimeMillis())
}

class WebViewTabManager(private val context: Context, private val settings: AppSettings, private val repository: BrowserRepository, private val bus: BrowserBus, private val proxy: ProxyInterceptor, private val adFilter: AdFilter) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO + kotlinx.coroutines.CoroutineExceptionHandler { _, e -> android.util.Log.w("DevSurf", "Tab manager task failed", e) })
    private val _tabs = MutableStateFlow<List<WebViewState>>(emptyList())
    val tabs = _tabs.asStateFlow()
    private val _active = MutableStateFlow("")
    val active = _active.asStateFlow()
    private val views = linkedMapOf<String, WV>()
    private val bundles = BundleStorage(context)
    private val favicons = FaviconStore(context)
    private val recovery = RendererRecovery()
    private val _fullscreen = MutableStateFlow<Pair<View, WebChromeClient.CustomViewCallback>?>(null)
    val fullscreen = _fullscreen.asStateFlow()
    private var lastClosed: Pair<WebViewState, String>? = null
    val memory: Int get() { val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager; val info = ActivityManager.MemoryInfo(); am.getMemoryInfo(info); return ((1.0 - info.availMem.toDouble() / info.totalMem.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100) }
    val inMemory: Int get() = views.size
    fun current(): WV? = views[_active.value]
    fun state(tag: String = _active.value): WebViewState? = _tabs.value.firstOrNull { it.tag == tag }
    fun get(tag: String): WV? = views[tag]
    private var initialized = false
    fun initialize() { if (initialized || _tabs.value.isNotEmpty()) return; initialized = true; scope.launch {
        val saved = repository.tabs(); val current = _tabs.value
        if (saved.isNotEmpty()) { val restored = saved.filter { item -> current.none { it.tag == item.tag } }.map { WebViewState(it.tag, it.extractedUrl ?: it.url).apply { title.value = it.title; lastAccessed.value = it.lastAccessed } }; _tabs.value = restored + current; if (_active.value.isBlank() || _tabs.value.none { it.tag == _active.value }) _active.value = settings.activeTab.takeIf { tag -> _tabs.value.any { it.tag == tag } } ?: _tabs.value.first().tag }
        else if (current.isEmpty()) { val tab = WebViewState(UUID.randomUUID().toString(), startPage()); _tabs.value = listOf(tab); _active.value = tab.tag; repository.putTab(TabEntity(tab.tag, tab.observableUrl.value)) }
    } }
    private fun startPage() = if (settings.startPage == "Custom" && settings.customStartPageUrl.startsWith("http")) settings.customStartPageUrl else BrowserConstants.HOME
    fun newTab(url: String = BrowserConstants.HOME, select: Boolean = true, popup: Boolean = false): WebViewState { val tab = WebViewState(UUID.randomUUID().toString(), url, popup); _tabs.value = _tabs.value + tab; if (select) _active.value = tab.tag; settings.activeTab = _active.value; scope.launch { repository.putTab(TabEntity(tab.tag, url)) }; return tab }
    fun select(tag: String) { if (_tabs.value.none { it.tag == tag }) return; _active.value = tag; settings.activeTab = tag; state(tag)?.lastAccessed?.value = System.currentTimeMillis(); scope.launch { repository.putTab(TabEntity(tag, state(tag)?.observableUrl?.value ?: BrowserConstants.HOME, state(tag)?.title?.value ?: "", WebViewUrlResolver.extractFinalUrl(state(tag)?.observableUrl?.value ?: ""), System.currentTimeMillis())) } }
    fun close(tag: String) { val tab = state(tag) ?: return; val url = tab.observableUrl.value; lastClosed = tab to url; discardView(tag); recovery.clear(tag); _tabs.value = _tabs.value.filterNot { it.tag == tag }; if (_active.value == tag) _active.value = _tabs.value.lastOrNull()?.tag ?: ""; if (_tabs.value.isEmpty()) newTab(); scope.launch { repository.deleteTab(tag) } }
    fun canUndoClose(): Boolean = lastClosed != null
    fun undoClose() { val (tab, url) = lastClosed ?: return; val replacement = _tabs.value.singleOrNull()?.takeIf { it.observableUrl.value == BrowserConstants.HOME && it.title.value.isBlank() }; if (replacement != null) { discardView(replacement.tag, false); _tabs.value = emptyList() }; _tabs.value = _tabs.value.filterNot { it.tag == tab.tag } + tab; _active.value = tab.tag; scope.launch { if (replacement != null) repository.deleteTab(replacement.tag); repository.putTab(TabEntity(tab.tag, url, tab.title.value)) }; lastClosed = null }
    fun ensure(tag: String, restore: Boolean = true, load: Boolean = true): WV? {
        views[tag]?.let { return it }
        val state = state(tag) ?: return null
        val wv = try { WV(context, tag, settings, bus, adFilter) } catch (e: Exception) { state.loading.value = false; bus.emit(BrowserEvent.Dialog(tag, "provider", message = e.message ?: "", accept = null)); return null }
        val browserClient = WVClient(wv, settings, bus, proxy, adFilter, repository) { view, crashed -> rendererGone(tag, view, crashed) }
        wv.browserClient = browserClient
        wv.webViewClient = browserClient
        wv.webChromeClient = WVCClient(wv, settings, bus, repository, { transport ->
            val tab = newTab(select = false, popup = true)
            val child = ensure(tab.tag, restore = false, load = false)
            if (child == null) { close(tab.tag); false } else { transport.webView = child; select(tab.tag); true }
        }, { p -> state.progress.value = p; state.loading.value = p < 100 }, { t -> state.title.value = t; persist(state) }, { view, callback -> _fullscreen.value = if (view != null && callback != null) view to callback else null }, { if (state.popup) close(tag) })
        runCatching { adFilter.setupWebView(wv) }
        wv.desktopModeOverride = state.desktopModeOverride.value
        if (wv.desktopModeOverride != null) wv.applySettings()
        views[tag] = wv
        if (load) { if (!restore || !runCatching { bundles.restore(tag, wv) }.getOrDefault(false)) navigate(wv, state.originalUrl.value, state) }
        state.favicon.value = favicons.load(state.observableUrl.value)
        evictIfNeeded()
        return wv
    }
    fun load(url: String, tag: String = _active.value) {
        if (tag.isBlank()) { newTab(url); return }
        val s = state(tag) ?: return
        s.observableUrl.value = WebViewUrlResolver.resolveDisplayUrl(url); s.originalUrl.value = url; s.error.value = null; s.rendererGone.value = null; s.loading.value = true
        val wv = ensure(tag, restore = false, load = false)
        if (wv != null) navigate(wv, url, s)
        persist(s)
    }
    private fun navigate(view: WV, url: String, state: WebViewState) {
        if (url.isBlank()) return
        val result = runCatching { val headers = settings.customHeaders; if (headers.isEmpty()) view.loadUrl(url) else view.loadUrl(url, headers) }
        if (result.isFailure) { state.error.value = result.exceptionOrNull()?.message ?: "common_page_error"; state.loading.value = false }
    }
    fun loadHtml(html: String) { val encoded = android.util.Base64.encodeToString(html.toByteArray(), android.util.Base64.NO_WRAP); newTab("data:text/html;base64,$encoded") }
    fun reload(tag: String = _active.value) {
        val s = state(tag) ?: return
        s.error.value = null
        if (s.rendererGone.value != null || get(tag) == null) { retry(tag); return }
        get(tag)?.reload()
    }
    fun retry(tag: String = _active.value) {
        val s = state(tag) ?: return
        recovery.clear(tag); s.error.value = null; s.rendererGone.value = null; s.loading.value = true
        val view = get(tag)
        if (view != null) navigate(view, s.originalUrl.value, s) else ensure(tag, restore = false)
    }
    fun goBack(tag: String = _active.value): Boolean { val w = get(tag) ?: return false; if (w.canGoBack()) { w.goBack(); return true }; return false }
    fun goForward(tag: String = _active.value) { get(tag)?.goForward() }
    fun stop(tag: String = _active.value) { get(tag)?.stopLoading(); state(tag)?.loading?.value = false }
    fun home(tag: String = _active.value) { load(BrowserConstants.HOME, tag) }
    fun applySettingsToAllWebViews() { views.values.forEach { it.applySettings() } }
    fun setDesktop(tag: String, value: Boolean) { state(tag)?.desktopModeOverride?.value = value; get(tag)?.desktopModeOverride = value; get(tag)?.applySettings(); reload(tag) }
    private fun rendererGone(tag: String, view: WebView, crashed: Boolean) {
        if (views[tag] !== view) return
        val s = state(tag) ?: return
        discardView(tag, save = false)
        s.loading.value = false; s.progress.value = 0; s.error.value = null; s.thumbnail.value = null
        val retry = recovery.shouldRetry(tag, SystemClock.elapsedRealtime())
        s.rendererGone.value = if (retry) null else crashed
        s.generation.value++
        if (retry) { s.loading.value = true; ensure(tag, restore = false) }
    }
    private fun discardView(tag: String, save: Boolean = true) {
        val view = views.remove(tag) ?: return
        if (save && !view.disposed) runCatching { bundles.save(tag, view) }
        (view.parent as? ViewGroup)?.removeView(view)
        runCatching { view.destroy() }
    }
    fun captureThumbnail(tag: String, window: Window?) {
        val view = get(tag)?.takeIf { !it.disposed && it.isAttachedToWindow && it.width > 0 && it.height > 0 } ?: return
        val target = window?.takeIf { it.decorView.isAttachedToWindow } ?: return
        val state = state(tag) ?: return
        val position = IntArray(2)
        view.getLocationInWindow(position)
        val rect = Rect(position[0], position[1], position[0] + view.width, position[1] + view.height)
        if (!rect.intersect(0, 0, target.decorView.width, target.decorView.height)) return
        val scale = minOf(240f / rect.width(), 360f / rect.height())
        val bitmap = runCatching { Bitmap.createBitmap((rect.width() * scale).toInt().coerceAtLeast(1), (rect.height() * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888) }.getOrNull() ?: return
        runCatching { PixelCopy.request(target, rect, bitmap, { result -> if (result == PixelCopy.SUCCESS && state(tag) === state && get(tag) === view) state.thumbnail.value = bitmap else bitmap.recycle() }, Handler(Looper.getMainLooper())) }.onFailure { bitmap.recycle() }
    }
    fun update(event: BrowserEvent) { when (event) {
        is BrowserEvent.PageStarted -> { val s = state(event.tab) ?: return; s.originalUrl.value = event.url; if (!WebViewUrlResolver.needsCanonicalLookup(event.url)) s.observableUrl.value = WebViewUrlResolver.resolveDisplayUrl(event.url); s.loading.value = true; s.error.value = null; s.rendererGone.value = null; s.favicon.value = null; s.thumbnail.value = null; s.sslCertificate.value = null; s.certificateX509.value = null; s.blockedUrls.value = emptyList() }
        is BrowserEvent.History -> { val s = state(event.tab) ?: return; if (!WebViewUrlResolver.needsCanonicalLookup(event.url)) s.observableUrl.value = WebViewUrlResolver.resolveDisplayUrl(event.url) }
        is BrowserEvent.PageFinished -> { val s = state(event.tab) ?: return; s.loading.value = false; s.progress.value = 100; if (s.error.value == null) { recovery.clear(event.tab); s.observableUrl.value = WebViewUrlResolver.resolveDisplayUrl(event.url); s.originalUrl.value = event.url; persist(s); if (event.url.startsWith("https") && s.sslCertificate.value == null) scope.launch { val cert = SslCertificateFetcher.fetch(event.url); if (cert != null && s.sslCertificate.value == null) { s.certificateX509.value = cert; s.sslCertificate.value = CertificateTools.fromX509(cert) } }; if (!WebViewUrlResolver.isHome(event.url)) scope.launch { repository.addHistory(WebViewUrlResolver.extractFinalUrl(event.url) ?: event.url, s.title.value) } } }
        is BrowserEvent.Favicon -> { val s = state(event.tab) ?: return; val resolved = WebViewUrlResolver.resolveDisplayUrl(event.url); if (event.icon != null) { s.favicon.value = event.icon; favicons.save(resolved, event.icon) } else s.favicon.value = null }
        is BrowserEvent.Certificate -> { val s = state(event.tab) ?: return; if (event.certificate != null) { s.sslCertificate.value = event.certificate; if (event.x509 != null) s.certificateX509.value = event.x509 } else { s.sslCertificate.value = null; s.certificateX509.value = null } }
        is BrowserEvent.Error -> { val s = state(event.tab) ?: return; s.error.value = event.description; s.originalUrl.value = event.url; s.loading.value = false }
        is BrowserEvent.Network -> if (event.request.errorMessage == "blocked") { val s = state(event.tab) ?: return; s.blockedUrls.value = (s.blockedUrls.value + event.request.url).distinct().takeLast(1000) }
        else -> Unit
    } }
    private fun persist(s: WebViewState) { scope.launch { repository.putTab(TabEntity(s.tag, s.observableUrl.value, s.title.value, WebViewUrlResolver.extractFinalUrl(s.observableUrl.value), System.currentTimeMillis())) } }
    fun saveAll() { views.forEach { (tag, view) -> if (!view.disposed) runCatching { bundles.save(tag, view) }; state(tag)?.let(::persist) } }
    private fun evictIfNeeded() { if (memory < 82 || views.size <= 2) return; val candidates = views.keys.filter { it != _active.value }.sortedBy { state(it)?.lastAccessed?.value ?: 0 }; val count = (views.size / 3).coerceAtLeast(1); candidates.take(count).forEach { discardView(it) }; if (candidates.isNotEmpty()) bus.emit(BrowserEvent.Toast("common_low_memory:$memory:$count")) }
    fun clearSiteData(url: String) { val host = WebViewUrlResolver.host(url); val cm = android.webkit.CookieManager.getInstance(); val cookies = cm.getCookie(url) ?: ""; cookies.split(';').forEach { val name = it.substringBefore('=').trim(); if (name.isNotBlank()) cm.setCookie(url, "$name=; Max-Age=0; Path=/") }; cm.flush(); current()?.evaluate("try{localStorage.clear();sessionStorage.clear()}catch(e){};true;"); current()?.clearCache(true); reload() }
    fun clearBrowsingData() { views.values.forEach { view -> view.clearCache(true); view.evaluate("try{localStorage.clear();sessionStorage.clear()}catch(e){};true;") }; runCatching { val cookies = android.webkit.CookieManager.getInstance(); cookies.removeAllCookies(null); cookies.flush(); android.webkit.WebStorage.getInstance().deleteAllData(); android.webkit.WebViewDatabase.getInstance(context).clearFormData() }; File(context.cacheDir, "logos").deleteRecursively() }
    fun destroy() { saveAll(); views.keys.toList().forEach { discardView(it, false) } }
}
