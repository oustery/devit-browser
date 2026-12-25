package com.opensource.devsurf.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.opensource.devsurf.R
import com.opensource.devsurf.core.GlobMatcher
import com.opensource.devsurf.core.HarExporter
import com.opensource.devsurf.core.Json
import com.opensource.devsurf.core.WebViewUrlResolver
import com.opensource.devsurf.data.OverrideRuleEntity
import com.opensource.devsurf.data.ToolsRepository
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.vm.Overlay
import com.opensource.devsurf.vm.ToolsViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import com.opensource.devsurf.core.CurlCodec
import com.opensource.devsurf.core.NetworkRequest
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Surface

@Composable fun ToolsHomeScreen(vm: AppViewModel) { ScreenScaffold(stringResource(R.string.pt_title), vm::closeOverlay) { p -> Column(Modifier.fillMaxSize().padding(p)) { SettingItem(stringResource(R.string.pt_network_lab), stringResource(R.string.pt_capture_scope), Icons.Filled.Cloud) { vm.openOverlay(Overlay.NetworkLab) }; SettingItem(stringResource(R.string.pt_storage), null, Icons.Filled.Storage) { vm.openOverlay(Overlay.Storage) }; SettingItem(stringResource(R.string.pt_overrides), null, Icons.Filled.Tune) { vm.openOverlay(Overlay.Overrides) }; SettingItem(stringResource(R.string.pt_api), null, Icons.Filled.Code) { vm.openOverlay(Overlay.ApiWorkbench) }; SettingItem(stringResource(R.string.pt_report), stringResource(R.string.pt_report_hint)) { vm.pushDialog(com.opensource.devsurf.vm.DialogState("report")) } } } }

