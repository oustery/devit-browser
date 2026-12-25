package com.opensource.devsurf.vm

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opensource.devsurf.R
import com.opensource.devsurf.adblock.AdFilterService
import com.opensource.devsurf.adfilter.AdFilter
import com.opensource.devsurf.core.BrowserConstants
import com.opensource.devsurf.core.Json
import com.opensource.devsurf.core.WebViewUrlResolver
import com.opensource.devsurf.data.BrowserRepository
import com.opensource.devsurf.data.ToolsRepository
import com.opensource.devsurf.security.SecretStore
import com.opensource.devsurf.settings.AppSettings
import com.opensource.devsurf.settings.SearchEngine
import com.opensource.devsurf.web.BrowserBus
import com.opensource.devsurf.web.BrowserEvent
import com.opensource.devsurf.web.JsProvider
import com.opensource.devsurf.web.ProxyInterceptor
import com.opensource.devsurf.web.WebViewTabManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlin.coroutines.resume

sealed class Overlay { data object Settings : Overlay(); data object History : Overlay(); data object WebViewSettings : Overlay(); data object AdBlockFilters : Overlay(); data object AdBlockCustomFilter : Overlay(); data object AdBlockFilterRules : Overlay(); data object ToolsHome : Overlay(); data object NetworkLab : Overlay(); data object Storage : Overlay(); data object Overrides : Overlay(); data object ApiWorkbench : Overlay(); data object SavePage : Overlay(); data object About : Overlay(); data object Shortcuts : Overlay(); data object SitePermissions : Overlay() }
private val blockingDialogTypes = setOf("ssl", "safe", "auth", "clientcert", "external", "alert", "confirm", "prompt", "beforeunload")
data class DialogState(val type: String, val title: String = "", val message: String = "", val accept: (() -> Unit)? = null, val reject: (() -> Unit)? = null, val input: String? = null, val onInput: ((String) -> Unit)? = null)
data class Suggestion(val label: String, val value: String, val type: String)

