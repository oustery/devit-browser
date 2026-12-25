package com.opensource.devsurf.settings

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.webkit.WebSettings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/** Preference names are stable; all runtime WebView keys also emit a shared change. */
class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val runtime = MutableSharedFlow<Unit>(extraBufferCapacity = 1, replay = 1)
    val webViewRuntimeConfigChanges = runtime.asSharedFlow()
    private val revisionState = MutableStateFlow(0)
    val revision = revisionState.asStateFlow()
    private val boolStates = mutableMapOf<String, MutableStateFlow<Boolean>>()
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key != null) { boolStates[key]?.value = prefs.getBoolean(key, defaults[key] ?: false); revisionState.value++; if (key in runtimeKeys) runtime.tryEmit(Unit) }
    }
    init { prefs.registerOnSharedPreferenceChangeListener(listener); runtime.tryEmit(Unit) }
    val defaults = linkedMapOf(
        "isPullToRefresh" to true, "isOverScrollMode" to true, "isDesktopMode" to false,
        "isJavaScriptEnabled" to true, "isAdBlockEnabled" to true, "isSaveFormData" to true,
        "isDoNotTrack" to false, "isCookiesEnabled" to true, "isThirdPartyCookiesEnabled" to true,
        "isBypassCopyRestrictions" to false, "isCopySelectionOnly" to true,
        "isErudaInject" to false, "isJsFullScreenshot" to true,
        "isDevToolsConsoleEnabled" to true, "isDevToolsNetworkEnabled" to true,
        "isDevToolsNetworkProxyAllResources" to false, "isDevToolsElementsEnabled" to true,
        "isDevToolsJsInjectorEnabled" to true, "isDevToolsResetOnNavigation" to true,
        "isUseBlurUI" to false, "isDomStorageEnabled" to true, "isFileAccessEnabled" to false,
        "isContentAccessEnabled" to true, "isZoomEnabled" to true, "isBuiltInZoomControls" to false,
        "isWideViewPortEnabled" to true, "isLoadWithOverviewMode" to true,
        "isAlgorithmicDarkeningEnabled" to false, "isMediaPlaybackRequiresGesture" to true,
        "isJsCanOpenWindows" to true, "isTextAutoSizingEnabled" to false, "isBackgroundPlaybackEnabled" to false,
        "isWelcomeAccepted" to false, "hasSeenCoach" to false, "isCustomFilterEnabled" to true,
        "adBlockDownloadSeeded" to false, "showTabGrid" to true, "devToolsLineNumbers" to true,
        "devToolsWrapLines" to true
    )
    private val runtimeKeys = setOf("isDesktopMode", "customUserAgent", "isJavaScriptEnabled", "isDoNotTrack", "isCookiesEnabled", "isThirdPartyCookiesEnabled", "isDomStorageEnabled", "isFileAccessEnabled", "isContentAccessEnabled", "mixedContentMode", "isZoomEnabled", "isBuiltInZoomControls", "cacheMode", "isWideViewPortEnabled", "isLoadWithOverviewMode", "isAlgorithmicDarkeningEnabled", "isMediaPlaybackRequiresGesture", "isJsCanOpenWindows", "isTextAutoSizingEnabled", "textZoom", "isOverScrollMode", "isPullToRefresh", "isSaveFormData", "customHeaders", "isErudaInject", "isDevToolsConsoleEnabled", "isDevToolsNetworkEnabled", "isDevToolsNetworkProxyAllResources", "isDevToolsJsInjectorEnabled", "isAdBlockEnabled", "adBlockDisabledHosts", "isCustomFilterEnabled")
    fun bool(key: String): Boolean = prefs.getBoolean(key, defaults[key] ?: false)
    fun setBool(key: String, value: Boolean) { prefs.edit().putBoolean(key, value).apply(); boolStates[key]?.value = value; revisionState.value++; if (key in runtimeKeys) runtime.tryEmit(Unit) }
    fun boolFlow(key: String) = boolStates.getOrPut(key) { MutableStateFlow(bool(key)) }.asStateFlow()
    private fun string(key: String, fallback: String = "") = prefs.getString(key, fallback) ?: fallback
    private fun put(key: String, value: String) { prefs.edit().putString(key, value).apply(); revisionState.value++; if (key in runtimeKeys) runtime.tryEmit(Unit) }
    private fun int(key: String, fallback: Int) = prefs.getInt(key, fallback)
    private fun putInt(key: String, value: Int) { prefs.edit().putInt(key, value).apply(); revisionState.value++; if (key in runtimeKeys) runtime.tryEmit(Unit) }
    private fun float(key: String, fallback: Float) = prefs.getFloat(key, fallback)
    private fun putFloat(key: String, value: Float) { prefs.edit().putFloat(key, value).apply(); revisionState.value++ }
    var isPullToRefresh: Boolean get() = bool("isPullToRefresh"); set(v) = setBool("isPullToRefresh", v)
    var isOverScrollMode: Boolean get() = bool("isOverScrollMode"); set(v) = setBool("isOverScrollMode", v)
    var isDesktopMode: Boolean get() = bool("isDesktopMode"); set(v) = setBool("isDesktopMode", v)
    var isJavaScriptEnabled: Boolean get() = bool("isJavaScriptEnabled"); set(v) = setBool("isJavaScriptEnabled", v)
    var isAdBlockEnabled: Boolean get() = bool("isAdBlockEnabled"); set(v) = setBool("isAdBlockEnabled", v)
    var isSaveFormData: Boolean get() = bool("isSaveFormData"); set(v) = setBool("isSaveFormData", v)
    var isDoNotTrack: Boolean get() = bool("isDoNotTrack"); set(v) = setBool("isDoNotTrack", v)
    var isCookiesEnabled: Boolean get() = bool("isCookiesEnabled"); set(v) = setBool("isCookiesEnabled", v)
    var isThirdPartyCookiesEnabled: Boolean get() = bool("isThirdPartyCookiesEnabled"); set(v) = setBool("isThirdPartyCookiesEnabled", v)
    var isBypassCopyRestrictions: Boolean get() = bool("isBypassCopyRestrictions"); set(v) = setBool("isBypassCopyRestrictions", v)
    var isCopySelectionOnly: Boolean get() = bool("isCopySelectionOnly"); set(v) = setBool("isCopySelectionOnly", v)
    var isErudaInject: Boolean get() = bool("isErudaInject"); set(v) = setBool("isErudaInject", v)
    var isJsFullScreenshot: Boolean get() = bool("isJsFullScreenshot"); set(v) = setBool("isJsFullScreenshot", v)
    var isDevToolsConsoleEnabled: Boolean get() = bool("isDevToolsConsoleEnabled"); set(v) = setBool("isDevToolsConsoleEnabled", v)
    var isDevToolsNetworkEnabled: Boolean get() = bool("isDevToolsNetworkEnabled"); set(v) = setBool("isDevToolsNetworkEnabled", v)
    var isDevToolsNetworkProxyAllResources: Boolean get() = bool("isDevToolsNetworkProxyAllResources"); set(v) = setBool("isDevToolsNetworkProxyAllResources", v)
    var isDevToolsElementsEnabled: Boolean get() = bool("isDevToolsElementsEnabled"); set(v) = setBool("isDevToolsElementsEnabled", v)
    var isDevToolsJsInjectorEnabled: Boolean get() = bool("isDevToolsJsInjectorEnabled"); set(v) = setBool("isDevToolsJsInjectorEnabled", v)
    var isDevToolsResetOnNavigation: Boolean get() = bool("isDevToolsResetOnNavigation"); set(v) = setBool("isDevToolsResetOnNavigation", v)
    var isUseBlurUI: Boolean get() = bool("isUseBlurUI"); set(v) = setBool("isUseBlurUI", v)
    var isDomStorageEnabled: Boolean get() = bool("isDomStorageEnabled"); set(v) = setBool("isDomStorageEnabled", v)
    var isFileAccessEnabled: Boolean get() = bool("isFileAccessEnabled"); set(v) = setBool("isFileAccessEnabled", v)
    var isContentAccessEnabled: Boolean get() = bool("isContentAccessEnabled"); set(v) = setBool("isContentAccessEnabled", v)
    var isZoomEnabled: Boolean get() = bool("isZoomEnabled"); set(v) = setBool("isZoomEnabled", v)
    var isBuiltInZoomControls: Boolean get() = bool("isBuiltInZoomControls"); set(v) = setBool("isBuiltInZoomControls", v)
    var isWideViewPortEnabled: Boolean get() = bool("isWideViewPortEnabled"); set(v) = setBool("isWideViewPortEnabled", v)
    var isLoadWithOverviewMode: Boolean get() = bool("isLoadWithOverviewMode"); set(v) = setBool("isLoadWithOverviewMode", v)
    var isAlgorithmicDarkeningEnabled: Boolean get() = bool("isAlgorithmicDarkeningEnabled"); set(v) = setBool("isAlgorithmicDarkeningEnabled", v)
    var isMediaPlaybackRequiresGesture: Boolean get() = bool("isMediaPlaybackRequiresGesture"); set(v) = setBool("isMediaPlaybackRequiresGesture", v)
    var isJsCanOpenWindows: Boolean get() = bool("isJsCanOpenWindows"); set(v) = setBool("isJsCanOpenWindows", v)
    var isTextAutoSizingEnabled: Boolean get() = bool("isTextAutoSizingEnabled"); set(v) = setBool("isTextAutoSizingEnabled", v)
    var isBackgroundPlaybackEnabled: Boolean get() = bool("isBackgroundPlaybackEnabled"); set(v) = setBool("isBackgroundPlaybackEnabled", v)
    var isWelcomeAccepted: Boolean get() = bool("isWelcomeAccepted"); set(v) = setBool("isWelcomeAccepted", v)
    var hasSeenCoach: Boolean get() = bool("hasSeenCoach"); set(v) = setBool("hasSeenCoach", v)
    var isCustomFilterEnabled: Boolean get() = bool("isCustomFilterEnabled"); set(v) = setBool("isCustomFilterEnabled", v)
    var adBlockDownloadSeeded: Boolean get() = bool("adBlockDownloadSeeded"); set(v) = setBool("adBlockDownloadSeeded", v)
    var showTabGrid: Boolean get() = bool("showTabGrid"); set(v) = setBool("showTabGrid", v)
    var devToolsLineNumbers: Boolean get() = bool("devToolsLineNumbers"); set(v) = setBool("devToolsLineNumbers", v)
    var devToolsWrapLines: Boolean get() = bool("devToolsWrapLines"); set(v) = setBool("devToolsWrapLines", v)
    var themeMode: String get() = string("themeMode", "System"); set(v) = put("themeMode", v)
    var appLanguage: String get() = string("appLanguage", "System"); set(v) = put("appLanguage", v)
    var searchEngine: String get() = string("searchEngine", "GOOGLE"); set(v) = put("searchEngine", v)
    var customUserAgent: String get() = string("customUserAgent"); set(v) = put("customUserAgent", v)
    var startPage: String get() = string("startPage", "Home"); set(v) = put("startPage", v)
    var customStartPageUrl: String get() = string("customStartPageUrl"); set(v) = put("customStartPageUrl", v)
    var textZoom: Int get() = int("textZoom", 100); set(v) = putInt("textZoom", v.coerceIn(50, 200))
    var mixedContentMode: Int get() = int("mixedContentMode", WebSettings.MIXED_CONTENT_NEVER_ALLOW); set(v) = putInt("mixedContentMode", v)
    var cacheMode: Int get() = int("cacheMode", WebSettings.LOAD_DEFAULT); set(v) = putInt("cacheMode", v)
    var devToolsHeightFraction: Float get() = float("devToolsHeightFraction", .52f); set(v) = putFloat("devToolsHeightFraction", v.coerceIn(.15f, .85f))
    var devToolsOpacity: Float get() = float("devToolsOpacity", 1f); set(v) = putFloat("devToolsOpacity", v.coerceIn(.35f, 1f))
    var customHeaders: Map<String, String> get() = string("customHeaders").lines().filter { it.contains(':') }.associate { it.substringBefore(':').trim() to it.substringAfter(':').trim() }; set(v) = put("customHeaders", v.entries.joinToString("\n") { "${it.key}: ${it.value}" })
    var adBlockDisabledHosts: Set<String> get() = prefs.getStringSet("adBlockDisabledHosts", emptySet()) ?: emptySet(); set(v) { prefs.edit().putStringSet("adBlockDisabledHosts", v).apply(); revisionState.value++; runtime.tryEmit(Unit) }
    fun isAdBlockEnabledForUrl(url: String): Boolean = isAdBlockEnabled && host(url) !in adBlockDisabledHosts
    fun toggleAdBlockForUrl(url: String) { val h = host(url); if (h.isNotBlank()) adBlockDisabledHosts = if (h in adBlockDisabledHosts) adBlockDisabledHosts - h else adBlockDisabledHosts + h }
    var customFilter: String get() = string("customFilter"); set(v) = put("customFilter", v)
    var pinned: String get() = string("pinned", "[\"https://developer.mozilla.org\",\"https://github.com\",\"https://kotlinlang.org\"]"); set(v) = put("pinned", v)
    var shortcuts: String get() = string("shortcuts", "back,forward,refresh,find,share,save,devtools"); set(v) = put("shortcuts", v)
    var activeTab: String get() = string("activeTab"); set(v) = put("activeTab", v)
    fun clear() { prefs.edit().clear().apply(); revisionState.value++; runtime.tryEmit(Unit) }
    companion object {
        const val PREFS = "devsurf_preferences"
        fun host(url: String): String = runCatching { java.net.URI(url).host?.lowercase(Locale.ROOT) ?: "" }.getOrDefault("")
        fun wrapLocale(context: Context): Context { val tag = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("appLanguage", "System") ?: "System"; if (tag == "System") return context; val locale = Locale.forLanguageTag(tag); Locale.setDefault(locale); val config = Configuration(context.resources.configuration); config.setLocale(locale); return context.createConfigurationContext(config) }
    }
}

