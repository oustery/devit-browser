package com.opensource.devsurf.ui

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.R
import com.opensource.devsurf.core.WebViewUrlResolver
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.vm.Overlay
import com.opensource.devsurf.web.WebViewState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

@Composable fun TopBarApp(vm: AppViewModel) {
    val active by vm.manager.active.collectAsState()
    val state = vm.manager.state(active)
    val url by (state?.observableUrl ?: remember { MutableStateFlow("") }).collectAsState()
    val loading by (state?.loading ?: remember { MutableStateFlow(false) }).collectAsState()
    val icon by (state?.favicon ?: remember { MutableStateFlow<Bitmap?>(null) }).collectAsState()
    val count by vm.manager.tabs.collectAsState()
    val menu by vm.menu.collectAsState()
    val devOpen by vm.devtools.open.collectAsState()
    // Zoom dialog state is hoisted here so it survives the menu closing (close(action) runs after setMenu(false)).
    var zoomDialog by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surface) {
        Column {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DevSurfIconButton(Icons.Filled.Terminal, stringResource(R.string.menu_devtools), { vm.devtools.setOpen(!devOpen) }, selected = devOpen, accent = true)
                Surface(
                    Modifier.weight(1f).height(46.dp).clickable { vm.setAddressOpen(true) },
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceVariant,
                    border = BorderStroke(1.dp, colors.outline.copy(alpha = .72f))
                ) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = colors.primary)
                        else if (icon != null && !WebViewUrlResolver.isHome(url)) Image(icon!!.asImageBitmap(), null, Modifier.size(20.dp))
                        else Icon(Icons.Filled.Search, null, Modifier.size(21.dp), tint = colors.onSurfaceVariant)
                        Spacer(Modifier.width(10.dp))
                        Text(if (WebViewUrlResolver.isHome(url)) stringResource(R.string.home_search_short) else url, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f), color = if (WebViewUrlResolver.isHome(url)) colors.onSurfaceVariant else colors.onSurface, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Surface(Modifier.size(44.dp).clickable { vm.setTabsSheet(true) }, shape = RoundedCornerShape(14.dp), color = colors.surfaceVariant, border = BorderStroke(1.dp, colors.outline.copy(alpha = .65f))) {
                    Box(contentAlignment = Alignment.Center) { Text(if (count.size > 99) stringResource(R.string.common_overflow) else count.size.toString(), color = colors.onSurface, style = MaterialTheme.typography.titleMedium) }
                }
                Box {
                    DevSurfIconButton(Icons.Filled.MoreVert, stringResource(R.string.common_more), { vm.setMenu(!menu) }, selected = menu)
                    // Only composed while the menu is open: a permanently-composed DropdownMenu kept
                    // re-measuring ~25 rows on every page-load state change (blocked URLs, loading),
                    // which is a constant main-thread tax and made opening feel janky.
                    if (menu) BrowserDropdownMenu(vm, menu, onZoom = { zoomDialog = true })
                }
            }
            if (!WebViewUrlResolver.isHome(url)) ToolbarShortcuts(vm)
        }
    }
    if (zoomDialog) TextZoomDialog(vm) { zoomDialog = false }
}

@Composable fun ToolbarShortcuts(vm: AppViewModel) { val shortcuts = vm.settings.shortcuts.split(',').filter { it.isNotBlank() }; if (shortcuts.isEmpty()) return; Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) { shortcuts.take(7).forEach { key -> val icon = when (key) { "back" -> Icons.AutoMirrored.Filled.ArrowBack; "forward" -> Icons.AutoMirrored.Filled.ArrowForward; "refresh" -> Icons.Filled.Refresh; "find" -> Icons.Filled.FindInPage; "share" -> Icons.Filled.Share; "save" -> Icons.Filled.Download; else -> Icons.Filled.Terminal }; IconButton({ shortcutAction(vm, key) }, Modifier.size(34.dp)) { Icon(icon, S("menu_$key"), Modifier.size(18.dp)) } } } }
private fun shortcutAction(vm: AppViewModel, key: String) { when (key) { "back" -> vm.manager.goBack(); "forward" -> vm.manager.goForward(); "refresh" -> vm.manager.reload(); "find" -> vm.devtools.setFind(true); "share" -> vm.share(vm.manager.state()?.observableUrl?.value ?: ""); "save" -> vm.openOverlay(Overlay.SavePage); "devtools" -> vm.devtools.setOpen(true) } }


