package com.opensource.devsurf.web

import com.opensource.devsurf.core.NetworkRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

sealed interface BrowserEvent {
    data class Console(val tab: String, val level: String, val message: String) : BrowserEvent
    data class Network(val tab: String, val request: NetworkRequest) : BrowserEvent
    data class Dom(val tab: String, val json: String) : BrowserEvent
    data class Picked(val tab: String, val path: String) : BrowserEvent
    data class Find(val tab: String, val current: Int, val total: Int) : BrowserEvent
    data class Dialog(val tab: String, val type: String, val title: String = "", val message: String = "", val accept: (() -> Unit)? = null, val reject: (() -> Unit)? = null, val onInput: ((String) -> Unit)? = null) : BrowserEvent
    data class Toast(val key: String) : BrowserEvent
    data class Download(val tab: String, val url: String, val userAgent: String = "", val contentDisposition: String = "", val mime: String = "", val length: Long = 0) : BrowserEvent
    data class NewWindow(val tab: String, val url: String) : BrowserEvent
    data class Home(val action: String, val value: String = "") : BrowserEvent
    data class Media(val tab: String, val action: String) : BrowserEvent
    data class LongPress(val tab: String, val type: String, val url: String, val text: String = "") : BrowserEvent
    data class FileChooser(val tab: String, val callback: android.webkit.ValueCallback<Array<android.net.Uri>>, val params: android.webkit.WebChromeClient.FileChooserParams) : BrowserEvent
    data class Permission(val tab: String, val origin: String, val resources: List<String>, val callback: android.webkit.PermissionRequest) : BrowserEvent
    data class Geolocation(val tab: String, val origin: String, val callback: android.webkit.GeolocationPermissions.Callback) : BrowserEvent
    data class Auth(val tab: String, val host: String, val realm: String, val handler: android.webkit.HttpAuthHandler) : BrowserEvent
    data class ClientCert(val tab: String, val host: String, val request: android.webkit.ClientCertRequest) : BrowserEvent
    data class PageStarted(val tab: String, val url: String) : BrowserEvent
    data class PageFinished(val tab: String, val url: String) : BrowserEvent
    data class History(val tab: String, val url: String) : BrowserEvent
    data class Favicon(val tab: String, val url: String, val icon: android.graphics.Bitmap?) : BrowserEvent
    data class Certificate(val tab: String, val url: String, val certificate: android.net.http.SslCertificate?, val x509: java.security.cert.X509Certificate? = null) : BrowserEvent
    data class Error(val tab: String, val url: String, val description: String) : BrowserEvent
}
class BrowserBus {
    private val _events = MutableSharedFlow<BrowserEvent>(extraBufferCapacity = 256)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val events = _events.asSharedFlow()
    fun emit(event: BrowserEvent) {
        if (!_events.tryEmit(event) && event !is BrowserEvent.Network && event !is BrowserEvent.Console) {
            scope.launch { _events.emit(event) }
        }
    }
}
