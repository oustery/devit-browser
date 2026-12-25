package com.opensource.devsurf.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.R
import com.opensource.devsurf.core.CurlCodec
import com.opensource.devsurf.core.Json
import com.opensource.devsurf.core.NetworkRequest
import com.opensource.devsurf.data.JsUserScriptEntity
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.vm.DevToolsTab
import com.opensource.devsurf.vm.DevToolsViewModel
import com.opensource.devsurf.vm.Overlay
import com.opensource.devsurf.web.JsProvider
import kotlinx.coroutines.launch

@Composable fun DevToolsBottomSheet(vm: AppViewModel) {
    val d = vm.devtools
    val open by d.open.collectAsState(); val picking by d.picking.collectAsState(); val tab by d.selected.collectAsState()
    val height by d.height.collectAsState(); val opacity by d.opacity.collectAsState()
    var options by remember { mutableStateOf(false) }
    val tabScroll = rememberScrollState()
    if (!open || picking) return
    val tabs = listOfNotNull(
        if (vm.settings.isDevToolsConsoleEnabled) DevToolsTab.CONSOLE else null,
        if (vm.settings.isDevToolsNetworkEnabled) DevToolsTab.NETWORK else null,
        if (vm.settings.isDevToolsElementsEnabled) DevToolsTab.ELEMENTS else null,
        if (vm.settings.isDevToolsJsInjectorEnabled) DevToolsTab.INJECTOR else null,
        DevToolsTab.STORAGE
    )
    val selected = if (tab in tabs) tab else tabs.first()
    val colors = MaterialTheme.colorScheme
    LaunchedEffect(selected) { val index = tabs.indexOf(selected); val target = when { index >= 3 -> tabScroll.maxValue; index == 2 -> tabScroll.maxValue / 2; else -> 0 }; tabScroll.animateScrollTo(target) }
    Surface(
        Modifier.fillMaxWidth().fillMaxHeight(height).navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = colors.surface.copy(alpha = opacity),
        tonalElevation = 0.dp,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, colors.outline.copy(alpha = .75f))
    ) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().height(22.dp).pointerInput(Unit) { detectDragGestures { _, drag -> d.setHeight(d.height.value - drag.y / 500f) } }, contentAlignment = Alignment.Center) {
                // Drag handle: 500px of travel covers the full .15→.85 range, so resizing feels
                // responsive instead of requiring half a screen of dragging (was 1200px).
                Box(Modifier.width(48.dp).height(4.dp).background(colors.onSurfaceVariant.copy(alpha = .55f), RoundedCornerShape(2.dp)))
            }
            Row(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).horizontalScroll(tabScroll), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    tabs.forEach { t ->
                        val active = selected == t
                        // Intrinsic tab width with a floor so long labels (JS-инжектор, Хранилище) are never clipped.
                        Box(Modifier.defaultMinSize(minWidth = 88.dp).height(48.dp).clickable { d.setTab(t) }.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                when (t) { DevToolsTab.CONSOLE -> stringResource(R.string.devtools_console); DevToolsTab.NETWORK -> stringResource(R.string.devtools_network); DevToolsTab.ELEMENTS -> stringResource(R.string.devtools_elements); DevToolsTab.INJECTOR -> stringResource(R.string.devtools_injector); DevToolsTab.STORAGE -> stringResource(R.string.devtools_storage) },
                                color = if (active) colors.primary else colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (active) Box(Modifier.align(Alignment.BottomCenter).width(54.dp).height(3.dp).background(colors.primary, RoundedCornerShape(2.dp)))
                        }
                    }
                }
                Box {
                    IconButton({ options = !options }) { Icon(Icons.Filled.Apps, stringResource(R.string.common_options), tint = colors.onSurfaceVariant) }
                    DropdownMenu(options, { options = false }, shape = RoundedCornerShape(18.dp), containerColor = colors.surface) {
                        Text(stringResource(R.string.devtools_opacity), Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = colors.onSurfaceVariant)
                        Slider(opacity, d::setOpacity, Modifier.width(190.dp).padding(horizontal = 16.dp), valueRange = .35f..1f)
                        DropdownMenuItem(text = { Text(stringResource(R.string.settings_title)) }, leadingIcon = { Icon(Icons.Filled.Settings, null) }, onClick = { options = false; vm.openOverlay(Overlay.Settings) })
                        DropdownMenuItem(text = { Text(stringResource(R.string.devtools_close)) }, leadingIcon = { Icon(Icons.Filled.Close, null) }, onClick = { options = false; d.setOpen(false) })
                    }
                }
            }
            HorizontalDivider(color = colors.outline.copy(alpha = .4f))
            when (selected) {
                DevToolsTab.CONSOLE -> ConsoleScreen(vm)
                DevToolsTab.NETWORK -> NetworkScreen(vm)
                DevToolsTab.ELEMENTS -> ElementsScreen(vm)
                DevToolsTab.INJECTOR -> InjectorScreen(vm)
                DevToolsTab.STORAGE -> StoragePanel(vm)
            }
        }
    }
}

