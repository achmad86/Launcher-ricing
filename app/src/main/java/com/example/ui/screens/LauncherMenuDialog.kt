package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.LauncherConfig
import com.example.data.model.NeofetchArtPresets
import com.example.data.model.NeofetchLogo
import com.example.data.model.WidgetType
import com.example.ui.components.GlassCard
import com.example.ui.theme.RiceTheme
import com.example.ui.theme.RiceThemeId
import com.example.ui.theme.paletteFor

@Composable
fun LauncherMenuDialog(
    onWidgetsClick: () -> Unit,
    onThemeClick: () -> Unit,
    onLogoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = RiceTheme.palette
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("launcher_menu_dialog"),
            contentPadding = 16.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$ hyprctl menu",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.primary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close menu", tint = palette.subtext)
                    }
                }
                Spacer(Modifier.height(6.dp))
                MenuActionRow(
                    icon = Icons.Outlined.DashboardCustomize,
                    title = "Widgets & Workspaces",
                    subtitle = "Toggle visibility & assign WS 1–4",
                    tag = "menu_widgets_button",
                    onClick = onWidgetsClick
                )
                Spacer(Modifier.height(8.dp))
                MenuActionRow(
                    icon = Icons.Outlined.Palette,
                    title = "Color Theme",
                    subtitle = "Catppuccin · Gruvbox · Nord",
                    tag = "menu_theme_button",
                    onClick = onThemeClick
                )
                Spacer(Modifier.height(8.dp))
                MenuActionRow(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "Neofetch Logo",
                    subtitle = "Switch mascot image or ASCII art",
                    tag = "menu_logo_button",
                    onClick = onLogoClick
                )
                Spacer(Modifier.height(8.dp))
                MenuActionRow(
                    icon = Icons.Outlined.Settings,
                    title = "Settings",
                    subtitle = "Font, glass opacity, default home",
                    tag = "menu_settings_button",
                    onClick = onSettingsClick
                )
            }
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    val palette = RiceTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.surface0.copy(alpha = 0.55f))
            .border(1.dp, palette.surface1.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.secondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.text
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = palette.subtext
            )
        }
    }
}

@Composable
fun ThemePickerDialog(
    currentTheme: RiceThemeId,
    onSelectTheme: (RiceThemeId) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = RiceTheme.palette
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("theme_picker_dialog"),
            contentPadding = 16.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$ theme --select",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.primary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = palette.subtext)
                    }
                }
                Spacer(Modifier.height(8.dp))
                RiceThemeId.entries.forEach { option ->
                    val optionPalette = paletteFor(option)
                    val selected = option == currentTheme
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(optionPalette.base.copy(alpha = 0.92f))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) optionPalette.primary else optionPalette.surface1,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable(role = Role.RadioButton) {
                                onSelectTheme(option)
                                onDismiss()
                            }
                            .padding(12.dp)
                            .testTag("theme_option_${option.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.displayName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = optionPalette.text
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                listOf(
                                    optionPalette.primary,
                                    optionPalette.secondary,
                                    optionPalette.accent,
                                    optionPalette.success,
                                    optionPalette.warning,
                                    optionPalette.danger
                                ).forEach { color ->
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                }
                            }
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Selected",
                                tint = optionPalette.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LogoPickerDialog(
    currentLogo: NeofetchLogo,
    onSelectLogo: (NeofetchLogo) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = RiceTheme.palette
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("logo_picker_dialog"),
            contentPadding = 16.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$ neofetch --logo",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.primary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = palette.subtext)
                    }
                }
                Spacer(Modifier.height(8.dp))
                NeofetchLogo.entries.forEach { logo ->
                    val selected = logo == currentLogo
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surface0.copy(alpha = 0.55f))
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) palette.primary else palette.surface1,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable(role = Role.RadioButton) {
                                onSelectLogo(logo)
                                onDismiss()
                            }
                            .padding(10.dp)
                            .testTag("logo_option_${logo.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.mantle),
                            contentAlignment = Alignment.Center
                        ) {
                            if (logo == NeofetchLogo.MASCOT_IMAGE) {
                                Text(
                                    text = "IMG",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.primary
                                )
                            } else {
                                Text(
                                    text = NeofetchArtPresets.asciiFor(logo),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 4.5.sp,
                                        lineHeight = 5.5.sp
                                    ),
                                    color = palette.primary
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = logo.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.text,
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            Icon(Icons.Outlined.Check, contentDescription = "Selected", tint = palette.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WidgetManagerDialog(
    config: LauncherConfig,
    onToggleWidget: (WidgetType, Boolean) -> Unit,
    onAssignWorkspace: (WidgetType, Int) -> Unit,
    onToggleShowAllWs1: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = RiceTheme.palette
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("widget_manager_dialog"),
            contentPadding = 16.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$ hyprctl widgets",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.primary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = palette.subtext)
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Overview on WS 1",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.text
                        )
                        Text(
                            text = "Show all enabled widgets on WS 1",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.subtext
                        )
                    }
                    Switch(
                        checked = config.showAllOnWorkspaceOne,
                        onCheckedChange = onToggleShowAllWs1,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.crust,
                            checkedTrackColor = palette.primary
                        )
                    )
                }

                Spacer(Modifier.height(10.dp))

                WidgetType.entries.forEach { type ->
                    val enabled = when (type) {
                        WidgetType.NEOFETCH -> config.showNeofetch
                        WidgetType.CLOCK -> config.showClock
                        WidgetType.NOTES -> config.showNotes
                        WidgetType.MUSIC -> config.showMusic
                    }
                    val assignedWs = config.workspaceAssignments[type] ?: 1

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surface0.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = type.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.text,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = enabled,
                                onCheckedChange = { onToggleWidget(type, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = palette.crust,
                                    checkedTrackColor = palette.primary
                                ),
                                modifier = Modifier.testTag("toggle_widget_${type.id}")
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "ws:",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.subtext
                            )
                            (1..4).forEach { ws ->
                                val isAssigned = ws == assignedWs
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable(role = Role.RadioButton) { onAssignWorkspace(type, ws) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (isAssigned) palette.secondary
                                                else palette.mantle
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ws.toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isAssigned) palette.crust else palette.subtext
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
