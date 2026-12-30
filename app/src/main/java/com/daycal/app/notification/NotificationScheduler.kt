package com.daycal.app.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object NotificationScheduler {
    private const val UNIQUE_NAME = "daycal_notification_check"
    private const val WEATHER_UNIQUE_NAME = "daycal_weather_watch"

    /** 15 分钟检查提醒与常驻通知；3 小时自动请求天气并检测显著变化。 */
    fun schedule(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.enqueueUniquePeriodicWork(
            UNIQUE_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<NotificationWorker>(15, TimeUnit.MINUTES).build()
        )
        workManager.enqueueUniquePeriodicWork(
            WEATHER_UNIQUE_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<WeatherWatchWorker>(3, TimeUnit.HOURS).build()
        )
    }
}
