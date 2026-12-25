package com.opensource.devsurf.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.R
import com.opensource.devsurf.core.WebViewUrlResolver
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.vm.DevToolsTab
import com.opensource.devsurf.vm.DialogState
import com.opensource.devsurf.vm.Overlay
import kotlinx.coroutines.flow.MutableStateFlow

@Composable fun BrowserDropdownMenu(vm: AppViewModel, expanded: Boolean) {
    val state = vm.manager.state()
    val loading by (state?.loading ?: remember { MutableStateFlow(false) }).collectAsState()
    val blocked by (state?.blockedUrls ?: remember { MutableStateFlow(emptyList()) }).collectAsState()
    val desktopOverride by (state?.desktopModeOverride ?: remember { MutableStateFlow<Boolean?>(null) }).collectAsState()
    val desktop = desktopOverride ?: vm.settings.isDesktopMode
    val wv = vm.manager.current()
    val eruda = wv?.erudaOn == true
    var zoom by remember { mutableStateOf(false) }
    val menuScroll = rememberScrollState()
    val colors = MaterialTheme.colorScheme
    fun close(action: () -> Unit) { vm.setMenu(false); action() }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { vm.setMenu(false) },
        // M3 1.3.2: scrolling must go through the scrollState parameter. A verticalScroll() on
        // the modifier is measured with infinite height constraints inside the popup and crashes.
        modifier = Modifier.width(268.dp).heightIn(max = 660.dp),
        offset = DpOffset((-8).dp, 8.dp),
        scrollState = menuScroll,
        shape = RoundedCornerShape(24.dp),
        containerColor = colors.surface,
        tonalElevation = 0.dp,
        shadowElevation = 18.dp,
        border = BorderStroke(1.dp, colors.outline.copy(alpha = .75f))
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            MenuNavigationIcon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.menu_back), wv?.canGoBack() == true) { close { vm.manager.goBack() } }
            MenuNavigationIcon(Icons.AutoMirrored.Filled.ArrowForward, stringResource(R.string.menu_forward), wv?.canGoForward() == true) { close { vm.manager.goForward() } }
            MenuNavigationIcon(Icons.Filled.Info, stringResource(R.string.menu_info), true) { close { vm.pushDialog(DialogState("pageinfo")) } }
            MenuNavigationIcon(if (loading) Icons.Filled.Close else Icons.Filled.Refresh, stringResource(if (loading) R.string.menu_stop else R.string.menu_refresh), true) { close { if (loading) vm.manager.stop() else vm.manager.reload() } }
        }
        HorizontalDivider(color = colors.outline.copy(alpha = .32f))
        val quick = listOf(
            MenuAction(stringResource(R.string.menu_share), Icons.Filled.Share) { vm.share(state?.observableUrl?.value ?: "") },
            MenuAction(stringResource(R.string.menu_find), Icons.Filled.FindInPage) { vm.devtools.setFind(true) },
            MenuAction(stringResource(R.string.settings_text_zoom), Icons.Filled.TextFields) { zoom = true },
            MenuAction(stringResource(R.string.common_screenshot), Icons.Filled.PhotoCamera) { vm.openOverlay(Overlay.SavePage) },
            MenuAction(stringResource(R.string.menu_print), Icons.Filled.Print) { vm.openOverlay(Overlay.SavePage) },
            MenuAction(stringResource(R.string.menu_history), Icons.Filled.History) { vm.openOverlay(Overlay.History) },
            MenuAction(stringResource(R.string.menu_create_shortcut), Icons.Filled.Add) {
                val url = state?.observableUrl?.value ?: ""
                if (!WebViewUrlResolver.isHome(url)) { vm.homeAction("pin", url); vm.toast("common_shortcut_created") } else vm.openOverlay(Overlay.Shortcuts)
            },
            MenuAction(stringResource(R.string.common_shortcuts), Icons.Filled.Edit, selected = true) { vm.openOverlay(Overlay.Shortcuts) }
        )
        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            quick.chunked(4).forEach { row -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) { row.forEach { action -> MenuQuickAction(action, Modifier.weight(1f)) { close(action.action) } } } }
        }
        HorizontalDivider(color = colors.outline.copy(alpha = .32f))
        MenuRow(Icons.Filled.Terminal, stringResource(R.string.menu_tools), selected = true) { close { vm.openOverlay(Overlay.ToolsHome) } }
        MenuRow(Icons.Filled.Terminal, stringResource(R.string.devtools_eruda), trailing = { Text(stringResource(if (eruda) R.string.common_on else R.string.common_off), color = if (eruda) colors.primary else colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium) }) {
            close { vm.toggleEruda() }
        }
        MenuRow(Icons.Filled.Shield, stringResource(R.string.menu_blocked), trailing = { Text(blocked.size.toString(), color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge) }) { close { vm.pushDialog(DialogState("blocked")) } }
        MenuRow(Icons.Filled.Block, stringResource(R.string.menu_block_element)) { close { vm.devtools.setTab(DevToolsTab.ELEMENTS); vm.devtools.setPicking(true) } }
        MenuRow(Icons.Filled.Settings, stringResource(R.string.menu_settings)) { close { vm.openOverlay(Overlay.Settings) } }
        MenuRow(Icons.Filled.DesktopWindows, stringResource(R.string.menu_desktop), trailing = { Switch(checked = desktop, onCheckedChange = null, colors = devSurfSwitchColors(), modifier = Modifier.height(24.dp)) }) {
            close { if (vm.settings.customUserAgent.isNotBlank()) vm.toast("settings_custom_ua_delete_first") else vm.manager.setDesktop(vm.manager.active.value, !desktop) }
        }
        MenuRow(Icons.Filled.Refresh, stringResource(R.string.menu_reload_clear)) { close { vm.manager.clearSiteData(state?.observableUrl?.value ?: "") } }
        MenuRow(Icons.Filled.Download, stringResource(R.string.menu_download)) { close { vm.openOverlay(Overlay.SavePage) } }
        MenuRow(Icons.Filled.ExitToApp, stringResource(R.string.menu_exit)) { close { vm.pushDialog(DialogState("exit", accept = { android.os.Process.killProcess(android.os.Process.myPid()) })) } }
    }
    if (zoom) TextZoomDialog(vm) { zoom = false }
}

private data class MenuAction(val label: String, val icon: ImageVector, val selected: Boolean = false, val action: () -> Unit)

@Composable private fun MenuNavigationIcon(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Icon(icon, description, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else .42f))
    }
}

@Composable private fun MenuQuickAction(action: MenuAction, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(Modifier.size(52.dp), shape = RoundedCornerShape(14.dp), color = if (action.selected) colors.primary.copy(alpha = .15f) else colors.surfaceVariant, border = BorderStroke(1.dp, if (action.selected) colors.primary else colors.outline.copy(alpha = .65f))) {
            Box(contentAlignment = Alignment.Center) { Icon(action.icon, null, tint = if (action.selected) colors.primary else colors.onSurface, modifier = Modifier.size(23.dp)) }
        }
        Spacer(Modifier.height(4.dp))
        Text(action.label, color = if (action.selected) colors.primary else colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.heightIn(min = 28.dp))
    }
}

@Composable private fun MenuRow(icon: ImageVector, label: String, selected: Boolean = false, trailing: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    // Two-line labels: actions like «Перезагрузить и очистить данные» must stay fully readable (data-adjacent).
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = if (selected) colors.primary else colors.onSurfaceVariant, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, Modifier.weight(1f), color = if (selected) colors.primary else colors.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
        if (trailing != null) trailing()
    }
}
