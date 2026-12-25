package com.opensource.devsurf.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.BuildConfig
import kotlinx.coroutines.launch
import com.opensource.devsurf.R
import com.opensource.devsurf.core.UserAgent
import com.opensource.devsurf.core.WebViewUrlResolver
import com.opensource.devsurf.settings.SearchEngine
import com.opensource.devsurf.settings.languages
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.vm.Overlay

object SettingsController { val categories = listOf("settings_appearance", "settings_search", "settings_browser", "settings_privacy", "settings_data", "settings_developer", "settings_devtools", "settings_about") }

@Composable private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    DevSurfSectionLabel(title, Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
    Surface(Modifier.fillMaxWidth().padding(horizontal = 12.dp), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .55f))) { Column { content() } }
}

@Composable fun SettingsScreen(vm: AppViewModel) {
    val s = vm.settings
    val revision by s.revision.collectAsState()
    var dialog by remember { mutableStateOf<String?>(null) }
    var category by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val activity = LocalActivity.current
    ScreenScaffold(if (category == null) stringResource(R.string.settings_title) else S(category!!), { if (category != null) category = null else vm.closeOverlay() }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
            if (category == null) {
                SettingsGroup(stringResource(R.string.settings_about)) {
                    SettingItem(stringResource(R.string.settings_about), stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME), Icons.Filled.Info) { vm.openOverlay(Overlay.About) }
                    SettingItem(stringResource(R.string.settings_about_report), stringResource(R.string.settings_about_report_hint), Icons.Filled.Shield) { vm.pushDialog(com.opensource.devsurf.vm.DialogState("report")) }
                }
                SettingsGroup(stringResource(R.string.settings_title)) {
                    SettingsController.categories.filterNot { it == "settings_about" }.forEach { key ->
                        SettingItem(S(key), icon = when (key) {
                            "settings_appearance" -> Icons.Filled.Settings
                            "settings_search" -> Icons.Filled.Search
                            "settings_browser" -> Icons.Filled.Language
                            "settings_privacy" -> Icons.Filled.Lock
                            "settings_data" -> Icons.Filled.Storage
                            "settings_developer" -> Icons.Filled.Build
                            "settings_devtools" -> Icons.Filled.Terminal
                            else -> Icons.Filled.Info
                        }) { category = key }
                    }
                }
            } else SettingsGroup(S(category!!)) { when (category) {
        "settings_appearance" -> { SettingItem(stringResource(R.string.settings_theme), s.themeMode) { dialog = "theme" }; SettingItem(stringResource(R.string.settings_language), languages[s.appLanguage] ?: s.appLanguage) { dialog = "language" }; SettingToggle(stringResource(R.string.settings_blur), s.isUseBlurUI, stringResource(R.string.settings_blur_hint)) { s.isUseBlurUI = it } }
        "settings_search" -> SettingItem(stringResource(R.string.settings_search_engine), SearchEngine.of(s.searchEngine).title) { dialog = "engine" }
        "settings_browser" -> { SettingToggle(stringResource(R.string.settings_pull_refresh), s.isPullToRefresh) { s.isPullToRefresh = it }; SettingToggle(stringResource(R.string.settings_overscroll), s.isOverScrollMode) { s.isOverScrollMode = it }; SettingToggle(stringResource(R.string.settings_desktop), s.isDesktopMode) { if (it && s.customUserAgent.isNotBlank()) vm.toast("settings_custom_ua_delete_first") else s.isDesktopMode = it }; SettingItem(stringResource(R.string.settings_custom_ua), s.customUserAgent.ifBlank { stringResource(R.string.common_default) }) { dialog = "ua" }; SettingItem(stringResource(R.string.settings_start_page), if (s.startPage == "Custom") s.customStartPageUrl else stringResource(R.string.settings_start_home)) { dialog = "start" }; SettingItem(stringResource(R.string.settings_text_zoom), "${s.textZoom}%") { dialog = "zoom" }; SettingItem(stringResource(R.string.settings_custom_headers), "${s.customHeaders.size}") { dialog = "headers" }; SettingItem(stringResource(R.string.settings_item_webview)) { vm.openOverlay(Overlay.WebViewSettings) } }
        "settings_privacy" -> { SettingToggle(stringResource(R.string.settings_javascript), s.isJavaScriptEnabled) { s.isJavaScriptEnabled = it }; SettingToggle(stringResource(R.string.settings_adblock), s.isAdBlockEnabled) { s.isAdBlockEnabled = it }; SettingItem(stringResource(R.string.settings_adblock_filters)) { vm.openOverlay(Overlay.AdBlockFilters) }; SettingToggle(stringResource(R.string.settings_form_data), s.isSaveFormData) { s.isSaveFormData = it }; SettingToggle(stringResource(R.string.settings_dnt), s.isDoNotTrack) { s.isDoNotTrack = it }; SettingToggle(stringResource(R.string.settings_cookies), s.isCookiesEnabled) { s.isCookiesEnabled = it }; SettingToggle(stringResource(R.string.settings_third_party_cookies), s.isThirdPartyCookiesEnabled, if (!s.isCookiesEnabled) stringResource(R.string.settings_third_party_needs_cookies) else null) { if (s.isCookiesEnabled) s.isThirdPartyCookiesEnabled = it else vm.toast("settings_third_party_needs_cookies") }; SettingToggle(stringResource(R.string.settings_bypass_copy), s.isBypassCopyRestrictions) { s.isBypassCopyRestrictions = it }; SettingToggle(stringResource(R.string.settings_copy_selection), s.isCopySelectionOnly) { s.isCopySelectionOnly = it }; SettingItem(stringResource(R.string.settings_site_permissions)) { vm.openOverlay(Overlay.SitePermissions) } }
        "settings_data" -> { SettingItem(stringResource(R.string.settings_clear_history)) { dialog = "history" }; SettingItem(stringResource(R.string.settings_clear_browsing)) { dialog = "browsing" }; SettingItem(stringResource(R.string.settings_clear_all)) { dialog = "reset" }; SettingItem(stringResource(R.string.settings_cache_size), cacheSize(LocalContext.current.cacheDir)) {} }
        "settings_developer" -> { SettingToggle(stringResource(R.string.settings_eruda), s.isErudaInject, stringResource(R.string.settings_eruda_hint)) { s.isErudaInject = it }; SettingToggle(stringResource(R.string.settings_full_screenshot), s.isJsFullScreenshot) { s.isJsFullScreenshot = it } }
        "settings_devtools" -> { SettingToggle(stringResource(R.string.settings_devtools_console), s.isDevToolsConsoleEnabled) { s.isDevToolsConsoleEnabled = it }; SettingToggle(stringResource(R.string.settings_devtools_network), s.isDevToolsNetworkEnabled) { s.isDevToolsNetworkEnabled = it }; SettingToggle(stringResource(R.string.settings_devtools_proxy_all), s.isDevToolsNetworkProxyAllResources, stringResource(R.string.settings_devtools_proxy_hint)) { s.isDevToolsNetworkProxyAllResources = it }; SettingToggle(stringResource(R.string.settings_devtools_elements), s.isDevToolsElementsEnabled) { s.isDevToolsElementsEnabled = it }; SettingToggle(stringResource(R.string.settings_devtools_injector), s.isDevToolsJsInjectorEnabled) { s.isDevToolsJsInjectorEnabled = it }; SettingToggle(stringResource(R.string.settings_devtools_reset), s.isDevToolsResetOnNavigation) { s.isDevToolsResetOnNavigation = it }; SettingItem(stringResource(R.string.settings_devtools_height), "${(s.devToolsHeightFraction * 100).toInt()}%") { dialog = "height" }; SettingItem(stringResource(R.string.settings_devtools_opacity), "${(s.devToolsOpacity * 100).toInt()}%") { dialog = "opacity" } }
    } } } }; when (dialog) {
        "theme" -> SelectionDialog(stringResource(R.string.settings_theme), listOf("System" to stringResource(R.string.settings_theme_system), "Light" to stringResource(R.string.settings_theme_light), "Dark" to stringResource(R.string.settings_theme_dark)), s.themeMode, { s.themeMode = it }, { dialog = null })
        "language" -> SelectionDialog(stringResource(R.string.settings_language), languages.toList(), s.appLanguage, { s.appLanguage = it; activity?.recreate() }, { dialog = null })
        "engine" -> SelectionDialog(stringResource(R.string.settings_search_engine), SearchEngine.entries.map { it.name to it.title }, s.searchEngine, { s.searchEngine = it }, { dialog = null })
        "ua" -> CustomUADialog(vm) { dialog = null }
        "start" -> StartPageDialog(vm) { dialog = null }
        "zoom" -> TextZoomDialog(vm) { dialog = null }
        "headers" -> CustomHeadersDialog(vm) { dialog = null }
        "height" -> TextDialog(stringResource(R.string.settings_devtools_height), s.devToolsHeightFraction.toString(), onConfirm = { s.devToolsHeightFraction = it.toFloatOrNull() ?: .42f }, onDismiss = { dialog = null })
        "opacity" -> TextDialog(stringResource(R.string.settings_devtools_opacity), s.devToolsOpacity.toString(), onConfirm = { s.devToolsOpacity = it.toFloatOrNull() ?: 1f }, onDismiss = { dialog = null })
        "history" -> ConfirmationDialog(stringResource(R.string.settings_clear_history), stringResource(R.string.common_clear_history_explanation), onConfirm = { scope.launch { vm.repository.clearHistory() }; dialog = null }, onDismiss = { dialog = null })
        "browsing" -> ConfirmationDialog(stringResource(R.string.settings_clear_browsing), stringResource(R.string.common_clear_browsing_explanation), onConfirm = { vm.manager.clearBrowsingData(); dialog = null }, onDismiss = { dialog = null })
        "reset" -> ConfirmationDialog(stringResource(R.string.settings_clear_all), stringResource(R.string.common_reset_explanation), onConfirm = { vm.clearAll(); dialog = null }, onDismiss = { dialog = null })
    }
}

