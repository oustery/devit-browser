package com.opensource.devsurf.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.R
import com.opensource.devsurf.core.WebViewUrlResolver
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.vm.DevToolsTab
import com.opensource.devsurf.vm.Overlay
import com.opensource.devsurf.web.WebViewState
import kotlinx.coroutines.flow.MutableStateFlow

@Composable fun TopBarApp(vm: AppViewModel) { val active by vm.manager.active.collectAsState(); val state = vm.manager.state(active); val url by (state?.observableUrl ?: remember { MutableStateFlow("") }).collectAsState(); val loading by (state?.loading ?: remember { MutableStateFlow(false) }).collectAsState(); val icon by (state?.favicon ?: remember { MutableStateFlow<Bitmap?>(null) }).collectAsState(); val count by vm.manager.tabs.collectAsState(); val menu by vm.menu.collectAsState(); val devOpen by vm.devtools.open.collectAsState(); Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) { Column { Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) { Surface(Modifier.weight(1f).height(46.dp).clickable { vm.setAddressOpen(true) }, shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceVariant) { Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) { if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else if (icon != null) Image(icon!!.asImageBitmap(), null, Modifier.size(20.dp).alpha(if (loading) 0f else 1f)) else Icon(Icons.Filled.Search, null, Modifier.size(18.dp)); Spacer(Modifier.width(10.dp)); Text(if (WebViewUrlResolver.isHome(url)) stringResource(R.string.suggestion_placeholder) else url, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)); } }; IconButton({ vm.devtools.setOpen(!devOpen) }) { Icon(Icons.Filled.Terminal, stringResource(R.string.menu_devtools), tint = if (devOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) }; Box { IconButton({ vm.setTabsSheet(true) }) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.MoreVert, stringResource(R.string.menu_tabs), Modifier.alpha(0f)); Text(count.size.toString(), color = MaterialTheme.colorScheme.onSurface) } } }; Box { IconButton({ vm.setMenu(true) }) { Icon(Icons.Filled.MoreVert, stringResource(R.string.common_more)) }; BrowserDropdownMenu(vm, menu) } }; ToolbarShortcuts(vm) } } }

@Composable fun ToolbarShortcuts(vm: AppViewModel) { val shortcuts = vm.settings.shortcuts.split(',').filter { it.isNotBlank() }; if (shortcuts.isEmpty()) return; Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) { shortcuts.take(7).forEach { key -> val icon = when (key) { "back" -> Icons.AutoMirrored.Filled.ArrowBack; "forward" -> Icons.AutoMirrored.Filled.ArrowForward; "refresh" -> Icons.Filled.Refresh; "find" -> Icons.Filled.FindInPage; "share" -> Icons.Filled.Share; "save" -> Icons.Filled.Download; else -> Icons.Filled.Terminal }; IconButton({ shortcutAction(vm, key) }, Modifier.size(34.dp)) { Icon(icon, S("menu_$key"), Modifier.size(18.dp)) } } } }
private fun shortcutAction(vm: AppViewModel, key: String) { when (key) { "back" -> vm.manager.goBack(); "forward" -> vm.manager.goForward(); "refresh" -> vm.manager.reload(); "find" -> vm.devtools.setFind(true); "share" -> vm.share(vm.manager.state()?.observableUrl?.value ?: ""); "save" -> vm.openOverlay(Overlay.SavePage); "devtools" -> vm.devtools.setOpen(true) } }

@Composable fun BrowserDropdownMenu(vm: AppViewModel, expanded: Boolean) { DropdownMenu(expanded, { vm.setMenu(false) }) { val items = listOf(Triple("menu_back", Icons.AutoMirrored.Filled.ArrowBack) { vm.manager.goBack() }, Triple("menu_forward", Icons.AutoMirrored.Filled.ArrowForward) { vm.manager.goForward() }, Triple("menu_refresh", Icons.Filled.Refresh) { vm.manager.reload() }, Triple("menu_stop", Icons.Filled.Close) { vm.manager.stop() }, Triple("menu_info", Icons.Filled.Info) { vm.pushDialog(com.opensource.devsurf.vm.DialogState("pageinfo")) }, Triple("menu_desktop", Icons.Filled.DesktopWindows) { if (vm.settings.customUserAgent.isNotBlank()) vm.toast("settings_custom_ua_delete_first") else vm.manager.setDesktop(vm.manager.active.value, !(vm.manager.state()?.desktopModeOverride?.value ?: vm.settings.isDesktopMode)) }, Triple("menu_find", Icons.Filled.FindInPage) { vm.devtools.setFind(true) }, Triple("menu_eruda_on", Icons.Filled.Terminal) { val w = vm.manager.current(); if (w != null) { w.erudaOn = !w.erudaOn; if (w.erudaOn) w.evaluate(com.opensource.devsurf.web.JsProvider.getConsoleInterceptor()) } }, Triple("menu_blocked", Icons.Filled.Shield) { vm.pushDialog(com.opensource.devsurf.vm.DialogState("blocked")) }, Triple("menu_block_element", Icons.Filled.Shield) { vm.devtools.setTab(DevToolsTab.ELEMENTS); vm.devtools.setPicking(true) }, Triple("menu_shortcuts", Icons.Filled.Settings) { vm.openOverlay(Overlay.Shortcuts) }, Triple("menu_create_shortcut", Icons.Filled.Add) { vm.toast("common_shortcut_created") }, Triple("menu_print", Icons.Filled.Print) { vm.openOverlay(Overlay.SavePage) }, Triple("menu_screenshot", Icons.Filled.Download) { vm.openOverlay(Overlay.SavePage) }, Triple("menu_share", Icons.Filled.Share) { vm.share(vm.manager.state()?.observableUrl?.value ?: "") }, Triple("menu_download", Icons.Filled.Download) { vm.openOverlay(Overlay.SavePage) }, Triple("menu_reload_clear", Icons.Filled.Refresh) { vm.manager.clearSiteData(vm.manager.state()?.observableUrl?.value ?: "") }, Triple("menu_history", Icons.Filled.History) { vm.openOverlay(Overlay.History) }, Triple("menu_settings", Icons.Filled.Settings) { vm.openOverlay(Overlay.Settings) }, Triple("menu_tools", Icons.Filled.Terminal) { vm.openOverlay(Overlay.ToolsHome) }, Triple("menu_exit", Icons.Filled.Close) { vm.pushDialog(com.opensource.devsurf.vm.DialogState("exit", accept = { android.os.Process.killProcess(android.os.Process.myPid()) })) }); items.forEach { (key, icon, action) -> DropdownMenuItem(text = { Text(S(key)) }, leadingIcon = { Icon(icon, null) }, onClick = { vm.setMenu(false); action() }) } } }

