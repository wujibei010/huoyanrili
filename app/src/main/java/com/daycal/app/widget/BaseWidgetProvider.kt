package com.daycal.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent

/** 统一处理小组件刷新广播的基类。 */
abstract class BaseWidgetProvider : AppWidgetProvider() {

    abstract val providerClass: Class<out AppWidgetProvider>

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (!isRefreshAction(intent.action)) return
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, providerClass))
        onUpdate(context, manager, ids)
    }

    companion object {
        fun isRefreshAction(action: String?): Boolean = action == CountdownWidgetProvider.ACTION_REFRESH ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_BOOT_COMPLETED
    }
}
