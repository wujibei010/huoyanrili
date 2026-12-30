package com.daycal.app.util

import java.time.LocalDate
import java.util.Locale

/** 天气数据展示格式化，与 UI 无关的小工具。 */
object WeatherFormat {

    fun emoji(weather: String): String = when {
        weather.contains("雷") -> "⛈️"
        weather.contains("雪") -> "❄️"
        weather.contains("雨") -> "🌧️"
        weather.contains("雾") || weather.contains("霾") ||
            weather.contains("沙") || weather.contains("尘") -> "🌫️"
        weather.contains("晴") -> "☀️"
        weather.contains("云") || weather.contains("阴") -> "☁️"
        else -> "🌤️"
    }

    fun temperature(value: Double?): String =
        value?.let { String.format(Locale.CHINA, "%.1f°", it) } ?: "—"

    fun tempRange(max: Double?, min: Double?): String = when {
        max == null && min == null -> "—"
        max != null && min != null -> "${one(max)}° / ${one(min)}°"
        max != null -> "最高 ${one(max)}°"
        else -> min?.let { "最低 ${one(it)}°" } ?: "—"
    }

    fun millimeters(value: Double?): String =
        value?.let { "${one(it)} mm" } ?: "0 mm"

    fun shortDate(iso: String): String = runCatching {
        val date = LocalDate.parse(iso)
        "${date.monthValue}月${date.dayOfMonth}日"
    }.getOrDefault(iso)

    fun weekdayCn(iso: String): String = runCatching {
        val date = LocalDate.parse(iso)
        listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")[date.dayOfWeek.value - 1]
    }.getOrDefault("")

    private fun one(value: Double): String = String.format(Locale.CHINA, "%.1f", value)
}
