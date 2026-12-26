package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherConfig
import com.example.data.model.MediaPlaybackState
import com.example.data.model.SystemStats
import com.example.data.model.WidgetType
import com.example.ui.components.ClockDateWidget
import com.example.ui.components.FloatingDock
import com.example.ui.components.GlassCard
import com.example.ui.components.MusicPlayerWidget
import com.example.ui.components.NanoNotesWidget
import com.example.ui.components.NeofetchWidget
import com.example.ui.components.WaybarTopBar
import com.example.ui.theme.RiceTheme

@Composable
fun HomeScreen(
    config: LauncherConfig,
    stats: SystemStats,
    mediaState: MediaPlaybackState,
    pinnedApps: List<InstalledApp>,
    notesSaved: Boolean,
    onMenuClick: () -> Unit,
    onLongPressHome: () -> Unit,
    onWorkspaceSelect: (Int) -> Unit,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onNeofetchLogoClick: () -> Unit,
    onNotesChange: (String) -> Unit,
    onNotesSave: (String) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onGrantMediaAccess: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenWidgetManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RiceTheme.palette

    Column(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onLongPress = { onLongPressHome() })
            }
            .testTag("home_screen_root")
    ) {
        // Waybar Top Bar honoring status bar / cutout insets
        WaybarTopBar(
            activeWorkspace = config.activeWorkspace,
            stats = stats,
            onMenuClick = onMenuClick,
            onWorkspaceSelect = onWorkspaceSelect,
            onWifiClick = onWifiClick,
            onBluetoothClick = onBluetoothClick,
            modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
        )

        // Dashboard Grid (adaptive 1-col phone / 2-col tablet)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val isWide = maxWidth >= 680.dp
            val scrollState = rememberScrollState()

            val showNeofetch = config.isWidgetVisible(WidgetType.NEOFETCH)
            val showClock = config.isWidgetVisible(WidgetType.CLOCK)
            val showMusic = config.isWidgetVisible(WidgetType.MUSIC)
            val showNotes = config.isWidgetVisible(WidgetType.NOTES)
            val anyVisible = showNeofetch || showClock || showMusic || showNotes

            AnimatedContent(
                targetState = config.activeWorkspace,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "workspace_content",
                modifier = Modifier.fillMaxSize()
            ) { ws ->
                if (!anyVisible) {
                    EmptyWorkspaceCard(
                        workspace = ws,
                        onOpenWidgetManager = onOpenWidgetManager,
                        onOpenMenu = onMenuClick,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    )
                } else if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (showClock) {
                                ClockDateWidget(modifier = Modifier.fillMaxWidth())
                            }
                            if (showNeofetch) {
                                NeofetchWidget(
                                    stats = stats,
                                    logo = config.neofetchLogo,
                                    onLogoClick = onNeofetchLogoClick,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (showMusic) {
                                MusicPlayerWidget(
                                    mediaState = mediaState,
                                    onPrevious = onMediaPrevious,
                                    onPlayPause = onMediaPlayPause,
                                    onNext = onMediaNext,
                                    onGrantAccessClick = onGrantMediaAccess,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (showNotes) {
                                NanoNotesWidget(
                                    notesText = config.notesText,
                                    isSaved = notesSaved,
                                    onNotesChange = onNotesChange,
                                    onSaveClick = onNotesSave,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val cardModifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)

                        if (showClock) {
                            ClockDateWidget(modifier = cardModifier)
                        }
                        if (showNeofetch) {
                            NeofetchWidget(
                                stats = stats,
                                logo = config.neofetchLogo,
                                onLogoClick = onNeofetchLogoClick,
                                modifier = cardModifier
                            )
                        }
                        if (showMusic) {
                            MusicPlayerWidget(
                                mediaState = mediaState,
                                onPrevious = onMediaPrevious,
                                onPlayPause = onMediaPlayPause,
                                onNext = onMediaNext,
                                onGrantAccessClick = onGrantMediaAccess,
                                modifier = cardModifier
                            )
                        }
                        if (showNotes) {
                            NanoNotesWidget(
                                notesText = config.notesText,
                                isSaved = notesSaved,
                                onNotesChange = onNotesChange,
                                onSaveClick = onNotesSave,
                                modifier = cardModifier
                            )
                        }

                        // Subtle hint footer at bottom of scrollable dashboard
                        Text(
                            text = "hold wallpaper for menu  ·  ws $ws/4",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.subtext.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                        )
                    }
                }
            }
        }

        // Floating Dock honoring bottom navigation bar insets
        FloatingDock(
            pinnedApps = pinnedApps,
            onAppClick = onLaunchApp,
            onDrawerClick = onOpenDrawer,
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
        )
    }
}

@Composable
private fun EmptyWorkspaceCard(
    workspace: Int,
    onOpenWidgetManager: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RiceTheme.palette
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            modifier = Modifier.widthIn(max = 360.dp),
            contentPadding = 22.dp
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Terminal,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "workspace $workspace is clean",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.text
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "No windows tiled here yet.\nAssign widgets or enjoy the bare wallpaper.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.subtext,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenWidgetManager,
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("empty_ws_widgets_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DashboardCustomize,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text("Widgets", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onOpenMenu,
                        border = BorderStroke(1.dp, palette.surface1),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.text),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text("Menu", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
