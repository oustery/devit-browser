package com.opensource.devsurf.adblock

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker.Result
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.opensource.devsurf.adfilter.AdFilter
import com.opensource.devsurf.adfilter.FilterContext
import com.opensource.devsurf.adfilter.FilterSubscription
import com.opensource.devsurf.adfilter.RuleWarning
import com.opensource.devsurf.core.Json
import com.opensource.devsurf.settings.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

class AdFilterService(private val context: Context, private val settings: AppSettings) {
    private val prefs = context.getSharedPreferences("devsurf_adblock", Context.MODE_PRIVATE)
    private val _subscriptions = MutableStateFlow<List<FilterSubscription>>(emptyList()); val subscriptions = _subscriptions.asStateFlow()
    private val _warnings = MutableStateFlow<List<RuleWarning>>(emptyList()); val warnings = _warnings.asStateFlow()
    private val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key -> if (key?.startsWith("status_") == true) { val id = key.removePrefix("status_"); val status = prefs.getString(key, null); if (status != null) { _subscriptions.value = _subscriptions.value.map { if (it.id == id) it.copy(status = status, updatedAt = if (status == "Success") System.currentTimeMillis() else it.updatedAt) else it }; persist() } } else if (key?.startsWith("warnings_") == true) { _warnings.value = Json.list(prefs.getString(key, "[]") ?: "[]").mapNotNull { val m = it as? Map<*, *> ?: return@mapNotNull null; RuleWarning((m["line"] as? Number)?.toInt() ?: 0, m["rule"]?.toString() ?: "", m["reason"]?.toString() ?: "") } } }
    val filter = AdFilter.create(object : FilterContext {
        override val filesDir: File = context.filesDir
        override fun readMetadata(key: String): String? = prefs.getString(key, null)
        override fun writeMetadata(key: String, value: String) { prefs.edit().putString(key, value).apply() }
        override fun enqueueDownload(id: String, url: String) { enqueue(id, url) }
    })
    init { prefs.registerOnSharedPreferenceChangeListener(listener); load(); filter.loadFiles(); filter.setCustom(settings.customFilter); filter.setCustomEnabled(settings.isCustomFilterEnabled); if (!settings.adBlockDownloadSeeded) { seed(); settings.adBlockDownloadSeeded = true } }
    private fun load() { val list = Json.list(prefs.getString("subscriptions", "[]") ?: "[]"); _subscriptions.value = list.mapNotNull { val m = it as? Map<*, *> ?: return@mapNotNull null; val id = m["id"].toString(); FilterSubscription(id, m["name"].toString(), m["url"].toString(), prefs.getString("status_$id", m["status"]?.toString()) ?: "Idle", (m["updatedAt"] as? Number)?.toLong() ?: 0) } }
    private fun persist() { prefs.edit().putString("subscriptions", Json.stringify(_subscriptions.value.map { mapOf("id" to it.id, "name" to it.name, "url" to it.url, "status" to it.status, "updatedAt" to it.updatedAt) })).apply() }
    private fun seed() { val raw = runCatching { context.assets.open("adblock_default_subscriptions.json").bufferedReader().use { it.readText() } }.getOrDefault("[]"); Json.list(raw).forEach { val m = it as? Map<*, *> ?: return@forEach; val id = m["id"].toString(); if (_subscriptions.value.none { it.id == id }) _subscriptions.value += FilterSubscription(id, m["name"].toString(), m["url"].toString(), "Idle") }; persist() }
    fun add(id: String = UUID.randomUUID().toString(), name: String, url: String) { if (url.isBlank()) return; _subscriptions.value = _subscriptions.value.filterNot { it.id == id } + FilterSubscription(id, name.ifBlank { url }, url); persist(); enqueue(id, url) }
    fun import(name: String, text: String) { val id = UUID.randomUUID().toString(); _subscriptions.value += FilterSubscription(id, name, "file:$name", "Installing"); persist(); val parsed = AdFilter.parse(text); _warnings.value = parsed.warnings; filter.rawFile(id).writeText(text); filter.processedFile(id).writeText(parsed.rules.joinToString("\n") { it.raw }); setStatus(id, "Success"); filter.loadFiles() }
    fun enqueue(id: String, url: String) { if (url.startsWith("file:")) return; setStatus(id, "Enqueued"); val data = Data.Builder().putString("id", id).putString("url", url).build(); val download = OneTimeWorkRequestBuilder<DownloadWorker>().setInputData(data).setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS).build(); val install = OneTimeWorkRequestBuilder<InstallationWorker>().setInputData(data).build(); WorkManager.getInstance(context).beginUniqueWork("devsurf_filter_$id", ExistingWorkPolicy.REPLACE, download).then(install).enqueue(); CoroutineScope(Dispatchers.IO + SupervisorJob() + kotlinx.coroutines.CoroutineExceptionHandler { _, e -> android.util.Log.w("DevSurf", "Filter status watch failed", e) }).launch { WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow("devsurf_filter_$id").collect { infos -> if (infos.any { it.state == WorkInfo.State.CANCELLED }) setStatus(id, "Cancelled") else if (infos.any { it.state == WorkInfo.State.FAILED }) setStatus(id, "Failed") else if (infos.isNotEmpty() && infos.all { it.state == WorkInfo.State.SUCCEEDED }) setStatus(id, "Success") } } }
    fun delete(id: String) { WorkManager.getInstance(context).cancelUniqueWork("devsurf_filter_$id"); filter.rawFile(id).delete(); filter.processedFile(id).delete(); _subscriptions.value = _subscriptions.value.filterNot { it.id == id }; persist(); filter.loadFiles() }
    fun setStatus(id: String, status: String) { prefs.edit().putString("status_$id", status).apply(); _subscriptions.value = _subscriptions.value.map { if (it.id == id) it.copy(status = status, updatedAt = if (status == "Success") System.currentTimeMillis() else it.updatedAt) else it }; persist() }
    fun setCustom(text: String): List<RuleWarning> { val warnings = filter.setCustom(text); settings.customFilter = text; _warnings.value = warnings; return warnings }
    fun rules(): List<String> = filter.allRules()
    fun clear() { _subscriptions.value.forEach { runCatching { WorkManager.getInstance(context).cancelUniqueWork("devsurf_filter_${it.id}").result.get(5, TimeUnit.SECONDS) } }; _subscriptions.value = emptyList(); _warnings.value = emptyList(); filter.setSubscriptions(emptyList()); filter.setCustom(""); prefs.edit().clear().apply(); File(context.filesDir, "adblock").deleteRecursively() }
}

class DownloadWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result { val id = inputData.getString("id") ?: return Result.failure(); val url = inputData.getString("url") ?: return Result.failure(); val prefs = applicationContext.getSharedPreferences("devsurf_adblock", Context.MODE_PRIVATE); prefs.edit().putString("status_$id", "Downloading").apply(); return try { val response = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS).build().newCall(Request.Builder().url(url).build()).execute(); if (!response.isSuccessful) { prefs.edit().putString("status_$id", "Failed").apply(); return Result.failure() }; val file = File(applicationContext.filesDir, "adblock/raw/$id.txt").apply { parentFile?.mkdirs() }; response.body?.byteStream()?.use { input -> file.outputStream().use { input.copyTo(it) } }; prefs.edit().putString("status_$id", "Installing").apply(); Result.success() } catch (e: Exception) { prefs.edit().putString("status_$id", if (coroutineContext.isActive) "Failed" else "Cancelled").apply(); Result.failure() } }
}
class InstallationWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result { val id = inputData.getString("id") ?: return Result.failure(); val prefs = applicationContext.getSharedPreferences("devsurf_adblock", Context.MODE_PRIVATE); return try { val raw = File(applicationContext.filesDir, "adblock/raw/$id.txt"); val parsed = AdFilter.parse(raw.readText()); val processed = File(applicationContext.filesDir, "adblock/processed/$id.txt").apply { parentFile?.mkdirs() }; processed.writeText(parsed.rules.joinToString("\n") { it.raw }); prefs.edit().putString("status_$id", "Success").putString("warnings_$id", Json.stringify(parsed.warnings.map { mapOf("line" to it.line, "rule" to it.rule, "reason" to it.reason) })).apply(); runCatching { AdFilter.get().loadFiles() }; Result.success() } catch (e: Exception) { prefs.edit().putString("status_$id", if (coroutineContext.isActive) "Failed" else "Cancelled").apply(); Result.failure() } }
}
