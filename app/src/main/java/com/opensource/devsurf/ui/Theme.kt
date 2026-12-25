package com.opensource.devsurf.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opensource.devsurf.settings.AppSettings

/**
 * DevSurf design system — palette layer.
 *
 * Notation used in docs and code reviews: DS.C.<Role>. Every role maps 1:1 to the CSS
 * variables in assets/home.html (`--bg`, `--surface`, `--accent`, …) so the Compose UI and
 * the web-based home screen share one visual language. Derived roles (chips, syntax
 * highlighting, method/status colors) must be taken from these helpers, never inlined.
 */
object DevSurfColors {
    // Foundations
    val Background = Color(0xFF25282D)      // DS.C.Bg
    val Surface = Color(0xFF2E3138)         // DS.C.Surface — cards, sheets, menus
    val Raised = Color(0xFF353B43)          // DS.C.Raised — nested elements, inputs
    val Outline = Color(0xFF414A55)         // DS.C.Outline — 1px card borders
    val Text = Color(0xFFF4F6F8)            // DS.C.Text
    val Muted = Color(0xFFA7AFBA)           // DS.C.Muted — secondary text
    val Accent = Color(0xFFA9D9F4)          // DS.C.Accent — primary/active
    val AccentStrong = Color(0xFF78C9F0)    // DS.C.AccentStrong — links, selection

    // Status roles (DS.C.Ok / Warn / Err / Info) — semantic, used by chips and logs
    val Success = Color(0xFF7FD6A3)
    val Warning = Color(0xFFF3B65B)
    val Danger = Color(0xFFFF6B73)
    val Info = Color(0xFF7DBAF5)
    val Neutral = Muted

    // DOM/code syntax roles (DS.C.Syntax.*) — Elements tree, editors, network payloads
    val SyntaxTag = Color(0xFFF2994A)
    val SyntaxAttr = Color(0xFF7DBAF5)
    val SyntaxValue = Color(0xFF7FD6A3)
    val SyntaxPunct = Color(0xFF8B949E)
    val SyntaxKeyword = AccentStrong
    val SyntaxComment = Color(0xFF8B949E)

    val Scrim = Color(0x7A000000)           // DS.C.Scrim — 48% black behind menus/sheets
}

/**
 * DevSurf design system — structural tokens (DS.S spacing, DS.R radii, DS.Z component sizes).
 * Screens must reference these instead of raw dp values; new values go here first.
 */
object DS {
    object Space { val xxs = 2.dp; val xs = 4.dp; val sm = 8.dp; val md = 12.dp; val lg = 16.dp; val xl = 20.dp; val xxl = 24.dp }
    object Radius { val xs = 8.dp; val sm = 12.dp; val chip = 14.dp; val card = 16.dp; val sheet = 28.dp; val pill = 100 }
    object Size { val icon = 20.dp; val iconSm = 16.dp; val iconButton = 34.dp; val touch = 48.dp; val chipHeight = 28.dp; val cardIcon = 34.dp }
}

/** HTTP method → status color role (GET=ok, mutating=warn, destructive=err). */
fun devSurfMethodColor(method: String): Color = when (method.uppercase()) {
    "GET", "HEAD", "OPTIONS" -> DevSurfColors.Success
    "POST" -> DevSurfColors.Warning
    "PUT", "PATCH" -> DevSurfColors.Info
    "DELETE" -> DevSurfColors.Danger
    else -> DevSurfColors.Neutral
}

/** HTTP status → status color role (2xx=ok, 3xx=info, 4xx/5xx=err, pending=neutral). */
fun devSurfStatusColor(status: Int): Color = when {
    status == 0 -> DevSurfColors.Neutral
    status in 200..299 -> DevSurfColors.Success
    status in 300..399 -> DevSurfColors.Info
    status >= 400 -> DevSurfColors.Danger
    else -> DevSurfColors.Neutral
}

private val dark = darkColorScheme(
    primary = DevSurfColors.Accent,
    onPrimary = Color(0xFF173447),
    primaryContainer = Color(0xFF304A60),
    onPrimaryContainer = Color(0xFFDDF2FF),
    secondary = DevSurfColors.AccentStrong,
    onSecondary = Color(0xFF102B3A),
    background = DevSurfColors.Background,
    onBackground = DevSurfColors.Text,
    surface = DevSurfColors.Surface,
    onSurface = DevSurfColors.Text,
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

/**
 * DevSurf design system — type scale (DS.T.*). Titles are compact and semibold like the
 * reference screens; technical data always uses the mono styles.
 */
private val devSurfTypography = Typography().let { base ->
    base.copy(
        displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 30.sp),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 25.sp),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 21.sp),
        titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp),
        bodyLarge = base.bodyLarge.copy(fontSize = 15.sp, lineHeight = 20.sp),
        bodyMedium = base.bodyMedium.copy(fontSize = 14.sp, lineHeight = 19.sp),
        bodySmall = base.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 16.sp),
        labelMedium = base.labelMedium.copy(fontSize = 12.sp, lineHeight = 15.sp),
        labelSmall = base.labelSmall.copy(fontSize = 11.sp, lineHeight = 14.sp)
    )
}

/** DS.T.Section — the "  // label" monospace section header role, shared with home.html. */
val DevSurfSectionStyle = TextStyle(fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 16.sp, letterSpacing = .3.sp, fontFamily = FontFamily.Monospace)

private val devSurfShapes = Shapes(
    extraSmall = RoundedCornerShape(DS.Radius.xs),
    small = RoundedCornerShape(DS.Radius.sm),
    medium = RoundedCornerShape(DS.Radius.chip),
    large = RoundedCornerShape(DS.Radius.card),
    extraLarge = RoundedCornerShape(DS.Radius.sheet)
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
    MaterialTheme(colorScheme = if (darkMode) dark else light, typography = devSurfTypography, shapes = devSurfShapes, content = content)
}
