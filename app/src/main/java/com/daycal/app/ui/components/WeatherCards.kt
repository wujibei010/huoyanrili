package com.daycal.app.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daycal.app.R
import com.daycal.app.data.CurrentWeather
import com.daycal.app.data.HistoryDay
import com.daycal.app.data.HistorySummary
import com.daycal.app.ui.WeatherViewModel
import com.daycal.app.util.WeatherFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun NoFutureNotice(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Text(
            text = stringResource(R.string.weather_no_future),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun CityInputCard(
    cityInput: String,
    onApply: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(cityInput) { mutableStateOf(cityInput) }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("查询地点", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "留空按客户端 IP 自动定位；可填中文或英文城市名，也可填 6 位行政区划编码",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("城市 / adcode") },
                    placeholder = { Text("留空 = 自动定位") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = { onApply(text) }, modifier = Modifier.height(56.dp)) {
                    Text("查询")
                }
            }
            if (cityInput.isBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "当前：自动定位",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun CurrentWeatherCard(weather: CurrentWeather, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(WeatherFormat.emoji(weather.weather), fontSize = 30.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = weather.weather.ifBlank { "实况" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = weather.locationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = WeatherFormat.temperature(weather.temperature),
                fontSize = 60.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                lineHeight = 66.sp
            )
            Text(
                text = "${weather.windDirection} ${weather.windPower} · 湿度 ${weather.humidity ?: "—"}%" +
                    if (weather.reportTime.isNotBlank()) " · 发布于 ${weather.reportTime}" else "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(16.dp))
            MetricRow(
                "体感温度", WeatherFormat.temperature(weather.feelsLike),
                "能见度", weather.visibility?.let { "${it}km" } ?: "—"
            )
            MetricRow(
                "气压", weather.pressure?.let { "${it}hPa" } ?: "—",
                "紫外线", weather.uv?.toString() ?: "—"
            )
            MetricRow(
                "空气质量", listOfNotNull(
                    weather.aqi?.let { "AQI $it" },
                    weather.aqiCategory.takeIf { it.isNotBlank() }
                ).joinToString(" · ").ifBlank { "—" },
                "首要污染物", weather.aqiPrimary.ifBlank { "—" }
            )
            MetricRow(
                "PM2.5 / PM10", "${weather.pm25 ?: "—"} / ${weather.pm10 ?: "—"}",
                "降水 / 云量", "${WeatherFormat.millimeters(weather.precipitation)} · ${weather.cloud ?: "—"}%"
            )
        }
    }
}

@Composable
private fun MetricRow(
    label1: String, value1: String,
    label2: String, value2: String
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        MetricItem(label1, value1, Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        MetricItem(label2, value2, Modifier.weight(1f))
    }
}

@Composable
private fun MetricItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RangeSelectorCard(
    rangeDays: Int,
    customStart: LocalDate?,
    customEnd: LocalDate?,
    onPreset: (Int) -> Unit,
    onCustom: (LocalDate, LocalDate) -> String?,
    modifier: Modifier = Modifier
) {
    val latest = WeatherViewModel.latestHistoryDay()
    var start by remember { mutableStateOf(customStart ?: latest.minusDays(6)) }
    var end by remember { mutableStateOf(customEnd ?: latest) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("回看区间", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "最近可查到昨天（${WeatherFormat.shortDate(latest.toString())}），最早可回看 ${WeatherViewModel.earliestHistoryDay()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7, 30, 90, 366).forEach { days ->
                    FilterChip(
                        selected = rangeDays == days,
                        onClick = {
                            error = null
                            onPreset(days)
                        },
                        label = { Text("${days}天") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            FilterChip(
                selected = rangeDays == 0,
                onClick = { error = null; onCustom(start, end).also { error = it } },
                label = { Text("自定义日期区间") }
            )
            if (rangeDays == 0) {
                Spacer(Modifier.height(12.dp))
                DateRow("开始日期", start) { showStartPicker = true }
                Spacer(Modifier.height(8.dp))
                DateRow("结束日期", end) { showEndPicker = true }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { error = onCustom(start, end) },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("查询这个区间") }
            }
            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = error.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (showStartPicker) {
        WeatherDatePickerDialog(
            initial = start,
            onDismiss = { showStartPicker = false },
            onConfirm = { start = it; showStartPicker = false; error = null }
        )
    }
    if (showEndPicker) {
        WeatherDatePickerDialog(
            initial = end,
            onDismiss = { showEndPicker = false },
            onConfirm = { end = it; showEndPicker = false; error = null }
        )
    }
}

@Composable
private fun DateRow(label: String, date: LocalDate, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.DateRange,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(
                text = "${date} · ${WeatherFormat.weekdayCn(date.toString())}",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        TextButton(onClick = onClick) { Text("选择") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeatherDatePickerDialog(
    initial: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let {
                    onConfirm(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                } ?: onDismiss()
            }) { Text("确定") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    ) {
        DatePicker(state = state)
    }
}

@Composable
fun HistorySummaryCard(summary: HistorySummary, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "${WeatherFormat.shortDate(summary.startDate)} — ${WeatherFormat.shortDate(summary.endDate)} 汇总",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(12.dp))
            SummaryItem("统计天数", "${summary.days} 天", "有降雨天数", "${summary.rainyDays} 天")
            SummaryItem(
                "总降水量", WeatherFormat.millimeters(summary.totalPrecipitation),
                "最大单日降雨", WeatherFormat.millimeters(summary.maxDailyRain)
            )
            if (summary.maxDailyRainDate.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "降雨最多的一天：${WeatherFormat.shortDate(summary.maxDailyRainDate)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SummaryItem(
    label1: String, value1: String,
    label2: String, value2: String
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.weight(1f)) {
            Text(label1, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value1, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f)) {
            Text(label2, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value2, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun HistoryDayRow(day: HistoryDay, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(WeatherFormat.emoji(day.weather), fontSize = 26.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "${WeatherFormat.shortDate(day.date)} · ${WeatherFormat.weekdayCn(day.date)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = day.weather.ifBlank { "—" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = WeatherFormat.tempRange(day.tempMax, day.tempMin),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (day.rained) "降雨 ${WeatherFormat.millimeters(day.rain)}" else "无降雨",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (day.rained) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun WeatherLoadingBlock(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun WeatherErrorBlock(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onRetry) { Text("重试") }
        }
    }
}
