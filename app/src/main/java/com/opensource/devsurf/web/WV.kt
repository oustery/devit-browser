package com.opensource.devsurf.web

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.view.ActionMode
import android.view.MotionEvent
import android.view.View
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.opensource.devsurf.R
import com.opensource.devsurf.adfilter.AdFilter
import com.opensource.devsurf.adfilter.FilterWebView
import com.opensource.devsurf.core.Json
import com.opensource.devsurf.core.NetworkRequest
import com.opensource.devsurf.core.UserAgent
import com.opensource.devsurf.settings.AppSettings
import java.util.concurrent.atomic.AtomicLong

@SuppressLint("ViewConstructor", "SetJavaScriptEnabled")
class WV(context: Context, val tagId: String, val settings: AppSettings, val bus: BrowserBus, private val adFilter: AdFilter) : WebView(context), FilterWebView {
    var picking = false
    var desktopModeOverride: Boolean? = null
    var erudaOn = false
    var browserClient: WVClient? = null
    private var touchX = 0f
    private var touchY = 0f
    private var pulling = false
    private var defaultUserAgent: String? = null
    private val jsIds = AtomicLong(1)
    private val filterBridges = mutableSetOf<String>()
    @Volatile var disposed = false
        private set
    init {
        setBackgroundColor(0xFF25282D.toInt())
        addJavascriptInterface(BrowserBridge(), "DevSurfBrowser")
        addJavascriptInterface(HomeBridge(), "DevSurfHome")
        addJavascriptInterface(ClipboardBridge(), "DevSurfClipboard")
        addJavascriptInterface(MediaBridge(), "DevSurfMedia")
        addJavascriptInterface(SocketBridge(), "DevSurfSockets")
        addBridge("ElementHiding", Unit)
        addBridge("Scriptlet", Unit)
        setOnLongClickListener { longPress() }
        setDownloadListener { url, ua, cd, mime, length -> bus.emit(BrowserEvent.Download(tagId, url, ua, cd, mime, length)) }
        applySettings()
    }
    fun applySettings() {
        if (defaultUserAgent == null) defaultUserAgent = settingsForDefault().userAgentString
        val s = super.getSettings()
        s.javaScriptEnabled = this.settingsApp().isJavaScriptEnabled
        s.domStorageEnabled = settingsApp().isDomStorageEnabled
        s.allowFileAccess = settingsApp().isFileAccessEnabled
        s.allowContentAccess = settingsApp().isContentAccessEnabled
        s.setSupportZoom(settingsApp().isZoomEnabled)
        s.builtInZoomControls = settingsApp().isBuiltInZoomControls
        s.displayZoomControls = false
        s.useWideViewPort = settingsApp().isWideViewPortEnabled
        s.loadWithOverviewMode = settingsApp().isLoadWithOverviewMode
        s.textZoom = settingsApp().textZoom
        s.layoutAlgorithm = if (settingsApp().isTextAutoSizingEnabled) WebSettings.LayoutAlgorithm.TEXT_AUTOSIZING else WebSettings.LayoutAlgorithm.NORMAL
        s.mediaPlaybackRequiresUserGesture = settingsApp().isMediaPlaybackRequiresGesture
        s.javaScriptCanOpenWindowsAutomatically = settingsApp().isJsCanOpenWindows
        s.setSupportMultipleWindows(true)
        s.mixedContentMode = settingsApp().mixedContentMode
        s.cacheMode = settingsApp().cacheMode
        s.saveFormData = settingsApp().isSaveFormData
        if (Build.VERSION.SDK_INT >= 33 && WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) WebSettingsCompat.setAlgorithmicDarkeningAllowed(s, settingsApp().isAlgorithmicDarkeningEnabled)
        if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) { /* Theme is controlled by the app; no forced page inversion. */ }
        val desktop = desktopModeOverride ?: settingsApp().isDesktopMode
        s.userAgentString = when { settingsApp().customUserAgent.isNotBlank() -> settingsApp().customUserAgent; desktop -> UserAgent.CHROME; else -> defaultUserAgent }
        overScrollMode = if (settingsApp().isOverScrollMode) View.OVER_SCROLL_ALWAYS else View.OVER_SCROLL_NEVER
        CookieManager.getInstance().setAcceptCookie(settingsApp().isCookiesEnabled)
        if (Build.VERSION.SDK_INT >= 21) CookieManager.getInstance().setAcceptThirdPartyCookies(this, settingsApp().isCookiesEnabled && settingsApp().isThirdPartyCookiesEnabled)
    }
    private fun settingsApp() = settings
    private fun settingsForDefault() = super.getSettings()
    override fun addBridge(name: String, bridge: Any) { if ((name == "ElementHiding" || name == "Scriptlet") && filterBridges.add(name)) addJavascriptInterface(FilterBridgeAdapter(), name) }
    override fun evaluateJavascript(source: String) { evaluate(source) }
    fun evaluate(source: String, callback: ((String?) -> Unit)? = null) {
        if (disposed) { callback?.invoke(null); return }
        val posted = runCatching { post { if (disposed) callback?.invoke(null) else { val result = runCatching { super.evaluateJavascript(source) { callback?.invoke(it) } }; if (result.isFailure) callback?.invoke(null) } } }.getOrDefault(false)
        if (!posted) callback?.invoke(null)
    }
    override fun destroy() { if (disposed) return; disposed = true; super.destroy() }
    fun jsResult(value: String?): String = if (value == null || value == "null") "" else if (value.startsWith('"') && value.endsWith('"')) runCatching { Json.parse(value) }.getOrNull() as? String ?: value else value
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (picking && event.actionMasked == MotionEvent.ACTION_UP) { evaluate(JsProvider.getPickNodeAt(event.x.toInt(), event.y.toInt(), scale)); return true }
        if (settings.isPullToRefresh && scrollY == 0) { when (event.actionMasked) { MotionEvent.ACTION_DOWN -> { touchX = event.x; touchY = event.y; pulling = false }; MotionEvent.ACTION_MOVE -> if (event.y - touchY > 120 && Math.abs(event.x - touchX) < event.y - touchY) pulling = true; MotionEvent.ACTION_UP -> if (pulling) { pulling = false; reload(); return true } } }
        return super.onTouchEvent(event)
    }
    private fun longPress(): Boolean { val hit = hitTestResult; val type = when (hit.type) { WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE, WebView.HitTestResult.IMAGE_TYPE -> "image"; WebView.HitTestResult.SRC_ANCHOR_TYPE -> "link"; else -> "text" }; val url = hit.extra ?: ""; if (type == "text") evaluate("String(window.getSelection() || '')") { bus.emit(BrowserEvent.LongPress(tagId, type, "", jsResult(it))) } else bus.emit(BrowserEvent.LongPress(tagId, type, url)); return true }
    override fun startActionMode(callback: ActionMode.Callback): ActionMode? { if (settings.isBypassCopyRestrictions) evaluate(JsProvider.bypassCopy()); return super.startActionMode(callback) }
    override fun startActionMode(callback: ActionMode.Callback, type: Int): ActionMode? { if (settings.isBypassCopyRestrictions) evaluate(JsProvider.bypassCopy()); return super.startActionMode(callback, type) }
    inner class BrowserBridge {
        @JavascriptInterface fun receiveConsoleMessage(level: String, message: String) { bus.emit(BrowserEvent.Console(tagId, level, message)) }
        @JavascriptInterface fun receiveNetworkRequest(json: String) { val m = Json.obj(json); val id = (m["id"] as? Number)?.toLong() ?: jsIds.getAndIncrement(); val headers = (m["reqHeaders"] as? Map<*, *>)?.entries?.associate { it.key.toString() to it.value.toString() } ?: emptyMap(); val response = (m["respHeaders"] as? Map<*, *>)?.entries?.associate { it.key.toString() to it.value.toString() } ?: emptyMap(); bus.emit(BrowserEvent.Network(tagId, NetworkRequest(id, (m["timestamp"] as? Number)?.toLong() ?: System.currentTimeMillis(), m["url"]?.toString() ?: "", m["method"]?.toString() ?: "GET", (m["status"] as? Number)?.toInt() ?: 0, m["statusText"]?.toString() ?: "", m["type"]?.toString() ?: "xhr", m["initiator"]?.toString() ?: "xhr", (m["size"] as? Number)?.toLong() ?: 0, (m["duration"] as? Number)?.toLong() ?: 0, headers, response, m["reqBody"]?.toString(), m["respBody"]?.toString(), false, (m["respBody"]?.toString()?.length ?: 0) >= 200000, m["fromCache"] == true, m["failed"] == true, m["errorMessage"]?.toString(), tagId))) }
        @JavascriptInterface fun receiveDOMTree(json: String) { bus.emit(BrowserEvent.Dom(tagId, json)) }
        @JavascriptInterface fun receivePickedNode(path: String) { bus.emit(BrowserEvent.Picked(tagId, path)) }
        @JavascriptInterface fun receiveFind(current: Int, total: Int) { bus.emit(BrowserEvent.Find(tagId, current, total)) }
    }
    inner class HomeBridge { @JavascriptInterface fun action(action: String, value: String) { bus.emit(BrowserEvent.Home(action, value)) } }
    inner class ClipboardBridge { @JavascriptInterface fun copySelectionOnly(text: String) { if (settings.isCopySelectionOnly) copy(text) } }
    inner class MediaBridge { @JavascriptInterface fun action(action: String) { bus.emit(BrowserEvent.Media(tagId, action)) } }
    inner class SocketBridge { @JavascriptInterface fun receiveFrames(json: String) { val frames = Json.list(json); frames.forEach { val m = it as? Map<*, *> ?: return@forEach; bus.emit(BrowserEvent.Network(tagId, NetworkRequest(jsIds.getAndIncrement(), (m["timestamp"] as? Number)?.toLong() ?: System.currentTimeMillis(), m["url"]?.toString() ?: "", "WS", 101, "", "websocket", "websocket", m["data"]?.toString()?.length?.toLong() ?: 0, 0, emptyMap(), emptyMap(), if (m["direction"] == "sent") m["data"]?.toString() else null, if (m["direction"] == "received") m["data"]?.toString() else null, false, false, false, false, null, tagId, true))) } } }
    inner class FilterBridgeAdapter { @JavascriptInterface fun selectors(url: String): String = adFilter.selectors(url).joinToString("\n"); @JavascriptInterface fun scriptlets(url: String): String = adFilter.scriptlets(url).joinToString("\n") { it.name }; @JavascriptInterface fun noop() = Unit }
    fun copy(text: String) { val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager; cm.setPrimaryClip(ClipData.newPlainText(context.getString(R.string.common_clipboard), text)) }
}
