package com.arc.academia.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.arc.academia.MainActivity
import com.arc.academia.R
import com.arc.academia.data.Derived
import com.arc.academia.data.Store
import com.arc.academia.data.today

class StudyWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        Store.init(context)
        for (id in appWidgetIds) appWidgetManager.updateAppWidget(id, build(context))
    }

    companion object {
        fun build(ctx: Context): RemoteViews {
            val d = Store.data.value
            val dv = Derived(d, today())
            val goal = d.quests.firstOrNull { it.enabled && it.subject.isBlank() }?.minutes
                ?: d.quests.firstOrNull { it.enabled }?.minutes ?: 30
            val mins = dv.minutesOn(dv.today)
            val v = RemoteViews(ctx.packageName, R.layout.widget_study)
            v.setTextViewText(R.id.widget_streak, dv.currentStreak.toString())
            v.setTextViewText(R.id.widget_best, "Best ${dv.longestStreak}")
            v.setTextViewText(R.id.widget_today, "Today $mins / $goal min")
            v.setProgressBar(R.id.widget_progress, 100, (mins * 100 / goal.coerceAtLeast(1)).coerceIn(0, 100), false)
            val open = PendingIntent.getActivity(
                ctx, 77, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            v.setOnClickPendingIntent(R.id.widget_root, open)
            return v
        }

        fun refresh(ctx: Context) {
            try {
                val mgr = AppWidgetManager.getInstance(ctx)
                val ids = mgr.getAppWidgetIds(ComponentName(ctx, StudyWidgetProvider::class.java))
                if (ids.isEmpty()) return
                val v = build(ctx)
                for (id in ids) mgr.updateAppWidget(id, v)
            } catch (_: Throwable) {
            }
        }
    }
}
