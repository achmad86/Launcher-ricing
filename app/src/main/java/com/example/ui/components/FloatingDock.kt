package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.InstalledApp
import com.example.ui.theme.RiceTheme

@Composable
fun FloatingDock(
    pinnedApps: List<InstalledApp>,
    onAppClick: (InstalledApp) -> Unit,
    onDrawerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RiceTheme.palette
    val glassAlpha = RiceTheme.glassAlpha
    val dockShape = RoundedCornerShape((RiceTheme.cornerRadiusDp + 6).dp)
    val drawerDesc = stringResource(R.string.app_drawer_desc)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .clip(dockShape)
                .background(palette.mantle.copy(alpha = (glassAlpha + 0.08f).coerceIn(0.55f, 0.96f)), dockShape)
                .border(
                    BorderStroke(1.dp, palette.primary.copy(alpha = 0.55f)),
                    dockShape
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            pinnedApps.take(5).forEach { app ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surface0.copy(alpha = 0.45f))
                        .clickable(role = Role.Button) { onAppClick(app) }
                        .testTag("dock_app_${app.packageName}")
                        .semantics { contentDescription = app.label },
                    contentAlignment = Alignment.Center
                ) {
                    if (app.icon != null) {
                        AsyncImage(
                            model = app.icon,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Android,
                            contentDescription = null,
                            tint = palette.secondary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            if (pinnedApps.isEmpty()) {
                Text(
                    text = "pin apps in drawer",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.subtext,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            // Subtle divider
            Box(
                modifier = Modifier
                    .padding(horizontal = 2.dp, vertical = 8.dp)
                    .size(width = 1.dp, height = 28.dp)
                    .background(palette.surface1)
            )

            // App Drawer trigger button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.primary.copy(alpha = 0.22f))
                    .border(
                        1.dp,
                        palette.primary.copy(alpha = 0.65f),
                        RoundedCornerShape(12.dp)
                    )
                    .clickable(role = Role.Button, onClick = onDrawerClick)
                    .testTag("dock_drawer_button")
                    .semantics { contentDescription = drawerDesc },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Apps,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
