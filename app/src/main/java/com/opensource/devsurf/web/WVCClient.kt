package com.opensource.devsurf.web

import android.net.Uri
import android.view.View
import android.webkit.GeolocationPermissions
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebView.WebViewTransport
import com.opensource.devsurf.data.BrowserRepository
import com.opensource.devsurf.settings.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WVCClient(private val wv: WV, private val settings: AppSettings, private val bus: BrowserBus, private val repository: BrowserRepository, private val openWindow: (WebViewTransport) -> Boolean, private val progress: (Int) -> Unit, private val title: (String) -> Unit, private val fullscreen: (View?, WebChromeClient.CustomViewCallback?) -> Unit, private val closeWindow: () -> Unit) : WebChromeClient() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main + kotlinx.coroutines.CoroutineExceptionHandler { _, e -> android.util.Log.w("DevSurf", "Chrome client task failed", e) })
    override fun onProgressChanged(view: WebView, newProgress: Int) { progress(newProgress) }
    override fun onReceivedTitle(view: WebView, title: String) { title(title) }
    override fun onReceivedIcon(view: WebView, icon: android.graphics.Bitmap) { wv.browserClient?.receivedIcon(view, icon) }
    override fun onJsAlert(view: WebView, url: String, message: String, result: JsResult): Boolean { bus.emit(BrowserEvent.Dialog(wv.tagId, "alert", message = message, accept = { result.confirm() }, reject = { result.cancel() })); return true }
    override fun onJsConfirm(view: WebView, url: String, message: String, result: JsResult): Boolean { bus.emit(BrowserEvent.Dialog(wv.tagId, "confirm", message = message, accept = { result.confirm() }, reject = { result.cancel() })); return true }
    override fun onJsPrompt(view: WebView, url: String, message: String, defaultValue: String, result: JsPromptResult): Boolean { bus.emit(BrowserEvent.Dialog(wv.tagId, "prompt", title = defaultValue, message = message, accept = { result.confirm(defaultValue) }, reject = { result.cancel() }, onInput = { result.confirm(it) })); return true }
    override fun onJsBeforeUnload(view: WebView, url: String, message: String, result: JsResult): Boolean { bus.emit(BrowserEvent.Dialog(wv.tagId, "beforeunload", message = message, accept = { result.confirm() }, reject = { result.cancel() })); return true }
    override fun onShowFileChooser(view: WebView, filePathCallback: ValueCallback<Array<Uri>>, fileChooserParams: FileChooserParams): Boolean { bus.emit(BrowserEvent.FileChooser(wv.tagId, filePathCallback, fileChooserParams)); return true }
    override fun onShowCustomView(view: View, callback: CustomViewCallback) { fullscreen(view, callback) }
    override fun onHideCustomView() { fullscreen(null, null) }
    override fun onCloseWindow(window: WebView) { if (window === wv) closeWindow() }
    override fun onCreateWindow(view: WebView, isDialog: Boolean, isUserGesture: Boolean, resultMsg: android.os.Message): Boolean { if (wv.disposed || !settings.isJsCanOpenWindows) { if (!wv.disposed) bus.emit(BrowserEvent.Toast("common_popup_blocked")); return false }; val transport = resultMsg.obj as? WebViewTransport ?: return false; val opened = openWindow(transport); if (opened) resultMsg.sendToTarget(); return opened }
    override fun onPermissionRequest(request: PermissionRequest) { val origin = request.origin.toString(); val names = request.resources.toList(); scope.launch { runCatching { val decisions = names.map { repository.permission(origin, it)?.decision }; if (decisions.all { it == "allow" }) request.grant(request.resources) else if (decisions.any { it == "deny" }) request.deny() else bus.emit(BrowserEvent.Permission(wv.tagId, origin, names, request)) }.onFailure { runCatching { request.deny() } } } }
    override fun onPermissionRequestCanceled(request: PermissionRequest) { runCatching { request.deny() } }
    override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) { scope.launch { runCatching { val d = repository.permission(origin, "location")?.decision; if (d == "allow") callback.invoke(origin, true, true) else if (d == "deny") callback.invoke(origin, false, true) else bus.emit(BrowserEvent.Geolocation(wv.tagId, origin, callback)) } } }
}
