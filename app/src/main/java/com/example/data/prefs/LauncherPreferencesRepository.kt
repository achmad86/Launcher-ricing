package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.LauncherConfig
import com.example.data.model.NeofetchLogo
import com.example.data.model.WidgetType
import com.example.ui.theme.RiceFontId
import com.example.ui.theme.RiceThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hyprRiceDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "hypr_rice_prefs"
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val FONT_ID = stringPreferencesKey("font_id")
        val NEOFETCH_LOGO = stringPreferencesKey("neofetch_logo")
        val GLASS_ALPHA = floatPreferencesKey("glass_alpha")
        val WALLPAPER_DIM_ALPHA = floatPreferencesKey("wallpaper_dim_alpha")
        val CORNER_RADIUS_DP = intPreferencesKey("corner_radius_dp")
        val NOTES_TEXT = stringPreferencesKey("notes_text")
        val PINNED_PACKAGES = stringPreferencesKey("pinned_packages")
        val SHOW_NEOFETCH = booleanPreferencesKey("show_neofetch")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        val SHOW_NOTES = booleanPreferencesKey("show_notes")
        val SHOW_MUSIC = booleanPreferencesKey("show_music")
        val SHOW_ALL_WS1 = booleanPreferencesKey("show_all_ws1")
        val WS_NEOFETCH = intPreferencesKey("ws_neofetch")
        val WS_CLOCK = intPreferencesKey("ws_clock")
        val WS_NOTES = intPreferencesKey("ws_notes")
        val WS_MUSIC = intPreferencesKey("ws_music")
    }

    val configFlow: Flow<LauncherConfig> = context.hyprRiceDataStore.data.map { prefs ->
        val pinnedRaw = prefs[Keys.PINNED_PACKAGES].orEmpty()
        val pinned = if (pinnedRaw.isBlank()) emptyList() else pinnedRaw.split(",").filter { it.isNotBlank() }

        LauncherConfig(
            themeId = RiceThemeId.fromId(prefs[Keys.THEME_ID]),
            fontId = RiceFontId.fromId(prefs[Keys.FONT_ID]),
            neofetchLogo = NeofetchLogo.fromId(prefs[Keys.NEOFETCH_LOGO]),
            glassAlpha = (prefs[Keys.GLASS_ALPHA] ?: 0.72f).coerceIn(0.35f, 0.96f),
            wallpaperDimAlpha = (prefs[Keys.WALLPAPER_DIM_ALPHA] ?: 0.30f).coerceIn(0f, 0.75f),
            cornerRadiusDp = (prefs[Keys.CORNER_RADIUS_DP] ?: 14).coerceIn(0, 28),
            notesText = prefs[Keys.NOTES_TEXT]
                ?: "# ~/.local/share/notes.txt\n- [x] rice hyprdroid\n- [ ] tweak waybar colors\n- [ ] pin favorite apps",
            pinnedPackages = pinned,
            showNeofetch = prefs[Keys.SHOW_NEOFETCH] ?: true,
            showClock = prefs[Keys.SHOW_CLOCK] ?: true,
            showNotes = prefs[Keys.SHOW_NOTES] ?: true,
            showMusic = prefs[Keys.SHOW_MUSIC] ?: true,
            showAllOnWorkspaceOne = prefs[Keys.SHOW_ALL_WS1] ?: true,
            workspaceAssignments = mapOf(
                WidgetType.NEOFETCH to (prefs[Keys.WS_NEOFETCH] ?: 1),
                WidgetType.CLOCK to (prefs[Keys.WS_CLOCK] ?: 1),
                WidgetType.NOTES to (prefs[Keys.WS_NOTES] ?: 2),
                WidgetType.MUSIC to (prefs[Keys.WS_MUSIC] ?: 1)
            )
        )
    }

    suspend fun setTheme(themeId: RiceThemeId) {
        context.hyprRiceDataStore.edit { it[Keys.THEME_ID] = themeId.id }
    }

    suspend fun setFont(fontId: RiceFontId) {
        context.hyprRiceDataStore.edit { it[Keys.FONT_ID] = fontId.id }
    }

    suspend fun setNeofetchLogo(logo: NeofetchLogo) {
        context.hyprRiceDataStore.edit { it[Keys.NEOFETCH_LOGO] = logo.id }
    }

    suspend fun setGlassAlpha(alpha: Float) {
        context.hyprRiceDataStore.edit { it[Keys.GLASS_ALPHA] = alpha.coerceIn(0.35f, 0.96f) }
    }

    suspend fun setWallpaperDimAlpha(alpha: Float) {
        context.hyprRiceDataStore.edit { it[Keys.WALLPAPER_DIM_ALPHA] = alpha.coerceIn(0f, 0.75f) }
    }

    suspend fun setCornerRadiusDp(radiusDp: Int) {
        context.hyprRiceDataStore.edit { it[Keys.CORNER_RADIUS_DP] = radiusDp.coerceIn(0, 28) }
    }

    suspend fun saveNotes(text: String) {
        context.hyprRiceDataStore.edit { it[Keys.NOTES_TEXT] = text }
    }

    suspend fun setWidgetVisible(type: WidgetType, visible: Boolean) {
        context.hyprRiceDataStore.edit { prefs ->
            when (type) {
                WidgetType.NEOFETCH -> prefs[Keys.SHOW_NEOFETCH] = visible
                WidgetType.CLOCK -> prefs[Keys.SHOW_CLOCK] = visible
                WidgetType.NOTES -> prefs[Keys.SHOW_NOTES] = visible
                WidgetType.MUSIC -> prefs[Keys.SHOW_MUSIC] = visible
            }
        }
    }

    suspend fun setWidgetWorkspace(type: WidgetType, workspace: Int) {
        val clamped = workspace.coerceIn(1, 4)
        context.hyprRiceDataStore.edit { prefs ->
            when (type) {
                WidgetType.NEOFETCH -> prefs[Keys.WS_NEOFETCH] = clamped
                WidgetType.CLOCK -> prefs[Keys.WS_CLOCK] = clamped
                WidgetType.NOTES -> prefs[Keys.WS_NOTES] = clamped
                WidgetType.MUSIC -> prefs[Keys.WS_MUSIC] = clamped
            }
        }
    }

    suspend fun setShowAllOnWorkspaceOne(showAll: Boolean) {
        context.hyprRiceDataStore.edit { it[Keys.SHOW_ALL_WS1] = showAll }
    }

    suspend fun togglePinnedPackage(packageName: String) {
        context.hyprRiceDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_PACKAGES]
                .orEmpty()
                .split(",")
                .filter { it.isNotBlank() }
                .toMutableList()

            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                if (current.size >= 5) {
                    current.removeAt(0)
                }
                current.add(packageName)
            }
            prefs[Keys.PINNED_PACKAGES] = current.joinToString(",")
        }
    }

    suspend fun setPinnedPackagesIfEmpty(defaults: List<String>) {
        context.hyprRiceDataStore.edit { prefs ->
            val existing = prefs[Keys.PINNED_PACKAGES].orEmpty()
            if (existing.isBlank() && defaults.isNotEmpty()) {
                prefs[Keys.PINNED_PACKAGES] = defaults.take(5).joinToString(",")
            }
        }
    }
}