@Composable fun WebViewSettingsScreen(vm: AppViewModel) { val s = vm.settings; val revision by s.revision.collectAsState(); ScreenScaffold(stringResource(R.string.webview_title), vm::closeOverlay) { p -> Column(Modifier.fillMaxSize().padding(p).verticalScroll(rememberScrollState())) { Section(stringResource(R.string.webview_storage)) { SettingToggle(stringResource(R.string.webview_dom_storage), s.isDomStorageEnabled, stringResource(R.string.webview_dom_hint)) { s.isDomStorageEnabled = it }; SettingToggle(stringResource(R.string.webview_file_access), s.isFileAccessEnabled, stringResource(R.string.webview_file_hint)) { s.isFileAccessEnabled = it }; SettingToggle(stringResource(R.string.webview_content_access), s.isContentAccessEnabled, stringResource(R.string.webview_content_hint)) { s.isContentAccessEnabled = it } }; Section(stringResource(R.string.webview_display)) { SettingToggle(stringResource(R.string.webview_zoom), s.isZoomEnabled) { s.isZoomEnabled = it }; SettingToggle(stringResource(R.string.webview_builtin_zoom), s.isBuiltInZoomControls) { s.isBuiltInZoomControls = it }; SettingToggle(stringResource(R.string.webview_wide_viewport), s.isWideViewPortEnabled) { s.isWideViewPortEnabled = it }; SettingToggle(stringResource(R.string.webview_load_overview), s.isLoadWithOverviewMode) { s.isLoadWithOverviewMode = it }; SettingToggle(stringResource(R.string.webview_text_autosizing), s.isTextAutoSizingEnabled) { s.isTextAutoSizingEnabled = it }; SettingToggle(stringResource(R.string.webview_darkening), s.isAlgorithmicDarkeningEnabled, stringResource(R.string.webview_darkening_hint)) { s.isAlgorithmicDarkeningEnabled = it }; Text(stringResource(R.string.webview_text_zoom), Modifier.padding(16.dp)); Slider(s.textZoom.toFloat(), { s.textZoom = it.toInt() }, Modifier.padding(horizontal = 16.dp), valueRange = 50f..200f) }; Section(stringResource(R.string.webview_behavior)) { SettingToggle(stringResource(R.string.webview_media_gesture), s.isMediaPlaybackRequiresGesture) { s.isMediaPlaybackRequiresGesture = it }; SettingToggle(stringResource(R.string.webview_popups), s.isJsCanOpenWindows, stringResource(R.string.webview_popup_hint)) { s.isJsCanOpenWindows = it }; SettingToggle(stringResource(R.string.webview_background_playback), s.isBackgroundPlaybackEnabled, stringResource(R.string.webview_background_hint)) { s.isBackgroundPlaybackEnabled = it } }; Section(stringResource(R.string.webview_security)) { SettingItem(stringResource(R.string.webview_mixed_content), S(when (s.mixedContentMode) { 0 -> "webview_mixed_always"; 1 -> "webview_mixed_never"; else -> "webview_mixed_compatibility" })) { s.mixedContentMode = (s.mixedContentMode + 1) % 3 } }; Section(stringResource(R.string.webview_cache)) { SettingItem(stringResource(R.string.webview_cache), S(when (s.cacheMode) { -1 -> "webview_cache_default"; 1 -> "webview_cache_first"; 2 -> "webview_cache_no"; else -> "webview_cache_only" })) { s.cacheMode = when (s.cacheMode) { -1 -> 1; 1 -> 2; 2 -> 3; else -> -1 } } }; Text(stringResource(R.string.webview_runtime_hint), Modifier.padding(16.dp), color = androidx.compose.material3.MaterialTheme.colorScheme.secondary) } } }

