package com.example.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.RiceTheme

@Composable
fun NanoNotesWidget(
    notesText: String,
    isSaved: Boolean,
    onNotesChange: (String) -> Unit,
    onSaveClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RiceTheme.palette
    var localText by remember { mutableStateOf(notesText) }

    // Sync initial/external DataStore updates cleanly without fighting cursor while typing
    LaunchedEffect(notesText) {
        if (notesText != localText && isSaved) {
            localText = notesText
        }
    }

    val lineCount = remember(localText) { localText.lines().size }
    val charCount = localText.length

    GlassWidgetColumn(
        command = "nano ~/notes.txt",
        badge = if (isSaved) "saved" else "modified*",
        badgeColor = if (isSaved) palette.success else palette.warning,
        modifier = modifier.testTag("widget_nano_notes")
    ) {
        Spacer(Modifier.height(8.dp))

        // Nano inverted title bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(palette.surface0.copy(alpha = 0.92f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "GNU nano 7.2",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.text
            )
            Text(
                text = "notes.txt",
                style = MaterialTheme.typography.labelSmall,
                color = palette.primary
            )
            Text(
                text = "${lineCount}L ${charCount}B",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = palette.subtext
            )
        }

        // Editable monospace buffer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 104.dp, max = 180.dp)
                .background(palette.mantle.copy(alpha = 0.85f))
                .border(
                    width = 0.5.dp,
                    color = palette.surface1.copy(alpha = 0.7f)
                )
                .padding(10.dp)
        ) {
            if (localText.isEmpty()) {
                Text(
                    text = stringResource(R.string.notes_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.overlay
                )
            }
            BasicTextField(
                value = localText,
                onValueChange = { updated ->
                    localText = updated
                    onNotesChange(updated)
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.text),
                cursorBrush = SolidColor(palette.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nano_notes_input")
            )
        }

        // Nano bottom bar with real save action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                .background(palette.crust.copy(alpha = 0.75f))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "auto-save: DataStore",
                style = MaterialTheme.typography.labelSmall,
                color = palette.overlay
            )
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(role = Role.Button) { onSaveClick(localText) }
                    .testTag("nano_save_button")
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(palette.primary)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "^O",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.crust
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "WriteOut",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.text
                )
            }
        }
    }
}
