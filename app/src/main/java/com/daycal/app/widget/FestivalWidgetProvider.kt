package com.daycal.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.daycal.app.MainActivity
import com.daycal.app.R
import com.daycal.app.data.FestivalData

/** 桌面小组件：显示最近一个内置节日还有多少天。 */
class FestivalWidgetProvider : BaseWidgetProvider() {

    override val providerClass: Class<out AppWidgetProvider> = FestivalWidgetProvider::class.java

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    companion object {
        const val EXTRA_OPEN_FESTIVAL = "open_festival"

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_festival)
            val next = FestivalData.upcoming().firstOrNull()
            if (next == null) {
                views.setTextViewText(R.id.festival_widget_emoji, "🎊")
                views.setTextViewText(R.id.festival_widget_name, "暂无节日数据")
                views.setTextViewText(R.id.festival_widget_date, "")
                views.setTextViewText(R.id.festival_widget_days, "--")
                views.setTextViewText(R.id.festival_widget_hint, "点击打开节日页")
            } else {
                views.setTextViewText(R.id.festival_widget_emoji, next.festival.emoji)
                views.setTextViewText(R.id.festival_widget_name, next.festival.name)
                views.setTextViewText(
                    R.id.festival_widget_date,
                    "${next.date.year}年${next.date.monthValue}月${next.date.dayOfMonth}日 · ${next.festival.category.label}"
                )
                views.setTextViewText(R.id.festival_widget_days, next.daysLeft.toString())
                views.setTextViewText(
                    R.id.festival_widget_hint,
                    if (next.daysLeft == 0L) "就是今天 · 点击查看全部节日"
                    else "点击查看全部 ${FestivalData.all.size} 个节日"
                )
            }
            val intent = Intent(context, MainActivity::class.java).putExtra(EXTRA_OPEN_FESTIVAL, true)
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
