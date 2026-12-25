package com.opensource.devsurf.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.opensource.devsurf.browser.DownloadCoordinator
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.vm.DevToolsTab
import kotlinx.coroutines.delay

@Composable fun ComposeAppDevToolsWiring(vm: AppViewModel) { val active by vm.manager.active.collectAsState(); val open by vm.devtools.open.collectAsState(); val tab by vm.devtools.selected.collectAsState(); val state = vm.manager.state(active); val url by (state?.observableUrl ?: kotlinx.coroutines.flow.MutableStateFlow("")).collectAsState(); LaunchedEffect(active, url, open, tab) { if (open && tab == DevToolsTab.ELEMENTS) { delay(800); vm.devtools.refreshDom() } } }
@Composable fun ComposeAppPickingCoordinator(vm: AppViewModel) { val event by vm.fileChooser.collectAsState(); val context = LocalContext.current; val single = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> event?.callback?.onReceiveValue(if (uri == null) null else arrayOf(uri)); vm.clearFileChooser() }; val multi = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris -> event?.callback?.onReceiveValue(if (uris.isEmpty()) null else uris.toTypedArray()); vm.clearFileChooser() }; LaunchedEffect(event) { val e = event ?: return@LaunchedEffect; val types = e.params.acceptTypes.filter { it.isNotBlank() }.ifEmpty { listOf("*/*") }.toTypedArray(); if (e.params.mode == android.webkit.WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE) multi.launch(types) else single.launch(types) } }
@Composable fun ComposeAppDownloadCoordinator(vm: AppViewModel) { val context = LocalContext.current; val pending by vm.pendingDownload.collectAsState(); val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (granted) pending?.let { DownloadCoordinator(context).download(it.url, it.userAgent, it.contentDisposition, it.mime, it.length) }; vm.pendingDownload.value = null }; LaunchedEffect(pending) { val p = pending ?: return@LaunchedEffect; if (Build.VERSION.SDK_INT < 29 && ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) launcher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE) else { DownloadCoordinator(context).download(p.url, p.userAgent, p.contentDisposition, p.mime, p.length); vm.pendingDownload.value = null } } }
