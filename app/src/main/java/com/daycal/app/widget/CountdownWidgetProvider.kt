package com.daycal.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.daycal.app.MainActivity
import com.daycal.app.R
import com.daycal.app.data.EventRepository
import com.daycal.app.util.CalendarUtils
import com.daycal.app.util.CountdownCalculator
import kotlin.math.abs

/** 桌面小组件：显示置顶（或最近）倒数的剩余天数与目标日期。 */
class CountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == ACTION_REFRESH ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_BOOT_COMPLETED
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, CountdownWidgetProvider::class.java))
            onUpdate(context, manager, ids)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.daycal.app.action.WIDGET_REFRESH"

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_countdown)
            val event = EventRepository.get(context).pickHero()

            if (event == null) {
                views.setTextViewText(R.id.widget_event_title, context.getString(R.string.widget_empty_title))
                views.setTextViewText(R.id.widget_days, "—")
                views.setTextViewText(R.id.widget_unit, "")
                views.setTextViewText(R.id.widget_target_date, context.getString(R.string.widget_empty_hint))
                views.setTextViewText(R.id.widget_tap_hint, context.getString(R.string.widget_tap_hint))
            } else {
                val snapshot = CountdownCalculator.snapshot(event)
                val targetDate = CalendarUtils.toLocalDate(event.targetMillis)
                views.setTextViewText(R.id.widget_event_title, "${event.emoji}  ${event.title}")
                views.setTextViewText(R.id.widget_days, abs(snapshot.days).toString())
                views.setTextViewText(
                    R.id.widget_unit,
                    when {
                        snapshot.isToday -> context.getString(R.string.widget_today)
                        snapshot.isPast -> "${context.getString(R.string.widget_past_prefix)} ${context.getString(R.string.widget_unit_days)}"
                        else -> context.getString(R.string.widget_unit_days)
                    }
                )
                views.setTextViewText(
                    R.id.widget_target_date,
                    "${CalendarUtils.formatFullDate(targetDate)} · ${CalendarUtils.weekdayCn(targetDate)}"
                )
                views.setTextViewText(
                    R.id.widget_tap_hint,
                    if (snapshot.isPast) context.getString(R.string.widget_past_prefix)
                    else context.getString(R.string.widget_tap_hint)
                )
                views.setViewVisibility(R.id.widget_badge, View.VISIBLE)
            }

            val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                ?: Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                widgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            manager.updateAppWidget(widgetId, views)
        }
    }
}
