package com.opensource.devsurf.ui

import android.content.Intent
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.opensource.devsurf.R
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.vm.Overlay
import org.koin.androidx.compose.koinViewModel

@Composable fun ComposeApp(intent: Intent?) { val vm: AppViewModel = koinViewModel(); val context = LocalContext.current; val activity = LocalActivity.current; val tabs by vm.manager.tabs.collectAsState(); val active by vm.manager.active.collectAsState(); val address by vm.addressOpen.collectAsState(); val find by vm.devtools.find.collectAsState(); val tabsSheet by vm.tabsSheet.collectAsState(); val wizard by vm.wizard.collectAsState(); val coach by vm.coach.collectAsState(); val snackbar by vm.snackbar.collectAsState(); val overlays by vm.overlays.collectAsState(); val fullscreen by vm.manager.fullscreen.collectAsState(); val menu by vm.menu.collectAsState(); val snack = remember { SnackbarHostState() }; val overlay = vm.activeOverlay(); val pager = rememberPagerState(pageCount = { tabs.size }); DevSurfTheme(vm.settings) { Scaffold(snackbarHost = { SnackbarHost(snack) }) { padding -> Box(Modifier.fillMaxSize().padding(padding)) { Column(Modifier.fillMaxSize()) { TopBarApp(vm); if (find) FindInPageBar(vm); if (tabs.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.common_loading)) } else { HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth()) { index -> val tab = tabs.getOrNull(index); if (tab != null) { val error by tab.error.collectAsState(); if (error != null) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(stringResource(R.string.page_error_title)); Text(error!!); Text(stringResource(R.string.page_error_hint)); Button({ vm.manager.load(tab.originalUrl.value, tab.tag) }) { Text(stringResource(R.string.common_retry)) } } } else AndroidView(factory = { c -> FrameLayout(c).apply { val w = vm.manager.ensure(tab.tag); if (w != null) { (w.parent as? ViewGroup)?.removeView(w); addView(w, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)) } } }, modifier = Modifier.fillMaxSize(), update = { frame -> val w = vm.manager.ensure(tab.tag); if (w != null && w.parent !== frame) { (w.parent as? ViewGroup)?.removeView(w); frame.addView(w, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)) } }) } } } }; if (menu) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .48f)).clickable { vm.setMenu(false) }); Box(Modifier.align(Alignment.BottomCenter)) { DevToolsBottomSheet(vm) }; if (address) InputAddress(vm); if (coach) Box(Modifier.align(Alignment.TopEnd).padding(top = 64.dp)) { CoachMark(vm) }; if (tabsSheet) TabSwitcher(vm); if (overlay != null) AnimatedContent(overlay, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "overlay") { o -> ComposeOverlayHost(vm, o) }; if (fullscreen != null) AndroidView({ c -> FrameLayout(c).apply { val v = fullscreen!!.first; (v.parent as? ViewGroup)?.removeView(v); addView(v) } }, Modifier.fillMaxSize()); DialogsHost(vm); ContextMenuDialog(vm); PermissionDialogs(vm); if (wizard) Wizard(vm) } }; BackHandler { vm.handleBack { activity?.moveTaskToBack(true) } }; ComposeAppDevToolsWiring(vm); ComposeAppPickingCoordinator(vm); ComposeAppDownloadCoordinator(vm); LaunchedEffect(active, tabs) { val index = tabs.indexOfFirst { it.tag == active }; if (index >= 0 && index != pager.currentPage) pager.scrollToPage(index) }; LaunchedEffect(pager.currentPage) { if (tabs.isNotEmpty() && pager.currentPage in tabs.indices && tabs[pager.currentPage].tag != active) vm.manager.select(tabs[pager.currentPage].tag) }; LaunchedEffect(intent) { handleIntent(vm, intent, context) }; LaunchedEffect(snackbar) { val key = snackbar ?: return@LaunchedEffect; val text = if (key.startsWith("common_low_memory:")) { val parts = key.split(':'); context.getString(R.string.common_low_memory, parts.getOrNull(1)?.toIntOrNull() ?: 0, parts.getOrNull(2)?.toIntOrNull() ?: 0) } else { val id = context.resources.getIdentifier(key, "string", context.packageName); if (id != 0) context.getString(id) else key }; snack.showSnackbar(text); vm.clearToast() } } }

@Composable fun ComposeOverlayHost(vm: AppViewModel, overlay: Overlay) { when (overlay) { Overlay.Settings -> SettingsScreen(vm); Overlay.History -> HistoryScreen(vm); Overlay.WebViewSettings -> WebViewSettingsScreen(vm); Overlay.AdBlockFilters -> AdBlockFiltersScreen(vm); Overlay.AdBlockCustomFilter -> AdBlockCustomFilterScreen(vm); Overlay.AdBlockFilterRules -> AdBlockFilterRulesScreen(vm); Overlay.ToolsHome -> ToolsHomeScreen(vm); Overlay.NetworkLab -> NetworkLabScreen(vm); Overlay.Storage -> StorageScreen(vm); Overlay.Overrides -> OverridesScreen(vm); Overlay.ApiWorkbench -> ApiWorkbenchScreen(vm); Overlay.SavePage -> SavePageScreen(vm); Overlay.About -> AboutScreen(vm); Overlay.Shortcuts -> ShortcutsScreen(vm); Overlay.SitePermissions -> SitePermissionsScreen(vm) } }
private fun handleIntent(vm: AppViewModel, intent: Intent?, context: android.content.Context) { if (intent == null) return; when (intent.action) {
    Intent.ACTION_VIEW -> { val url = intent.dataString; if (!url.isNullOrBlank()) { if (url.startsWith("content:") || url.startsWith("file:")) { val uri = intent.data; val mime = intent.type?.takeUnless { it == "*/*" } ?: uri?.let { runCatching { context.contentResolver.getType(it) }.getOrNull() }; val htmlFile = mime?.contains("html", true) == true || url.substringBefore('?').endsWith(".html", true) || url.substringBefore('?').endsWith(".htm", true); val textFile = mime?.startsWith("text/", true) == true; val content = if (htmlFile || textFile) runCatching { uri?.let { context.contentResolver.openInputStream(it)?.bufferedReader()?.use { r -> r.readText() } } }.getOrNull() else null; if (content != null) { val html = if (textFile && !htmlFile) "<pre>" + content.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") + "</pre>" else content; vm.manager.loadHtml(html) } else vm.manager.newTab(url) } else vm.manager.newTab(url) } }
    Intent.ACTION_SEND -> { val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""; if (intent.type?.contains("html") == true || text.trimStart().startsWith("<")) vm.manager.loadHtml(text) else if (text.startsWith("http")) vm.manager.newTab(text) else vm.submit(text) }
} }
