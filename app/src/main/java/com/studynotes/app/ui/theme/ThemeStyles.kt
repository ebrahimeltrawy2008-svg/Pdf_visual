package com.studynotes.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

/**
 * The colour styles the app can be drawn in. [ORIGINAL] is the warm paper look the app has always
 * had; the others build a whole colour scheme from one accent colour, so every surface, container and
 * text colour moves together instead of one colour changing on its own.
 */
enum class ColorStyle {
    ORIGINAL,
    SOFT,
    VIVID,
    PLAYFUL,
    FRESH,
    CLEAN,
    MUTED,
    GRAYSCALE
}

/** Everything the theme needs to know: which mode, which style, which accent, and whether to follow
 * the phone's own wallpaper colours (Android 12 and up). */
@Immutable
data class ThemeSettings(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val style: ColorStyle = ColorStyle.ORIGINAL,
    val accent: Int = DefaultAccent,
    val dynamic: Boolean = false,
    /** Glass panels: translucent surface with a light edge. Off gives the plain panels back. */
    val glass: Boolean = true
)

/** The warm brown the app is built around, used until he picks another accent. */
const val DefaultAccent: Int = 0xFF8C5A2B.toInt()

/** Accents offered in settings: the app's own brown first, then a spread of hues. */
val AccentSwatches: List<Int> = listOf(
    DefaultAccent,
    0xFFB0553F.toInt(),
    0xFFC4783C.toInt(),
    0xFFB08A2E.toInt(),
    0xFF5E8C4A.toInt(),
    0xFF2F8A82.toInt(),
    0xFF3F7FBF.toInt(),
    0xFF6A6FC0.toInt(),
    0xFF9A5FA8.toInt(),
    0xFFC4557A.toInt(),
    0xFF6B7F8C.toInt(),
    0xFF7A6A5A.toInt()
)

/**
 * Builds a Material 3 colour scheme from one accent. The eight styles differ in how saturated the
 * accent is and how much of it reaches the surfaces: a grayscale style keeps the hue out of the
 * background entirely, a vivid one lets it into every container.
 */
object ThemePalettes {

    private data class Profile(
        val saturation: Float,
        val surfaceSaturation: Float,
        val secondaryShift: Float,
        val tertiaryShift: Float
    )

    private fun profile(style: ColorStyle): Profile = when (style) {
        ColorStyle.SOFT -> Profile(0.55f, 0.20f, 16f, 34f)
        ColorStyle.VIVID -> Profile(1.00f, 0.12f, 30f, 62f)
        ColorStyle.PLAYFUL -> Profile(0.85f, 0.16f, 56f, 112f)
        ColorStyle.FRESH -> Profile(0.70f, 0.13f, -26f, 46f)
        ColorStyle.CLEAN -> Profile(0.45f, 0.05f, 12f, 24f)
        ColorStyle.MUTED -> Profile(0.30f, 0.06f, 10f, 20f)
        ColorStyle.GRAYSCALE -> Profile(0f, 0f, 0f, 0f)
        ColorStyle.ORIGINAL -> Profile(0.55f, 0.16f, 18f, 36f)
    }

    fun scheme(accent: Int, style: ColorStyle, dark: Boolean): ColorScheme {
        val profile = profile(style)
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(accent, hsv)
        val hue = hsv[0]
        val saturation = hsv[1] * profile.saturation
        val surfaceSaturation = hsv[1] * profile.surfaceSaturation
        return if (dark) darkScheme(hue, saturation, surfaceSaturation, profile)
        else lightScheme(hue, saturation, surfaceSaturation, profile)
    }

    private fun lightScheme(
        hue: Float,
        saturation: Float,
        surfaceSaturation: Float,
        profile: Profile
    ): ColorScheme {
        val second = hue + profile.secondaryShift
        val third = hue + profile.tertiaryShift
        return lightColorScheme(
            primary = hsl(hue, saturation, 0.40f),
            onPrimary = Color.White,
            primaryContainer = hsl(hue, saturation * 0.45f, 0.91f),
            onPrimaryContainer = hsl(hue, saturation, 0.18f),
            inversePrimary = hsl(hue, saturation * 0.8f, 0.78f),
            secondary = hsl(second, saturation * 0.72f, 0.42f),
            onSecondary = Color.White,
            secondaryContainer = hsl(second, saturation * 0.40f, 0.91f),
            onSecondaryContainer = hsl(second, saturation * 0.8f, 0.19f),
            tertiary = hsl(third, saturation * 0.72f, 0.42f),
            onTertiary = Color.White,
            tertiaryContainer = hsl(third, saturation * 0.40f, 0.91f),
            onTertiaryContainer = hsl(third, saturation * 0.8f, 0.19f),
            background = hsl(hue, surfaceSaturation, 0.975f),
            onBackground = hsl(hue, surfaceSaturation * 0.7f, 0.13f),
            surface = hsl(hue, surfaceSaturation, 0.985f),
            onSurface = hsl(hue, surfaceSaturation * 0.7f, 0.13f),
            surfaceVariant = hsl(hue, surfaceSaturation, 0.91f),
            onSurfaceVariant = hsl(hue, surfaceSaturation * 0.6f, 0.36f),
            surfaceTint = hsl(hue, saturation, 0.40f),
            inverseSurface = hsl(hue, surfaceSaturation * 0.6f, 0.20f),
            inverseOnSurface = hsl(hue, surfaceSaturation * 0.4f, 0.95f),
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            outline = hsl(hue, surfaceSaturation * 0.6f, 0.54f),
            outlineVariant = hsl(hue, surfaceSaturation * 0.5f, 0.82f),
            scrim = Color.Black,
            surfaceContainerLowest = hsl(hue, surfaceSaturation, 0.995f),
            surfaceContainerLow = hsl(hue, surfaceSaturation, 0.965f),
            surfaceContainer = hsl(hue, surfaceSaturation, 0.945f),
            surfaceContainerHigh = hsl(hue, surfaceSaturation, 0.925f),
            surfaceContainerHighest = hsl(hue, surfaceSaturation, 0.895f)
        )
    }