@Composable fun NetworkLabScreen(vm: AppViewModel) {
    val tools: ToolsViewModel = koinViewModel(); val repository: ToolsRepository = koinInject()
    val active by vm.manager.active.collectAsState(); val network by vm.devtools.network.collectAsState(); val paused by vm.devtools.networkPaused.collectAsState(); val detail by vm.devtools.detail.collectAsState()
    var query by remember { mutableStateOf("") }; var wsTab by remember { mutableStateOf(false) }; var filtersOpen by remember { mutableStateOf(false) }
    var host by remember { mutableStateOf("") }; var method by remember { mutableStateOf("") }; var status by remember { mutableStateOf("") }; var type by remember { mutableStateOf("") }
    var export by remember { mutableStateOf(false) }; var bodies by remember { mutableStateOf(false) }; var secrets by remember { mutableStateOf(false) }; var redact by remember { mutableStateOf(true) }
    val context = LocalContext.current; val colors = MaterialTheme.colorScheme
    val all = network[active].orEmpty()
    val origin = WebViewUrlResolver.origin(vm.manager.state()?.observableUrl?.value ?: "")
    fun match(r: NetworkRequest) = (query.isBlank() || r.url.contains(query, true) || r.method.contains(query, true)) &&
        (host.isBlank() || WebViewUrlResolver.host(r.url).contains(host, true)) &&
        (method.isBlank() || r.method.contains(method, true)) &&
        (status.isBlank() || r.status.toString().contains(status)) &&
        (type.isBlank() || r.type.contains(type, true))
    val shown = all.filter { (wsTab == it.ws) && match(it) }
    val httpCount = all.count { !it.ws }; val wsCount = all.count { it.ws }
    ScreenScaffold(stringResource(R.string.pt_network_title), vm::closeOverlay, subtitle = stringResource(R.string.pt_network_subtitle), actions = {
        IconButton({ vm.devtools.setPaused(!paused) }, Modifier.size(DS.Size.iconButton)) { Icon(if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause, stringResource(if (paused) R.string.pt_network_resume else R.string.pt_network_pause), tint = if (paused) DevSurfColors.Success else colors.onSurfaceVariant, modifier = Modifier.size(DS.Size.icon)) }
        IconButton({ vm.devtools.clearNetwork(active) }, Modifier.size(DS.Size.iconButton)) { Icon(Icons.Filled.Delete, stringResource(R.string.pt_network_clear), tint = colors.onSurfaceVariant, modifier = Modifier.size(DS.Size.icon)) }
        IconButton({ export = true }, Modifier.size(DS.Size.iconButton)) { Icon(Icons.Filled.Download, stringResource(R.string.pt_network_export_har), tint = colors.onSurfaceVariant, modifier = Modifier.size(DS.Size.icon)) }
    }) { p ->
        Column(Modifier.fillMaxSize().padding(p)) {
            // Reference layout: two tab cards with live capture counts (HTTP / WebSocket).
            Row(Modifier.fillMaxWidth().padding(horizontal = DS.Space.md, vertical = DS.Space.sm), horizontalArrangement = Arrangement.spacedBy(DS.Space.sm)) {
                NetworkLabTab("HTTP", httpCount, !wsTab, Modifier.weight(1f)) { wsTab = false }
                NetworkLabTab("WebSocket", wsCount, wsTab, Modifier.weight(1f)) { wsTab = true }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = DS.Space.md), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DS.Space.sm)) {
                OutlinedTextField(query, { query = it }, Modifier.weight(1f), placeholder = { Text(stringResource(R.string.pt_network_search), maxLines = 1, overflow = TextOverflow.Ellipsis) }, leadingIcon = { Icon(Icons.Filled.Search, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(DS.Size.icon)) }, singleLine = true, shape = RoundedCornerShape(DS.Radius.chip), colors = devSurfFieldColors())
                IconButton({ filtersOpen = !filtersOpen }, Modifier.size(DS.Size.iconButton)) { Icon(Icons.Filled.Tune, stringResource(R.string.pt_network_filters), tint = if (filtersOpen || host.isNotBlank() || method.isNotBlank() || status.isNotBlank() || type.isNotBlank()) colors.primary else colors.onSurfaceVariant, modifier = Modifier.size(DS.Size.icon)) }
            }
            if (filtersOpen) Row(Modifier.fillMaxWidth().padding(horizontal = DS.Space.md, vertical = DS.Space.sm), horizontalArrangement = Arrangement.spacedBy(DS.Space.sm)) {
                OutlinedTextField(host, { host = it }, Modifier.weight(1f), label = { Text(stringResource(R.string.pt_network_host), maxLines = 1) }, singleLine = true, shape = RoundedCornerShape(DS.Radius.chip), textStyle = MaterialTheme.typography.bodySmall, colors = devSurfFieldColors())
                OutlinedTextField(method, { method = it }, Modifier.weight(1f), label = { Text(stringResource(R.string.pt_network_method), maxLines = 1) }, singleLine = true, shape = RoundedCornerShape(DS.Radius.chip), textStyle = MaterialTheme.typography.bodySmall, colors = devSurfFieldColors())
                OutlinedTextField(status, { status = it }, Modifier.weight(1f), label = { Text(stringResource(R.string.pt_network_status), maxLines = 1) }, singleLine = true, shape = RoundedCornerShape(DS.Radius.chip), textStyle = MaterialTheme.typography.bodySmall, colors = devSurfFieldColors())
                OutlinedTextField(type, { type = it }, Modifier.weight(1f), label = { Text(stringResource(R.string.pt_network_type), maxLines = 1) }, singleLine = true, shape = RoundedCornerShape(DS.Radius.chip), textStyle = MaterialTheme.typography.bodySmall, colors = devSurfFieldColors())
            }
            if (origin.isNotBlank()) Row(Modifier.fillMaxWidth().padding(horizontal = DS.Space.md, vertical = DS.Space.xs), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Language, null, Modifier.size(DS.Size.iconSm), tint = colors.onSurfaceVariant)
                Text(origin, Modifier.padding(start = DS.Space.xs), color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
            }
            if (shown.isEmpty()) DevSurfEmptyState(Icons.Filled.Sync, stringResource(R.string.pt_network_empty), if (wsTab) "WebSocket" else stringResource(R.string.pt_network_empty_hint), Modifier.weight(1f))
            else LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = DS.Space.xs)) {
                items(shown, key = { it.id }) { r ->
                    NetworkLabCard(r, onDetails = { vm.devtools.selectRequest(r) }, onResend = { tools.importNetwork(r); vm.openOverlay(Overlay.ApiWorkbench) }, onCopy = { vm.manager.current()?.copy(CurlCodec.toCurl(com.opensource.devsurf.core.ApiRequest(r.method, r.url, r.reqHeaders, r.reqBody))) })
                }
            }
            if (detail != null) { Row(Modifier.fillMaxWidth().padding(horizontal = DS.Space.md, vertical = DS.Space.xs), horizontalArrangement = Arrangement.spacedBy(DS.Space.sm)) { TextButton({ tools.importNetwork(detail!!); vm.openOverlay(Overlay.ApiWorkbench) }) { Text(stringResource(R.string.pt_network_edit_resend)) }; TextButton({ vm.devtools.fetchDetails(detail!!) }) { Text(stringResource(R.string.pt_network_refresh)) } }; NetworkDetail(vm, detail!!) }
        }
    }; if (export) androidx.compose.material3.AlertDialog(onDismissRequest = { export = false }, shape = RoundedCornerShape(DS.Radius.card), containerColor = colors.surface, title = { Text(stringResource(R.string.pt_network_export_har)) }, text = { Column { SettingToggle(stringResource(R.string.pt_network_include_bodies), bodies) { bodies = it }; SettingToggle(stringResource(R.string.pt_network_include_cookie), secrets) { secrets = it }; SettingToggle(stringResource(R.string.pt_network_redact), redact) { redact = it }; Text(stringResource(R.string.pt_network_redact_hint)) } }, confirmButton = { TextButton({ val f = repository.exportFile("network.har"); f.writeText(HarExporter.generate(network[active].orEmpty(), bodies, secrets, redact)); shareFile(context, f); export = false }) { Text(stringResource(R.string.common_export)) } }, dismissButton = { TextButton({ export = false }) { Text(stringResource(R.string.common_cancel)) } }) }