@Composable fun CustomUADialog(vm: AppViewModel, dismiss: () -> Unit) { var tab by remember { mutableStateOf(0) }; var browser by remember { mutableStateOf("Chrome") }; var device by remember { mutableStateOf("phone") }; var os by remember { mutableStateOf("Android") }; var custom by remember { mutableStateOf(vm.settings.customUserAgent) }; androidx.compose.material3.AlertDialog(onDismissRequest = dismiss, title = { Text(stringResource(R.string.settings_custom_ua)) }, text = { Column { TabRow(tab) { Tab(tab == 0, { tab = 0 }, text = { Text(stringResource(R.string.settings_custom_ua_presets)) }); Tab(tab == 1, { tab = 1 }, text = { Text(stringResource(R.string.settings_custom_ua_constructor)) }); Tab(tab == 2, { tab = 2 }, text = { Text(stringResource(R.string.settings_custom_ua_custom)) }) }; when (tab) { 0 -> Column(Modifier.height(280.dp).verticalScroll(rememberScrollState())) { UserAgent.presets(vm.manager.current()?.getSettings()?.userAgentString ?: "").forEachIndexed { index, (name, ua) -> SettingItem(S(presetKey(index)), name) { custom = ua } } }; 1 -> { SettingItem(stringResource(R.string.settings_ua_browser), browser) { browser = listOf("Chrome", "Edge", "Firefox", "Safari", "Opera", "Samsung").let { it[(it.indexOf(browser) + 1) % it.size] } }; SettingItem(stringResource(R.string.settings_ua_device), device) { device = listOf("phone", "tablet", "desktop").let { it[(it.indexOf(device) + 1) % it.size] } }; SettingItem(stringResource(R.string.settings_ua_os), os) { os = listOf("Android", "iOS", "Windows", "macOS", "Linux").let { it[(it.indexOf(os) + 1) % it.size] } }; custom = UserAgent.construct(browser, device, os); Text(custom, Modifier.padding(8.dp)) }; else -> OutlinedTextField(custom, { custom = it }, label = { Text(stringResource(R.string.settings_custom_ua_custom)) }, modifier = Modifier.fillMaxWidth()) } } }, confirmButton = { TextButton({ if (vm.settings.isDesktopMode && custom.isNotBlank()) vm.toast("settings_custom_ua_desktop_first") else { vm.settings.customUserAgent = custom; dismiss() } }) { Text(stringResource(R.string.common_save)) } }, dismissButton = { TextButton(dismiss) { Text(stringResource(R.string.common_cancel)) } }) }
private fun presetKey(index: Int) = listOf("settings_ua_current", "settings_ua_mobile", "settings_ua_desktop_chrome", "settings_ua_desktop_edge", "settings_ua_desktop_firefox", "settings_ua_android_chrome", "settings_ua_android_firefox", "settings_ua_iphone_safari", "settings_ua_ipad_safari", "settings_ua_ipados17", "settings_ua_ios17", "settings_ua_macos_safari", "settings_ua_samsung", "settings_ua_galaxy", "settings_ua_opera", "settings_ua_googlebot", "settings_ua_bingbot", "settings_ua_crawler", "settings_ua_macos_safari")[index]

