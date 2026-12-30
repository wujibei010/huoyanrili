package com.daycal.app.notification

import com.daycal.app.data.CurrentWeather
import com.daycal.app.util.WeatherFormat
import java.util.Locale
import kotlin.math.abs

/** 一次检测到的天气显著变化；type 用于同日去重。 */
data class WeatherChange(val type: String, val text: String)

/**
 * 对比上次缓存与最新实况，只保留「变化比较大」的项。
 * 首次建立基线（old == null）不产生任何通知。
 */
object WeatherChangeDetector {

    fun detect(old: CurrentWeather?, new: CurrentWeather, threshold: Int): List<WeatherChange> {
        if (old == null) return emptyList()
        val result = mutableListOf<WeatherChange>()

        val before = old.temperature
        val after = new.temperature
        if (before != null && after != null && abs(after - before) >= threshold) {
            val arrow = if (after > before) "↑" else "↓"
            val delta = String.format(Locale.CHINA, "%.1f", abs(after - before))
            val tip = if (after < before) "，注意添衣" else "，注意降温防暑"
            result += WeatherChange(
                "temp",
                "温度由 ${WeatherFormat.temperature(before)} 变为 ${WeatherFormat.temperature(after)}（$arrow$delta°）$tip"
            )
        }

        if (old.weather.isNotBlank() && new.weather.isNotBlank() && old.weather != new.weather) {
            result += WeatherChange("phenomenon", "天气由「${old.weather}」转为「${new.weather}」")
        }

        if (old.aqiCategory.isNotBlank() && new.aqiCategory.isNotBlank() &&
            old.aqiCategory != new.aqiCategory
        ) {
            result += WeatherChange("aqi", "空气质量由「${old.aqiCategory}」变为「${new.aqiCategory}」")
        }

        val oldRain = (old.precipitation ?: 0.0) > 0.0
        val newRain = (new.precipitation ?: 0.0) > 0.0
        if (oldRain != newRain) {
            result += WeatherChange(
                "rain",
                if (newRain) "开始出现降水，出门记得带伞" else "降水已停止"
            )
        }

        return result
    }
}
