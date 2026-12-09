/*
 * Unique Island — app theme.
 *
 * The colour scheme builder (accentColorScheme / asGlass) and the liquid glass look are adapted from Aether Island
 * (github.com/masudur0411/AetherIsland), which is based on Smart Island by Animesh Gupta (github.com/agupta07505),
 * licensed under the GNU GPL v3. Modified for Unique Island's own palette object.
 */

package com.masud.uniqueisland.ui

import android.app.Activity
import android.content.res.Resources
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import com.masud.uniqueisland.ui.glass.GlassBackdropColors
import com.masud.uniqueisland.ui.glass.LocalGlassBackdropColors
import com.masud.uniqueisland.ui.glass.LocalGlassDark
import com.masud.uniqueisland.ui.glass.LocalLiquidGlass

@Immutable
internal data class UiPalette(
    val Bg: Color,
    val Card: Color,
    val CardBorder: Color,
    val IconBg: Color,
    val Primary: Color,
    val OnPrimary: Color,
    val Text: Color,
    val Sub: Color,
    val Divider: Color,
    val Nav: Color,
    val Outline: Color,
    val InactiveTrack: Color,
    val ValueBg: Color,
    val PreviewStart: Color,
    val PreviewEnd: Color,
    val PreviewLight: Color,
    val PreviewBorder: Color,
    val isLight: Boolean,
    /** Nearly solid fill for dialogs and menus, which sit over a dimmed screen. */
    val Dialog: Color = Card,
    /** Tinted container for the selected navigation item and accent chips. */
    val PrimaryContainer: Color = ValueBg,
    val OnPrimaryContainer: Color = Text,
    /** True while the liquid glass look is on. */
    val glass: Boolean = false,
)

private val DefaultPalette = UiPalette(
    Bg = Color(0xFF14151B),
    Card = Color(0xFF202127),
    CardBorder = Color(0xFF303139),
    IconBg = Color(0xFF2F3039),
    Primary = Color(0xFFC9ACFF),
    OnPrimary = Color(0xFF30253E),
    Text = Color(0xFFF5F4FC),
    Sub = Color(0xFFC0BFCA),
    Divider = Color(0xFF34353D),
    Nav = Color(0xFF1C1D25),
    Outline = Color(0xFF878593),
    InactiveTrack = Color(0xFF51515D),
    ValueBg = Color(0xFF35303F),
    PreviewStart = Color(0xFF353044),
    PreviewEnd = Color(0xFF292533),
    PreviewLight = Color(0xFF55476D),
    PreviewBorder = Color(0xFF584C69),
    isLight = false,
)

private val LocalPalette = staticCompositionLocalOf { DefaultPalette }

internal val Ui: UiPalette
    @Composable get() = LocalPalette.current

@Composable
internal fun Activity.AppSystemBars() {
    val light = Ui.isLight
    SideEffect {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }
}

/** Icon tile colours of the settings rows: each category has its own, as in Aether's feature studio. */
object Tile {
    val Blue = Color(0xFF3B82F6)
    val Green = Color(0xFF16A34A)
    val Orange = Color(0xFFF59E0B)
    val Red = Color(0xFFEF4444)
    val Purple = Color(0xFF8B5CF6)
    val Pink = Color(0xFFEC4899)
    val Teal = Color(0xFF14B8A6)
    val Indigo = Color(0xFF6366F1)
    val Yellow = Color(0xFFEAB308)
    val Gray = Color(0xFF64748B)
    val Battery = Color(0xFF9BDBB3)
    val Connection = Color(0xFF9FCFFF)
    val Music = Color(0xFFEAAACF)
    val Time = Color(0xFFF2CA94)
    val Device = Color(0xFF99D4DB)
}

private fun hsl(hue: Float, sat: Float, light: Float): Color {
    val h = ((hue % 360f) + 360f) % 360f
    return Color(ColorUtils.HSLToColor(floatArrayOf(h, sat.coerceIn(0f, 1f), light.coerceIn(0f, 1f))))
}

/**
 * A full Material 3 colour scheme grown from [seed]: primary, secondary (the same hue, calmer) and tertiary (a warm-
 * shifted hue) families plus neutrals that lean slightly towards the seed's hue.
 */
