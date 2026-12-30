package com.daycal.app.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/** 周期性检查到期提醒并刷新常驻通知。 */
class NotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        NotificationHelper.refreshAll(applicationContext)
        return Result.success()
    }
}
