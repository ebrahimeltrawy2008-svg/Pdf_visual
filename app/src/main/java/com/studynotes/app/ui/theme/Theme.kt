package com.studynotes.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Immutable
data class GlassColors(
    val container: Color,
    val border: Color,
    /** The light sheen along the top edge that makes a translucent panel read as glass. */
    val highlight: Color = Color.White.copy(alpha = 0.30f),
    /** False turns every panel back into the plain translucent surface it was before. */
    val enabled: Boolean = true
)

val LocalGlassColors = staticCompositionLocalOf {
    GlassColors(container = GlassLight, border = GlassLightBorder)
}

private val PaperColorScheme = lightColorScheme(
    primary = PaperPrimary,
    onPrimary = PaperOnPrimary,
    primaryContainer = PaperPrimaryContainer,
    onPrimaryContainer = PaperOnPrimaryContainer,
    inversePrimary = PaperInversePrimary,
    secondary = PaperSecondary,
    onSecondary = PaperOnSecondary,
    secondaryContainer = PaperSecondaryContainer,
    onSecondaryContainer = PaperOnSecondaryContainer,
    tertiary = PaperTertiary,
    onTertiary = PaperOnTertiary,
    tertiaryContainer = PaperTertiaryContainer,
    onTertiaryContainer = PaperOnTertiaryContainer,
    background = PaperBackground,
    onBackground = PaperOnBackground,
    surface = PaperSurface,
    onSurface = PaperOnSurface,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = PaperOnSurfaceVariant,
    surfaceTint = PaperPrimary,
    inverseSurface = PaperInverseSurface,
    inverseOnSurface = PaperInverseOnSurface,
    error = PaperError,
    onError = PaperOnError,
    errorContainer = PaperErrorContainer,
    onErrorContainer = PaperOnErrorContainer,
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant,
    scrim = PaperScrim,
    surfaceContainerLowest = PaperSurfaceContainerLowest,
    surfaceContainerLow = PaperSurfaceContainerLow,
    surfaceContainer = PaperSurfaceContainer,
    surfaceContainerHigh = PaperSurfaceContainerHigh,
    surfaceContainerHighest = PaperSurfaceContainerHighest
)

private val OledColorScheme = darkColorScheme(
    primary = OledPrimary,
    onPrimary = OledOnPrimary,
    primaryContainer = OledPrimaryContainer,
    onPrimaryContainer = OledOnPrimaryContainer,
    inversePrimary = OledInversePrimary,
    secondary = OledSecondary,
    onSecondary = OledOnSecondary,
    secondaryContainer = OledSecondaryContainer,
    onSecondaryContainer = OledOnSecondaryContainer,
    tertiary = OledTertiary,
    onTertiary = OledOnTertiary,
    tertiaryContainer = OledTertiaryContainer,
    onTertiaryContainer = OledOnTertiaryContainer,
    background = OledBackground,
    onBackground = OledOnBackground,
    surface = OledSurface,
    onSurface = OledOnSurface,
    surfaceVariant = OledSurfaceVariant,
    onSurfaceVariant = OledOnSurfaceVariant,
    surfaceTint = OledPrimary,
    inverseSurface = OledInverseSurface,
    inverseOnSurface = OledInverseOnSurface,
    error = OledError,
    onError = OledOnError,
    errorContainer = OledErrorContainer,
    onErrorContainer = OledOnErrorContainer,
    outline = OledOutline,
    outlineVariant = OledOutlineVariant,
    scrim = OledScrim,
    surfaceContainerLowest = OledSurfaceContainerLowest,
    surfaceContainerLow = OledSurfaceContainerLow,
    surfaceContainer = OledSurfaceContainer,
    surfaceContainerHigh = OledSurfaceContainerHigh,
    surfaceContainerHighest = OledSurfaceContainerHighest
)

/**
 * The app's theme. [settings] decides the mode (light, dark or the phone's), the colour style, the
 * accent, and whether the phone's own wallpaper colours are used on Android 12 and up.
 */
@Composable
fun StudyNotesTheme(
    settings: ThemeSettings = ThemeSettings(),
    content: @Composable () -> Unit
) {
    val themeMode = settings.mode
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val fromSystem = settings.dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        fromSystem -> if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        settings.style == ColorStyle.ORIGINAL -> if (darkTheme) OledColorScheme else PaperColorScheme
        else -> ThemePalettes.scheme(settings.accent, settings.style, darkTheme)
    }
    // The glass follows the scheme it sits on, so a recoloured app never keeps a warm brown glass.
    // Glass panels: the surface takes the scheme's own colour at a low alpha, with a light top edge
    // and a soft sheen, so what is behind it shows through instead of being covered.
    val glassAlpha = if (darkTheme) 0.58f else 0.66f
    val glass = when {
        fromSystem || settings.style != ColorStyle.ORIGINAL -> GlassColors(
            container = colorScheme.surface.copy(alpha = glassAlpha),
            border = colorScheme.outlineVariant.copy(alpha = 0.55f),
            highlight = Color.White.copy(alpha = if (darkTheme) 0.14f else 0.42f),
            enabled = settings.glass
        )
        darkTheme -> GlassColors(
            container = GlassDark.copy(alpha = glassAlpha),
            border = GlassDarkBorder,
            highlight = Color.White.copy(alpha = 0.14f),
            enabled = settings.glass
        )
        else -> GlassColors(
            container = GlassLight.copy(alpha = glassAlpha),
            border = GlassLightBorder,
            highlight = Color.White.copy(alpha = 0.42f),
            enabled = settings.glass
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalGlassColors provides glass) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
