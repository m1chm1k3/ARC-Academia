package com.arc.academia.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.arc.academia.data.Store

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Store.init(context)
        val type = intent.getStringExtra(Scheduler.EXTRA_TYPE) ?: return
        val id = intent.getStringExtra(Scheduler.EXTRA_ID) ?: return
        val d = Store.data.value
        when (type) {
            "r" -> {
                val r = d.reminders.firstOrNull { it.id == id } ?: return
                if (r.enabled) {
                    NotificationHelper.showReminder(context, r, d)
                    Scheduler.scheduleReminder(context, r)
                }
            }
            "p" -> {
                val p = d.planned.firstOrNull { it.id == id } ?: return
                if (!p.done && p.notify) NotificationHelper.showPlanned(context, p)
            }
        }
    }
}
