package com.opensource.devsurf.ui

import android.view.WindowManager
import androidx.activity.compose.LocalActivity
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.R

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun ScreenScaffold(title: String, onBack: () -> Unit, actions: @Composable RowScope.() -> Unit = {}, content: @Composable (PaddingValues) -> Unit) { Scaffold(topBar = { TopAppBar(title = { Text(title) }, navigationIcon = { IconButton(onClick = onBack) { Icon(AppIcons.back, stringResource(R.string.common_back)) } }, actions = actions) }, content = content) }

@Composable fun Section(title: String, content: @Composable ColumnScope.() -> Unit) { Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) { Text(title, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)); content() } }
@Composable fun SettingItem(title: String, subtitle: String? = null, icon: ImageVector? = null, onClick: () -> Unit) { Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) { if (icon != null) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.width(16.dp)) }; Column(Modifier.weight(1f)) { Text(title); if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } }; HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f)) }
@Composable fun SettingToggle(title: String, value: Boolean, subtitle: String? = null, onChange: (Boolean) -> Unit) { Row(modifier = Modifier.fillMaxWidth().clickable { onChange(!value) }.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title); if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }; Switch(checked = value, onCheckedChange = onChange) }; HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f)) }
@Composable fun EmptyState(text: String) { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
@Composable fun ConfirmationDialog(title: String, message: String = "", confirm: String = stringResource(R.string.common_confirm), onConfirm: () -> Unit, onDismiss: () -> Unit) { AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = { if (message.isNotBlank()) Text(message) }, confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } }, dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } }) }
@Composable fun SelectionDialog(title: String, options: List<Pair<String, String>>, selected: String?, onSelect: (String) -> Unit, onDismiss: () -> Unit) { AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = { Column(Modifier.verticalScroll(rememberScrollState())) { options.forEach { (key, label) -> Row(Modifier.fillMaxWidth().clickable { onSelect(key); onDismiss() }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Text(label, color = if (key == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) } } } }, confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) } }) }
@Composable fun TextDialog(title: String, initial: String = "", label: String = "", onConfirm: (String) -> Unit, onDismiss: () -> Unit) { var value by remember(initial) { mutableStateOf(initial) }; AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = { OutlinedTextField(value, { value = it }, label = { if (label.isNotBlank()) Text(label) }, modifier = Modifier.fillMaxWidth()) }, confirmButton = { TextButton(onClick = { onConfirm(value); onDismiss() }) { Text(stringResource(R.string.common_save)) } }, dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } }) }

@Composable fun rememberIsSoftInputAdjustPan(): Boolean { val activity = LocalActivity.current; return (activity?.window?.attributes?.softInputMode ?: 0) and WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST == WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN }
@Composable fun rememberDevToolsImeBottomPadding(): Dp { val pan = rememberIsSoftInputAdjustPan(); return if (pan) 0.dp else WindowInsets.ime.asPaddingValues().calculateBottomPadding() }

@Composable fun DevToolsEditor(value: String, onValueChange: (String) -> Unit, language: String = "JavaScript", lineNumbers: Boolean = true, wrap: Boolean = true, loading: Boolean = false, modifier: Modifier = Modifier) { val large = value.length > 80_000; val limited = value.length > 2 * 1024 * 1024; val display = if (limited) value.take(2 * 1024 * 1024) else value; val transformation = remember(language, large) { SyntaxTransformation(language, !large) }; Column(modifier) { if (loading) Text(stringResource(R.string.devtools_editor_loading)); if (large) Text(stringResource(R.string.devtools_editor_large), color = MaterialTheme.colorScheme.secondary); if (limited) Text(stringResource(R.string.devtools_editor_limit), color = MaterialTheme.colorScheme.error); Row(Modifier.fillMaxWidth()) { if (lineNumbers) { val lines = display.count { it == '\n' } + 1; Column(Modifier.width(36.dp).padding(top = 14.dp)) { (1..minOf(lines, 300)).forEach { Text(it.toString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } } }; OutlinedTextField(display, { if (!limited) onValueChange(it) }, modifier = Modifier.weight(1f).fillMaxWidth(), visualTransformation = transformation, singleLine = false, textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace), minLines = 8) } } }
private class SyntaxTransformation(private val language: String, private val enabled: Boolean) : VisualTransformation { override fun filter(text: AnnotatedString): TransformedText { if (!enabled) return TransformedText(text, OffsetMapping.Identity); val spans = mutableListOf<AnnotatedString.Range<SpanStyle>>(); val regex = if (language.equals("HTML", true)) Regex("</?[A-Za-z][A-Za-z0-9-]*|\"[^\"]*\"") else Regex("\\b(function|const|let|var|return|if|else|true|false|null|class|async|await)\\b|//[^\\n]*|\"[^\"]*\""); regex.findAll(text.text).forEach { spans += AnnotatedString.Range(SpanStyle(color = if (it.value.startsWith("//")) Color.Gray else Color(0xFF6EE7B7)), it.range.first, it.range.last + 1) }; return TransformedText(AnnotatedString(text.text, spans), OffsetMapping.Identity) } }
