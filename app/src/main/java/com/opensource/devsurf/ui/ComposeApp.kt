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
import androidx.compose.runtime.key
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
import com.opensource.devsurf.web.WebViewState
import org.koin.androidx.compose.koinViewModel

@Composable fun ComposeApp(intent: Intent?) { val vm: AppViewModel = koinViewModel(); val context = LocalContext.current; val activity = LocalActivity.current; val tabs by vm.manager.tabs.collectAsState(); val active by vm.manager.active.collectAsState(); val address by vm.addressOpen.collectAsState(); val find by vm.devtools.find.collectAsState(); val tabsSheet by vm.tabsSheet.collectAsState(); val wizard by vm.wizard.collectAsState(); val coach by vm.coach.collectAsState(); val snackbar by vm.snackbar.collectAsState(); val overlays by vm.overlays.collectAsState(); val fullscreen by vm.manager.fullscreen.collectAsState(); val menu by vm.menu.collectAsState(); val snack = remember { SnackbarHostState() }; val overlay = vm.activeOverlayFrom(overlays); val pager = rememberPagerState(pageCount = { tabs.size }); DevSurfTheme(vm.settings) { Scaffold(snackbarHost = { SnackbarHost(snack) }) { padding -> Box(Modifier.fillMaxSize().padding(padding)) { Column(Modifier.fillMaxSize()) { TopBarApp(vm); if (find) FindInPageBar(vm); if (tabs.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.common_loading)) } else { // userScrollEnabled=false: the pager's drag detector steals diagonal gestures from the
                    // WebView mid-fling, so pages scroll in small interrupted chunks. Tab switching
                    // stays programmatic (TabSwitcher / LaunchedEffect below), which browsers like
                    // DevSurf drive from the tab sheet anyway.
                    HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth(), userScrollEnabled = false, key = { index -> tabs.getOrNull(index)?.tag ?: "#$index" }) { index -> tabs.getOrNull(index)?.let { BrowserPage(vm, it) } } } }; if (menu) MenuScrim { vm.setMenu(false) }; Box(Modifier.align(Alignment.BottomCenter)) { DevToolsBottomSheet(vm) }; if (address) InputAddress(vm); if (coach) Box(Modifier.align(Alignment.TopEnd).padding(top = 64.dp)) { CoachMark(vm) }; if (tabsSheet) TabSwitcher(vm); if (overlay != null) AnimatedContent(overlay, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "overlay") { o -> ComposeOverlayHost(vm, o) }; if (fullscreen != null) AndroidView({ c -> FrameLayout(c).apply { val v = fullscreen!!.first; (v.parent as? ViewGroup)?.removeView(v); addView(v) } }, Modifier.fillMaxSize()); DialogsHost(vm); ContextMenuDialog(vm); PermissionDialogs(vm); if (wizard) Wizard(vm) } }; BackHandler { vm.handleBack { activity?.moveTaskToBack(true) } }; ComposeAppDevToolsWiring(vm); ComposeAppPickingCoordinator(vm); ComposeAppDownloadCoordinator(vm); LaunchedEffect(active, tabs) { val index = tabs.indexOfFirst { it.tag == active }; if (index >= 0 && index != pager.currentPage) pager.scrollToPage(index) }; LaunchedEffect(pager.currentPage) { if (tabs.isNotEmpty() && pager.currentPage in tabs.indices && tabs[pager.currentPage].tag != active) vm.manager.select(tabs[pager.currentPage].tag) }; LaunchedEffect(intent) { handleIntent(vm, intent, context) }; LaunchedEffect(snackbar) { val key = snackbar ?: return@LaunchedEffect; val text = if (key.startsWith("common_low_memory:")) { val parts = key.split(':'); context.getString(R.string.common_low_memory, parts.getOrNull(1)?.toIntOrNull() ?: 0, parts.getOrNull(2)?.toIntOrNull() ?: 0) } else { val id = context.resources.getIdentifier(key, "string", context.packageName); if (id != 0) context.getString(id) else key }; snack.showSnackbar(text); vm.clearToast() } } }

/** Scrim behind the browser menu; fades in over ~180ms so the menu doesn't pop onto a hard black flash. */
@Composable private fun MenuScrim(onDismiss: () -> Unit) {
    val alpha = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) { alpha.animateTo(1f, androidx.compose.animation.core.tween(180)) }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .48f * alpha.value)).clickable(onClick = onDismiss))
}

