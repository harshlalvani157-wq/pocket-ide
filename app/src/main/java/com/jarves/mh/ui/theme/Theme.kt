package com.jarves.mh.ui.theme

import android.app.Activity
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import kotlin.math.roundToInt

val PocketOrange = Color(0xFFF28C52)
val PocketBlue = Color(0xFF8EA8FF)
val PocketGreen = Color(0xFF69D69E)
val PocketBackground = Color(0xFF0B0E14)
val PocketSurface = Color(0xFF131821)
val PocketSurfaceVariant = Color(0xFF1B222D)
val PocketOutline = Color(0xFF2A3240)

private val DarkColors = darkColorScheme(
    primary = PocketOrange,
    onPrimary = Color(0xFF241107),
    primaryContainer = Color(0xFF42281D),
    onPrimaryContainer = Color(0xFFFFDDCC),
    secondary = PocketBlue,
    onSecondary = Color(0xFF001F58),
    tertiary = PocketGreen,
    onTertiary = Color(0xFF00391E),
    background = PocketBackground,
    onBackground = Color(0xFFE6EDF3),
    surface = PocketSurface,
    onSurface = Color(0xFFE6EDF3),
    surfaceVariant = PocketSurfaceVariant,
    onSurfaceVariant = Color(0xFF9AA0A6),
    outline = PocketOutline,
    outlineVariant = Color(0xFF333B4A),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFFD85A20),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE0D2),
    onPrimaryContainer = Color(0xFF451A08),
    secondary = Color(0xFF3366CC),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF1B8A5A),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF6F8FA),
    onBackground = Color(0xFF1F2328),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F2328),
    surfaceVariant = Color(0xFFEAEFF5),
    onSurfaceVariant = Color(0xFF57606A),
    outline = Color(0xFFD0D7DE),
    outlineVariant = Color(0xFFD8DEE4),
)

enum class AppThemeMode { SYSTEM, DARK, LIGHT }

enum class PageTransitionStyle(
    val id: String,
    val label: String,
    val shortDescription: String,
) {
    DEPTH_DECK(
        id = "depth_deck",
        label = "3D Depth Deck",
        shortDescription = "Outgoing card shrinks & tilts back while the new page glides in",
    ),
    PARALLAX_SHUTTER(
        id = "parallax_shutter",
        label = "Parallax Shutter",
        shortDescription = "Layered slide with micro-lift and glowing edge seam",
    ),
    SPRING_SLIDE(
        id = "spring_slide",
        label = "Physical Spring Slide",
        shortDescription = "Real-time spring physics with live momentum, velocity carry-over & dynamic shadow",
    ),
    MIXED(
        id = "mixed",
        label = "Mix (Deck + Shutter)",
        shortDescription = "3D Depth Deck on main pages, Parallax Shutter inside projects",
    ),
    CLASSIC_FADE(
        id = "classic_fade",
        label = "Classic Fade",
        shortDescription = "Smooth simple crossfade",
    ),
    ;

    companion object {
        fun fromId(value: String?): PageTransitionStyle =
            entries.firstOrNull {
                it.id.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true)
            } ?: DEPTH_DECK
    }
}

enum class PageTransitionSpeed(
    val id: String,
    val label: String,
    val badge: String,
    val multiplier: Float,
) {
    CRISP(
        id = "crisp",
        label = "Crisp",
        badge = "0.75×",
        multiplier = 0.75f,
    ),
    BALANCED(
        id = "balanced",
        label = "Balanced",
        badge = "1.0×",
        multiplier = 1.0f,
    ),
    RELAXED(
        id = "relaxed",
        label = "Relaxed",
        badge = "1.25×",
        multiplier = 1.25f,
    ),
    ;

    fun scaleDuration(baseDurationMs: Int): Int =
        (baseDurationMs * multiplier).roundToInt().coerceAtLeast(1)

    companion object {
        fun fromId(value: String?): PageTransitionSpeed =
            entries.firstOrNull {
                it.id.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true)
            } ?: BALANCED
    }
}

data class CubicBezierSpec(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
)

fun CubicBezierSpec.toEasing(): CubicBezierEasing = CubicBezierEasing(x1, y1, x2, y2)

