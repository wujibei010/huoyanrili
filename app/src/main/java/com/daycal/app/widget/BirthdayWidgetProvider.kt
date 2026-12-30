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
import com.daycal.app.util.BirthdayUtils

/** 桌面小组件：显示距离下次生日还有多少天。 */
class BirthdayWidgetProvider : BaseWidgetProvider() {

    override val providerClass: Class<out AppWidgetProvider> = BirthdayWidgetProvider::class.java

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    companion object {
        const val EXTRA_OPEN_SETTINGS = "open_settings"

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_birthday)
            val birthday = AppSettings.get(context).current.birthday
            val days = BirthdayUtils.daysUntilNext(birthday)
            if (birthday.isEmpty() || days == null) {
                views.setTextViewText(R.id.birthday_widget_days, "--")
                views.setTextViewText(R.id.birthday_widget_date, "还没有设置生日")
                views.setTextViewText(R.id.birthday_widget_hint, "点击去设置里填写生日")
            } else {
                views.setTextViewText(R.id.birthday_widget_days, days.toString())
                views.setTextViewText(R.id.birthday_widget_date, "我的生日 · ${BirthdayUtils.label(birthday)}")
                views.setTextViewText(
                    R.id.birthday_widget_hint,
                    if (days == 0L) "🎉 生日快乐，今天是你特别的日子"
                    else "距离下次生日还有 $days 天"
                )
            }
            val intent = Intent(context, MainActivity::class.java).putExtra(EXTRA_OPEN_SETTINGS, true)
            views.setOnClickPendingIntent(
                R.id.widget_root,
                PendingIntent.getActivity(
                    context, widgetId, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            manager.updateAppWidget(widgetId, views)
        }
    }
}
