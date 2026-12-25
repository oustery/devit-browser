package com.opensource.devsurf.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.opensource.devsurf.settings.AppSettings

private val dark = darkColorScheme(primary = Color(0xFF6EE7B7), onPrimary = Color(0xFF06281A), secondary = Color(0xFF93C5FD), background = Color(0xFF121212), surface = Color(0xFF1E1E1E), surfaceVariant = Color(0xFF292929), onSurface = Color(0xFFF5F5F5), onBackground = Color(0xFFF5F5F5), error = Color(0xFFF87171))
private val light = lightColorScheme(primary = Color(0xFF047857), onPrimary = Color.White, secondary = Color(0xFF2563EB), background = Color(0xFFF8FAFC), surface = Color.White, surfaceVariant = Color(0xFFE2E8F0), onSurface = Color(0xFF0F172A), onBackground = Color(0xFF0F172A), error = Color(0xFFDC2626))
@Composable fun DevSurfTheme(settings: AppSettings, content: @Composable () -> Unit) { val revision by settings.revision.collectAsState(); val mode = remember(revision) { settings.themeMode }; val darkMode = when (mode) { "Light" -> false; "Dark" -> true; else -> isSystemInDarkTheme() }; MaterialTheme(colorScheme = if (darkMode) dark else light, content = content) }
