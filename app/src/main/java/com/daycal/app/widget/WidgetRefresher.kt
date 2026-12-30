package com.daycal.app.widget

import android.content.Context
import android.content.Intent
import com.daycal.app.notification.NotificationHelper

/** 应用内数据变更后主动刷新所有桌面小组件与通知栏卡片。 */
object WidgetRefresher {
    fun refresh(context: Context) {
        val intent = Intent(CountdownWidgetProvider.ACTION_REFRESH).setPackage(context.packageName)
        context.sendBroadcast(intent)
        NotificationHelper.refreshAll(context)
    }
}
