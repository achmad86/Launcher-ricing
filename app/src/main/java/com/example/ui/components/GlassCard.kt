package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RiceTheme

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    highlightAccent: Boolean = true,
    cornerRadius: Dp? = null,
    contentPadding: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = RiceTheme.palette
    val glassAlpha = RiceTheme.glassAlpha
    val radius = cornerRadius ?: RiceTheme.cornerRadiusDp.dp
    val shape = RoundedCornerShape(radius)

    val borderBrush = if (highlightAccent) {
        Brush.linearGradient(
            colors = listOf(
                palette.primary.copy(alpha = 0.72f),
                palette.secondary.copy(alpha = 0.42f),
                palette.surface1.copy(alpha = 0.50f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                palette.surface1.copy(alpha = 0.85f),
                palette.overlay.copy(alpha = 0.35f)
            )
        )
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            palette.surface0.copy(alpha = (glassAlpha * 0.65f).coerceIn(0.25f, 0.90f)),
            palette.base.copy(alpha = glassAlpha.coerceIn(0.35f, 0.96f)),
            palette.mantle.copy(alpha = (glassAlpha * 1.05f).coerceIn(0.40f, 0.97f))
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundBrush, shape)
            .border(BorderStroke(1.dp, borderBrush), shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun TerminalWindowHeader(
    command: String,
    badge: String? = null,
    badgeColor: Color? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = RiceTheme.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Minimal tiling window status dots
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(palette.danger.copy(alpha = 0.9f))
            )
            Spacer(Modifier.width(5.dp))
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(palette.warning.copy(alpha = 0.9f))
            )
            Spacer(Modifier.width(5.dp))
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(palette.success.copy(alpha = 0.9f))
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "$ $command",
            style = MaterialTheme.typography.labelMedium,
            color = palette.subtext,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!badge.isNullOrBlank()) {
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background((badgeColor ?: palette.primary).copy(alpha = 0.16f))
                    .border(
                        width = 0.5.dp,
                        color = (badgeColor ?: palette.primary).copy(alpha = 0.45f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor ?: palette.primary,
                    maxLines = 1
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(4.dp))
            trailing()
        }
    }
}

@Composable
fun GlassWidgetColumn(
    command: String,
    badge: String? = null,
    badgeColor: Color? = null,
    modifier: Modifier = Modifier,
    highlightAccent: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassCard(
        modifier = modifier,
        highlightAccent = highlightAccent,
        contentPadding = 12.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TerminalWindowHeader(
                command = command,
                badge = badge,
                badgeColor = badgeColor,
                trailing = trailing
            )
            content()
        }
    }
}
