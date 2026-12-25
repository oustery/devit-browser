package com.opensource.devsurf.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.R
import com.opensource.devsurf.core.WebViewUrlResolver
import com.opensource.devsurf.vm.AppViewModel

@Composable fun Wizard(vm: AppViewModel) { var step by remember { mutableStateOf(0) }; var custom by remember { mutableStateOf(false) }; var url by remember { mutableStateOf("") }; AlertDialog(onDismissRequest = {}, title = { Text(stringResource(when (step) { 0 -> R.string.wizard_welcome; 1 -> R.string.wizard_setup; else -> R.string.wizard_done })) }, text = { Column { when (step) { 0 -> { Text(stringResource(R.string.wizard_intro)); Text(stringResource(R.string.wizard_feature_console), Modifier.padding(top = 12.dp)); Text(stringResource(R.string.wizard_feature_network)); Text(stringResource(R.string.wizard_feature_elements)); Text(stringResource(R.string.wizard_feature_injector)) }; 1 -> { Text(stringResource(R.string.wizard_defaults)); SettingToggle(stringResource(R.string.wizard_custom_url), custom) { custom = it }; if (custom) OutlinedTextField(url, { url = it }, label = { Text(stringResource(R.string.wizard_url_hint)) }, modifier = Modifier.fillMaxWidth()); Text(stringResource(R.string.wizard_content_note), Modifier.padding(top = 12.dp)); Text(stringResource(R.string.wizard_change_anytime)) }; else -> { Text(stringResource(R.string.wizard_summary)); Text(if (custom) url else stringResource(R.string.wizard_home)); Text(stringResource(R.string.wizard_change_anytime)) } } } }, confirmButton = { Button({ if (step < 2) { if (step == 1 && custom && !url.startsWith("http")) vm.toast("wizard_invalid_url") else { if (step == 1) { vm.settings.startPage = if (custom) "Custom" else "Home"; vm.settings.customStartPageUrl = url }; step++ } } else vm.finishWizard() }) { Text(stringResource(if (step == 2) R.string.wizard_start_browsing else R.string.common_next)) } }, dismissButton = { TextButton({ vm.finishWizard() }) { Text(stringResource(R.string.wizard_skip)) } }) }
@Composable fun CoachMark(vm: AppViewModel) { Surface(Modifier.padding(16.dp), tonalElevation = 8.dp, shape = androidx.compose.material3.MaterialTheme.shapes.medium) { Column(Modifier.padding(16.dp)) { Text(stringResource(R.string.coach_title)); Text(stringResource(R.string.coach_description)); TextButton(vm::dismissCoach) { Text(stringResource(R.string.coach_got_it)) } } } }
