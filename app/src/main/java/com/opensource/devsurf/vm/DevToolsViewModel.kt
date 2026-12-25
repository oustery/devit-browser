package com.opensource.devsurf.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opensource.devsurf.core.Json
import com.opensource.devsurf.core.NetworkRequest
import com.opensource.devsurf.data.BrowserRepository
import com.opensource.devsurf.settings.AppSettings
import com.opensource.devsurf.web.JsProvider
import com.opensource.devsurf.web.ProxyInterceptor
import com.opensource.devsurf.web.WebViewTabManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

 data class ConsoleMessage(val id: Long = System.nanoTime(), val level: String, val message: String, val timestamp: Long = System.currentTimeMillis(), val user: Boolean = false)
 data class DomNode(val id: String, val tag: String, val text: String = "", val attributes: Map<String, String> = emptyMap(), val children: List<DomNode> = emptyList(), val childCount: Int = children.size)
 data class DomRow(val node: DomNode, val depth: Int, val open: Boolean, val closing: Boolean = false)

enum class DevToolsTab { CONSOLE, NETWORK, ELEMENTS, INJECTOR, STORAGE }

class DevToolsViewModel(private val settings: AppSettings, private val repository: BrowserRepository, private val manager: WebViewTabManager, private val proxy: ProxyInterceptor) : ViewModel() {
    private val _console = MutableStateFlow<Map<String, List<ConsoleMessage>>>(emptyMap()); val console = _console.asStateFlow()
    private val _network = MutableStateFlow<Map<String, List<NetworkRequest>>>(emptyMap()); val network = _network.asStateFlow()
    private val _dom = MutableStateFlow<Map<String, DomNode?>>(emptyMap()); val dom = _dom.asStateFlow()
    private val _selected = MutableStateFlow<DevToolsTab>(DevToolsTab.CONSOLE); val selected = _selected.asStateFlow()
    private val _open = MutableStateFlow(false); val open = _open.asStateFlow()
    private val _picking = MutableStateFlow(false); val picking = _picking.asStateFlow()
    private val _find = MutableStateFlow(false); val find = _find.asStateFlow()
    private val _findText = MutableStateFlow(""); val findText = _findText.asStateFlow()
    private val _findCount = MutableStateFlow(0 to 0); val findCount = _findCount.asStateFlow()
    private val _height = MutableStateFlow(settings.devToolsHeightFraction); val height = _height.asStateFlow()
    private val _opacity = MutableStateFlow(settings.devToolsOpacity); val opacity = _opacity.asStateFlow()
    private val _filters = MutableStateFlow(setOf("error", "warn", "info")); val filters = _filters.asStateFlow()
    private val _selectedNode = MutableStateFlow<String?>(null); val selectedNode = _selectedNode.asStateFlow()
    private val _expanded = MutableStateFlow<Set<String>>(setOf("0")); val expanded = _expanded.asStateFlow()
    private val _networkPaused = MutableStateFlow(false); val networkPaused = _networkPaused.asStateFlow()
    private val _networkQuery = MutableStateFlow(""); val networkQuery = _networkQuery.asStateFlow()
    private val _networkCached = MutableStateFlow(true); val networkCached = _networkCached.asStateFlow()
    private val _detail = MutableStateFlow<NetworkRequest?>(null); val detail = _detail.asStateFlow()
    private val _consoleDetail = MutableStateFlow<ConsoleMessage?>(null); val consoleDetail = _consoleDetail.asStateFlow()
    private val _history = MutableStateFlow<List<String>>(emptyList()); val history = _history.asStateFlow()
    private val _styles = MutableStateFlow<Map<String, Any?>>(emptyMap()); val styles = _styles.asStateFlow()
    fun setOpen(value: Boolean) { _open.value = value; if (!value) setPicking(false) }
    fun setTab(tab: DevToolsTab) { _selected.value = tab; _open.value = true; if (tab == DevToolsTab.ELEMENTS) refreshDom() }
    fun setHeight(value: Float) { _height.value = value.coerceIn(.15f, .85f); settings.devToolsHeightFraction = _height.value }
    fun setOpacity(value: Float) { _opacity.value = value.coerceIn(.35f, 1f); settings.devToolsOpacity = _opacity.value }
    fun toggleFilter(level: String) { _filters.value = if (level in _filters.value) _filters.value - level else _filters.value + level }
    fun addConsoleMessage(tab: String, level: String, message: String, user: Boolean = false) { val l = when (level.lowercase()) { "warning" -> "warn"; "log" -> "log"; "error" -> "error"; "info" -> "info"; "user" -> "user"; else -> "info" }; val list = _console.value[tab].orEmpty() + ConsoleMessage(level = l, message = message, user = user); _console.value = _console.value + (tab to list.takeLast(1000)) }
    fun addNetworkRequest(tab: String, request: NetworkRequest) { if (_networkPaused.value) return; val list = _network.value[tab].orEmpty().toMutableList(); val same = list.indexOfFirst { it.id == request.id }; if (same >= 0) list[same] = merge(list[same], request) else { val cross = list.indexOfFirst { it.url == request.url && it.method == request.method && kotlin.math.abs(it.timestamp - request.timestamp) < 5000 && ((it.initiator == "proxy" && request.initiator in setOf("fetch", "xhr")) || (request.initiator == "proxy" && it.initiator in setOf("fetch", "xhr"))) }; if (cross >= 0) list[cross] = merge(list[cross], request) else list += request }; _network.value = _network.value + (tab to list.takeLast(1000)) }
    private fun merge(a: NetworkRequest, b: NetworkRequest): NetworkRequest = b.copy(id = if (a.id < 0) a.id else b.id, reqHeaders = if (b.reqHeaders.isEmpty()) a.reqHeaders else b.reqHeaders, respHeaders = if (b.respHeaders.isEmpty()) a.respHeaders else b.respHeaders, reqBody = b.reqBody ?: a.reqBody, respBody = b.respBody ?: a.respBody, size = if (b.size > 0) b.size else a.size, duration = if (b.duration > 0) b.duration else a.duration, status = if (b.status > 0) b.status else a.status, statusText = if (b.statusText.isNotBlank()) b.statusText else a.statusText, initiator = if (a.initiator == "proxy") a.initiator else b.initiator)
    fun clear(tab: String) { _console.value = _console.value - tab; _network.value = _network.value - tab; _dom.value = _dom.value - tab }
    fun clearNavigation(tab: String) { if (settings.isDevToolsResetOnNavigation) clear(tab) }
    fun clearConsole(tab: String) { _console.value = _console.value - tab }
    fun clearNetwork(tab: String) { _network.value = _network.value - tab }
    fun setPaused(value: Boolean) { _networkPaused.value = value }
    fun setNetworkQuery(value: String) { _networkQuery.value = value }
    fun setNetworkCached(value: Boolean) { _networkCached.value = value }
    fun selectRequest(request: NetworkRequest?) { _detail.value = request }
    fun selectConsole(message: ConsoleMessage?) { _consoleDetail.value = message }
    fun runJs(command: String, fileName: String? = null) { val tab = manager.active.value; if (command.isBlank()) return; addConsoleMessage(tab, "user", if (fileName == null) "> $command" else "> [file] $fileName", true); viewModelScope.launch { repository.addConsole(command) }; manager.current()?.evaluate(command) { value -> if (value != null && value != "null") addConsoleMessage(tab, "log", manager.current()?.jsResult(value) ?: value) } }
    fun loadHistory() { viewModelScope.launch { _history.value = repository.consoleHistory().map { it.command } } }
    fun updateDOMTree(tab: String, json: String) { val root = parseDOMNode(json) ?: return; val existing = _dom.value[tab]; _dom.value = _dom.value + (tab to if (existing != null && root.id != "0") mergeDOMSubtree(existing, root) else root) }
    fun refreshDom() { manager.current()?.evaluate(JsProvider.getDomTreeSerializer()) }
    fun selectNode(path: String) { _selectedNode.value = path; ensurePathInTree(path); manager.current()?.evaluate(JsProvider.highlightNode(path)); manager.current()?.evaluate(JsProvider.scrollToNode(path)); manager.current()?.evaluate(JsProvider.getNodeStylesSnapshot(path)) { result -> _styles.value = Json.obj(manager.current()?.jsResult(result) ?: "{}") } }
    fun picked(tab: String, path: String) { if (tab != manager.active.value) return; _selectedNode.value = path; _selected.value = DevToolsTab.ELEMENTS; _open.value = true; setPicking(false); ensurePathInTree(path); manager.current()?.evaluate(JsProvider.getDomTreeSubtree(path)); selectNode(path) }
    fun setPicking(value: Boolean) { _picking.value = value; manager.current()?.picking = value; manager.current()?.evaluate(if (value) JsProvider.getEnableElementPicker() else JsProvider.getDisableElementPicker()) }
    fun toggleExpanded(path: String) { _expanded.value = if (path in _expanded.value) _expanded.value - path else _expanded.value + path }
    fun ensurePathInTree(path: String) { val parts = path.split('.'); var prefix = ""; val set = _expanded.value.toMutableSet(); for (p in parts) { prefix = if (prefix.isEmpty()) p else "$prefix.$p"; set += prefix }; _expanded.value = set }
    fun fetchDetails(request: NetworkRequest) { viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) { val r = proxy.fetchDetails(request); _detail.value = r; addNetworkRequest(request.tab, r) } }
    fun setFind(value: Boolean) { _find.value = value; if (!value) { manager.current()?.evaluate(JsProvider.getFindInPageClear()); _findText.value = "" } }
    fun find(text: String) { _findText.value = text; manager.current()?.evaluate(JsProvider.getFindInPageSearch(text)) }
    fun findNext() { manager.current()?.evaluate(JsProvider.getFindInPageNext()) }
    fun findPrevious() { manager.current()?.evaluate(JsProvider.getFindInPagePrevious()) }
    fun findResult(current: Int, total: Int) { _findCount.value = current to total }
    companion object {
        fun parseDOMNode(json: String): DomNode? = runCatching { val m = Json.obj(json); fun node(x: Map<*, *>): DomNode { val attrs = (x["attributes"] as? Map<*, *>)?.entries?.associate { it.key.toString() to it.value.toString() } ?: emptyMap(); val children = (x["children"] as? List<*>)?.mapNotNull { (it as? Map<*, *>)?.let(::node) } ?: emptyList(); return DomNode(x["id"]?.toString() ?: "0", x["tag"]?.toString() ?: "", x["text"]?.toString() ?: "", attrs, children, (x["childCount"] as? Number)?.toInt() ?: children.size) }; node(m) }.getOrNull()
        fun mergeDOMSubtree(root: DomNode, subtree: DomNode): DomNode { if (root.id == subtree.id) return subtree; if (!subtree.id.startsWith(root.id + ".")) return root.copy(children = root.children.map { mergeDOMSubtree(it, subtree) }); val relative = subtree.id.removePrefix(root.id + "."); val next = relative.substringBefore('.').toIntOrNull() ?: return root; val children = root.children.toMutableList(); while (children.size <= next) children += DomNode("${root.id}.${children.size}", "…", childCount = 0); children[next] = mergeDOMSubtree(children[next], subtree); return root.copy(children = children) }
        fun flattenRows(root: DomNode?, expanded: Set<String>): List<DomRow> { if (root == null) return emptyList(); val rows = mutableListOf<DomRow>(); fun walk(n: DomNode, depth: Int) { val open = n.id in expanded; rows += DomRow(n, depth, open); if (open) { n.children.forEach { walk(it, depth + 1) }; if (n.children.isNotEmpty()) rows += DomRow(n, depth, false, true) } }; walk(root, 0); return rows }
    }
}
