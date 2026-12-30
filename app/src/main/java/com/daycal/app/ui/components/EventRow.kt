package com.daycal.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daycal.app.data.CountdownEvent
import com.daycal.app.ui.theme.eventColor
import com.daycal.app.util.CalendarUtils
import com.daycal.app.util.CountdownCalculator
import java.util.Locale

@Composable
fun EventRow(
    event: CountdownEvent,
    nowMillis: Long,
    onEdit: (CountdownEvent) -> Unit,
    onTogglePin: (CountdownEvent) -> Unit,
    onDelete: (CountdownEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = CountdownCalculator.snapshot(event, nowMillis)
    val accent = eventColor(event.colorIndex)
    val date = CalendarUtils.toLocalDate(event.targetMillis)
    val timeText = if (event.hasTime) {
        String.format(Locale.CHINA, " %02d:%02d", CalendarUtils.hourOf(event.targetMillis), CalendarUtils.minuteOf(event.targetMillis))
    } else ""

    Card(
        modifier = modifier.fillMaxWidth().clickable { onEdit(event) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(event.emoji, fontSize = 24.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(event.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    text = "${CalendarUtils.formatShortDate(date)} · ${CalendarUtils.weekdayCn(date)}$timeText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${snapshot.days} 天",
                    style = MaterialTheme.typography.titleMedium,
                    color = accent
                )
                Text(
                    text = if (snapshot.isPast) "已过去" else if (snapshot.isToday) "就是今天" else "剩余",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { onTogglePin(event) }, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = if (event.pinned) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = if (event.pinned) "取消置顶" else "置顶到首页",
                    tint = if (event.pinned) accent else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { onDelete(event) }, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除 ${event.title}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
