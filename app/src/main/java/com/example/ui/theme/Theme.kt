package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalRicePalette = staticCompositionLocalOf { CatppuccinMochaPalette }
val LocalRiceGlassAlpha = staticCompositionLocalOf { 0.72f }
val LocalRiceCornerRadius = staticCompositionLocalOf { 14 }

object RiceTheme {
    val palette: RicePalette
        @Composable get() = LocalRicePalette.current

    val glassAlpha: Float
        @Composable get() = LocalRiceGlassAlpha.current

    val cornerRadiusDp: Int
        @Composable get() = LocalRiceCornerRadius.current
}

@Composable
fun HyprRiceTheme(
    themeId: RiceThemeId = RiceThemeId.CATPPUCCIN_MOCHA,
    fontId: RiceFontId = RiceFontId.JETBRAINS_MONO,
    glassAlpha: Float = 0.72f,
    cornerRadiusDp: Int = 14,
    content: @Composable () -> Unit
) {
    val palette = paletteFor(themeId)
    val fontFamily = fontFamilyFor(fontId)

    val colorScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = palette.crust,
        primaryContainer = palette.surface0,
        onPrimaryContainer = palette.primary,
        secondary = palette.secondary,
        onSecondary = palette.crust,
        secondaryContainer = palette.surface0,
        onSecondaryContainer = palette.secondary,
        tertiary = palette.accent,
        onTertiary = palette.crust,
        background = palette.base.copy(alpha = 0f),
        onBackground = palette.text,
        surface = palette.base.copy(alpha = glassAlpha),
        onSurface = palette.text,
        surfaceVariant = palette.surface0.copy(alpha = glassAlpha),
        onSurfaceVariant = palette.subtext,
        outline = palette.surface1,
        outlineVariant = palette.overlay,
        error = palette.danger,
        onError = palette.crust
    )

    val shapes = Shapes(
        small = RoundedCornerShape((cornerRadiusDp - 6).coerceAtLeast(4).dp),
        medium = RoundedCornerShape(cornerRadiusDp.dp),
        large = RoundedCornerShape((cornerRadiusDp + 6).dp)
    )

    CompositionLocalProvider(
        LocalRicePalette provides palette,
        LocalRiceGlassAlpha provides glassAlpha,
        LocalRiceCornerRadius provides cornerRadiusDp
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildRiceTypography(fontFamily),
            shapes = shapes,
            content = content
        )
    }
}