@Composable fun StartPageDialog(vm: AppViewModel, dismiss: () -> Unit) { var custom by remember { mutableStateOf(vm.settings.startPage == "Custom") }; var url by remember { mutableStateOf(vm.settings.customStartPageUrl) }; androidx.compose.material3.AlertDialog(onDismissRequest = dismiss, title = { Text(stringResource(R.string.settings_start_page)) }, text = { Column { SettingToggle(stringResource(R.string.settings_start_custom), custom) { custom = it }; if (custom) OutlinedTextField(url, { url = it }, label = { Text(stringResource(R.string.settings_start_custom_hint)) }, modifier = Modifier.fillMaxWidth()) } }, confirmButton = { TextButton({ if (!custom || WebViewUrlResolver.normalize(url) { "" }.startsWith("http")) { vm.settings.startPage = if (custom) "Custom" else "Home"; vm.settings.customStartPageUrl = url; dismiss() } else vm.toast("common_invalid_url") }) { Text(stringResource(R.string.common_save)) } }, dismissButton = { TextButton(dismiss) { Text(stringResource(R.string.common_cancel)) } }) }
@Composable fun TextZoomDialog(vm: AppViewModel, dismiss: () -> Unit) { var value by remember { mutableStateOf(vm.settings.textZoom.toFloat()) }; androidx.compose.material3.AlertDialog(onDismissRequest = dismiss, title = { Text(stringResource(R.string.settings_text_zoom)) }, text = { Column { Text(stringResource(R.string.settings_text_zoom_sample)); Slider(value, { value = it }, valueRange = 50f..200f); Text("${value.toInt()}%") } }, confirmButton = { TextButton({ vm.settings.textZoom = value.toInt(); dismiss() }) { Text(stringResource(R.string.common_save)) } }, dismissButton = { TextButton(dismiss) { Text(stringResource(R.string.common_cancel)) } }) }
@Composable fun CustomHeadersDialog(vm: AppViewModel, dismiss: () -> Unit) { var text by remember { mutableStateOf(vm.settings.customHeaders.entries.joinToString("\n") { "${it.key}: ${it.value}" }) }; androidx.compose.material3.AlertDialog(onDismissRequest = dismiss, title = { Text(stringResource(R.string.settings_custom_headers)) }, text = { OutlinedTextField(text, { text = it }, label = { Text(stringResource(R.string.settings_custom_headers_hint)) }, modifier = Modifier.fillMaxWidth(), minLines = 6) }, confirmButton = { TextButton({ vm.settings.customHeaders = text.lines().filter { it.contains(':') }.associate { it.substringBefore(':').trim() to it.substringAfter(':').trim() }; dismiss() }) { Text(stringResource(R.string.common_save)) } }, dismissButton = { TextButton(dismiss) { Text(stringResource(R.string.common_cancel)) } }) }

