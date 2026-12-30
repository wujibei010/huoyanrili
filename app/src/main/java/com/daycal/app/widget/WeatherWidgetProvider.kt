package com.daycal.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.daycal.app.MainActivity
import com.daycal.app.R
import com.daycal.app.data.AppSettings
import com.daycal.app.data.WeatherApi
import com.daycal.app.data.WeatherCache
import com.daycal.app.util.WeatherFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** 桌面小组件：显示当日实况天气（读取天气页写入的缓存，必要时异步补拉一次）。 */
class WeatherWidgetProvider : BaseWidgetProvider() {

    override val providerClass: Class<out AppWidgetProvider> = WeatherWidgetProvider::class.java

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (!WeatherCache.isStale(context)) {
            appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
            return
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val raw = WeatherApi.currentRaw(AppSettings.get(context).current.weatherCity)
                WeatherCache.save(context, raw)
            } catch (ignored: Exception) {
            }
            appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
            pending.finish()
        }
    }

    companion object {
        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_weather)
            val weather = WeatherCache.read(context)
            if (weather == null) {
                views.setTextViewText(R.id.weather_widget_city, "今日天气")
                views.setTextViewText(R.id.weather_widget_emoji, "🌤️")
                views.setTextViewText(R.id.weather_widget_temp, "--°")
                views.setTextViewText(R.id.weather_widget_desc, "暂无数据")
                views.setTextViewText(R.id.weather_widget_detail, "打开应用查看天气后即可显示")
                views.setTextViewText(R.id.weather_widget_air, "")
                views.setTextViewText(R.id.weather_widget_time, "")
            } else {
                views.setTextViewText(R.id.weather_widget_city, weather.locationLabel)
                views.setTextViewText(R.id.weather_widget_emoji, WeatherFormat.emoji(weather.weather))
                views.setTextViewText(R.id.weather_widget_temp, WeatherFormat.temperature(weather.temperature))
                views.setTextViewText(R.id.weather_widget_desc, weather.weather)
                views.setTextViewText(
                    R.id.weather_widget_detail,
                    "${weather.windDirection} ${weather.windPower} · 湿度 ${weather.humidity ?: "—"}% · 体感 ${WeatherFormat.temperature(weather.feelsLike)}"
                )
                views.setTextViewText(
                    R.id.weather_widget_air,
                    listOfNotNull(
                        weather.aqi?.let { "AQI $it" },
                        weather.aqiCategory.takeIf { it.isNotBlank() },
                        weather.aqiPrimary.takeIf { it.isNotBlank() }
                    ).joinToString(" · ").ifBlank { "空气质量数据暂无" }
                )
                views.setTextViewText(
                    R.id.weather_widget_time,
                    if (weather.reportTime.isNotBlank()) "实况发布于 ${weather.reportTime}" else ""
                )
            }
            val intent = Intent(context, MainActivity::class.java).putExtra(EXTRA_OPEN_WEATHER, true)
            views.setOnClickPendingIntent(
                R.id.widget_root,
                PendingIntent.getActivity(
                    context, widgetId, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            manager.updateAppWidget(widgetId, views)
        }

        const val EXTRA_OPEN_WEATHER = "open_weather"
    }
}