@Composable fun InputAddress(vm: AppViewModel) {
    val value by vm.address.collectAsState(); val suggestions by vm.suggestions.collectAsState()
    val context = LocalContext.current
    val focus = remember { FocusRequester() }
    var clipboard by remember { mutableStateOf<String?>(null) }
    val colors = MaterialTheme.colorScheme
    LaunchedEffect(Unit) {
        focus.requestFocus()
        val copied = runCatching { val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager; val clip = manager?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0); clip?.coerceToText(context)?.toString() }.getOrNull()
        clipboard = WebViewUrlResolver.clipboardUrl(copied)
    }
    Surface(Modifier.fillMaxSize(), color = colors.background) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DevSurfIconButton(AppIcons.back, stringResource(R.string.common_back), { vm.setAddressOpen(false) })
                OutlinedTextField(value, vm::setAddress, Modifier.weight(1f).focusRequester(focus), placeholder = { Text(stringResource(R.string.suggestion_placeholder), maxLines = 1, overflow = TextOverflow.Ellipsis) }, singleLine = true, shape = RoundedCornerShape(18.dp), colors = devSurfFieldColors(), keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { vm.submit() }), trailingIcon = { if (value.isNotBlank()) IconButton({ vm.setAddress("") }) { Icon(Icons.Filled.Clear, stringResource(R.string.suggestion_clear)) } })
                DevSurfIconButton(Icons.Filled.Search, stringResource(R.string.common_search), { vm.submit() }, selected = true)
            }
            if (value.isNotBlank()) SettingItem(stringResource(R.string.suggestion_open_url), value, Icons.Filled.Search) { vm.submit(value) }
            if (value.isBlank() && clipboard != null) {
                val url = clipboard!!
                Surface(Modifier.fillMaxWidth().padding(top = 12.dp), shape = RoundedCornerShape(18.dp), color = colors.surfaceVariant, border = BorderStroke(1.dp, colors.outline.copy(alpha = .75f))) {
                    Row(Modifier.fillMaxWidth().clickable { vm.submit(url) }.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Language, null, Modifier.size(28.dp), tint = colors.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(url.removePrefix("https://").removePrefix("http://"), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
                            Text(stringResource(R.string.suggestion_clipboard), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton({ vm.setAddress(url) }) { Icon(Icons.Filled.Edit, stringResource(R.string.common_edit), tint = colors.primary) }
                    }
                }
            }
            LazyColumn { items(suggestions) { s -> SettingItem(s.label, S("suggestion_${s.type}"), Icons.Filled.History) { vm.submit(s.value) } } }
        }
    }
}