@Composable fun ConsoleScreen(vm: AppViewModel) {
    val d = vm.devtools; val active by vm.manager.active.collectAsState(); val messages by d.console.collectAsState(); val filters by d.filters.collectAsState(); val detail by d.consoleDetail.collectAsState(); val history by d.history.collectAsState()
    var input by remember { mutableStateOf("") }; var showHistory by remember { mutableStateOf(false) }
    val context = LocalContext.current; val colors = MaterialTheme.colorScheme
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) { val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""; val name = uri.lastPathSegment?.substringAfterLast('/') ?: "script.js"; d.runJs(text, name) } }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton({ d.clearConsole(active) }, Modifier.size(34.dp)) { Icon(Icons.Filled.Delete, stringResource(R.string.devtools_clear), tint = colors.error, modifier = Modifier.size(20.dp)) }
            listOf("error" to R.string.devtools_console_errors, "warn" to R.string.devtools_console_warnings, "info" to R.string.devtools_console_info, "log" to R.string.devtools_console_logs).forEach { (key, label) ->
                val tint = when (key) { "error" -> colors.error; "warn" -> DevSurfColors.Warning; "info" -> DevSurfColors.Info; else -> colors.onSurfaceVariant }
                DevToolFilter(stringResource(label), key in filters, tint, messages[active].orEmpty().count { it.level == key && !it.user }) { d.toggleFilter(key) }
            }
        }
        HorizontalDivider(color = colors.outline.copy(alpha = .3f))
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp)) {
            val activeMessages = messages[active].orEmpty()
            val counts = listOf("error", "warn", "info", "log").associateWith { key -> activeMessages.count { it.level == key && !it.user } }
            items(activeMessages.filter { it.user || it.level in filters }, key = { it.id }) { m ->
                val color = when (m.level) { "error" -> colors.error; "warn" -> DevSurfColors.Warning; "user" -> colors.primary; else -> colors.onSurface }
                Row(Modifier.fillMaxWidth().clickable { d.selectConsole(m) }.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                    Text(m.message, color = color, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f).padding(top = 6.dp))
                    IconButton({ vm.manager.current()?.copy(m.message) }, Modifier.size(28.dp)) { Icon(AppIcons.copy, stringResource(R.string.common_copy), tint = colors.onSurfaceVariant, modifier = Modifier.size(14.dp)) }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            OutlinedTextField(input, { input = it }, Modifier.weight(1f), placeholder = { Text(stringResource(R.string.devtools_console_placeholder), maxLines = 1, overflow = TextOverflow.Ellipsis) }, leadingIcon = { Icon(Icons.Filled.Terminal, null, tint = colors.primary) }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = devSurfFieldColors())
            IconButton({ d.loadHistory(); showHistory = true }, Modifier.size(34.dp)) { Icon(Icons.Filled.History, stringResource(R.string.devtools_console_history), tint = colors.onSurfaceVariant) }
            IconButton({ picker.launch(arrayOf("text/*", "application/javascript")) }, Modifier.size(34.dp)) { Icon(Icons.Filled.AttachFile, stringResource(R.string.devtools_console_attach), tint = colors.onSurfaceVariant) }
            IconButton({ d.runJs(input); input = "" }, Modifier.size(34.dp)) { Icon(Icons.AutoMirrored.Filled.Send, stringResource(R.string.devtools_console_run), tint = colors.primary) }
        }
    }
    if (showHistory) SelectionDialog(stringResource(R.string.devtools_console_history), history.map { it to it }, null, { input = it; d.runJs(it) }, { showHistory = false })
    if (detail != null) ConfirmationDialog(stringResource(R.string.devtools_console_details), detail!!.message, confirm = stringResource(R.string.common_copy), onConfirm = { vm.manager.current()?.copy(detail!!.message); d.selectConsole(null) }, onDismiss = { d.selectConsole(null) })
}

