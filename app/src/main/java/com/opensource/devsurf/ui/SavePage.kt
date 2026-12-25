package com.opensource.devsurf.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.R
import com.opensource.devsurf.browser.SavePageCoordinator
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.web.ProxyInterceptor
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.koin.compose.koinInject

@Composable fun SavePageScreen(vm: AppViewModel) { val context = LocalContext.current; val proxy: ProxyInterceptor = koinInject(); val client: OkHttpClient = koinInject(); val scope = rememberCoroutineScope(); var format by remember { mutableStateOf("PNG") }; var name by remember { mutableStateOf(vm.manager.state()?.title?.value?.ifBlank { "untitled" } ?: "untitled") }; var folder by remember { mutableStateOf<Uri?>(null) }; var full by remember { mutableStateOf(vm.settings.isJsFullScreenshot) }; var progress by remember { mutableStateOf("") }; val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { folder = it }; ScreenScaffold(stringResource(R.string.save_title), vm::closeOverlay) { p -> Column(Modifier.fillMaxSize().padding(p).padding(16.dp)) { listOf("PNG", "PDF", "MHTML", "HTML", "DOM", "ZIP").chunked(3).forEach { row -> Row { row.forEach { f -> FilterChip(format == f, { format = f }, label = { Text(f) }, modifier = Modifier.padding(end = 6.dp)) } } }; OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.save_name)) }, modifier = Modifier.fillMaxWidth()); if (format == "PNG") SettingToggle(stringResource(R.string.save_full), full) { full = it }; SettingItem(stringResource(R.string.save_folder), if (folder == null) stringResource(R.string.save_default_downloads) else folder.toString()) { picker.launch(null) }; if (progress.isNotBlank()) Text(progress); Button({ val view = vm.manager.current() ?: return@Button; progress = context.getString(R.string.save_preparing); scope.launch { val uri = SavePageCoordinator(context, proxy, client).save(view, format, name, folder, full) { stage, i, n -> progress = when (stage) { "Downloading files" -> context.getString(R.string.save_downloading_files, i, n); "Writing" -> context.getString(R.string.save_writing); else -> context.getString(R.string.save_preparing) } }; progress = if (uri != null) context.getString(R.string.save_done, name) else context.getString(R.string.save_failed); if (uri != null) vm.toast("common_saved") } }) { Text(stringResource(R.string.save_save_format, format)) }; TextButton({ val w = vm.manager.current(); if (w != null) SavePageCoordinator(context, proxy, client).print(w) }) { Text(stringResource(R.string.save_print)) } } } }
