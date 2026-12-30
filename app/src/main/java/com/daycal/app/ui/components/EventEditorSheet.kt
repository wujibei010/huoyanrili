package com.daycal.app.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.daycal.app.data.CountdownEvent
import com.daycal.app.ui.theme.EventPalette
import com.daycal.app.util.CalendarUtils
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

private val EmojiChoices = listOf("🎯", "🎉", "🎂", "✈️", "📚", "💍", "🏖️", "❤️", "🎄", "⭐")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditorSheet(
    event: CountdownEvent?,
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (title: String, date: LocalDate, hour: Int, minute: Int, hasTime: Boolean, emoji: String, colorIndex: Int) -> Unit,
    onUpdate: (CountdownEvent) -> Unit,
    onDelete: ((String) -> Unit)?
) {
    var title by remember(event, initialDate) { mutableStateOf(event?.title.orEmpty()) }
    var date by remember(event, initialDate) {
        mutableStateOf(event?.let { CalendarUtils.toLocalDate(it.targetMillis) } ?: initialDate)
    }
    var hasTime by remember(event, initialDate) { mutableStateOf(event?.hasTime ?: false) }
    var hour by remember(event, initialDate) { mutableStateOf(event?.let { CalendarUtils.hourOf(it.targetMillis) } ?: 9) }
    var minute by remember(event, initialDate) { mutableStateOf(event?.let { CalendarUtils.minuteOf(it.targetMillis) } ?: 0) }
    var emoji by remember(event, initialDate) { mutableStateOf(event?.emoji ?: "🎯") }
    var colorIndex by remember(event, initialDate) { mutableStateOf(event?.colorIndex ?: 0) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = if (event == null) "新建倒数日" else "编辑倒数日",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("标题，例如：期末考试") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { showDatePicker = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("目标日期", style = MaterialTheme.typography.labelSmall)
                    Text(
                        "${CalendarUtils.formatFullDate(date)} · ${CalendarUtils.weekdayCn(date)}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                TextButton(onClick = { showDatePicker = true }) { Text("选择") }
            }

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("精确到时分", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "开启后首页会显示秒级倒计时",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = hasTime, onCheckedChange = { hasTime = it })
            }
            if (hasTime) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { showTimePicker = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format(Locale.CHINA, "%02d:%02d", hour, minute),
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { showTimePicker = true }) { Text("修改时间") }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("选个图标", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EmojiChoices.take(5).forEach { choice ->
                    FilterChip(
                        selected = emoji == choice,
                        onClick = { emoji = choice },
                        label = { Text(choice) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EmojiChoices.drop(5).forEach { choice ->
                    FilterChip(
                        selected = emoji == choice,
                        onClick = { emoji = choice },
                        label = { Text(choice) }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("选个颜色", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                EventPalette.forEachIndexed { index, item ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(item.color)
                            .then(
                                if (index == colorIndex)
                                    Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                else Modifier
                            )
                            .clickable { colorIndex = index },
                        contentAlignment = Alignment.Center
                    ) {
                        if (index == colorIndex) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "已选择${item.name}",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (event != null && onDelete != null) {
                    OutlinedButton(onClick = { onDelete(event.id) }) { Text("删除") }
                }
                Button(
                    onClick = {
                        if (event == null) {
                            onSave(title, date, hour, minute, hasTime, emoji, colorIndex)
                        } else {
                            val target = if (hasTime) CalendarUtils.millisOf(date, hour, minute)
                            else CalendarUtils.startOfDayMillis(date)
                            onUpdate(
                                event.copy(
                                    title = title.ifBlank { "未命名倒数" },
                                    targetMillis = target,
                                    hasTime = hasTime,
                                    emoji = emoji,
                                    colorIndex = colorIndex
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("保存") }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    hour = timeState.hour
                    minute = timeState.minute
                    showTimePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("取消") }
            },
            text = { TimePicker(state = timeState) }
        )
    }
}
