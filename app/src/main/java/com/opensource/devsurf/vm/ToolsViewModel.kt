package com.opensource.devsurf.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opensource.devsurf.api.ApiClient
import com.opensource.devsurf.api.ApiOptions
import com.opensource.devsurf.api.ApiResponse
import com.opensource.devsurf.api.FormPart
import com.opensource.devsurf.core.ApiRequest
import com.opensource.devsurf.core.CurlCodec
import com.opensource.devsurf.core.Json
import com.opensource.devsurf.core.NetworkRequest
import com.opensource.devsurf.data.ApiCollectionEntity
import com.opensource.devsurf.data.ApiEnvironmentEntity
import com.opensource.devsurf.data.ApiHistoryEntity
import com.opensource.devsurf.data.OverrideRuleEntity
import com.opensource.devsurf.data.SavedApiRequestEntity
import com.opensource.devsurf.data.ToolsRepository
import com.opensource.devsurf.security.SecretStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

 data class ApiTab(val id: String = java.util.UUID.randomUUID().toString(), val name: String = "New request", val request: ApiRequest = ApiRequest(), val options: ApiOptions = ApiOptions(), val form: List<FormPart> = emptyList(), val dirty: Boolean = false, val running: Boolean = false, val state: String = "Ready", val progress: Int = 0, val response: ApiResponse? = null)

