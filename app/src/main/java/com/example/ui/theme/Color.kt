package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class RiceThemeId(val id: String, val displayName: String, val shortTag: String) {
    CATPPUCCIN_MOCHA("catppuccin_mocha", "Catppuccin Mocha", "mocha"),
    GRUVBOX_DARK("gruvbox_dark", "Gruvbox Dark", "gruvbox"),
    NORD("nord", "Nord", "nord");

    companion object {
        fun fromId(id: String?): RiceThemeId =
            entries.firstOrNull { it.id == id } ?: CATPPUCCIN_MOCHA
    }
}

@Immutable
data class RicePalette(
    val id: RiceThemeId,
    val base: Color,
    val mantle: Color,
    val crust: Color,
    val surface0: Color,
    val surface1: Color,
    val overlay: Color,
    val text: Color,
    val subtext: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val info: Color
) {
    val swatches: List<Color>
        get() = listOf(crust, danger, success, warning, secondary, primary, info, text)
}

val CatppuccinMochaPalette = RicePalette(
    id = RiceThemeId.CATPPUCCIN_MOCHA,
    base = Color(0xFF1E1E2E),
    mantle = Color(0xFF181825),
    crust = Color(0xFF11111B),
    surface0 = Color(0xFF313244),
    surface1 = Color(0xFF45475A),
    overlay = Color(0xFF6C7086),
    text = Color(0xFFCDD6F4),
    subtext = Color(0xFFA6ADC8),
    primary = Color(0xFFCBA6F7),   // Mauve
    secondary = Color(0xFF89B4FA), // Blue
    accent = Color(0xFFFAB387),    // Peach
    success = Color(0xFFA6E3A1),   // Green
    warning = Color(0xFFF9E2AF),   // Yellow
    danger = Color(0xFFF38BA8),    // Red
    info = Color(0xFF94E2D5)       // Teal
)

val GruvboxDarkPalette = RicePalette(
    id = RiceThemeId.GRUVBOX_DARK,
    base = Color(0xFF282828),
    mantle = Color(0xFF1D2021),
    crust = Color(0xFF141617),
    surface0 = Color(0xFF3C3836),
    surface1 = Color(0xFF504945),
    overlay = Color(0xFF7C6F64),
    text = Color(0xFFEBDBB2),
    subtext = Color(0xFFBDAE93),
    primary = Color(0xFFFE8019),   // Orange
    secondary = Color(0xFF83A598), // Blue
    accent = Color(0xFFD3869B),    // Purple
    success = Color(0xFFB8BB26),   // Green
    warning = Color(0xFFFABD2F),   // Yellow
    danger = Color(0xFFFB4934),    // Red
    info = Color(0xFF8EC07C)       // Aqua
)

val NordPalette = RicePalette(
    id = RiceThemeId.NORD,
    base = Color(0xFF2E3440),
    mantle = Color(0xFF242933),
    crust = Color(0xFF1B1F27),
    surface0 = Color(0xFF3B4252),
    surface1 = Color(0xFF434C5E),
    overlay = Color(0xFF616E88),
    text = Color(0xFFECEFF4),
    subtext = Color(0xFFD8DEE9),
    primary = Color(0xFF88C0D0),   // Frost Cyan
    secondary = Color(0xFF81A1C1), // Frost Blue
    accent = Color(0xFFB48EAD),    // Aurora Purple
    success = Color(0xFFA3BE8C),   // Aurora Green
    warning = Color(0xFFEBCB8B),   // Aurora Yellow
    danger = Color(0xFFBF616A),    // Aurora Red
    info = Color(0xFFD08770)       // Aurora Orange
)

fun paletteFor(themeId: RiceThemeId): RicePalette = when (themeId) {
    RiceThemeId.CATPPUCCIN_MOCHA -> CatppuccinMochaPalette
    RiceThemeId.GRUVBOX_DARK -> GruvboxDarkPalette
    RiceThemeId.NORD -> NordPalette
}