object PageTransitionMotion {
    const val CLASSIC_FADE_MS = 380
    const val DEPTH_DECK_MS = 480
    const val PARALLAX_SHUTTER_MS = 450
    const val SPRING_SLIDE_NOMINAL_MS = 460
    const val PARALLAX_SHUTTER_OUTGOING_OFFSET_FACTOR = 0.30f

    const val SPRING_SLIDE_DAMPING_RATIO = 0.80f
    const val SPRING_SLIDE_BASE_STIFFNESS = 220f
    const val SPRING_SLIDE_VISIBILITY_THRESHOLD = 0.0005f

    const val NAV_INDICATOR_MS = 360
    const val NAV_ICON_TINT_MS = 260
    const val FILES_DRAWER_MS = 380
    const val ONBOARDING_STEP_MS = 420
    const val DASHBOARD_TAB_MS = 380
    const val QUICK_TERMINAL_SHEET_MS = 380

    val CLASSIC_FADE_EASING = CubicBezierSpec(0.36f, 0.0f, 0.24f, 1.0f)
    val DEPTH_DECK_EASING = CubicBezierSpec(0.28f, 0.0f, 0.16f, 1.0f)
    val PARALLAX_SHUTTER_EASING = CubicBezierSpec(0.30f, 0.0f, 0.18f, 1.0f)
    val NAV_EASING = CubicBezierSpec(0.32f, 0.0f, 0.20f, 1.0f)
    val FILES_DRAWER_EASING = CubicBezierSpec(0.32f, 0.0f, 0.20f, 1.0f)
    val ONBOARDING_STEP_EASING = CubicBezierSpec(0.28f, 0.0f, 0.16f, 1.0f)
    val DASHBOARD_TAB_EASING = CubicBezierSpec(0.36f, 0.0f, 0.24f, 1.0f)
    val QUICK_TERMINAL_EASING = CubicBezierSpec(0.32f, 0.0f, 0.20f, 1.0f)

    /** Natural period scales as 1/sqrt(k), so divide base stiffness by multiplier^2. */
    fun springStiffnessFor(speed: PageTransitionSpeed = PageTransitionSpeed.BALANCED): Float =
        SPRING_SLIDE_BASE_STIFFNESS / (speed.multiplier * speed.multiplier)

    fun resolveEffectiveStyle(
        style: PageTransitionStyle,
        isWorkspace: Boolean,
    ): PageTransitionStyle = when (style) {
        PageTransitionStyle.MIXED ->
            if (isWorkspace) PageTransitionStyle.PARALLAX_SHUTTER else PageTransitionStyle.DEPTH_DECK
        else -> style
    }

    fun baseDurationMillisFor(
        style: PageTransitionStyle,
        isWorkspace: Boolean,
    ): Int = when (resolveEffectiveStyle(style, isWorkspace)) {
        PageTransitionStyle.CLASSIC_FADE -> CLASSIC_FADE_MS
        PageTransitionStyle.DEPTH_DECK -> DEPTH_DECK_MS
        PageTransitionStyle.PARALLAX_SHUTTER -> PARALLAX_SHUTTER_MS
        PageTransitionStyle.SPRING_SLIDE -> SPRING_SLIDE_NOMINAL_MS
        PageTransitionStyle.MIXED -> DEPTH_DECK_MS
    }

    fun durationMillisFor(
        style: PageTransitionStyle,
        isWorkspace: Boolean,
        speed: PageTransitionSpeed = PageTransitionSpeed.BALANCED,
    ): Int = speed.scaleDuration(baseDurationMillisFor(style, isWorkspace))

    fun easingSpecFor(
        style: PageTransitionStyle,
        isWorkspace: Boolean,
    ): CubicBezierSpec = when (resolveEffectiveStyle(style, isWorkspace)) {
        PageTransitionStyle.CLASSIC_FADE -> CLASSIC_FADE_EASING
        PageTransitionStyle.DEPTH_DECK -> DEPTH_DECK_EASING
        PageTransitionStyle.PARALLAX_SHUTTER -> PARALLAX_SHUTTER_EASING
        PageTransitionStyle.SPRING_SLIDE -> PARALLAX_SHUTTER_EASING
        PageTransitionStyle.MIXED -> DEPTH_DECK_EASING
    }
}

@Composable
fun PocketTheme(themeMode: AppThemeMode = AppThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = if (isDark) DarkColors else LightColors,
        content = content,
    )
}
