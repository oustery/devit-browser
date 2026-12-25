package com.opensource.devsurf.ui

import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.R
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.filled.Info

object AppIcons {
    val terminal = Icons.Filled.Terminal
    val back = Icons.AutoMirrored.Filled.ArrowBack
    val more = Icons.Filled.MoreVert
    val refresh = Icons.Filled.Refresh
    val close = Icons.Filled.Close
    val copy = Icons.Filled.ContentCopy
    val delete = Icons.Filled.Delete
}

@Composable fun S(key: String): String { val context = LocalContext.current; val id = context.resources.getIdentifier(key, "string", context.packageName); return if (id != 0) stringResource(id) else key }

/** Localized, human-readable byte size used across DevTools and Settings. */
@Composable fun formatBytes(bytes: Long): String = when {
    bytes >= 1_073_741_824L -> stringResource(R.string.common_size_gb, bytes / 1_073_741_824.0)
    bytes >= 1_048_576L -> stringResource(R.string.common_size_mb, bytes / 1_048_576.0)
    bytes >= 1024L -> stringResource(R.string.common_size_kb, bytes / 1024.0)
    else -> "$bytes ${stringResource(R.string.common_bytes)}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun ScreenScaffold(title: String, onBack: () -> Unit, actions: @Composable RowScope.() -> Unit = {}, subtitle: String? = null, content: @Composable (PaddingValues) -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(AppIcons.back, stringResource(R.string.common_back)) } },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface, titleContentColor = MaterialTheme.colorScheme.onSurface)
            )
        },
        content = content
    )
}

@Composable fun DevSurfSectionLabel(title: String, modifier: Modifier = Modifier) {
    Text("// $title", modifier = modifier, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge, fontFamily = FontFamily.Monospace)
}

@Composable fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        DevSurfSectionLabel(title, Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        content()
    }
}

@Composable fun DevSurfIconButton(icon: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier, selected: Boolean = false, size: Dp = 48.dp, enabled: Boolean = true, accent: Boolean = false) {
    val color = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) color.primary.copy(alpha = .16f) else if (accent) color.primary.copy(alpha = .09f) else color.surfaceVariant,
        border = BorderStroke(1.dp, if (selected) color.primary.copy(alpha = .75f) else color.outline.copy(alpha = .65f))
    ) {
        IconButton(onClick = onClick, enabled = enabled) {
            Icon(icon, description, tint = if (selected || accent) color.primary else color.onSurface.copy(alpha = if (enabled) 1f else .38f), modifier = Modifier.size(22.dp))
        }
    }
}

/**
 * DS.C.Chip — the pill chip from the reference screens (method tags, status codes, console
 * filters). `selected` renders the tinted state; pass [onClick] to make it interactive.
 */
@Composable fun DevSurfChip(label: String, tint: Color = MaterialTheme.colorScheme.onSurfaceVariant, selected: Boolean = true, onClick: (() -> Unit)? = null, trailing: String? = null) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.heightIn(min = DS.Size.chipHeight).let { m -> if (onClick != null) m.clickable(onClick = onClick) else m },
        shape = RoundedCornerShape(DS.Radius.pill),
        color = if (selected) tint.copy(alpha = .16f) else colors.surfaceVariant,
        border = BorderStroke(1.dp, if (selected) tint.copy(alpha = .85f) else colors.outline.copy(alpha = .7f))
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, color = if (selected) tint else colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            if (!trailing.isNullOrBlank()) Text(trailing, color = if (selected) tint else colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** DS.C.EmptyState — centered icon in a tinted rounded square with a title and optional hint. */
@Composable fun DevSurfEmptyState(icon: ImageVector, title: String, hint: String? = null, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().padding(horizontal = DS.Space.xxl, vertical = DS.Space.xl), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(Modifier.size(56.dp), shape = RoundedCornerShape(DS.Radius.card), color = colors.surfaceVariant.copy(alpha = .75f), border = BorderStroke(1.dp, colors.outline.copy(alpha = .6f))) {
            Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = colors.primary, modifier = Modifier.size(26.dp)) }
        }
        Spacer(Modifier.height(DS.Space.md))
        Text(title, color = colors.onSurfaceVariant, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        if (!hint.isNullOrBlank()) {
            Spacer(Modifier.height(DS.Space.xs))
            Text(hint, color = colors.onSurfaceVariant.copy(alpha = .85f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
    }
}

@Composable fun devSurfFieldColors() = OutlinedTextFieldDefaults.colors(    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = .7f),
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable fun devSurfSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
    checkedTrackColor = MaterialTheme.colorScheme.primary,
    checkedBorderColor = MaterialTheme.colorScheme.primary,
    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
    uncheckedBorderColor = MaterialTheme.colorScheme.outline
)

@Composable private fun SettingLeadingIcon(icon: ImageVector) {
    Surface(Modifier.size(34.dp), shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp)) }
    }
    Spacer(Modifier.width(12.dp))
}

