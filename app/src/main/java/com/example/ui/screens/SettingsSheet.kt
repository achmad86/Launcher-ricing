package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LauncherConfig
import com.example.ui.components.GlassCard
import com.example.ui.theme.RiceFontId
import com.example.ui.theme.RiceTheme
import kotlin.math.roundToInt

@Composable
fun SettingsSheet(
    config: LauncherConfig,
    hasNotificationAccess: Boolean,
    onSelectFont: (RiceFontId) -> Unit,
    onGlassAlphaChange: (Float) -> Unit,
    onWallpaperDimChange: (Float) -> Unit,
    onCornerRadiusChange: (Int) -> Unit,
    onOpenThemePicker: () -> Unit,
    onOpenLogoPicker: () -> Unit,
    onOpenDefaultHome: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onRefreshApps: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)
    val palette = RiceTheme.palette

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.crust.copy(alpha = 0.86f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("settings_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_close_button")
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close settings", tint = palette.text)
                }
            }

            // Font & Theme Card
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "[appearance]",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.secondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RiceFontId.entries.forEach { font ->
                            val selected = font == config.fontId
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) palette.primary else palette.surface0.copy(alpha = 0.6f))
                                    .clickable(role = Role.RadioButton) { onSelectFont(font) }
                                    .padding(vertical = 12.dp, horizontal = 8.dp)
                                    .testTag("font_option_${font.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = font.displayName,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) palette.crust else palette.text
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenThemePicker,
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Theme: ${config.themeId.shortTag}", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onOpenLogoPicker,
                            border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.secondary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Logo", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Glassmorphism Sliders Card
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "[glassmorphism]",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.secondary
                    )

                    SettingSlider(
                        label = "Surface opacity",
                        valueText = "${(config.glassAlpha * 100).roundToInt()}%",
                        value = config.glassAlpha,
                        range = 0.35f..0.96f,
                        onValueChange = onGlassAlphaChange
                    )

                    SettingSlider(
                        label = "Wallpaper dim",
                        valueText = "${(config.wallpaperDimAlpha * 100).roundToInt()}%",
                        value = config.wallpaperDimAlpha,
                        range = 0f..0.75f,
                        onValueChange = onWallpaperDimChange
                    )

                    SettingSlider(
                        label = "Window rounding",
                        valueText = "${config.cornerRadiusDp}dp",
                        value = config.cornerRadiusDp.toFloat(),
                        range = 0f..28f,
                        onValueChange = { onCornerRadiusChange(it.roundToInt()) }
                    )
                }
            }

            // System Integration Actions
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "[system]",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.secondary
                    )

                    OutlinedButton(
                        onClick = onOpenDefaultHome,
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_default_home_button")
                    ) {
                        Icon(Icons.Outlined.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.default_launcher_action), style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onOpenNotificationAccess,
                        border = BorderStroke(
                            1.dp,
                            if (hasNotificationAccess) palette.success.copy(alpha = 0.65f)
                            else palette.warning.copy(alpha = 0.65f)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (hasNotificationAccess) palette.success else palette.warning
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_media_access_button")
                    ) {
                        Icon(Icons.Outlined.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (hasNotificationAccess) "Media Access: Enabled"
                            else "Enable Media Access",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onRefreshApps,
                        border = BorderStroke(1.dp, palette.surface1),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.text),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Reload Installed Apps", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Minimal config footer
            Text(
                text = "HyprRice v1.0 · Wayland-inspired Android launcher\nconfig persisted locally via DataStore Preferences",
                style = MaterialTheme.typography.labelSmall,
                color = palette.subtext,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun SettingSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val palette = RiceTheme.palette
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.text
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = palette.primary
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = palette.primary,
                activeTrackColor = palette.primary,
                inactiveTrackColor = palette.surface0
            )
        )
    }
}