@Composable private fun NetworkLabTab(label: String, count: Int, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(DS.Radius.chip), color = if (selected) colors.primary.copy(alpha = .1f) else colors.surfaceVariant.copy(alpha = .5f), border = BorderStroke(1.dp, if (selected) colors.primary.copy(alpha = .6f) else colors.outline.copy(alpha = .5f))) {
        Column(Modifier.fillMaxWidth().padding(vertical = DS.Space.sm), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(label, color = if (selected) colors.primary else colors.onSurfaceVariant, style = MaterialTheme.typography.titleSmall)
                Text("\u00b7 $count", color = if (selected) colors.primary else colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace)
            }
            Spacer(Modifier.height(DS.Space.xs))
            Box(Modifier.width(44.dp).height(3.dp).background(if (selected) colors.primary else Color.Transparent, RoundedCornerShape(2.dp)))
        }
    }
}

/** Reference card: method/status chips, duration, mono path, muted meta, kebab actions. */
@Composable private fun NetworkLabCard(request: NetworkRequest, onDetails: () -> Unit, onResend: () -> Unit, onCopy: () -> Unit) {
    val colors = MaterialTheme.colorScheme; var menu by remember { mutableStateOf(false) }
    val host = WebViewUrlResolver.host(request.url)
    val path = runCatching { val uri = java.net.URI(request.url); ((uri.path ?: "") + if (uri.rawQuery != null) "?${uri.rawQuery}" else "").ifBlank { request.url } }.getOrDefault(request.url)
    val meta = buildList {
        if (host.isNotBlank()) add(host)
        if (request.ws) add("WebSocket")
        if (request.initiator == "webview") add(stringResource(R.string.devtools_network_metadata))
        if (request.fromCache) add(stringResource(R.string.devtools_network_from_cache))
        if (request.failed) add(stringResource(R.string.devtools_network_failed))
    }.joinToString(" \u00b7 ")
    Surface(Modifier.fillMaxWidth().padding(horizontal = DS.Space.md, vertical = DS.Space.xs).clickable(onClick = onDetails), shape = RoundedCornerShape(DS.Radius.chip), color = colors.surface, border = BorderStroke(1.dp, colors.outline.copy(alpha = .55f))) {
        Column(Modifier.padding(horizontal = DS.Space.md, vertical = DS.Space.md)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DS.Space.sm)) {
                DevSurfChip(request.method.ifBlank { "GET" }, devSurfMethodColor(request.method))
                DevSurfChip(if (request.status == 0) "\u2014" else request.status.toString(), devSurfStatusColor(request.status))
                if (request.duration > 0) Text("${request.duration} ms", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                Spacer(Modifier.weight(1f))
                Box {
                    IconButton({ menu = true }, Modifier.size(DS.Size.iconButton)) { Icon(Icons.Filled.MoreVert, stringResource(R.string.common_options), tint = colors.onSurfaceVariant, modifier = Modifier.size(DS.Size.icon)) }
                    DropdownMenu(menu, { menu = false }, shape = RoundedCornerShape(DS.Radius.card), containerColor = colors.surface) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.devtools_network_details)) }, onClick = { menu = false; onDetails() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.pt_network_edit_resend)) }, onClick = { menu = false; onResend() })
                        DropdownMenuItem(text = { Text(stringResource(R.string.devtools_network_copy_curl)) }, onClick = { menu = false; onCopy() })
                    }
                }
            }
            Text(path, Modifier.padding(top = DS.Space.xs), color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
            if (meta.isNotBlank()) Text(meta, Modifier.padding(top = DS.Space.xxs), color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable fun StorageScreen(vm: AppViewModel) {
    ScreenScaffold(stringResource(R.string.pt_storage_title), vm::closeOverlay) { padding -> StoragePanel(vm, Modifier.padding(padding)) }
}

@Composable fun OverridesScreen(vm: AppViewModel) { val tools: ToolsViewModel = koinViewModel(); val repository: ToolsRepository = koinInject(); val rules by repository.overrides.collectAsState(initial = emptyList()); var editing by remember { mutableStateOf<OverrideRuleEntity?>(null) }; var test by remember { mutableStateOf("") }; var delete by remember { mutableStateOf<OverrideRuleEntity?>(null) }; val context = LocalContext.current; val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null && editing != null) { val f = repository.overrideFile(); context.contentResolver.openInputStream(uri)?.use { input -> f.outputStream().use { input.copyTo(it) } }; editing = editing!!.copy(bodyFile = f.absolutePath) } }; ScreenScaffold(stringResource(R.string.pt_overrides_title), vm::closeOverlay) { p -> Column(Modifier.fillMaxSize().padding(p)) { Text(stringResource(R.string.pt_overrides_limit), Modifier.padding(8.dp), color = androidx.compose.material3.MaterialTheme.colorScheme.secondary); Button({ editing = OverrideRuleEntity(sitePattern = WebViewUrlResolver.origin(vm.manager.state()?.observableUrl?.value ?: ""), urlGlob = "*", name = "", sortOrder = rules.size) }, Modifier.padding(8.dp)) { Text(stringResource(R.string.pt_overrides_add)) }; LazyColumn(Modifier.weight(1f)) { items(rules, key = { it.id }) { r -> Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f).clickable { editing = r }) { Text(r.name); Text(r.urlGlob) }; TextButton({ tools.saveOverride(r.copy(sortOrder = (r.sortOrder - 1).coerceAtLeast(0))) }) { Text(stringResource(R.string.pt_overrides_up)) }; TextButton({ tools.saveOverride(r.copy(sortOrder = r.sortOrder + 1)) }) { Text(stringResource(R.string.pt_overrides_down)) }; TextButton({ delete = r }) { Text(stringResource(R.string.pt_overrides_delete)) } } } }; OutlinedTextField(test, { test = it }, label = { Text(stringResource(R.string.pt_overrides_test_url)) }, modifier = Modifier.fillMaxWidth().padding(8.dp)); if (test.isNotBlank()) Text(if (rules.any { GlobMatcher.matches(it.urlGlob, test) }) stringResource(R.string.pt_overrides_match) else stringResource(R.string.pt_overrides_no_match), color = androidx.compose.material3.MaterialTheme.colorScheme.primary, modifier = Modifier.padding(8.dp)); if (editing != null) { var name by remember(editing) { mutableStateOf(editing!!.name) }; var pattern by remember(editing) { mutableStateOf(editing!!.urlGlob) }; var status by remember(editing) { mutableStateOf(editing!!.mockStatus.toString()) }; var body by remember(editing) { mutableStateOf(editing!!.bodyFile?.let { runCatching { File(it).readText() }.getOrNull() } ?: "") }; var headers by remember(editing) { mutableStateOf(editing!!.headersJson) }; androidx.compose.material3.AlertDialog(onDismissRequest = { editing = null }, title = { Text(stringResource(R.string.pt_overrides_edit)) }, text = { Column { OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.pt_overrides_name)) }); OutlinedTextField(pattern, { pattern = it }, label = { Text(stringResource(R.string.pt_overrides_pattern)) }); OutlinedTextField(status, { status = it }, label = { Text(stringResource(R.string.pt_overrides_status)) }); OutlinedTextField(headers, { headers = it }, label = { Text(stringResource(R.string.pt_overrides_headers)) }); DevToolsEditor(body, { body = it }, modifier = Modifier.fillMaxWidth()); TextButton({ picker.launch(arrayOf("*/*")) }) { Text(stringResource(R.string.pt_overrides_import)) } } }, confirmButton = { TextButton({ if (name.isBlank() || pattern.isBlank()) return@TextButton; val f = repository.overrideFile(); f.writeText(body); tools.saveOverride(editing!!.copy(name = name, urlGlob = pattern, mockStatus = status.toIntOrNull() ?: 200, headersJson = headers, bodyFile = f.absolutePath)); editing = null; vm.toast("pt_overrides_reload") }) { Text(stringResource(R.string.pt_overrides_apply)) } }, dismissButton = { TextButton({ editing = null }) { Text(stringResource(R.string.common_cancel)) } }) }; if (delete != null) ConfirmationDialog(stringResource(R.string.pt_overrides_delete), stringResource(R.string.pt_overrides_delete_confirm), onConfirm = { tools.deleteOverride(delete!!.id); delete = null }, onDismiss = { delete = null }) } } }