@Composable fun AboutScreen(vm: AppViewModel) { val context = LocalContext.current; ScreenScaffold(stringResource(R.string.settings_about), vm::closeOverlay) { p -> Column(Modifier.fillMaxSize().padding(p)) { Text(stringResource(R.string.app_name), Modifier.padding(16.dp), style = androidx.compose.material3.MaterialTheme.typography.headlineMedium); Text(stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME), Modifier.padding(horizontal = 16.dp)); Text(stringResource(R.string.settings_about_tagline), Modifier.padding(16.dp)); SettingItem(stringResource(R.string.settings_about_github), if (BuildConfig.PROJECT_URL.isBlank()) stringResource(R.string.settings_about_no_repo) else BuildConfig.PROJECT_URL) { if (BuildConfig.PROJECT_URL.isNotBlank()) context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PROJECT_URL))) }; SettingItem(stringResource(R.string.settings_about_contact), stringResource(R.string.settings_about_no_email)) { val i = Intent(Intent.ACTION_SEND).setType("text/plain"); if (BuildConfig.CONTACT_EMAIL.isNotBlank()) i.putExtra(Intent.EXTRA_EMAIL, arrayOf(BuildConfig.CONTACT_EMAIL)); context.startActivity(Intent.createChooser(i, context.getString(R.string.common_share))) }; SettingItem(stringResource(R.string.settings_about_report)) { vm.openOverlay(Overlay.ToolsHome) }; SettingItem(stringResource(R.string.settings_about_tools)) { vm.openOverlay(Overlay.ToolsHome) }; if (com.opensource.devsurf.core.CrashLog.latest(context) != null) SettingItem(stringResource(R.string.settings_about_crash), stringResource(R.string.settings_about_crash_hint)) { val f = com.opensource.devsurf.core.CrashLog.latest(context) ?: return@SettingItem; val i = Intent(android.content.Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_SUBJECT, "DevSurf crash log").putExtra(Intent.EXTRA_TEXT, runCatching { f.readText() }.getOrNull() ?: ""); context.startActivity(Intent.createChooser(i, context.getString(R.string.common_share))) }; Text(stringResource(R.string.settings_about_license), Modifier.padding(16.dp)); Text(stringResource(R.string.settings_about_local), Modifier.padding(horizontal = 16.dp)); Text(stringResource(R.string.settings_about_no_tracking), Modifier.padding(16.dp)) } } }

@Composable fun SitePermissionsScreen(vm: AppViewModel) { val permissions by vm.repository.permissions.collectAsState(initial = emptyList()); val scope = androidx.compose.runtime.rememberCoroutineScope(); ScreenScaffold(stringResource(R.string.settings_site_permissions), vm::closeOverlay) { p -> Column(Modifier.fillMaxSize().padding(p)) { Text(stringResource(R.string.common_permission_count, permissions.size), Modifier.padding(16.dp)); Button({ scope.launch { vm.repository.clearPermissions() } }, Modifier.padding(16.dp)) { Text(stringResource(R.string.common_clear_permissions)) }; permissions.forEach { p -> SettingItem(p.origin, "${p.permission}: ${p.decision}") {} } } } }
@Composable private fun cacheSize(file: java.io.File): String = formatBytes(file.walkTopDown().filter { it.isFile }.sumOf { it.length() })
