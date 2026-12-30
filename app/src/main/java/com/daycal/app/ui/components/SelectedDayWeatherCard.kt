package com.daycal.app.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daycal.app.data.CurrentWeather
import com.daycal.app.data.HistoryDay
import com.daycal.app.ui.DayWeatherKind
import com.daycal.app.ui.SelectedDayWeatherState
import com.daycal.app.util.CalendarUtils
import com.daycal.app.util.WeatherFormat

/** 首页日历选中某一天后，就地展示这一天的天气信息。 */
@Composable
fun SelectedDayWeatherCard(
    state: SelectedDayWeatherState,
    onRetry: () -> Unit,
    onOpenWeather: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "选中日期的天气",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "${CalendarUtils.formatFullDate(state.date)} · ${CalendarUtils.weekdayCn(state.date)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = state.kindLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            val current = state.current
            val day = state.day
            when {
                state.loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "正在获取这一天的天气…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                state.error != null -> {
                    WeatherHintText(state.error.orEmpty())
                    TextButton(onClick = onRetry) { Text("重试") }
                }
                state.hint != null -> WeatherHintText(state.hint.orEmpty())
                state.kind == DayWeatherKind.TODAY && current != null ->
                    TodayWeatherBlock(current)
                state.kind == DayWeatherKind.HISTORY && day != null ->
                    HistoryWeatherBlock(day)
                else -> {
                    WeatherHintText("这一天暂时没有天气数据")
                    TextButton(onClick = onRetry) { Text("重试") }
                }
            }

            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onOpenWeather) { Text("查看完整天气 →") }
        }
    }
}

@Composable
private fun WeatherHintText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer
    )
}

@Composable
private fun TodayWeatherBlock(weather: CurrentWeather) {
    val onCard = MaterialTheme.colorScheme.onPrimaryContainer
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(WeatherFormat.emoji(weather.weather), fontSize = 44.sp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = weather.weather.ifBlank { "实况" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = onCard
            )
            Text(
                text = weather.locationLabel,
                style = MaterialTheme.typography.labelSmall,
                color = onCard.copy(alpha = 0.8f)
            )
        }
        Text(
            text = WeatherFormat.temperature(weather.temperature),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = onCard
        )
    }
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WeatherMiniMetric("风", "${weather.windDirection} ${weather.windPower}".trim().ifBlank { "—" }, Modifier.weight(1f))
        WeatherMiniMetric("湿度", "${weather.humidity ?: "—"}%", Modifier.weight(1f))
        WeatherMiniMetric("体感", WeatherFormat.temperature(weather.feelsLike), Modifier.weight(1f))
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WeatherMiniMetric("AQI", weather.aqi?.toString() ?: "—", Modifier.weight(1f))
        WeatherMiniMetric("能见度", weather.visibility?.let { "${it}km" } ?: "—", Modifier.weight(1f))
        WeatherMiniMetric("降水", WeatherFormat.millimeters(weather.precipitation), Modifier.weight(1f))
    }
    if (weather.reportTime.isNotBlank()) {
        Spacer(Modifier.height(8.dp))
        Text(
            text = "实况发布于 ${weather.reportTime}",
            style = MaterialTheme.typography.labelSmall,
            color = onCard.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun HistoryWeatherBlock(day: HistoryDay) {
    val onCard = MaterialTheme.colorScheme.onPrimaryContainer
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(WeatherFormat.emoji(day.weather), fontSize = 44.sp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = day.weather.ifBlank { "历史天气" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = onCard
            )
            Text(
                text = "${WeatherFormat.shortDate(day.date)} · ${WeatherFormat.weekdayCn(day.date)}",
                style = MaterialTheme.typography.labelSmall,
                color = onCard.copy(alpha = 0.8f)
            )
        }
        Text(
            text = WeatherFormat.tempRange(day.tempMax, day.tempMin),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = onCard
        )
    }
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WeatherMiniMetric("降水量", WeatherFormat.millimeters(day.precipitation), Modifier.weight(1f))
        WeatherMiniMetric("降雨", if (day.rained) WeatherFormat.millimeters(day.rain) else "无", Modifier.weight(1f))
        WeatherMiniMetric(
            "降水时长",
            day.precipitationHours?.let { "${it}小时" } ?: "—",
            Modifier.weight(1f)
        )
    }
    if ((day.snowfall ?: 0.0) > 0.0) {
        Spacer(Modifier.height(8.dp))
        Text(
            text = "降雪 ${WeatherFormat.millimeters(day.snowfall)}",
            style = MaterialTheme.typography.labelSmall,
            color = onCard.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun WeatherMiniMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}
