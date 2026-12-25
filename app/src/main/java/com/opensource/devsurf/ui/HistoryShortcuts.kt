package com.opensource.devsurf.ui

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.R
import com.opensource.devsurf.vm.AppViewModel
import kotlinx.coroutines.launch

@Composable fun HistoryScreen(vm: AppViewModel) { val history by vm.repository.history.collectAsState(initial = emptyList()); var query by remember { mutableStateOf("") }; val scope = rememberCoroutineScope(); ScreenScaffold(stringResource(R.string.history_title), vm::closeOverlay, actions = { TextButton({ scope.launch { vm.repository.clearHistory() } }) { Text(stringResource(R.string.history_clear)) } }) { p -> Column(Modifier.fillMaxSize().padding(p)) { OutlinedTextField(query, { query = it }, label = { Text(stringResource(R.string.history_search)) }, modifier = Modifier.fillMaxWidth().padding(8.dp)); LazyColumn { items(history.filter { it.title.contains(query, true) || it.url.contains(query, true) }, key = { it.id }) { item -> SettingItem(item.title.ifBlank { item.url }, item.url) { vm.openUrl(item.url); vm.closeOverlay() } } } } } }
@Composable fun ShortcutsScreen(vm: AppViewModel) { val all = listOf("back", "forward", "refresh", "find", "share", "save", "devtools"); var list by remember { mutableStateOf(vm.settings.shortcuts.split(',').filter { it.isNotBlank() }) }; var grid by remember { mutableStateOf(false) }; ScreenScaffold(stringResource(R.string.menu_shortcuts), vm::closeOverlay) { p -> Column(Modifier.fillMaxSize().padding(p)) { Text(stringResource(R.string.menu_shortcuts_drag), Modifier.padding(16.dp)); Row { TextButton({ grid = !grid }) { Text(if (grid) stringResource(R.string.menu_shortcuts_list) else stringResource(R.string.menu_shortcuts_grid)) }; TextButton({ list = all; vm.settings.shortcuts = list.joinToString(",") }) { Text(stringResource(R.string.menu_shortcuts_reset)) } }; LazyColumn { items(list, key = { it }) { key -> Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.DragHandle, stringResource(R.string.common_reorder), Modifier.pointerInput(list) { detectDragGestures { _, drag -> if (drag.y > 15) { val i = list.indexOf(key); if (i < list.lastIndex) { val m = list.toMutableList(); m.add(i + 1, m.removeAt(i)); list = m; vm.settings.shortcuts = list.joinToString(",") } } else if (drag.y < -15) { val i = list.indexOf(key); if (i > 0) { val m = list.toMutableList(); m.add(i - 1, m.removeAt(i)); list = m; vm.settings.shortcuts = list.joinToString(",") } } } }); Text(S("menu_$key"), Modifier.weight(1f).padding(start = 12.dp)); IconButton({ list = list - key; vm.settings.shortcuts = list.joinToString(",") }) { Icon(Icons.Filled.Close, stringResource(R.string.common_hide)) } } } }; Text(stringResource(R.string.menu_shortcuts_hidden), Modifier.padding(16.dp)); all.filter { it !in list }.forEach { key -> TextButton({ list = list + key; vm.settings.shortcuts = list.joinToString(",") }) { Text(S("menu_$key")) } } } } }
