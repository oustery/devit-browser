package com.opensource.devsurf.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.R
import com.opensource.devsurf.core.Json
import com.opensource.devsurf.core.WebViewUrlResolver
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.web.JsProvider
import kotlinx.coroutines.flow.MutableStateFlow

@Composable fun StoragePanel(vm: AppViewModel, modifier: Modifier = Modifier) {
    val active by vm.manager.active.collectAsState()
    val state = vm.manager.state(active)
    val url by (state?.observableUrl ?: remember { MutableStateFlow("") }).collectAsState()
    var tab by remember { mutableStateOf(0) }
    var entries by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var editor by remember { mutableStateOf<Pair<String, String>?>(null) }
    var clear by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var cookieRevision by remember { mutableStateOf(0) }
    var menu by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val origin = WebViewUrlResolver.origin(url)
    val cookies = remember(url, cookieRevision) {
        if (origin.isBlank()) emptyMap() else android.webkit.CookieManager.getInstance().getCookie(url)?.split(';')?.mapNotNull {
            val part = it.trim(); if (part.isBlank()) null else part.substringBefore('=') to part.substringAfter('=', "")
        }?.toMap() ?: emptyMap()
    }
    fun refresh() {
        if (tab == 0) { cookieRevision++; return }
        if (origin.isBlank()) { entries = emptyMap(); return }
        vm.manager.current()?.evaluate(JsProvider.storage("get", if (tab == 1) "localStorage" else "sessionStorage")) {
            entries = Json.obj(vm.manager.current()?.jsResult(it) ?: "{}").mapValues { value -> value.value.toString() }
        }
    }
    LaunchedEffect(tab, active, url) { entries = emptyMap(); refresh() }
    val visible = (if (tab == 0) cookies else entries).filter { query.isBlank() || it.key.contains(query, true) || it.value.contains(query, true) }
    Column(modifier.fillMaxSize()) {
        // Scrollable so technical storage names (localStorage, sessionStorage) are never clipped to "localStora…".
        ScrollableTabRow(tab, edgePadding = 12.dp, containerColor = colors.surface, contentColor = colors.primary) {
            listOf("Cookies", "localStorage", "sessionStorage").forEachIndexed { index, label -> Tab(tab == index, { tab = index }, text = { Text(label, maxLines = 1, fontFamily = if (index == 0) FontFamily.Default else FontFamily.Monospace) }) }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Public, null, tint = colors.primary, modifier = Modifier.size(20.dp))
            Text(origin.ifBlank { stringResource(R.string.pt_storage_origin) }, Modifier.weight(1f).padding(start = 8.dp), color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            IconButton({ refresh() }, Modifier.size(34.dp)) { Icon(Icons.Filled.Refresh, stringResource(R.string.pt_storage_refresh), tint = colors.onSurfaceVariant) }
        }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(horizontal = 12.dp), placeholder = { Text(stringResource(R.string.common_search)) }, leadingIcon = { Icon(Icons.Filled.Search, null, tint = colors.onSurfaceVariant) }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = devSurfFieldColors())
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("// ${if (tab == 0) "cookies" else if (tab == 1) "localStorage" else "sessionStorage"}", Modifier.weight(1f), color = colors.onSurfaceVariant, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelLarge)
            Text(visible.size.toString(), color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
            IconButton({ if (tab > 0 && origin.isNotBlank()) editor = "" to "" }, Modifier.size(34.dp), enabled = tab > 0 && origin.isNotBlank()) { Icon(Icons.Filled.Add, stringResource(R.string.pt_storage_add), tint = if (tab > 0 && origin.isNotBlank()) colors.primary else colors.onSurfaceVariant.copy(alpha = .45f)) }
            Box {
                IconButton({ menu = true }, Modifier.size(34.dp)) { Icon(Icons.Filled.MoreVert, stringResource(R.string.common_options), tint = colors.onSurfaceVariant) }
                DropdownMenu(menu, { menu = false }, shape = RoundedCornerShape(16.dp), containerColor = colors.surface) {
                    DropdownMenuItem(text = { Text(stringResource(R.string.pt_storage_clear)) }, leadingIcon = { Icon(Icons.Filled.Delete, null) }, enabled = origin.isNotBlank(), onClick = { menu = false; clear = true })
                    if (tab == 0) DropdownMenuItem(text = { Text(stringResource(R.string.pt_storage_limited), style = MaterialTheme.typography.bodySmall) }, onClick = { menu = false })
                }
            }
        }
        if (tab == 0 && visible.isNotEmpty()) Text(stringResource(R.string.pt_storage_limited), Modifier.padding(horizontal = 12.dp, vertical = 2.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            items(visible.entries.toList(), key = { it.key }) { (key, value) ->
                Row(Modifier.fillMaxWidth().clickable(enabled = tab > 0) { editor = key to value }.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(key, maxLines = 1, overflow = TextOverflow.Ellipsis); Text(value, maxLines = 1, overflow = TextOverflow.Ellipsis, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
                    if (tab > 0) IconButton({ vm.manager.current()?.evaluate(JsProvider.storage("remove", if (tab == 1) "localStorage" else "sessionStorage", key)); refresh() }) { Icon(Icons.Filled.Delete, stringResource(R.string.pt_storage_delete), tint = colors.error) }
                }
                HorizontalDivider(color = colors.outline.copy(alpha = .28f))
            }
        }
    }
    if (editor != null) {
        var key by remember(editor) { mutableStateOf(editor!!.first) }; var value by remember(editor) { mutableStateOf(editor!!.second) }
        AlertDialog(onDismissRequest = { editor = null }, title = { Text(stringResource(R.string.pt_storage_edit)) }, text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(key, { key = it }, label = { Text(stringResource(R.string.pt_storage_key)) }, shape = RoundedCornerShape(12.dp), colors = devSurfFieldColors())
                OutlinedTextField(value, { value = it }, label = { Text(stringResource(R.string.pt_storage_value)) }, shape = RoundedCornerShape(12.dp), colors = devSurfFieldColors())
            }
        }, confirmButton = { TextButton({ vm.manager.current()?.evaluate(JsProvider.storage("set", if (tab == 1) "localStorage" else "sessionStorage", key, value)); editor = null; refresh() }) { Text(stringResource(R.string.common_save)) } }, dismissButton = { TextButton({ editor = null }) { Text(stringResource(R.string.common_cancel)) } })
    }
    if (clear) ConfirmationDialog(stringResource(R.string.pt_storage_clear), stringResource(R.string.pt_storage_clear_confirm), onConfirm = {
        if (tab == 0) {
            val manager = android.webkit.CookieManager.getInstance()
            cookies.keys.forEach { key -> manager.setCookie(origin, "$key=; Max-Age=0; Path=/") }
            manager.flush()
        } else vm.manager.current()?.evaluate(JsProvider.storage("clear", if (tab == 1) "localStorage" else "sessionStorage"))
        clear = false; refresh()
    }, onDismiss = { clear = false })
}