@Composable fun SettingItem(title: String, subtitle: String? = null, icon: ImageVector? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 62.dp).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) SettingLeadingIcon(icon)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = .28f))
}

@Composable fun SettingToggle(title: String, value: Boolean, subtitle: String? = null, icon: ImageVector? = null, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 62.dp).clickable { onChange(!value) }.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) SettingLeadingIcon(icon)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Switch(checked = value, onCheckedChange = onChange, colors = devSurfSwitchColors())
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = .28f))
}

@Composable fun EmptyState(text: String) { DevSurfEmptyState(Icons.Filled.Info, text) }
@Composable fun ConfirmationDialog(title: String, message: String = "", confirm: String = stringResource(R.string.common_confirm), onConfirm: () -> Unit, onDismiss: () -> Unit) { AlertDialog(onDismissRequest = onDismiss, shape = RoundedCornerShape(DS.Radius.card), containerColor = MaterialTheme.colorScheme.surface, title = { Text(title) }, text = { if (message.isNotBlank()) Text(message) }, confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } }, dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } }) }
@Composable fun SelectionDialog(title: String, options: List<Pair<String, String>>, selected: String?, onSelect: (String) -> Unit, onDismiss: () -> Unit) { AlertDialog(onDismissRequest = onDismiss, shape = RoundedCornerShape(DS.Radius.card), containerColor = MaterialTheme.colorScheme.surface, title = { Text(title) }, text = { Column(Modifier.verticalScroll(rememberScrollState())) { options.forEach { (key, label) -> Row(Modifier.fillMaxWidth().clickable { onSelect(key); onDismiss() }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Text(label, color = if (key == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) } } } }, confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) } }) }
@Composable fun TextDialog(title: String, initial: String = "", label: String = "", onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var value by remember(initial) { mutableStateOf(initial) }
    AlertDialog(onDismissRequest = onDismiss, shape = RoundedCornerShape(DS.Radius.card), containerColor = MaterialTheme.colorScheme.surface, title = { Text(title) }, text = {
        OutlinedTextField(value, { value = it }, label = { if (label.isNotBlank()) Text(label) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = devSurfFieldColors())
    }, confirmButton = { TextButton(onClick = { onConfirm(value); onDismiss() }) { Text(stringResource(R.string.common_save)) } }, dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } })
}

@Composable fun rememberIsSoftInputAdjustPan(): Boolean { val activity = LocalActivity.current; return (activity?.window?.attributes?.softInputMode ?: 0) and WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST == WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN }
@Composable fun rememberDevToolsImeBottomPadding(): Dp { val pan = rememberIsSoftInputAdjustPan(); return if (pan) 0.dp else WindowInsets.ime.asPaddingValues().calculateBottomPadding() }

@Composable fun DevToolsEditor(value: String, onValueChange: (String) -> Unit, language: String = "JavaScript", lineNumbers: Boolean = true, wrap: Boolean = true, loading: Boolean = false, modifier: Modifier = Modifier) {
    val large = value.length > 80_000
    val limited = value.length > 2 * 1024 * 1024
    val display = if (limited) value.take(2 * 1024 * 1024) else value
    val transformation = remember(language, large) { SyntaxTransformation(language, !large) }
    Column(modifier) {
        if (loading) Text(stringResource(R.string.devtools_editor_loading))
        if (large) Text(stringResource(R.string.devtools_editor_large), color = MaterialTheme.colorScheme.secondary)
        if (limited) Text(stringResource(R.string.devtools_editor_limit), color = MaterialTheme.colorScheme.error)
        Row(Modifier.fillMaxWidth()) {
            if (lineNumbers) {
                val lines = display.count { it == '\n' } + 1
                Column(Modifier.width(36.dp).padding(top = 14.dp)) {
                    (1..minOf(lines, 300)).forEach { Text(it.toString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = FontFamily.Monospace) }
                }
            }
            OutlinedTextField(display, { if (!limited) onValueChange(it) }, modifier = Modifier.weight(1f).fillMaxWidth(), visualTransformation = transformation, singleLine = false, textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace), minLines = 8, shape = RoundedCornerShape(14.dp), colors = devSurfFieldColors())
        }
    }
}

private class SyntaxTransformation(private val language: String, private val enabled: Boolean) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        if (!enabled) return TransformedText(text, OffsetMapping.Identity)
        val spans = mutableListOf<AnnotatedString.Range<SpanStyle>>()
        val regex = if (language.equals("HTML", true)) Regex("</?[A-Za-z][A-Za-z0-9-]*|\"[^\"]*\"") else Regex("\\b(function|const|let|var|return|if|else|true|false|null|class|async|await)\\b|//[^\\n]*|\"[^\"]*\"")
        regex.findAll(text.text).forEach { spans += AnnotatedString.Range(SpanStyle(color = if (it.value.startsWith("//")) Color.Gray else DevSurfColors.AccentStrong), it.range.first, it.range.last + 1) }
        return TransformedText(AnnotatedString(text.text, spans), OffsetMapping.Identity)
    }
}
