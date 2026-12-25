package com.opensource.devsurf.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.R
import com.opensource.devsurf.adblock.AdFilterService
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.vm.Overlay
import org.koin.compose.koinInject

@Composable fun AdBlockFiltersScreen(vm: AppViewModel) { val service: AdFilterService = koinInject(); val list by service.subscriptions.collectAsState(); val warnings by service.warnings.collectAsState(); var add by remember { mutableStateOf(false) }; var url by remember { mutableStateOf("") }; val context = LocalContext.current; val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) { val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""; service.import(uri.lastPathSegment?.substringAfterLast('/') ?: "filter.txt", text) } }; ScreenScaffold(stringResource(R.string.adblock_title), vm::closeOverlay) { p -> Column(Modifier.fillMaxSize().padding(p)) { Row(Modifier.fillMaxWidth().padding(8.dp)) { Button({ add = true }) { Text(stringResource(R.string.adblock_add_url)) }; TextButton({ picker.launch(arrayOf("text/*")) }) { Text(stringResource(R.string.adblock_import)) }; TextButton({ vm.openOverlay(Overlay.AdBlockCustomFilter) }) { Text(stringResource(R.string.adblock_custom)) } }; if (warnings.isNotEmpty()) Text(stringResource(R.string.adblock_custom_invalid, warnings.size), color = androidx.compose.material3.MaterialTheme.colorScheme.error, modifier = Modifier.padding(8.dp)); LazyColumn { items(list, key = { it.id }) { sub -> Column(Modifier.fillMaxWidth().padding(12.dp)) { Text(sub.name); Text(S("adblock_status_${sub.status.lowercase()}")); Text(sub.url); Row { TextButton({ service.enqueue(sub.id, sub.url) }) { Text(stringResource(R.string.adblock_download)) }; TextButton({ service.enqueue(sub.id, sub.url) }) { Text(stringResource(R.string.adblock_update)) }; TextButton({ service.delete(sub.id) }) { Text(stringResource(R.string.adblock_delete)) }; TextButton({ vm.openOverlay(Overlay.AdBlockFilterRules) }) { Text(stringResource(R.string.adblock_rules)) } } } } }; if (add) TextDialog(stringResource(R.string.adblock_add_url), url, stringResource(R.string.adblock_subscription_url), { if (it.startsWith("http")) service.add(name = it.substringAfterLast('/'), url = it) }, { add = false }) } } }
@Composable fun AdBlockCustomFilterScreen(vm: AppViewModel) { val service: AdFilterService = koinInject(); var text by remember { mutableStateOf(vm.settings.customFilter) }; var discard by remember { mutableStateOf(false) }; val warnings by service.warnings.collectAsState(); ScreenScaffold(stringResource(R.string.adblock_custom), { if (text != vm.settings.customFilter) discard = true else vm.closeOverlay() }) { p -> Column(Modifier.fillMaxSize().padding(p).padding(12.dp)) { SettingToggle(stringResource(R.string.adblock_custom_enable), vm.settings.isCustomFilterEnabled) { vm.settings.isCustomFilterEnabled = it }; Text(stringResource(R.string.adblock_custom_hint)); DevToolsEditor(text, { text = it }, "Plain", modifier = Modifier.weight(1f)); if (warnings.isNotEmpty()) Text(stringResource(R.string.adblock_custom_invalid, warnings.size), color = androidx.compose.material3.MaterialTheme.colorScheme.error); Button({ service.setCustom(text); vm.toast("adblock_custom_saved") }) { Text(stringResource(R.string.common_save)) } } }; if (discard) ConfirmationDialog(stringResource(R.string.adblock_custom_discard), onConfirm = { discard = false; vm.closeOverlay() }, onDismiss = { discard = false }) }
@Composable fun AdBlockFilterRulesScreen(vm: AppViewModel) { val service: AdFilterService = koinInject(); val rules = service.rules(); var query by remember { mutableStateOf("") }; ScreenScaffold(stringResource(R.string.adblock_rules), vm::closeOverlay) { p -> Column(Modifier.fillMaxSize().padding(p)) { OutlinedTextField(query, { query = it }, label = { Text(stringResource(R.string.adblock_rules_search)) }, modifier = Modifier.fillMaxWidth().padding(8.dp)); if (rules.isEmpty()) EmptyState(stringResource(R.string.adblock_rules_download_first)) else LazyColumn { items(rules.filter { it.contains(query, true) }) { rule -> Text(rule, Modifier.padding(8.dp)) } } } } }
@Composable fun AdBlockSiteDialog(vm: AppViewModel, dismiss: () -> Unit) { val state = vm.manager.state(); val blocked by (state?.blockedUrls ?: kotlinx.coroutines.flow.MutableStateFlow(emptyList())).collectAsState(); val url = state?.observableUrl?.value ?: ""; androidx.compose.material3.AlertDialog(onDismissRequest = dismiss, title = { Text(stringResource(R.string.adblock_site_title)) }, text = { Column { SettingToggle(stringResource(R.string.adblock_site_toggle), vm.settings.isAdBlockEnabledForUrl(url)) { vm.settings.toggleAdBlockForUrl(url) }; if (blocked.isEmpty()) Text(stringResource(R.string.adblock_site_empty)); blocked.take(99).forEach { Text(it, Modifier.padding(vertical = 4.dp)) }; if (blocked.size > 99) Text(stringResource(R.string.adblock_site_overflow)) } }, confirmButton = { TextButton(dismiss) { Text(stringResource(R.string.common_close)) } }) }
