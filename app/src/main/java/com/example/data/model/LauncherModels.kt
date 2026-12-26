package com.example.data.model

import android.graphics.drawable.Drawable
import androidx.compose.runtime.Immutable
import com.example.ui.theme.RiceFontId
import com.example.ui.theme.RiceThemeId

enum class WidgetType(val id: String, val title: String, val commandHint: String) {
    NEOFETCH("neofetch", "neofetch", "fastfetch --logo"),
    CLOCK("date", "date", "date '+%H:%M:%S'"),
    NOTES("nano_notes", "nano notes.txt", "nano ~/notes.txt"),
    MUSIC("music_player", "playerctl", "playerctl status")
}

enum class NeofetchLogo(val id: String, val displayName: String) {
    MASCOT_IMAGE("mascot_image", "Cyber Tux (Img)"),
    ARCH_ASCII("arch_ascii", "Arch ASCII"),
    TUX_ASCII("tux_ascii", "Tux ASCII"),
    HYPR_ASCII("hypr_ascii", "Hyprland ASCII"),
    TERM_ASCII("term_ascii", "Terminal ASCII");

    companion object {
        fun fromId(id: String?): NeofetchLogo =
            entries.firstOrNull { it.id == id } ?: MASCOT_IMAGE
    }
}

@Immutable
data class SystemStats(
    val deviceModel: String = "",
    val androidVersion: String = "",
    val sdkInt: Int = 0,
    val kernelVersion: String = "",
    val buildId: String = "",
    val uptimeFormatted: String = "0m",
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val ramUsedBytes: Long = 0L,
    val ramTotalBytes: Long = 1L,
    val storageUsedBytes: Long = 0L,
    val storageTotalBytes: Long = 1L,
    val isWifiConnected: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val hasBluetoothPermission: Boolean = true,
    val activeNetworkLabel: String = "offline"
) {
    val ramPercent: Float
        get() = if (ramTotalBytes > 0L) (ramUsedBytes.toFloat() / ramTotalBytes).coerceIn(0f, 1f) else 0f

    val storagePercent: Float
        get() = if (storageTotalBytes > 0L) (storageUsedBytes.toFloat() / storageTotalBytes).coerceIn(0f, 1f) else 0f
}

@Immutable
data class InstalledApp(
    val label: String,
    val packageName: String,
    val componentName: String,
    val icon: Drawable? = null
)

@Immutable
data class MediaPlaybackState(
    val hasNotificationAccess: Boolean = false,
    val hasActiveSession: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val appPackage: String = "",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

@Immutable
data class LauncherConfig(
    val themeId: RiceThemeId = RiceThemeId.CATPPUCCIN_MOCHA,
    val fontId: RiceFontId = RiceFontId.JETBRAINS_MONO,
    val neofetchLogo: NeofetchLogo = NeofetchLogo.MASCOT_IMAGE,
    val activeWorkspace: Int = 1,
    val glassAlpha: Float = 0.72f,
    val wallpaperDimAlpha: Float = 0.30f,
    val cornerRadiusDp: Int = 14,
    val notesText: String = "# ~/.local/share/notes.txt\n- [x] rice hyprdroid\n- [ ] tweak waybar colors\n- [ ] add favorite apps",
    val pinnedPackages: List<String> = emptyList(),
    val showNeofetch: Boolean = true,
    val showClock: Boolean = true,
    val showNotes: Boolean = true,
    val showMusic: Boolean = true,
    val workspaceAssignments: Map<WidgetType, Int> = mapOf(
        WidgetType.NEOFETCH to 1,
        WidgetType.CLOCK to 1,
        WidgetType.NOTES to 2,
        WidgetType.MUSIC to 1
    ),
    val showAllOnWorkspaceOne: Boolean = true
) {
    fun isWidgetVisible(type: WidgetType): Boolean {
        val enabled = when (type) {
            WidgetType.NEOFETCH -> showNeofetch
            WidgetType.CLOCK -> showClock
            WidgetType.NOTES -> showNotes
            WidgetType.MUSIC -> showMusic
        }
        if (!enabled) return false
        if (activeWorkspace == 1 && showAllOnWorkspaceOne) return true
        return (workspaceAssignments[type] ?: 1) == activeWorkspace
    }
}