class ToolsViewModel(private val repository: ToolsRepository, private val client: ApiClient, private val secrets: SecretStore) : ViewModel() {
    val environments = repository.environments; val collections = repository.collections; val saved = repository.saved; val history = repository.history; val overrides = repository.overrides
    private val _tabs = MutableStateFlow(listOf(ApiTab())); val tabs = _tabs.asStateFlow()
    private val _active = MutableStateFlow(_tabs.value.first().id); val active = _active.asStateFlow()
    private val _activeEnvironment = MutableStateFlow<ApiEnvironmentEntity?>(null); val activeEnvironment = _activeEnvironment.asStateFlow()
    private val _closeConfirm = MutableStateFlow<String?>(null); val closeConfirm = _closeConfirm.asStateFlow()
    private val jobs = mutableMapOf<String, Job>()
    fun current(): ApiTab? = _tabs.value.firstOrNull { it.id == _active.value }
    fun select(id: String) { _active.value = id }
    fun newTab(request: ApiRequest = ApiRequest(), name: String = "New request") { val tab = ApiTab(request = request, name = name); _tabs.value += tab; _active.value = tab.id }
    fun update(transform: (ApiTab) -> ApiTab) { _tabs.value = _tabs.value.map { if (it.id == _active.value) transform(it).copy(dirty = true) else it } }
    fun setRequest(request: ApiRequest) = update { it.copy(request = request) }
    fun setOptions(options: ApiOptions) = update { it.copy(options = options) }
    fun setForm(form: List<FormPart>) = update { it.copy(form = form) }
    fun close(id: String, force: Boolean = false) { val tab = _tabs.value.firstOrNull { it.id == id } ?: return; if (!force && (tab.dirty || tab.running)) { _closeConfirm.value = id; return }; jobs[id]?.cancel(); jobs.remove(id); _tabs.value = _tabs.value.filterNot { it.id == id }; if (_tabs.value.isEmpty()) _tabs.value = listOf(ApiTab()); if (_active.value == id) _active.value = _tabs.value.last().id; _closeConfirm.value = null }
    fun cancelClose() { _closeConfirm.value = null }
    fun send() { val tab = current() ?: return; if (tab.running) return; val id = tab.id; val resolved = resolve(tab.request); jobs[id] = viewModelScope.launch { setTab(id) { it.copy(running = true, state = "Connecting", progress = 0) }; val response = client.send(resolved, tab.options, tab.form) { state, p -> setTab(id) { it.copy(state = state, progress = p) } }; setTab(id) { it.copy(running = false, state = if (response.error != null) "Failed" else if (response.truncated) "Partial" else "Complete", response = response) }; repository.addHistory(ApiHistoryEntity(method = resolved.method, url = resolved.url, responseMeta = Json.stringify(mapOf("status" to response.status, "statusText" to response.statusText, "headers" to response.headers, "size" to response.size, "duration" to response.duration, "mime" to response.mime, "filename" to response.filename, "truncated" to response.truncated)), bodyFile = response.bodyFile)) } }
    private fun setTab(id: String, transform: (ApiTab) -> ApiTab) { _tabs.value = _tabs.value.map { if (it.id == id) transform(it) else it } }
    fun cancel() { val id = _active.value; jobs[id]?.cancel(); setTab(id) { it.copy(running = false, state = "Cancelled") } }
    fun importCurl(command: String) { newTab(CurlCodec.parse(command), "Imported request") }
    fun importNetwork(request: NetworkRequest) { newTab(ApiRequest(request.method, request.url, request.reqHeaders, request.reqBody, bodyType = if (request.reqBody == null) "none" else "raw"), request.url.substringAfterLast('/').ifBlank { "Request" }) }
    fun copyCurl(): String = current()?.let { CurlCodec.toCurl(resolve(it.request)) } ?: ""
    fun saveRequest(name: String, collectionId: Long? = null) { val tab = current() ?: return; viewModelScope.launch { val ref = "auth_${tab.id}"; if (!tab.request.auth.isNullOrBlank()) secrets.save(ref, tab.request.auth); val headers = tab.request.headers.toMutableMap(); headers.entries.toList().forEach { (key, value) -> if (key.equals("Authorization", true) || key.equals("Cookie", true) || key.equals("X-Api-Key", true)) { val secretRef = "header_${tab.id}_${key.lowercase()}"; secrets.save(secretRef, value); headers[key] = "secret:$secretRef" } }; repository.putSaved(SavedApiRequestEntity(collectionId = collectionId, name = name, method = tab.request.method, url = tab.request.url, params = Json.stringify(tab.request.params), headers = Json.stringify(headers), auth = if (tab.request.auth.isNullOrBlank()) "" else ref, bodyType = tab.request.bodyType, bodyRef = if (tab.request.bodyType == "file") tab.request.file else tab.request.body, options = Json.stringify(mapOf("followRedirects" to tab.options.followRedirects, "verifyTls" to tab.options.verifyTls, "connect" to tab.options.connect, "read" to tab.options.read, "write" to tab.options.write, "overall" to tab.options.overall, "responseLimitMiB" to tab.options.responseLimitMiB, "decompress" to tab.options.decompress, "useCookies" to tab.options.useCookies)))); setTab(tab.id) { it.copy(name = name, dirty = false) } } }
    fun loadSaved(item: SavedApiRequestEntity) { val headers = repository.map(item.headers).toMutableMap(); headers.entries.toList().forEach { if (it.value.startsWith("secret:")) headers[it.key] = secrets.load(it.value.removePrefix("secret:")) ?: "" }; val options = Json.obj(item.options); newTab(ApiRequest(item.method, item.url, headers, if (item.bodyType == "file") null else item.bodyRef, repository.map(item.params), secrets.load(item.auth), item.bodyType, if (item.bodyType == "file") item.bodyRef else null), item.name); if (options.isNotEmpty()) { val id = _active.value; setTab(id) { it.copy(options = ApiOptions(options["followRedirects"] as? Boolean ?: true, options["verifyTls"] as? Boolean ?: true, (options["connect"] as? Number)?.toInt() ?: 15, (options["read"] as? Number)?.toInt() ?: 30, (options["write"] as? Number)?.toInt() ?: 30, (options["overall"] as? Number)?.toInt() ?: 0, (options["responseLimitMiB"] as? Number)?.toInt() ?: 0, options["decompress"] as? Boolean ?: true, options["useCookies"] as? Boolean ?: true), dirty = false) } } }
    fun setEnvironment(item: ApiEnvironmentEntity?) { _activeEnvironment.value = item }
    fun saveEnvironment(name: String, variables: Map<String, String>, id: Long = 0) { viewModelScope.launch { val entity = ApiEnvironmentEntity(id = id, name = name, variablesJson = Json.stringify(variables)); val savedId = repository.putEnvironment(entity); if (_activeEnvironment.value?.id == savedId) _activeEnvironment.value = entity.copy(id = savedId) } }
    fun deleteEnvironment(id: Long) { viewModelScope.launch { repository.deleteEnvironment(id); if (_activeEnvironment.value?.id == id) _activeEnvironment.value = null } }
    fun saveCollection(name: String) { viewModelScope.launch { repository.putCollection(ApiCollectionEntity(name = name)) } }
    fun deleteCollection(id: Long) { viewModelScope.launch { repository.deleteCollection(id) } }
    fun clearHistory() { viewModelScope.launch { repository.clearHistory() } }
    fun saveOverride(item: OverrideRuleEntity) { viewModelScope.launch { repository.putOverride(item) } }
    fun deleteOverride(id: Long) { viewModelScope.launch { repository.deleteOverride(id) } }
    private fun resolve(request: ApiRequest): ApiRequest {
        val vars: Map<String, String> = _activeEnvironment.value?.let { repository.map(it.variablesJson) } ?: emptyMap()
        val regex = Regex("\\{\\{([^}]+)\\}\\}")
        fun replace(s: String): String { return regex.replace(s) { match -> vars[match.groupValues[1].trim()] ?: match.value } }
        return request.copy(url = replace(request.url), headers = request.headers.mapValues { replace(it.value) }, params = request.params.mapValues { replace(it.value) }, auth = request.auth?.let(::replace), body = request.body?.let(::replace))
    }
}
