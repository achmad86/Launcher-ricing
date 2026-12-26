package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RiceTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ClockDateWidget(
    modifier: Modifier = Modifier
) {
    val palette = RiceTheme.palette
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            val delayToNextSecond = 1000L - (nowMs % 1000L)
            delay(delayToNextSecond.coerceAtLeast(100L))
        }
    }

    val hmFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val secFormatter = remember { SimpleDateFormat("ss", Locale.getDefault()) }
    val fullDateFormatter = remember { SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()) }

    val dateObj = remember(nowMs) { Date(nowMs) }
    val weekOfYear = remember(nowMs / 60_000L) {
        Calendar.getInstance().apply { timeInMillis = nowMs }.get(Calendar.WEEK_OF_YEAR)
    }

    GlassWidgetColumn(
        command = "date '+%H:%M:%S'",
        badge = "W${weekOfYear.toString().padStart(2, '0')}",
        badgeColor = palette.secondary,
        modifier = modifier.testTag("widget_clock")
    ) {
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = hmFormatter.format(dateObj),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = palette.text
            )
            Box(
                modifier = Modifier
                    .padding(start = 6.dp, bottom = 8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(palette.primary.copy(alpha = 0.18f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = secFormatter.format(dateObj),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = palette.primary
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = fullDateFormatter.format(dateObj),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.subtext
            )
        }
    }
}
