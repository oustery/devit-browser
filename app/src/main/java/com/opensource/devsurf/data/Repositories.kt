package com.opensource.devsurf.data

import android.content.Context
import com.opensource.devsurf.core.Json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class BrowserRepository(private val db: BrowserDatabase, private val context: Context) {
    val history = db.history().pages(); val scripts = db.scripts().all(); val permissions = db.permissions().all()
    suspend fun tabs() = db.tabs().all()
    suspend fun putTab(tab: TabEntity) = db.tabs().put(tab)
    suspend fun deleteTab(tag: String) = db.tabs().delete(tag)
    suspend fun addHistory(url: String, title: String) { if (url.isNotBlank() && !url.startsWith("file:///android_asset")) db.history().add(PageHistoryEntity(url = url, title = title)) }
    suspend fun recent() = db.history().recent()
    suspend fun searchHistory(query: String) = db.history().search(query)
    suspend fun searches() = db.history().searches()
    suspend fun addSearch(query: String) = db.history().addSearch(SearchQueryEntity(query = query))
    suspend fun clearHistory() { db.history().clear(); db.history().clearSearch() }
    suspend fun consoleHistory() = db.console().all()
    suspend fun addConsole(command: String) { db.console().add(ConsoleHistoryEntity(command = command)); db.console().trim() }
    suspend fun scripts() = db.scripts().list()
    suspend fun autoScripts(start: Boolean) = db.scripts().auto(start)
    suspend fun saveScript(item: JsUserScriptEntity, content: String): Long = withContext(Dispatchers.IO) { val name = if (item.fileName.isNotBlank()) item.fileName else UUID.randomUUID().toString() + ".js"; scriptFile(name).writeText(content); db.scripts().put(item.copy(fileName = name, updatedAt = System.currentTimeMillis())) }
    suspend fun deleteScript(item: JsUserScriptEntity) { db.scripts().delete(item.id); scriptFile(item.fileName).delete() }
    fun scriptFile(name: String): File = File(context.filesDir, "js_scripts/$name").apply { parentFile?.mkdirs() }
    suspend fun permission(origin: String, permission: String) = db.permissions().get(origin, permission)
    suspend fun setPermission(origin: String, permission: String, decision: String) = db.permissions().put(SitePermissionEntity(origin, permission, decision))
    suspend fun clearPermissions() = db.permissions().clear()
    suspend fun clearAll() { db.clearAllTables(); db.console().clear() }
}

class ToolsRepository(private val db: ToolsDatabase, private val context: Context) {
    val environments = db.tools().environments(); val collections = db.tools().collections(); val saved = db.tools().saved(); val history = db.tools().history(); val overrides = db.tools().overrides()
    suspend fun putEnvironment(item: ApiEnvironmentEntity) = db.tools().putEnvironment(item)
    suspend fun deleteEnvironment(id: Long) = db.tools().deleteEnvironment(id)
    suspend fun putCollection(item: ApiCollectionEntity) = db.tools().putCollection(item)
    suspend fun deleteCollection(id: Long) = db.tools().deleteCollection(id)
    suspend fun putSaved(item: SavedApiRequestEntity) = db.tools().putSaved(item)
    suspend fun deleteSaved(id: Long) = db.tools().deleteSaved(id)
    suspend fun addHistory(item: ApiHistoryEntity) = db.tools().addHistory(item)
    suspend fun clearHistory() = db.tools().clearHistory()
    suspend fun activeOverrides() = db.tools().activeOverrides()
    suspend fun putOverride(item: OverrideRuleEntity) = db.tools().putOverride(item)
    suspend fun deleteOverride(id: Long) = db.tools().deleteOverride(id)
    fun bodyFile(name: String = UUID.randomUUID().toString()): File = File(context.filesDir, "tools/bodies/$name").apply { parentFile?.mkdirs() }
    fun overrideFile(name: String = UUID.randomUUID().toString()): File = File(context.filesDir, "tools/overrides/$name").apply { parentFile?.mkdirs() }
    fun exportFile(name: String): File = File(context.cacheDir, "pro_exports/$name").apply { parentFile?.mkdirs() }
    suspend fun clearAll() = db.clearAllTables()
    fun map(json: String): Map<String, String> = Json.obj(json).mapValues { it.value.toString() }
}
