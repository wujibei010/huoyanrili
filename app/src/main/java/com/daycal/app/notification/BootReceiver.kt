package com.daycal.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.daycal.app.widget.WidgetRefresher

/** 开机后重排周期任务、恢复常驻通知并刷新桌面小组件。 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_LOCKED_BOOT_COMPLETED &&
            intent.action != "android.intent.action.QUICKBOOT_POWERON"
        ) return
        NotificationScheduler.schedule(context)
        NotificationHelper.refreshAll(context)
        WidgetRefresher.refresh(context)
    }
}