@Composable private fun BrowserPage(vm: AppViewModel, tab: WebViewState) {
    val error by tab.error.collectAsState()
    val renderer by tab.rendererGone.collectAsState()
    val generation by tab.generation.collectAsState()
    if (error != null || renderer != null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val title = if (renderer == true) R.string.common_page_crashed else if (renderer == false) R.string.common_page_killed else R.string.page_error_title
                Text(stringResource(title), style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                if (renderer == null && !error.isNullOrBlank()) Text(if (error == "common_page_error") stringResource(R.string.common_page_error) else error!!, Modifier.padding(top = 8.dp))
                Text(stringResource(if (renderer != null) R.string.page_renderer_retry else R.string.page_error_hint), Modifier.padding(vertical = 12.dp), color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                Button({ vm.manager.retry(tab.tag) }) { Text(stringResource(R.string.common_retry)) }
            }
        }
    } else key(tab.tag, generation) {
        AndroidView(
            factory = { c -> FrameLayout(c).apply { attachBrowserView(this, vm, tab) } },
            modifier = Modifier.fillMaxSize(),
            update = { frame -> attachBrowserView(frame, vm, tab) },
            onRelease = { frame -> frame.removeAllViews() }
        )
    }
}

private fun attachBrowserView(frame: FrameLayout, vm: AppViewModel, tab: WebViewState) {
    val view = vm.manager.ensure(tab.tag) ?: return
    if (view.parent === frame) return
    (view.parent as? ViewGroup)?.removeView(view)
    frame.removeAllViews()
    frame.addView(view, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
}

@Composable fun ComposeOverlayHost(vm: AppViewModel, overlay: Overlay) { when (overlay) { Overlay.Settings -> SettingsScreen(vm); Overlay.History -> HistoryScreen(vm); Overlay.WebViewSettings -> WebViewSettingsScreen(vm); Overlay.AdBlockFilters -> AdBlockFiltersScreen(vm); Overlay.AdBlockCustomFilter -> AdBlockCustomFilterScreen(vm); Overlay.AdBlockFilterRules -> AdBlockFilterRulesScreen(vm); Overlay.ToolsHome -> ToolsHomeScreen(vm); Overlay.NetworkLab -> NetworkLabScreen(vm); Overlay.Storage -> StorageScreen(vm); Overlay.Overrides -> OverridesScreen(vm); Overlay.ApiWorkbench -> ApiWorkbenchScreen(vm); Overlay.SavePage -> SavePageScreen(vm); Overlay.About -> AboutScreen(vm); Overlay.Shortcuts -> ShortcutsScreen(vm); Overlay.SitePermissions -> SitePermissionsScreen(vm) } }
private fun handleIntent(vm: AppViewModel, intent: Intent?, context: android.content.Context) { if (intent == null) return; val key = "${intent.action}|${intent.dataString}|${intent.type}|${intent.getStringExtra(Intent.EXTRA_TEXT)}"; if (key == vm.lastIntentKey) return; vm.lastIntentKey = key; when (intent.action) {
    Intent.ACTION_VIEW -> { val url = intent.dataString; if (!url.isNullOrBlank()) { if (url.startsWith("content:") || url.startsWith("file:")) { val uri = intent.data; val mime = intent.type?.takeUnless { it == "*/*" } ?: uri?.let { runCatching { context.contentResolver.getType(it) }.getOrNull() }; val htmlFile = mime?.contains("html", true) == true || url.substringBefore('?').endsWith(".html", true) || url.substringBefore('?').endsWith(".htm", true); val textFile = mime?.startsWith("text/", true) == true; val content = if (htmlFile || textFile) runCatching { uri?.let { context.contentResolver.openInputStream(it)?.bufferedReader()?.use { r -> r.readText() } } }.getOrNull() else null; if (content != null) { val html = if (textFile && !htmlFile) "<pre>" + content.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") + "</pre>" else content; vm.manager.loadHtml(html) } else vm.manager.newTab(url) } else vm.manager.newTab(url) } }
    Intent.ACTION_SEND -> { val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""; if (intent.type?.contains("html") == true || text.trimStart().startsWith("<")) vm.manager.loadHtml(text) else if (text.startsWith("http")) vm.manager.newTab(text) else vm.submit(text) }
} }
