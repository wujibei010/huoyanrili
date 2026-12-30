package com.daycal.app.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.daycal.app.data.AppSettings
import com.daycal.app.data.WeatherApi
import com.daycal.app.data.WeatherCache
import com.daycal.app.widget.WidgetRefresher

/**
 * 每 3 小时自动请求一次当日实况，与上次缓存对比；
 * 变化较大时发通知，并顺带刷新天气小组件与常驻通知。
 * 网络失败时直接结束本次检查，等待下一个周期，不做重试风暴。
 */
class WeatherWatchWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val settings = AppSettings.get(applicationContext)
        if (!settings.current.weatherChangeNotification) return Result.success()
        if (!NotificationHelper.canNotify(applicationContext)) return Result.success()

        return try {
            val raw = WeatherApi.currentRaw(settings.current.weatherCity)
            val latest = WeatherApi.parseCurrent(raw)
            val previous = WeatherCache.read(applicationContext)
            val changes = WeatherChangeDetector.detect(
                previous, latest, settings.current.weatherChangeThreshold
            )
            if (changes.isNotEmpty()) {
                NotificationHelper.notifyWeatherChange(applicationContext, latest, changes)
            }
            WeatherCache.save(applicationContext, raw)
            WidgetRefresher.refresh(applicationContext)
            Result.success()
        } catch (ignored: Exception) {
            Result.success()
        }
    }
}
