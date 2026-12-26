package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MediaPlaybackState
import com.example.ui.theme.RiceTheme

@Composable
fun MusicPlayerWidget(
    mediaState: MediaPlaybackState,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onGrantAccessClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RiceTheme.palette

    val statusBadge = when {
        !mediaState.hasNotificationAccess -> "no perm"
        mediaState.isPlaying -> "playing"
        mediaState.hasActiveSession -> "paused"
        else -> "idle"
    }
    val statusColor = when {
        !mediaState.hasNotificationAccess -> palette.warning
        mediaState.isPlaying -> palette.success
        mediaState.hasActiveSession -> palette.secondary
        else -> palette.overlay
    }

    GlassWidgetColumn(
        command = "playerctl",
        badge = statusBadge,
        badgeColor = statusColor,
        modifier = modifier.testTag("widget_music_player")
    ) {
        Spacer(Modifier.height(10.dp))

        if (!mediaState.hasNotificationAccess) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.warning.copy(alpha = 0.14f))
                        .border(1.dp, palette.warning.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = palette.warning,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.media_permission_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.text
                    )
                    Text(
                        text = stringResource(R.string.media_permission_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.subtext
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onGrantAccessClick,
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.warning.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.warning),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("media_grant_access_button")
            ) {
                Text(
                    text = stringResource(R.string.grant_access),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            return@GlassWidgetColumn
        }

        // Active or idle session view
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.surface0.copy(alpha = 0.8f))
                    .border(
                        1.dp,
                        if (mediaState.isPlaying) palette.success.copy(alpha = 0.6f)
                        else palette.surface1,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (mediaState.isPlaying) {
                    MiniEqualizerBars(color = palette.success)
                } else {
                    Icon(
                        imageVector = Icons.Outlined.GraphicEq,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (mediaState.hasActiveSession) mediaState.title
                    else stringResource(R.string.media_no_session),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (mediaState.hasActiveSession) mediaState.artist
                    else stringResource(R.string.media_no_session_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.subtext,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Transport controls (full 48dp touch targets)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPrevious,
                enabled = mediaState.hasActiveSession,
                modifier = Modifier.testTag("media_prev_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipPrevious,
                    contentDescription = stringResource(R.string.media_prev_desc),
                    tint = if (mediaState.hasActiveSession) palette.text else palette.overlay,
                    modifier = Modifier.size(24.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (mediaState.hasActiveSession) palette.primary
                        else palette.surface0
                    )
                    .clickable(enabled = mediaState.hasActiveSession, onClick = onPlayPause)
                    .testTag("media_play_pause_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (mediaState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.media_play_pause_desc),
                    tint = if (mediaState.hasActiveSession) palette.crust else palette.overlay,
                    modifier = Modifier.size(24.dp)
                )
            }

            IconButton(
                onClick = onNext,
                enabled = mediaState.hasActiveSession,
                modifier = Modifier.testTag("media_next_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = stringResource(R.string.media_next_desc),
                    tint = if (mediaState.hasActiveSession) palette.text else palette.overlay,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniEqualizerBars(color: androidx.compose.ui.graphics.Color) {
    val transition = rememberInfiniteTransition(label = "eq")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f, targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.85f, targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.35f, targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq3"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(22.dp)
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((22f * fraction).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}