@Composable private fun DevToolFilter(label: String, selected: Boolean, tint: Color, count: Int = 0, onClick: () -> Unit) = DevSurfChip(label, tint, selected, onClick, trailing = if (count > 0) count.toString() else null)

@Composable fun NetworkScreen(vm: AppViewModel) {
    val d = vm.devtools; val active by vm.manager.active.collectAsState(); val requests by d.network.collectAsState(); val query by d.networkQuery.collectAsState(); val cached by d.networkCached.collectAsState(); val detail by d.detail.collectAsState()
    var searchOpen by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val all = requests[active].orEmpty()
    val filtered = all.filter { (cached || !it.fromCache) && (query.isBlank() || it.url.contains(query, true) || it.method.contains(query, true)) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton({ d.clearNetwork(active) }, Modifier.size(34.dp)) { Icon(Icons.Filled.Delete, stringResource(R.string.devtools_clear), tint = colors.error, modifier = Modifier.size(20.dp)) }
            IconButton({ searchOpen = !searchOpen }, Modifier.size(34.dp)) { Icon(Icons.Filled.Search, stringResource(R.string.common_search), tint = if (searchOpen) colors.primary else colors.onSurfaceVariant) }
            Text(stringResource(R.string.devtools_network_summary, all.size, formatBytes(all.sumOf { it.size })), Modifier.weight(1f).padding(start = 6.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            IconButton({ vm.openOverlay(Overlay.NetworkLab) }, Modifier.size(36.dp)) { Icon(Icons.Filled.Science, stringResource(R.string.pt_network_title), tint = DevSurfColors.Success) }
        }
        if (searchOpen) Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(query, d::setNetworkQuery, Modifier.weight(1f), placeholder = { Text(stringResource(R.string.devtools_network_search)) }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = devSurfFieldColors())
            FilterChip(cached, { d.setNetworkCached(!cached) }, label = { Text(stringResource(R.string.devtools_network_cached), maxLines = 1) })
        }
        Row(Modifier.fillMaxWidth().background(colors.surfaceVariant.copy(alpha = .6f)).padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.devtools_network_url), Modifier.weight(1f), color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            Text(stringResource(R.string.devtools_network_method), Modifier.width(48.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            Text(stringResource(R.string.devtools_network_status), Modifier.width(42.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            Text(stringResource(R.string.devtools_network_type), Modifier.width(42.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            Text(stringResource(R.string.devtools_network_size), Modifier.width(52.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            Text(stringResource(R.string.devtools_network_time), Modifier.width(48.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(Modifier.fillMaxSize()) { items(filtered, key = { it.id }) { r -> NetworkRow(r) { d.selectRequest(r) } } }
            if (detail != null) NetworkDetail(vm, detail!!)
        }
    }
}

@Composable fun NetworkRow(request: NetworkRequest, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(request.url, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
            if (request.fromCache) Text(stringResource(R.string.devtools_network_from_cache), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            if (request.initiator == "webview") Text(stringResource(R.string.devtools_network_metadata), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
        Text(request.method, Modifier.width(48.dp), color = devSurfMethodColor(request.method), style = MaterialTheme.typography.labelSmall)
        Text(if (request.status == 0) "—" else request.status.toString(), Modifier.width(42.dp), color = devSurfStatusColor(request.status), style = MaterialTheme.typography.labelSmall)
        Text(request.type, Modifier.width(42.dp), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(formatBytes(request.size), Modifier.width(60.dp), style = MaterialTheme.typography.labelSmall, maxLines = 1)
        Text("${request.duration} ms", Modifier.width(48.dp), style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
    HorizontalDivider(color = colors.outline.copy(alpha = .28f))
}
@Composable fun NetworkDetail(vm: AppViewModel, request: NetworkRequest) { var tab by remember { mutableStateOf(0) }; val tabs = listOf(R.string.devtools_network_general, R.string.devtools_network_request_headers, R.string.devtools_network_payload, R.string.devtools_network_response_headers, R.string.devtools_network_response); Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) { Column(Modifier.fillMaxSize()) { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(stringResource(R.string.devtools_network_details), Modifier.weight(1f).padding(12.dp)); IconButton({ vm.devtools.selectRequest(null) }) { Icon(Icons.Filled.Close, stringResource(R.string.common_close)) } }; TabRow(tab) { tabs.forEachIndexed { i, r -> Tab(tab == i, { tab = i }, text = { Text(stringResource(r), maxLines = 1) }) } }; if (request.initiator == "webview" && request.respHeaders.isEmpty()) Text(stringResource(R.string.devtools_network_metadata_hint), Modifier.padding(8.dp), color = MaterialTheme.colorScheme.secondary); Row { TextButton({ vm.devtools.fetchDetails(request) }) { Text(stringResource(R.string.devtools_network_refresh)) }; TextButton({ vm.manager.current()?.copy(CurlCodec.toCurl(com.opensource.devsurf.core.ApiRequest(request.method, request.url, request.reqHeaders, request.reqBody))) }) { Text(stringResource(R.string.devtools_network_copy_curl)) } }; val text = when (tab) { 0 -> "${request.method} ${request.url}\n${request.status} ${request.statusText}\n${request.type} • ${request.size} B • ${request.duration} ms"; 1 -> request.reqHeaders.entries.joinToString("\n") { "${it.key}: ${it.value}" }; 2 -> request.reqBody ?: ""; 3 -> request.respHeaders.entries.joinToString("\n") { "${it.key}: ${it.value}" }; else -> request.respBody ?: "" }; DevToolsEditor(text, {}, "HTML", lineNumbers = false, modifier = Modifier.fillMaxSize().padding(8.dp)); if (request.truncated) Text(stringResource(R.string.devtools_network_truncated), color = MaterialTheme.colorScheme.error) } } }

@Composable fun ElementsScreen(vm: AppViewModel) {
    val d = vm.devtools; val active by vm.manager.active.collectAsState(); val dom by d.dom.collectAsState(); val expanded by d.expanded.collectAsState(); val selected by d.selectedNode.collectAsState(); val styles by d.styles.collectAsState()
    val rows by remember(dom, active, expanded) { derivedStateOf { DevToolsViewModel.flattenRows(dom[active], expanded) } }
    var search by remember { mutableStateOf("") }; var searchOpen by remember { mutableStateOf(false) }; var mode by remember { mutableStateOf(0) }; var html by remember { mutableStateOf("") }; var style by remember { mutableStateOf("") }; var selector by remember { mutableStateOf<String?>(null) }; var confirm by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    LaunchedEffect(selected) {
        if (selected != null) {
            vm.manager.current()?.evaluate(JsProvider.getOuterHtml(selected!!)) { html = vm.manager.current()?.jsResult(it) ?: "" }
            vm.manager.current()?.evaluate(JsProvider.getNodeStylesSnapshot(selected!!)) { style = (Json.obj(vm.manager.current()?.jsResult(it) ?: "{}")["inline"] ?: "").toString() }
        }
    }
    fun save() { if (selected == null) return; if (mode == 0) { vm.manager.current()?.evaluate(JsProvider.setInlineStyle(selected!!, style)); vm.toast("devtools_elements_style_saved") } else { vm.manager.current()?.evaluate(JsProvider.setOuterHtml(selected!!, html)); d.refreshDom() } }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton({ d.refreshDom() }, Modifier.size(34.dp)) { Icon(Icons.Filled.Refresh, stringResource(R.string.devtools_elements_refresh), tint = colors.primary) }
            Text(stringResource(R.string.devtools_dom_tree), Modifier.weight(1f).padding(start = 6.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            IconButton({ searchOpen = !searchOpen }, Modifier.size(34.dp)) { Icon(Icons.Filled.Search, stringResource(R.string.common_search), tint = if (searchOpen) colors.primary else colors.onSurfaceVariant) }
            IconButton({ save() }, Modifier.size(34.dp), enabled = selected != null) { Icon(Icons.Filled.Save, stringResource(R.string.common_save), tint = if (selected != null) colors.onSurface else colors.onSurfaceVariant.copy(alpha = .4f)) }
            IconButton({ mode = if (mode == 0) 1 else 0 }, Modifier.size(34.dp)) { Icon(Icons.Filled.TextFields, stringResource(R.string.devtools_elements_styles), tint = colors.onSurfaceVariant) }
            IconButton({ d.setPicking(true) }, Modifier.size(34.dp)) { Icon(Icons.Filled.Visibility, stringResource(R.string.devtools_elements_pick), tint = colors.onSurfaceVariant) }
        }
        if (searchOpen) Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(search, { search = it }, Modifier.weight(1f), placeholder = { Text(stringResource(R.string.devtools_elements_search)) }, singleLine = true, shape = RoundedCornerShape(12.dp), colors = devSurfFieldColors())
            IconButton({ vm.manager.current()?.evaluate(JsProvider.getDomSearchPaths(search)) { val paths = Json.list(vm.manager.current()?.jsResult(it) ?: "[]"); paths.firstOrNull()?.toString()?.let(d::selectNode) } }) { Icon(Icons.Filled.Search, stringResource(R.string.common_search), tint = colors.primary) }
        }
        if (rows.isEmpty()) Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text(stringResource(R.string.devtools_elements_empty), color = colors.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.devtools_elements_refresh_hint), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        } else Row(Modifier.weight(1f)) {
            LazyColumn(Modifier.weight(1.2f).fillMaxHeight()) {
                items(rows, key = { it.node.id + if (it.closing) "/close" else "" }) { row ->
                    val tagColor = if (selected == row.node.id) colors.primary else DevSurfColors.SyntaxTag
                    Row(Modifier.fillMaxWidth().clickable { if (row.node.children.isNotEmpty() || row.node.childCount > 0) d.toggleExpanded(row.node.id); d.selectNode(row.node.id) }.background(if (selected == row.node.id) colors.primary.copy(alpha = .12f) else Color.Transparent).padding(start = (row.depth * 10).dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        // DS.C.Syntax: chevron + syntax-highlighted tag/attrs/values like the reference tree.
                        Box(Modifier.width(16.dp)) { if ((row.node.children.isNotEmpty() || row.node.childCount > 0) && !row.closing) Icon(if (row.open) Icons.Filled.KeyboardArrowDown else Icons.Filled.ChevronRight, null, Modifier.size(14.dp), tint = DevSurfColors.SyntaxPunct) }
                        Text(buildAnnotatedString {
                            if (row.closing) {
                                withStyle(SpanStyle(DevSurfColors.SyntaxPunct)) { append("</") }
                                withStyle(SpanStyle(tagColor)) { append(row.node.tag) }
                                withStyle(SpanStyle(DevSurfColors.SyntaxPunct)) { append(">") }
                            } else {
                                withStyle(SpanStyle(DevSurfColors.SyntaxPunct)) { append("<") }
                                withStyle(SpanStyle(tagColor)) { append(row.node.tag) }
                                row.node.attributes.forEach { (k, v) ->
                                    withStyle(SpanStyle(DevSurfColors.SyntaxPunct)) { append(" ") }
                                    withStyle(SpanStyle(DevSurfColors.SyntaxAttr)) { append(k) }
                                    withStyle(SpanStyle(DevSurfColors.SyntaxPunct)) { append("=\"") }
                                    withStyle(SpanStyle(DevSurfColors.SyntaxValue)) { append(v) }
                                    withStyle(SpanStyle(DevSurfColors.SyntaxPunct)) { append("\"") }
                                }
                                withStyle(SpanStyle(DevSurfColors.SyntaxPunct)) { append(">") }
                            }
                        }, modifier = Modifier.weight(1f, fill = false), color = colors.onSurface, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (row.node.text.isNotBlank()) Text(row.node.text.take(30), Modifier.padding(start = 6.dp), maxLines = 1, overflow = TextOverflow.Ellipsis, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(8.dp)) {
                TabRow(mode, containerColor = colors.surface, contentColor = colors.primary) {
                    Tab(mode == 0, { mode = 0 }, text = { Text(stringResource(R.string.devtools_elements_styles)) })
                    Tab(mode == 1, { mode = 1 }, text = { Text(stringResource(R.string.devtools_elements_view)) })
                }
                if (selected == null) Text(stringResource(R.string.devtools_elements_pick_hint), color = colors.onSurfaceVariant, modifier = Modifier.padding(8.dp))
                else if (mode == 0) {
                    Text(stringResource(R.string.devtools_elements_rules, (styles["rules"] as? List<*>)?.size ?: 0), color = colors.onSurfaceVariant)
                    Text(stringResource(R.string.devtools_elements_computed), color = colors.onSurfaceVariant)
                    Text(Json.stringify(styles["computed"] ?: emptyMap<String, Any>()), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(style, { style = it }, label = { Text(stringResource(R.string.devtools_elements_inline)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = devSurfFieldColors())
                    Button({ save() }) { Text(stringResource(R.string.common_save)) }
                    Row { TextButton({ vm.manager.current()?.evaluate(JsProvider.hideNode(selected!!)) }) { Text(stringResource(R.string.devtools_elements_hide)) }; TextButton({ vm.manager.current()?.evaluate(JsProvider.unhideNode(selected!!)) }) { Text(stringResource(R.string.devtools_elements_unhide)) }; TextButton({ vm.manager.current()?.evaluate(JsProvider.deleteNode(selected!!)); d.refreshDom() }) { Text(stringResource(R.string.devtools_elements_delete)) } }
                } else {
                    OutlinedTextField(html, { html = it }, label = { Text(stringResource(R.string.devtools_elements_outer_html, dom[active]?.tag ?: "element")) }, modifier = Modifier.fillMaxWidth(), minLines = 6, shape = RoundedCornerShape(12.dp), colors = devSurfFieldColors())
                    Button({ save() }) { Text(stringResource(R.string.devtools_elements_save_dom)) }
                }
                if (selected != null) TextButton({ vm.manager.current()?.evaluate(JsProvider.getCssSelector(selected!!)) { selector = vm.manager.current()?.jsResult(it); confirm = true } }) { Text(stringResource(R.string.devtools_elements_block)) }
            }
        }
    }
    if (confirm && selector != null) ConfirmationDialog(stringResource(R.string.adblock_block_element), selector!!, onConfirm = { val host = com.opensource.devsurf.core.WebViewUrlResolver.host(vm.manager.state()?.observableUrl?.value ?: ""); vm.settings.customFilter += "\n$host##$selector"; vm.adFilter.setCustom(vm.settings.customFilter); vm.manager.current()?.evaluate(JsProvider.hideNode(selected ?: "0")); confirm = false; vm.toast("adblock_element_hidden") }, onDismiss = { confirm = false })
}

@Composable fun InjectorScreen(vm: AppViewModel) {
    val scripts by vm.repository.scripts.collectAsState(initial = emptyList())
    var editing by remember { mutableStateOf<JsUserScriptEntity?>(null) }; var name by remember { mutableStateOf("") }; var content by remember { mutableStateOf("") }; var auto by remember { mutableStateOf(false) }; var start by remember { mutableStateOf(true) }; var deleting by remember { mutableStateOf<JsUserScriptEntity?>(null) }
    val scope = rememberCoroutineScope(); val context = LocalContext.current; val colors = MaterialTheme.colorScheme
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) { name = uri.lastPathSegment?.substringAfterLast('/') ?: "script.js"; content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""; editing = JsUserScriptEntity(name = name, fileName = name) } }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton({ editing = JsUserScriptEntity(name = "", fileName = ""); name = ""; content = "" }, Modifier.size(34.dp)) { Icon(Icons.Filled.Add, stringResource(R.string.devtools_injector_add), tint = colors.primary) }
            Text(stringResource(R.string.devtools_injector_count, scripts.size), Modifier.weight(1f).padding(start = 6.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            IconButton({ picker.launch(arrayOf("text/*", "application/javascript")) }, Modifier.size(34.dp)) { Icon(Icons.Filled.AttachFile, stringResource(R.string.devtools_injector_import), tint = colors.onSurfaceVariant) }
        }
        LazyColumn(Modifier.weight(1f)) {
            items(scripts, key = { it.id }) { script ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).clickable { editing = script; name = script.name; content = vm.repository.scriptFile(script.fileName).readText(); auto = script.autoInject; start = script.injectOnStart }) {
                        Text(script.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (script.autoInject) stringResource(R.string.devtools_injector_auto) else stringResource(R.string.common_disabled), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    IconButton({ vm.manager.current()?.evaluate(vm.repository.scriptFile(script.fileName).readText()) }) { Icon(Icons.Filled.PlayArrow, stringResource(R.string.devtools_injector_run), tint = colors.primary) }
                    IconButton({ deleting = script }) { Icon(Icons.Filled.Delete, stringResource(R.string.devtools_injector_delete), tint = colors.error) }
                }
                HorizontalDivider(color = colors.outline.copy(alpha = .28f))
            }
        }
        if (editing != null) Surface(Modifier.fillMaxWidth().fillMaxHeight(.7f), shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp), color = colors.surfaceVariant, border = BorderStroke(1.dp, colors.outline.copy(alpha = .65f))) {
            Column(Modifier.fillMaxSize().padding(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.devtools_injector_name)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = devSurfFieldColors())
                SettingToggle(stringResource(R.string.devtools_injector_auto), auto) { auto = it }
                SettingToggle(stringResource(R.string.devtools_injector_start), start) { start = it }
                DevToolsEditor(content, { content = it }, modifier = Modifier.weight(1f))
                Row { Button({ scope.launch { vm.repository.saveScript(editing!!.copy(name = name, autoInject = auto, injectOnStart = start), content); editing = null } }) { Text(stringResource(R.string.common_save)) }; TextButton({ editing = null }) { Text(stringResource(R.string.common_cancel)) } }
            }
        }
    }
    if (deleting != null) ConfirmationDialog(stringResource(R.string.devtools_injector_delete), stringResource(R.string.devtools_injector_delete_confirm), onConfirm = { scope.launch { vm.repository.deleteScript(deleting!!); deleting = null } }, onDismiss = { deleting = null })
}