@Composable fun InputAddress(vm: AppViewModel) { val value by vm.address.collectAsState(); val suggestions by vm.suggestions.collectAsState(); Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { Column(Modifier.fillMaxSize().padding(16.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { IconButton({ vm.setAddressOpen(false) }) { Icon(AppIcons.back, stringResource(R.string.common_back)) }; OutlinedTextField(value, vm::setAddress, Modifier.weight(1f), placeholder = { Text(stringResource(R.string.suggestion_placeholder)) }, singleLine = true, trailingIcon = { if (value.isNotBlank()) IconButton({ vm.setAddress("") }) { Icon(Icons.Filled.Clear, stringResource(R.string.suggestion_clear)) } }); IconButton({ vm.submit() }) { Icon(Icons.Filled.Search, stringResource(R.string.common_search)) } }; if (value.isNotBlank()) SettingItem(stringResource(R.string.suggestion_open_url), value, Icons.Filled.Search) { vm.submit(value) }; LazyColumn { items(suggestions) { s -> SettingItem(s.label, S("suggestion_${s.type}"), Icons.Filled.History) { vm.submit(s.value) } } } } } }

@Composable fun FindInPageBar(vm: AppViewModel) { val text by vm.devtools.findText.collectAsState(); val count by vm.devtools.findCount.collectAsState(); Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) { Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) { OutlinedTextField(text, vm.devtools::find, Modifier.weight(1f), placeholder = { Text(stringResource(R.string.page_find_hint)) }, singleLine = true); Text(if (count.second == 0) stringResource(R.string.page_find_no_matches) else stringResource(R.string.page_find_count, count.first, count.second), Modifier.padding(horizontal = 8.dp)); IconButton(vm.devtools::findPrevious) { Icon(Icons.Filled.KeyboardArrowUp, stringResource(R.string.page_find_previous)) }; IconButton(vm.devtools::findNext) { Icon(Icons.Filled.KeyboardArrowDown, stringResource(R.string.page_find_next)) }; IconButton({ vm.devtools.setFind(false) }) { Icon(Icons.Filled.Close, stringResource(R.string.page_find_clear)) } } } }

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun TabSwitcher(vm: AppViewModel) { val tabs by vm.manager.tabs.collectAsState(); val active by vm.manager.active.collectAsState(); var grid by remember { mutableStateOf(vm.settings.showTabGrid) }; ModalBottomSheet(onDismissRequest = { vm.setTabsSheet(false) }) { Column(Modifier.padding(16.dp)) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(stringResource(R.string.menu_tab_count, tabs.size), style = MaterialTheme.typography.titleLarge); Row { TextButton({ grid = !grid; vm.settings.showTabGrid = grid }) { Text(if (grid) stringResource(R.string.menu_tab_list) else stringResource(R.string.menu_tab_grid)) }; TextButton({ vm.manager.undoClose() }, enabled = vm.manager.canUndoClose()) { Text(stringResource(R.string.common_undo)) }; TextButton({ vm.manager.newTab(); vm.setTabsSheet(false) }) { Icon(Icons.Filled.Add, null); Text(stringResource(R.string.common_new_tab)) } } }; Text(stringResource(R.string.common_in_memory, vm.manager.inMemory, tabs.size)); Text(stringResource(R.string.common_memory, vm.manager.memory)); Spacer(Modifier.height(12.dp)); if (grid) LazyVerticalGrid(GridCells.Fixed(2), modifier = Modifier.height(320.dp)) { items(tabs, key = { it.tag }) { tab -> TabCard(tab, active == tab.tag, { vm.manager.select(tab.tag); vm.setTabsSheet(false) }, { vm.manager.close(tab.tag); vm.toast("common_tab_closed") }) } } else LazyColumn(Modifier.height(320.dp)) { items(tabs, key = { it.tag }) { tab -> TabCard(tab, active == tab.tag, { vm.manager.select(tab.tag); vm.setTabsSheet(false) }, { vm.manager.close(tab.tag); vm.toast("common_tab_closed") }) } } } } }
@Composable fun TabCard(tab: WebViewState, active: Boolean, select: () -> Unit, close: () -> Unit) { val title by tab.title.collectAsState(); val url by tab.observableUrl.collectAsState(); Surface(Modifier.fillMaxWidth().padding(6.dp).clickable(onClick = select), shape = RoundedCornerShape(16.dp), color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = .15f) else MaterialTheme.colorScheme.surfaceVariant) { Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(if (WebViewUrlResolver.isHome(url)) stringResource(R.string.menu_tab_home) else title.ifBlank { stringResource(R.string.menu_tab_untitled) }, maxLines = 1, overflow = TextOverflow.Ellipsis); Text(url, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall) }; IconButton(close) { Icon(Icons.Filled.Close, stringResource(R.string.common_close_tab)) } } } }
