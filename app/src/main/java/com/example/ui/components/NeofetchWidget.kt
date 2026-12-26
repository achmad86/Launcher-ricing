package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.NeofetchArtPresets
import com.example.data.model.NeofetchLogo
import com.example.data.model.SystemStats
import com.example.data.system.SystemStatsRepository
import com.example.ui.theme.RiceTheme

@Composable
fun NeofetchWidget(
    stats: SystemStats,
    logo: NeofetchLogo,
    onLogoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RiceTheme.palette

    GlassWidgetColumn(
        command = "neofetch",
        badge = palette.id.shortTag,
        badgeColor = palette.primary,
        modifier = modifier.testTag("widget_neofetch")
    ) {
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Custom mascot image or ASCII art (tappable to change logo)
            Box(
                modifier = Modifier
                    .width(108.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.mantle.copy(alpha = 0.85f))
                    .border(
                        width = 1.dp,
                        color = palette.primary.copy(alpha = 0.32f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(role = Role.Button, onClick = onLogoClick)
                    .testTag("neofetch_logo_button")
                    .padding(if (logo == NeofetchLogo.MASCOT_IMAGE) 4.dp else 6.dp),
                contentAlignment = Alignment.Center
            ) {
                if (logo == NeofetchLogo.MASCOT_IMAGE) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_neofetch_mascot)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_neofetch_mascot,
                        contentDescription = "Neofetch mascot logo",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    Text(
                        text = NeofetchArtPresets.asciiFor(logo),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 8.5.sp,
                            lineHeight = 10.sp
                        ),
                        color = palette.primary,
                        maxLines = 9
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Right: Real system info lines
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "root@hyprdroid",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(1.dp)
                        .background(palette.surface1)
                )
                Spacer(Modifier.height(2.dp))
                NeofetchLine("model", stats.deviceModel, palette.secondary)
                NeofetchLine("os", "Android ${stats.androidVersion} (API ${stats.sdkInt})", palette.secondary)
                NeofetchLine("ker", stats.kernelVersion.ifBlank { stats.buildId }, palette.secondary)
                NeofetchLine("up", stats.uptimeFormatted, palette.secondary)
                NeofetchLine("wm", "HyprRice v1.0", palette.secondary)
                NeofetchLine("theme", palette.id.displayName, palette.accent)

                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    palette.swatches.forEach { swatch ->
                        Box(
                            modifier = Modifier
                                .size(width = 14.dp, height = 8.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(swatch)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Bottom: Battery, RAM, and Storage progress bars
        val ramLabel = "${SystemStatsRepository.formatGigabytes(stats.ramUsedBytes)}/${SystemStatsRepository.formatGigabytes(stats.ramTotalBytes)}"
        val dskLabel = "${SystemStatsRepository.formatGigabytes(stats.storageUsedBytes)}/${SystemStatsRepository.formatGigabytes(stats.storageTotalBytes)}"

        SystemProgressBar(
            label = "BAT",
            valueText = if (stats.isCharging) "${stats.batteryPercent}% +" else "${stats.batteryPercent}%",
            progress = (stats.batteryPercent / 100f).coerceIn(0f, 1f),
            barColor = when {
                stats.isCharging -> palette.success
                stats.batteryPercent <= 20 -> palette.danger
                else -> palette.info
            }
        )
        Spacer(Modifier.height(6.dp))
        SystemProgressBar(
            label = "RAM",
            valueText = ramLabel,
            progress = stats.ramPercent,
            barColor = palette.primary
        )
        Spacer(Modifier.height(6.dp))
        SystemProgressBar(
            label = "DSK",
            valueText = dskLabel,
            progress = stats.storagePercent,
            barColor = palette.accent
        )
    }
}

@Composable
private fun NeofetchLine(
    key: String,
    value: String,
    keyColor: Color
) {
    val palette = RiceTheme.palette
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "${key.padEnd(5, ' ')}:",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = keyColor
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = palette.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SystemProgressBar(
    label: String,
    valueText: String,
    progress: Float,
    barColor: Color
) {
    val palette = RiceTheme.palette
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "bar_$label"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = barColor,
            modifier = Modifier.width(30.dp)
        )
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(palette.surface0.copy(alpha = 0.85f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = palette.subtext,
            maxLines = 1
        )
    }
}