enum class SearchEngine(val title: String, val url: String, val suggest: String? = null) {
    GOOGLE("Google", "https://www.google.com/search?q=", "https://suggestqueries.google.com/complete/search?client=chrome&q="),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=", "https://duckduckgo.com/ac/?q="),
    BING("Bing", "https://www.bing.com/search?q="), YANDEX("Yandex", "https://yandex.com/search/?text=", "https://suggest-ff.yandex.com/suggest-ff.cgi?part="),
    ECOSIA("Ecosia", "https://www.ecosia.org/search?q=", "https://ac.ecosia.org/autocomplete?q="), BRAVE("Brave", "https://search.brave.com/search?q=", "https://search.brave.com/api/suggest?q="),
    STARTPAGE("Startpage", "https://www.startpage.com/sp/search?query="), YAHOO("Yahoo", "https://search.yahoo.com/search?p="), PERPLEXITY("Perplexity", "https://www.perplexity.ai/search?q=");
    fun search(text: String) = url + java.net.URLEncoder.encode(text, "UTF-8")
    companion object { fun of(value: String) = entries.firstOrNull { it.name == value } ?: GOOGLE }
}

val languages = linkedMapOf("System" to "System", "en" to "English", "de" to "Deutsch", "es" to "Español", "fr" to "Français", "hi" to "हिन्दी", "it" to "Italiano", "ja" to "日本語", "ko" to "한국어", "pl" to "Polski", "pt-BR" to "Português (Brasil)", "ru" to "Русский", "uk" to "Українська", "zh" to "中文")
