package com.opensource.devsurf.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.opensource.devsurf.settings.AppSettings

object DevSurfColors {
    val Background = Color(0xFF25282D)
    val Surface = Color(0xFF2E3138)
    val Raised = Color(0xFF353B43)
    val Outline = Color(0xFF414A55)
    val Accent = Color(0xFFA9D9F4)
    val AccentStrong = Color(0xFF78C9F0)
    val Muted = Color(0xFFA7AFBA)
    val Warning = Color(0xFFF3B65B)
    val Info = Color(0xFF7DBAF5)
    val Success = Color(0xFF7FD6A3)
    val Danger = Color(0xFFFF6B73)
}

private val dark = darkColorScheme(
    primary = DevSurfColors.Accent,
    onPrimary = Color(0xFF173447),
    primaryContainer = Color(0xFF304A60),
    onPrimaryContainer = Color(0xFFDDF2FF),
    secondary = DevSurfColors.AccentStrong,
    onSecondary = Color(0xFF102B3A),
    background = DevSurfColors.Background,
    onBackground = Color(0xFFF4F6F8),
    surface = DevSurfColors.Surface,
    onSurface = Color(0xFFF4F6F8),
    surfaceVariant = DevSurfColors.Raised,
    onSurfaceVariant = DevSurfColors.Muted,
    outline = DevSurfColors.Outline,
    outlineVariant = Color(0xFF343C46),
    error = DevSurfColors.Danger,
    onError = Color(0xFF2C1115),
    inverseSurface = Color(0xFFE7EEF4),
    inverseOnSurface = Color(0xFF25282D)
)

private val light = lightColorScheme(
    primary = Color(0xFF176A99),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EEFC),
    onPrimaryContainer = Color(0xFF10374E),
    secondary = Color(0xFF087FA5),
    onSecondary = Color.White,
    background = Color(0xFFF4F7FA),
    onBackground = Color(0xFF17212C),
    surface = Color.White,
    onSurface = Color(0xFF17212C),
    surfaceVariant = Color(0xFFE7EDF3),
    onSurfaceVariant = Color(0xFF5C6A78),
    outline = Color(0xFFCBD5DF),
    outlineVariant = Color(0xFFE0E7EE),
    error = Color(0xFFBF3446),
    onError = Color.White
)

private val devSurfShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun activityWindow(context: android.content.Context): android.view.Window? {
    var ctx: android.content.Context = context
    while (true) { when (ctx) {
        is android.app.Activity -> return ctx.window
        is android.content.ContextWrapper -> { val base = ctx.baseContext ?: return null; ctx = base }
        else -> return null
    } }
}

@Composable fun DevSurfTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val revision by settings.revision.collectAsState()
    val mode = remember(revision) { settings.themeMode }
    val darkMode = when (mode) { "Light" -> false; "Dark" -> true; else -> isSystemInDarkTheme() }
    // Status/navigation bar icons must stay visible in the light theme (the manifest keeps both bars transparent).
    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) androidx.compose.runtime.SideEffect {
        val window = activityWindow(view.context) ?: return@SideEffect
        val controller = androidx.core.view.WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !darkMode
        controller.isAppearanceLightNavigationBars = !darkMode
    }
    MaterialTheme(colorScheme = if (darkMode) dark else light, shapes = devSurfShapes, content = content)
}
