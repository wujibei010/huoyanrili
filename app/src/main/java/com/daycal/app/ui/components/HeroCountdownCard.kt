package com.daycal.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daycal.app.data.CountdownEvent
import com.daycal.app.ui.theme.CoralAccent
import com.daycal.app.ui.theme.IndigoPrimary
import com.daycal.app.util.CalendarUtils
import com.daycal.app.util.CountdownCalculator
import java.time.LocalDate
import java.util.Locale

@Composable
fun HeroCountdownCard(
    event: CountdownEvent?,
    nowMillis: Long,
    onEdit: (CountdownEvent) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = Brush.linearGradient(
        listOf(IndigoPrimary, Color(0xFF6C5AE0), Color(0xFF8B62D6))
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(gradient, RoundedCornerShape(28.dp))
            .clickable { event?.let(onEdit) ?: onCreate() }
            .padding(24.dp)
    ) {
        Box(
            Modifier
                .size(170.dp)
                .align(Alignment.TopEnd)
                .offset(x = 48.dp, y = (-56).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
        )
        Box(
            Modifier
                .size(110.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-48).dp, y = 52.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f))
        )
        if (event == null) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("✨", fontSize = 40.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "还没有倒数日",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onCreate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = IndigoPrimary
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("创建第一个倒数")
                }
            }
            return@Box
        }

        val snapshot = CountdownCalculator.snapshot(event, nowMillis)
        val targetDate: LocalDate = CalendarUtils.toLocalDate(event.targetMillis)
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(event.emoji, fontSize = 26.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(CoralAccent)
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = when {
                    snapshot.isPast -> "已过去"
                    snapshot.isToday -> "就是今天"
                    else -> "距离目标还有"
                },
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.85f)
            )

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = snapshot.days.toString(),
                    fontSize = 76.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    lineHeight = 82.sp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "天",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            if (event.hasTime && !snapshot.isPast) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeUnitChip("时", snapshot.hours)
                    TimeUnitChip("分", snapshot.minutes)
                    TimeUnitChip("秒", snapshot.seconds)
                }
            } else {
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.28f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(snapshot.progress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "已走过 ${(snapshot.progress * 100).toInt()}% 的等待",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "${CalendarUtils.formatFullDate(targetDate)} · ${CalendarUtils.weekdayCn(targetDate)}" +
                    if (event.hasTime) String.format(Locale.CHINA, " %02d:%02d", CalendarUtils.hourOf(event.targetMillis), CalendarUtils.minuteOf(event.targetMillis)) else "",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            Text(
                text = "点击卡片可编辑这个倒数",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun TimeUnitChip(label: String, value: Long) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.18f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = String.format(Locale.CHINA, "%02d", value),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White)
    }
}