internal fun accentColorScheme(seed: Color, dark: Boolean): ColorScheme {
    val hslOut = FloatArray(3)
    ColorUtils.colorToHSL(seed.toArgb(), hslOut)
    val h = hslOut[0]
    val s = hslOut[1].coerceIn(0.40f, 0.95f)
    val h3 = h + 58f
    val n = (s * 0.16f).coerceIn(0.05f, 0.14f)
    return if (!dark) {
        lightColorScheme(
            primary = hsl(h, s, 0.42f),
            onPrimary = Color.White,
            primaryContainer = hsl(h, s * 0.95f, 0.91f),
            onPrimaryContainer = hsl(h, s, 0.16f),
            secondary = hsl(h, s * 0.40f, 0.40f),
            onSecondary = Color.White,
            secondaryContainer = hsl(h, s * 0.50f, 0.91f),
            onSecondaryContainer = hsl(h, s * 0.55f, 0.15f),
            tertiary = hsl(h3, s * 0.60f, 0.42f),
            onTertiary = Color.White,
            tertiaryContainer = hsl(h3, s * 0.65f, 0.91f),
            onTertiaryContainer = hsl(h3, s * 0.70f, 0.15f),
            background = hsl(h, n * 1.8f, 0.965f),
            onBackground = hsl(h, 0.20f, 0.11f),
            surface = hsl(h, n * 1.2f, 0.99f),
            onSurface = hsl(h, 0.20f, 0.11f),
            surfaceVariant = hsl(h, n * 1.6f, 0.93f),
            onSurfaceVariant = hsl(h, 0.10f, 0.34f),
            surfaceTint = hsl(h, s, 0.42f),
            outline = hsl(h, 0.08f, 0.72f),
            outlineVariant = hsl(h, 0.10f, 0.88f),
            surfaceBright = hsl(h, n, 0.99f),
            surfaceDim = hsl(h, n * 1.4f, 0.90f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = hsl(h, n * 1.4f, 0.965f),
            surfaceContainer = hsl(h, n * 1.5f, 0.945f),
            surfaceContainerHigh = hsl(h, n * 1.6f, 0.925f),
            surfaceContainerHighest = hsl(h, n * 1.7f, 0.905f),
        )
    } else {
        darkColorScheme(
            primary = hsl(h, s, 0.74f),
            onPrimary = hsl(h, s, 0.14f),
            primaryContainer = hsl(h, s * 0.60f, 0.26f),
            onPrimaryContainer = hsl(h, s * 0.75f, 0.90f),
            secondary = hsl(h, s * 0.45f, 0.76f),
            onSecondary = hsl(h, s * 0.5f, 0.14f),
            secondaryContainer = hsl(h, s * 0.35f, 0.25f),
            onSecondaryContainer = hsl(h, s * 0.50f, 0.90f),
            tertiary = hsl(h3, s * 0.55f, 0.76f),
            onTertiary = hsl(h3, s * 0.5f, 0.14f),
            tertiaryContainer = hsl(h3, s * 0.40f, 0.26f),
            onTertiaryContainer = hsl(h3, s * 0.55f, 0.90f),
            background = hsl(h, n, 0.075f),
            onBackground = hsl(h, 0.06f, 0.92f),
            surface = hsl(h, n, 0.115f),
            onSurface = hsl(h, 0.06f, 0.92f),
            surfaceVariant = hsl(h, n * 1.1f, 0.19f),
            onSurfaceVariant = hsl(h, 0.08f, 0.72f),
            surfaceTint = hsl(h, s, 0.74f),
            outline = hsl(h, 0.08f, 0.40f),
            outlineVariant = hsl(h, 0.08f, 0.24f),
            surfaceBright = hsl(h, n, 0.20f),
            surfaceDim = hsl(h, n, 0.07f),
            surfaceContainerLowest = hsl(h, n, 0.06f),
            surfaceContainerLow = hsl(h, n, 0.10f),
            surfaceContainer = hsl(h, n, 0.13f),
            surfaceContainerHigh = hsl(h, n, 0.165f),
            surfaceContainerHighest = hsl(h, n, 0.20f),
        )
    }
}

/**
 * The glass version of a scheme: the page background is clear (the backdrop is drawn behind it), panels are
 * see-through so the backdrop tints them, and the roles dialogs and menus sit on stay nearly solid.
 */
internal fun ColorScheme.asGlass(dark: Boolean): ColorScheme = copy(
    background = Color.Transparent,
    surface = surface.copy(alpha = if (dark) 0.58f else 0.62f),
    surfaceVariant = surfaceVariant.copy(alpha = if (dark) 0.50f else 0.55f),
    surfaceContainerLowest = surfaceContainerLowest.copy(alpha = 0.50f),
    surfaceContainerLow = surfaceContainerLow.copy(alpha = 0.58f),
    surfaceContainer = surfaceContainer.copy(alpha = if (dark) 0.72f else 0.78f),
    surfaceContainerHigh = surfaceContainerHigh.copy(alpha = 0.95f),
    surfaceContainerHighest = surfaceContainerHighest.copy(alpha = 0.96f),
    outline = if (dark) Color.White.copy(alpha = 0.34f) else Color.Black.copy(alpha = 0.22f),
    outlineVariant = if (dark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.10f),
)

/** Unique Island's palette object, filled from an Aether-style scheme ([solid] and its drawn variant [drawn]). */
private fun palette(solid: ColorScheme, drawn: ColorScheme, dark: Boolean, glass: Boolean) = UiPalette(
    Bg = solid.background,
    Card = drawn.surface,
    CardBorder = if (glass) drawn.outlineVariant else solid.outlineVariant.copy(alpha = 0.55f),
    IconBg = drawn.surfaceVariant,
    Primary = solid.primary,
    OnPrimary = solid.onPrimary,
    Text = solid.onSurface,
    Sub = solid.onSurfaceVariant,
    Divider = if (glass) drawn.outlineVariant else solid.outlineVariant.copy(alpha = 0.6f),
    Nav = drawn.surfaceContainer,
    Outline = drawn.outline,
    InactiveTrack = if (glass) solid.onSurface.copy(alpha = 0.16f) else lerp(solid.surfaceVariant, solid.outline, 0.36f),
    ValueBg = solid.primaryContainer.copy(alpha = if (glass) 0.70f else 1f),
    PreviewStart = lerp(solid.surfaceContainer, solid.primaryContainer, 0.48f),
    PreviewEnd = solid.surfaceContainerHigh,
    PreviewLight = solid.primaryContainer.copy(alpha = 0.72f),
    PreviewBorder = solid.outlineVariant,
    isLight = !dark,
    Dialog = solid.surfaceContainerHigh,
    PrimaryContainer = solid.primaryContainer,
    OnPrimaryContainer = solid.onPrimaryContainer,
    glass = glass,
)

/**
 * The app's theme, in Aether Island's look: a Material 3 scheme grown from one accent colour (or from the wallpaper
 * with Material You), drawn either flat or as liquid glass. The island window uses its own styling.
 *
 * [followSystem] keeps the old call sites working: true follows the user's app theme choice, false gives the fixed
 * dark palette.
 */
@Composable
fun IslandTheme(followSystem: Boolean = false, content: @Composable () -> Unit) {
    val context = LocalContext.current
    remember(context) { AppThemePrefs.init(context) }
    val prefs by AppThemePrefs.state.collectAsState()
    val configuration = LocalConfiguration.current
    val systemDark = isSystemInDarkTheme()
    val dark = when (prefs.themeMode) {
        AppThemeSettings.MODE_LIGHT -> false
        AppThemeSettings.MODE_DARK -> true
        else -> systemDark
    }
    val solid = remember(context, configuration, dark, prefs.materialYou, prefs.accentColor) {
        val dynamic = if (prefs.materialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } catch (_: Resources.NotFoundException) {
                null
            }
        } else null
        dynamic ?: accentColorScheme(Color(prefs.accentColor.toInt()), dark)
    }
    val glass = followSystem && prefs.liquidGlass
    val drawn = if (glass) solid.asGlass(dark) else solid
    val pal = remember(solid, drawn, dark, glass, followSystem) {
        if (followSystem) palette(solid, drawn, dark, glass) else DefaultPalette
    }
    CompositionLocalProvider(
        LocalPalette provides pal,
        LocalLiquidGlass provides glass,
        LocalGlassDark provides dark,
        LocalGlassBackdropColors provides remember(solid) {
            GlassBackdropColors(solid.background, solid.primary, solid.tertiary, solid.secondary)
        },
    ) {
        MaterialTheme(
            colorScheme = if (followSystem) drawn else darkColorScheme(
                primary = DefaultPalette.Primary,
                onPrimary = DefaultPalette.OnPrimary,
                background = DefaultPalette.Bg,
                surface = DefaultPalette.Card,
            ),
            typography = InterTypography,
            shapes = Shapes(
                small = RoundedCornerShape(10.dp),
                medium = RoundedCornerShape(14.dp),
                large = RoundedCornerShape(20.dp),
                extraLarge = RoundedCornerShape(26.dp),
            ),
            content = content,
        )
    }
}
