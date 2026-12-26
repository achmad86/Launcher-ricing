package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.BluetoothDisabled
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SystemStats
import com.example.ui.theme.RiceTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WaybarTopBar(
    activeWorkspace: Int,
    stats: SystemStats,
    onMenuClick: () -> Unit,
    onWorkspaceSelect: (Int) -> Unit,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RiceTheme.palette
    val glassAlpha = RiceTheme.glassAlpha
    val shape = RoundedCornerShape(RiceTheme.cornerRadiusDp.dp)

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormatter = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
    val dateObj = remember(nowMs) { Date(nowMs) }

    val menuDesc = stringResource(R.string.menu_button_desc)
    val wifiDesc = stringResource(R.string.wifi_status_desc)
    val btDesc = stringResource(R.string.bluetooth_status_desc)
    val batDesc = stringResource(R.string.battery_status_desc)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Left pill: Menu + Workspaces (1..4)
        Row(
            modifier = Modifier
                .clip(shape)
                .background(palette.base.copy(alpha = glassAlpha.coerceIn(0.45f, 0.95f)), shape)
                .border(BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f)), shape)
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(shape)
                    .clickable(role = Role.Button, onClick = onMenuClick)
                    .testTag("waybar_menu_button")
                    .semantics { contentDescription = menuDesc },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Terminal,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            (1..4).forEach { ws ->
                val selected = ws == activeWorkspace
                val pillWidth by animateDpAsState(
                    targetValue = if (selected) 26.dp else 18.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "ws_width"
                )
                val pillBg by animateColorAsState(
                    targetValue = if (selected) palette.primary else palette.surface0.copy(alpha = 0.45f),
                    label = "ws_bg"
                )
                val pillFg by animateColorAsState(
                    targetValue = if (selected) palette.crust else palette.subtext,
                    label = "ws_fg"
                )
                val wsDesc = stringResource(R.string.workspace_content_desc, ws)

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(role = Role.Tab) { onWorkspaceSelect(ws) }
                        .testTag("workspace_pill_$ws")
                        .semantics { contentDescription = wsDesc },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(pillWidth)
                            .height(22.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(pillBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ws.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = pillFg
                        )
                    }
                }
            }
        }

        // Center/Right spacer
        Spacer(Modifier.weight(1f))

        // Right pill: Clock + WiFi + Bluetooth + Battery
        Row(
            modifier = Modifier
                .clip(shape)
                .background(palette.base.copy(alpha = glassAlpha.coerceIn(0.45f, 0.95f)), shape)
                .border(BorderStroke(1.dp, palette.secondary.copy(alpha = 0.38f)), shape)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${timeFormatter.format(dateObj)} ${dateFormatter.format(dateObj)}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = palette.text,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Button, onClick = onWifiClick)
                    .testTag("waybar_wifi_button")
                    .semantics { contentDescription = wifiDesc },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (stats.isWifiConnected) Icons.Outlined.Wifi else Icons.Outlined.WifiOff,
                    contentDescription = null,
                    tint = if (stats.isWifiConnected) palette.success else palette.overlay,
                    modifier = Modifier.size(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Button, onClick = onBluetoothClick)
                    .testTag("waybar_bt_button")
                    .semantics { contentDescription = btDesc },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (stats.isBluetoothEnabled) Icons.Outlined.Bluetooth else Icons.Outlined.BluetoothDisabled,
                    contentDescription = null,
                    tint = when {
                        !stats.hasBluetoothPermission -> palette.warning
                        stats.isBluetoothEnabled -> palette.secondary
                        else -> palette.overlay
                    },
                    modifier = Modifier.size(16.dp)
                )
            }

            val batColor = when {
                stats.isCharging -> palette.success
                stats.batteryPercent <= 20 -> palette.danger
                stats.batteryPercent <= 40 -> palette.warning
                else -> palette.info
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(start = 2.dp, end = 4.dp)
                    .semantics { contentDescription = "$batDesc ${stats.batteryPercent}%" }
            ) {
                Icon(
                    imageVector = if (stats.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryStd,
                    contentDescription = null,
                    tint = batColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = "${stats.batteryPercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = batColor,
                    maxLines = 1
                )
            }
        }
    }
}