fun shareFile(context: android.content.Context, file: File) { val uri = FileProvider.getUriForFile(context, context.packageName + ".pro.exports", file); val intent = Intent(Intent.ACTION_SEND).setType("*/*").putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); context.startActivity(Intent.createChooser(intent, context.getString(R.string.common_share)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
@Composable fun ReportDialog(vm: AppViewModel, dismiss: () -> Unit) { val repository: ToolsRepository = koinInject(); val network by vm.devtools.network.collectAsState(); val console by vm.devtools.console.collectAsState(); var notes by remember { mutableStateOf("") }; var screenshot by remember { mutableStateOf(false) }; val context = LocalContext.current; val scope = rememberCoroutineScope(); androidx.compose.material3.AlertDialog(onDismissRequest = dismiss, title = { Text(stringResource(R.string.pt_report_title)) }, text = { Column { OutlinedTextField(notes, { notes = it }, label = { Text(stringResource(R.string.pt_report_notes)) }); SettingToggle(stringResource(R.string.pt_report_screenshot), screenshot) { screenshot = it }; Text(stringResource(R.string.pt_report_hint)) } }, confirmButton = { TextButton({ scope.launch { val f = repository.exportFile("diagnostics.zip"); ZipOutputStream(f.outputStream()).use { z -> fun add(name: String, text: String) { z.putNextEntry(ZipEntry(name)); z.write(text.toByteArray()); z.closeEntry() }; add("network.har", HarExporter.generate(network.values.flatten(), false, false, true)); add("console.txt", console.values.flatten().joinToString("\n") { "${it.level}: ${it.message}" }); add("page.txt", vm.manager.state()?.observableUrl?.value ?: ""); add("notes.txt", notes); if (screenshot) { val w = vm.manager.current(); if (w != null) { val b = android.graphics.Bitmap.createBitmap(w.width.coerceAtLeast(1), w.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888); w.draw(android.graphics.Canvas(b)); val out = java.io.ByteArrayOutputStream(); b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out); z.putNextEntry(ZipEntry("screenshot.png")); z.write(out.toByteArray()); z.closeEntry() } } }; shareFile(context, f); dismiss() } }) { Text(stringResource(R.string.common_share)) } }, dismissButton = { TextButton(dismiss) { Text(stringResource(R.string.common_cancel)) } }) }