@Composable fun FindInPageBar(vm: AppViewModel) {
    val text by vm.devtools.findText.collectAsState(); val count by vm.devtools.findCount.collectAsState()
    Surface(color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .35f))) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(text, vm.devtools::find, Modifier.weight(1f), placeholder = { Text(stringResource(R.string.page_find_hint)) }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = devSurfFieldColors())
            Text(if (count.second == 0) stringResource(R.string.page_find_no_matches) else stringResource(R.string.page_find_count, count.first, count.second), Modifier.padding(horizontal = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            IconButton(vm.devtools::findPrevious) { Icon(Icons.Filled.KeyboardArrowUp, stringResource(R.string.page_find_previous)) }
            IconButton(vm.devtools::findNext) { Icon(Icons.Filled.KeyboardArrowDown, stringResource(R.string.page_find_next)) }
            IconButton({ vm.devtools.setFind(false) }) { Icon(Icons.Filled.Close, stringResource(R.string.page_find_clear)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun TabSwitcher(vm: AppViewModel) {
    val tabs by vm.manager.tabs.collectAsState(); val active by vm.manager.active.collectAsState()
    var grid by remember { mutableStateOf(vm.settings.showTabGrid) }
    var memory by remember { mutableIntStateOf(vm.manager.memory) }
    val window = LocalActivity.current?.window
    val colors = MaterialTheme.colorScheme
    val height = (LocalConfiguration.current.screenHeightDp * .76f).dp.coerceIn(280.dp, 620.dp)
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    LaunchedEffect(active) { vm.manager.captureThumbnail(active, window) }
    LaunchedEffect(Unit) { while (true) { delay(3000); memory = vm.manager.memory } }
    ModalBottomSheet(onDismissRequest = { vm.setTabsSheet(false) }, sheetState = sheet, containerColor = colors.surface, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), tonalElevation = 0.dp) {
        Column(Modifier.fillMaxWidth().height(height).padding(horizontal = 16.dp).navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column { Text(stringResource(R.string.menu_tab_count, tabs.size), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold); Text(stringResource(R.string.common_in_memory, vm.manager.inMemory, tabs.size), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.common_memory, memory), color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                    IconButton({ grid = !grid; vm.settings.showTabGrid = grid }) { Icon(if (grid) Icons.Filled.GridView else Icons.Filled.ViewList, stringResource(if (grid) R.string.menu_tab_list else R.string.menu_tab_grid), tint = colors.primary) }
                    IconButton({ vm.manager.undoClose() }, enabled = vm.manager.canUndoClose()) { Icon(Icons.Filled.Undo, stringResource(R.string.common_undo), tint = if (vm.manager.canUndoClose()) colors.primary else colors.onSurfaceVariant) }
                }
            }
            Spacer(Modifier.height(12.dp))
            if (grid) LazyVerticalGrid(GridCells.Fixed(2), modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tabs, key = { it.tag }) { tab -> TabCard(tab, active == tab.tag, true, { vm.manager.select(tab.tag); vm.setTabsSheet(false) }, { vm.manager.close(tab.tag); vm.toast("common_tab_closed") }) }
            } else LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs, key = { it.tag }) { tab -> TabCard(tab, active == tab.tag, false, { vm.manager.select(tab.tag); vm.setTabsSheet(false) }, { vm.manager.close(tab.tag); vm.toast("common_tab_closed") }) }
            }
            Spacer(Modifier.height(12.dp))
            Button({ vm.manager.newTab(); vm.setTabsSheet(false) }, Modifier.align(Alignment.End).widthIn(min = 170.dp).height(48.dp), shape = RoundedCornerShape(18.dp)) {
                Icon(Icons.Filled.Add, null, Modifier.size(23.dp)); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.common_new_tab), style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable fun TabCard(tab: WebViewState, active: Boolean, grid: Boolean, select: () -> Unit, close: () -> Unit) {
    val title by tab.title.collectAsState(); val url by tab.observableUrl.collectAsState(); val icon by tab.favicon.collectAsState(); val thumbnail by tab.thumbnail.collectAsState(); val colors = MaterialTheme.colorScheme
    val home = WebViewUrlResolver.isHome(url)
    val label = if (home) stringResource(R.string.app_name) else title.ifBlank { WebViewUrlResolver.host(url).ifBlank { stringResource(R.string.menu_tab_untitled) } }
    Surface(Modifier.fillMaxWidth().clickable(onClick = select), shape = RoundedCornerShape(18.dp), color = colors.surfaceVariant, border = BorderStroke(if (active) 2.dp else 1.dp, if (active) colors.primary else colors.outline.copy(alpha = .7f))) {
        if (grid) Column {
            TabPreview(thumbnail, icon, home, Modifier.fillMaxWidth().height(128.dp))
            TabCardLabel(label, if (home) stringResource(R.string.menu_tab_home) else WebViewUrlResolver.host(url), active, close, Modifier.fillMaxWidth())
        } else Row(verticalAlignment = Alignment.CenterVertically) {
            TabPreview(thumbnail, icon, home, Modifier.size(72.dp))
            TabCardLabel(label, if (home) stringResource(R.string.menu_tab_home) else WebViewUrlResolver.host(url), active, close, Modifier.weight(1f))
        }
    }
}

@Composable private fun TabPreview(thumbnail: Bitmap?, favicon: Bitmap?, home: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.background(colors.background), contentAlignment = Alignment.Center) {
        if (thumbnail != null) Image(thumbnail.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else if (home) Image(painterResource(R.drawable.ic_devsurf), null, Modifier.size(52.dp))
        else if (favicon != null) Image(favicon.asImageBitmap(), null, Modifier.size(36.dp))
        else Icon(Icons.Filled.Language, null, Modifier.size(36.dp), tint = colors.onSurfaceVariant)
    }
}

@Composable private fun TabCardLabel(label: String, subtitle: String, active: Boolean, close: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge, color = if (active) colors.primary else colors.onSurface)
            if (subtitle.isNotBlank()) Text(subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        IconButton(close, Modifier.size(36.dp)) { Icon(Icons.Filled.Close, stringResource(R.string.common_close_tab), Modifier.size(19.dp), tint = colors.onSurfaceVariant) }
    }
}