class AppViewModel(private val context: Context, val settings: AppSettings, val repository: BrowserRepository, val manager: WebViewTabManager, val devtools: DevToolsViewModel, private val bus: BrowserBus, private val proxy: ProxyInterceptor, private val client: OkHttpClient, val adFilter: AdFilter, private val tools: ToolsRepository, private val secrets: SecretStore, private val filters: AdFilterService) : ViewModel() {
    private val _overlays = MutableStateFlow<List<Overlay>>(emptyList()); val overlays = _overlays.asStateFlow()
    private val _dialogs = MutableStateFlow<List<DialogState>>(emptyList()); val dialogs = _dialogs.asStateFlow()
    private val _addressOpen = MutableStateFlow(false); val addressOpen = _addressOpen.asStateFlow()
    private val _address = MutableStateFlow(""); val address = _address.asStateFlow()
    private val _suggestions = MutableStateFlow<List<Suggestion>>(emptyList()); val suggestions = _suggestions.asStateFlow()
    private val _menu = MutableStateFlow(false); val menu = _menu.asStateFlow()
    private val _tabsSheet = MutableStateFlow(false); val tabsSheet = _tabsSheet.asStateFlow()
    private val _snackbar = MutableStateFlow<String?>(null); val snackbar = _snackbar.asStateFlow()
    private val _wizard = MutableStateFlow(!settings.isWelcomeAccepted); val wizard = _wizard.asStateFlow()
    private val _coach = MutableStateFlow(false); val coach = _coach.asStateFlow()
    private val _fileChooser = MutableStateFlow<BrowserEvent.FileChooser?>(null); val fileChooser = _fileChooser.asStateFlow()
    private val _permission = MutableStateFlow<BrowserEvent.Permission?>(null); val permission = _permission.asStateFlow()
    private val _geolocation = MutableStateFlow<BrowserEvent.Geolocation?>(null); val geolocation = _geolocation.asStateFlow()
    private val _auth = MutableStateFlow<BrowserEvent.Auth?>(null); val auth = _auth.asStateFlow()
    private val _clientCert = MutableStateFlow<BrowserEvent.ClientCert?>(null); val clientCert = _clientCert
    private val _contextMenu = MutableStateFlow<BrowserEvent.LongPress?>(null); val contextMenu = _contextMenu.asStateFlow()
    val pendingDownload = MutableStateFlow<BrowserEvent.Download?>(null)
    private val _fullUrl = MutableStateFlow(false); val fullUrl = _fullUrl.asStateFlow()
    private var suggestionJob: Job? = null
    private var lastBack = 0L
    /** Key of the last launch intent handled by ComposeApp.handleIntent; prevents duplicate tabs after activity recreation. */
    var lastIntentKey: String? = null
    private inline fun safe(block: () -> Unit) { try { block() } catch (e: Throwable) { if (e is kotlinx.coroutines.CancellationException) throw e; android.util.Log.w("DevSurf", "Event handling failed", e) } }
    init { manager.initialize(); viewModelScope.launch { bus.events.collect { event -> safe { manager.update(event); when (event) {
        is BrowserEvent.Console -> devtools.addConsoleMessage(event.tab, event.level, event.message)
        is BrowserEvent.Network -> devtools.addNetworkRequest(event.tab, event.request)
        is BrowserEvent.Dom -> devtools.updateDOMTree(event.tab, event.json)
        is BrowserEvent.Picked -> devtools.picked(event.tab, event.path)
        is BrowserEvent.Find -> devtools.findResult(event.current, event.total)
        is BrowserEvent.Dialog -> pushDialog(DialogState(event.type, event.title, event.message, event.accept, event.reject, if (event.type == "prompt") event.title else null, event.onInput))
        is BrowserEvent.Toast -> toast(event.key)
        is BrowserEvent.Download -> { pendingDownload.value = event; toast("common_download_started") }
        is BrowserEvent.NewWindow -> manager.newTab(event.url)
        is BrowserEvent.Home -> homeAction(event.action, event.value)
        is BrowserEvent.Media -> if (event.action == "play") com.opensource.devsurf.media.DevSurfMediaService.start(context) else if (event.action == "pause") com.opensource.devsurf.media.DevSurfMediaService.stop(context)
        is BrowserEvent.LongPress -> _contextMenu.value = event
        is BrowserEvent.PageStarted -> devtools.clearNavigation(event.tab)
        is BrowserEvent.PageFinished -> if (devtools.selected.value == DevToolsTab.ELEMENTS && devtools.open.value) { delay(800); devtools.refreshDom() }
        is BrowserEvent.FileChooser -> _fileChooser.value = event
        is BrowserEvent.Permission -> _permission.value = event
        is BrowserEvent.Geolocation -> _geolocation.value = event
        is BrowserEvent.Auth -> _auth.value = event
        is BrowserEvent.ClientCert -> _clientCert.value = event
        else -> Unit
    } } } }; viewModelScope.launch { settings.webViewRuntimeConfigChanges.collect { safe { adFilter.setCustomEnabled(settings.isCustomFilterEnabled); manager.applySettingsToAllWebViews() } } } }
    fun openOverlay(overlay: Overlay) { _overlays.value = _overlays.value.filterNot { it == overlay } + overlay; _menu.value = false; _tabsSheet.value = false }
    fun closeOverlay() { if (_overlays.value.isNotEmpty()) { _overlays.value = _overlays.value.dropLast(1); if (_overlays.value.isEmpty() && WebViewUrlResolver.isHome(manager.state()?.observableUrl?.value ?: "")) updateHome() } }
    fun activeOverlay(): Overlay? = activeOverlayFrom(_overlays.value)
    // Pure helper: the UI must derive the active overlay from the COLLECTED overlays list
    // (reactive), not from reading the StateFlow inside composition (a plain read that
    // never invalidates — overlays opened from home/DevTools never appeared).
    fun activeOverlayFrom(list: List<Overlay>): Overlay? { val priority = listOf(Overlay.History, Overlay.WebViewSettings, Overlay.AdBlockFilters, Overlay.AdBlockCustomFilter, Overlay.AdBlockFilterRules, Overlay.Settings); return priority.firstOrNull { it in list } ?: list.lastOrNull() }
    fun pushDialog(dialog: DialogState) {
        // A pending dialog of the same blocking type would leave its WebView callback (SslErrorHandler, JsResult…)
        // unresolved forever; cancel the stale one before showing the new dialog.
        val stale = _dialogs.value.lastOrNull { it.type == dialog.type && it.type in blockingDialogTypes }
        if (stale != null) { runCatching { stale.reject?.invoke() }; _dialogs.value = _dialogs.value.filterNot { it === stale } }
        _dialogs.value = _dialogs.value + dialog
    }
    fun dismissDialog() { val d = _dialogs.value.lastOrNull(); d?.reject?.invoke(); _dialogs.value = _dialogs.value.dropLast(1) }
    fun acceptDialog() { val d = _dialogs.value.lastOrNull(); d?.accept?.invoke(); _dialogs.value = _dialogs.value.dropLast(1) }
    fun popDialog() { _dialogs.value = _dialogs.value.dropLast(1) }
    fun toast(key: String) { _snackbar.value = key }
    fun clearToast() { _snackbar.value = null }
    fun setMenu(value: Boolean) { _menu.value = value }
    fun toggleEruda() { val web = manager.current() ?: return; web.erudaOn = !web.erudaOn; if (web.erudaOn) { web.evaluate(JsProvider.getConsoleInterceptor()); web.evaluate(proxy.erudaScript()) } else web.evaluate("if(window.eruda)window.eruda.hide()") }
    fun setTabsSheet(value: Boolean) { _tabsSheet.value = value }
    fun setAddressOpen(value: Boolean) { _addressOpen.value = value; if (value) { val url = manager.state()?.observableUrl?.value ?: ""; _address.value = if (WebViewUrlResolver.isHome(url)) "" else url; updateSuggestions(_address.value) } }
    fun setAddress(value: String) { _address.value = value; updateSuggestions(value) }
    private fun updateSuggestions(value: String) { suggestionJob?.cancel(); suggestionJob = viewModelScope.launch(Dispatchers.IO) { val list = mutableListOf<Suggestion>(); if (value.isNotBlank()) { repository.searchHistory(value).take(5).forEach { list += Suggestion(it.title.ifBlank { it.url }, it.url, "history") }; repository.searches().filter { it.query.contains(value, true) }.take(3).forEach { list += Suggestion(it.query, it.query, "search") } }; _suggestions.value = list; delay(250); val endpoint = SearchEngine.of(settings.searchEngine).suggest ?: return@launch; if (value.isBlank()) return@launch; runCatching { val response = client.newCall(Request.Builder().url(endpoint + WebViewUrlResolver.encode(value)).build()).execute(); val raw = response.body?.string() ?: ""; val parsed = Json.parse(raw); val values = when (parsed) { is List<*> -> (parsed.getOrNull(1) as? List<*>) ?: parsed; is Map<*, *> -> (parsed["suggestions"] as? List<*>) ?: (parsed["results"] as? List<*>) ?: emptyList<Any>(); else -> emptyList<Any>() }; values.take(6).forEach { val s = when (it) { is String -> it; is Map<*, *> -> it["phrase"]?.toString() ?: it["value"]?.toString() ?: it["query"]?.toString(); else -> null }; if (!s.isNullOrBlank()) list += Suggestion(s, s, "suggestion") }; _suggestions.value = list.distinctBy { it.value } } } }
    fun submit(value: String = _address.value) { val url = WebViewUrlResolver.normalize(value) { SearchEngine.of(settings.searchEngine).search(it) }; if (value.isNotBlank() && !value.contains('.') && !value.contains("://")) viewModelScope.launch { repository.addSearch(value) }; manager.load(url); _addressOpen.value = false; _suggestions.value = emptyList() }
    fun openUrl(url: String, newTab: Boolean = false) { if (newTab) manager.newTab(url) else manager.load(url); _addressOpen.value = false }
    fun homeAction(action: String, value: String) { when (action) { "ready" -> updateHome(); "open" -> openUrl(value); "search" -> submit(value); "pin" -> { val pins = Json.list(settings.pinned).map { it.toString() }.toMutableList(); if (value !in pins) pins += value; settings.pinned = Json.stringify(pins); updateHome() }; "unpin" -> { settings.pinned = Json.stringify(Json.list(settings.pinned).map { it.toString() }.filterNot { it == value }); updateHome() }; "engine" -> { settings.searchEngine = value; updateHome() }; "devtools" -> devtools.setOpen(true); "console" -> devtools.setTab(DevToolsTab.CONSOLE); "network" -> devtools.setTab(DevToolsTab.NETWORK); "elements" -> devtools.setTab(DevToolsTab.ELEMENTS); "pick" -> { devtools.setTab(DevToolsTab.ELEMENTS); devtools.setPicking(true) }; "injector" -> devtools.setTab(DevToolsTab.INJECTOR); "history" -> openOverlay(Overlay.History); "settings" -> openOverlay(Overlay.Settings); "tools" -> openOverlay(Overlay.ToolsHome); "about" -> openOverlay(Overlay.About); "address" -> setAddressOpen(true) } }
    private fun updateHome() { viewModelScope.launch {
        val history = repository.recent().map { mapOf("url" to it.url, "title" to it.title, "relative" to relative(it.visitedAt)) }
        val pins = Json.list(settings.pinned)
        val localized = AppSettings.wrapLocale(context)
        val labels = mapOf(
            "search" to localized.getString(R.string.home_search), "pinned" to localized.getString(R.string.home_pinned), "pinnedEmpty" to localized.getString(R.string.home_pinned_empty),
            "history" to localized.getString(R.string.history_title), "historyAll" to localized.getString(R.string.home_history_all), "historyEmpty" to localized.getString(R.string.home_empty_history),
            "settings" to localized.getString(R.string.settings_title), "devtools" to localized.getString(R.string.menu_devtools), "tagline" to localized.getString(R.string.home_tagline),
            "privacy" to localized.getString(R.string.home_privacy), "remove" to localized.getString(R.string.home_remove_pin), "console" to localized.getString(R.string.home_quick_console),
            "network" to localized.getString(R.string.home_quick_network), "elements" to localized.getString(R.string.home_quick_elements), "injector" to localized.getString(R.string.home_quick_injector),
            "tools" to localized.getString(R.string.menu_tools), "about" to localized.getString(R.string.settings_about), "engine" to localized.getString(R.string.home_engine), "footer" to localized.getString(R.string.home_footer)
        )
        val language = localized.resources.configuration.locales[0].language
        val dark = when (settings.themeMode) { "Dark" -> true; "Light" -> false; else -> (localized.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES }
        manager.current()?.evaluate("if(window.DevSurfUpdate)window.DevSurfUpdate(${Json.stringify(mapOf("pins" to pins, "history" to history, "engine" to settings.searchEngine, "labels" to labels, "language" to language, "theme" to if (dark) "dark" else "light"))});")
    } }
    private fun relative(time: Long): String { val d = (System.currentTimeMillis() - time).coerceAtLeast(0); val localized = AppSettings.wrapLocale(context); return when { d < 60000 -> localized.getString(com.opensource.devsurf.R.string.common_now); d < 3600000 -> localized.getString(com.opensource.devsurf.R.string.common_min, d / 60000); d < 86400000 -> localized.getString(com.opensource.devsurf.R.string.common_hour, d / 3600000); else -> localized.getString(com.opensource.devsurf.R.string.common_day, d / 86400000) } }
    fun finishWizard() { settings.isWelcomeAccepted = true; _wizard.value = false; if (!settings.hasSeenCoach) _coach.value = true }
    fun dismissCoach() { _coach.value = false; settings.hasSeenCoach = true }
    fun setContextMenu(value: BrowserEvent.LongPress?) { _contextMenu.value = value }
    fun requestDownload(url: String) { if (url.isBlank()) return; pendingDownload.value = BrowserEvent.Download(manager.active.value, url, manager.current()?.getSettings()?.userAgentString ?: ""); toast("common_download_started") }
    fun clearFileChooser() { _fileChooser.value = null }
    fun clearPermission() { _permission.value = null }
    fun clearGeolocation() { _geolocation.value = null }
    fun clearAuth() { _auth.value = null }
    fun clearClientCert() { _clientCert.value = null }
    fun rememberPermission(origin: String, permission: String, decision: String) { viewModelScope.launch { repository.setPermission(origin, permission, decision) } }
    fun rememberPermissions(origin: String, permissions: List<String>, decision: String) { viewModelScope.launch { for (permission in permissions) repository.setPermission(origin, permission, decision) } }
    fun setFullUrl(value: Boolean) { _fullUrl.value = value }
    fun handleBack(moveTaskToBack: () -> Unit): Boolean { when { _dialogs.value.isNotEmpty() -> dismissDialog(); _permission.value != null -> _permission.value = null; _geolocation.value != null -> _geolocation.value = null; _auth.value != null -> _auth.value = null; _clientCert.value != null -> _clientCert.value = null; _fileChooser.value != null -> { _fileChooser.value?.callback?.onReceiveValue(null); _fileChooser.value = null }; _contextMenu.value != null -> _contextMenu.value = null; _overlays.value.isNotEmpty() -> closeOverlay(); devtools.picking.value -> devtools.setPicking(false); devtools.find.value -> devtools.setFind(false); _addressOpen.value -> _addressOpen.value = false; _menu.value -> _menu.value = false; _tabsSheet.value -> _tabsSheet.value = false; devtools.open.value -> devtools.setOpen(false); manager.goBack() -> Unit; !WebViewUrlResolver.isHome(manager.state()?.observableUrl?.value ?: "") -> manager.home(); System.currentTimeMillis() - lastBack < 2000 -> moveTaskToBack(); else -> { lastBack = System.currentTimeMillis(); toast("common_back_to_exit") } }; return true }
    fun share(url: String) { val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, url); context.startActivity(Intent.createChooser(i, context.getString(com.opensource.devsurf.R.string.common_share)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    fun external(url: String) { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
    fun clearAll() { viewModelScope.launch {
        manager.current()?.clearCache(true)
        manager.destroy()
        val cookies = runCatching { android.webkit.CookieManager.getInstance() }.getOrNull()
        if (cookies != null) withTimeoutOrNull(3000) { suspendCancellableCoroutine<Unit> { continuation -> cookies.removeAllCookies { if (continuation.isActive) continuation.resume(Unit) } } }
        runCatching { cookies?.flush(); android.webkit.WebStorage.getInstance().deleteAllData(); android.webkit.WebViewDatabase.getInstance(context).clearFormData() }
        withContext(Dispatchers.IO) {
            repository.clearAll(); tools.clearAll(); secrets.clear(); filters.clear()
            listOf("tabs", "js_scripts", "tools").forEach { java.io.File(context.filesDir, it).deleteRecursively() }
            listOf("pro_exports", "logos").forEach { java.io.File(context.cacheDir, it).deleteRecursively() }
        }
        settings.clear()
        val i = context.packageManager.getLaunchIntentForPackage(context.packageName); i?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK); if (i != null) context.startActivity(i); kotlin.system.exitProcess(0)
    } }
}