    private fun darkScheme(
        hue: Float,
        saturation: Float,
        surfaceSaturation: Float,
        profile: Profile
    ): ColorScheme {
        val second = hue + profile.secondaryShift
        val third = hue + profile.tertiaryShift
        return darkColorScheme(
            primary = hsl(hue, saturation * 0.85f, 0.79f),
            onPrimary = hsl(hue, saturation, 0.20f),
            primaryContainer = hsl(hue, saturation * 0.75f, 0.28f),
            onPrimaryContainer = hsl(hue, saturation * 0.40f, 0.92f),
            inversePrimary = hsl(hue, saturation, 0.40f),
            secondary = hsl(second, saturation * 0.65f, 0.80f),
            onSecondary = hsl(second, saturation * 0.8f, 0.20f),
            secondaryContainer = hsl(second, saturation * 0.60f, 0.26f),
            onSecondaryContainer = hsl(second, saturation * 0.35f, 0.92f),
            tertiary = hsl(third, saturation * 0.65f, 0.80f),
            onTertiary = hsl(third, saturation * 0.8f, 0.20f),
            tertiaryContainer = hsl(third, saturation * 0.60f, 0.26f),
            onTertiaryContainer = hsl(third, saturation * 0.35f, 0.92f),
            background = hsl(hue, surfaceSaturation * 0.8f, 0.055f),
            onBackground = hsl(hue, surfaceSaturation * 0.4f, 0.93f),
            surface = hsl(hue, surfaceSaturation * 0.8f, 0.065f),
            onSurface = hsl(hue, surfaceSaturation * 0.4f, 0.93f),
            surfaceVariant = hsl(hue, surfaceSaturation, 0.20f),
            onSurfaceVariant = hsl(hue, surfaceSaturation * 0.4f, 0.78f),
            surfaceTint = hsl(hue, saturation * 0.85f, 0.79f),
            inverseSurface = hsl(hue, surfaceSaturation * 0.4f, 0.92f),
            inverseOnSurface = hsl(hue, surfaceSaturation * 0.6f, 0.20f),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            outline = hsl(hue, surfaceSaturation * 0.5f, 0.58f),
            outlineVariant = hsl(hue, surfaceSaturation * 0.6f, 0.30f),
            scrim = Color.Black,
            surfaceContainerLowest = hsl(hue, surfaceSaturation * 0.8f, 0.035f),
            surfaceContainerLow = hsl(hue, surfaceSaturation * 0.8f, 0.075f),
            surfaceContainer = hsl(hue, surfaceSaturation * 0.9f, 0.105f),
            surfaceContainerHigh = hsl(hue, surfaceSaturation, 0.135f),
            surfaceContainerHighest = hsl(hue, surfaceSaturation, 0.17f)
        )
    }

    /** One colour from a hue, a saturation and a lightness, all in 0..1 except the hue in degrees. */
    private fun hsl(hue: Float, saturation: Float, lightness: Float): Color {
        val s = saturation.coerceIn(0f, 1f)
        val l = lightness.coerceIn(0f, 1f)
        val c = (1f - abs(2f * l - 1f)) * s
        val h = (((hue % 360f) + 360f) % 360f) / 60f
        val x = c * (1f - abs(h % 2f - 1f))
        val (r, g, b) = when (h.toInt()) {
            0 -> Triple(c, x, 0f)
            1 -> Triple(x, c, 0f)
            2 -> Triple(0f, c, x)
            3 -> Triple(0f, x, c)
            4 -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        val m = l - c / 2f
        return Color(r + m, g + m, b + m)
    }
}

/** The name the settings screen shows for a colour style. */
fun styleLabel(style: ColorStyle): Int = when (style) {
    ColorStyle.ORIGINAL -> com.studynotes.app.R.string.style_original
    ColorStyle.SOFT -> com.studynotes.app.R.string.style_soft
    ColorStyle.VIVID -> com.studynotes.app.R.string.style_vivid
    ColorStyle.PLAYFUL -> com.studynotes.app.R.string.style_playful
    ColorStyle.FRESH -> com.studynotes.app.R.string.style_fresh
    ColorStyle.CLEAN -> com.studynotes.app.R.string.style_clean
    ColorStyle.MUTED -> com.studynotes.app.R.string.style_muted
    ColorStyle.GRAYSCALE -> com.studynotes.app.R.string.style_grayscale
}
