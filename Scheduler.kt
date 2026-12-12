package com.arc.academia.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.arc.academia.data.AppData
import com.arc.academia.data.Reminder
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

object Scheduler {
    const val EXTRA_TYPE = "type"
    const val EXTRA_ID = "id"

    private fun pending(ctx: Context, type: String, id: String, create: Boolean): PendingIntent? {
        val i = Intent(ctx, AlarmReceiver::class.java)
            .setData(Uri.parse("arcalarm://k/$type/$id"))
            .putExtra(EXTRA_TYPE, type)
            .putExtra(EXTRA_ID, id)
        val flags = PendingIntent.FLAG_IMMUTABLE or
            (if (create) PendingIntent.FLAG_UPDATE_CURRENT else PendingIntent.FLAG_NO_CREATE)
        return PendingIntent.getBroadcast(ctx, "$type:$id".hashCode(), i, flags)
    }

    private fun am(ctx: Context): AlarmManager = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun cancel(ctx: Context, type: String, id: String) {
        val pi = pending(ctx, type, id, false) ?: return
        am(ctx).cancel(pi)
        pi.cancel()
    }

    private fun setAt(ctx: Context, millis: Long, pi: PendingIntent) {
        val a = am(ctx)
        try {
            if (Build.VERSION.SDK_INT >= 31 && !a.canScheduleExactAlarms()) {
                a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
            } else {
                a.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
            }
        } catch (e: SecurityException) {
            a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        }
    }

    fun nextReminderTime(r: Reminder, now: ZonedDateTime = ZonedDateTime.now()): Long? {
        if (!r.enabled || (r.days and 127) == 0) return null
        for (offset in 0..7) {
            val date = now.toLocalDate().plusDays(offset.toLong())
            val dow = date.dayOfWeek.value - 1
            if (!r.firesOn(dow)) continue
            val at = ZonedDateTime.of(date, LocalTime.of(r.hour, r.minute), now.zone)
            if (at.isAfter(now.plusSeconds(1))) return at.toInstant().toEpochMilli()
        }
        return null
    }

    fun scheduleReminder(ctx: Context, r: Reminder) {
        val next = nextReminderTime(r)
        if (next == null) {
            cancel(ctx, "r", r.id)
            return
        }
        val pi = pending(ctx, "r", r.id, true) ?: return
        setAt(ctx, next, pi)
    }

    fun schedulePlanned(ctx: Context, p: com.arc.academia.data.PlannedSession) {
        val at = ZonedDateTime.of(
            java.time.LocalDate.ofEpochDay(p.epochDay),
            LocalTime.of((p.startMin / 60) % 24, p.startMin % 60),
            ZoneId.systemDefault()
        ).toInstant().toEpochMilli()
        if (!p.notify || p.done || at <= System.currentTimeMillis()) {
            cancel(ctx, "p", p.id)
            return
        }
        val pi = pending(ctx, "p", p.id, true) ?: return
        setAt(ctx, at, pi)
    }

    /** Re-arms every alarm from scratch. Safe to call any time. */
    fun syncAll(ctx: Context, d: AppData) {
        d.reminders.forEach { scheduleReminder(ctx, it) }
        d.planned.forEach { schedulePlanned(ctx, it) }
    }

    fun canExact(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 31 || am(ctx).canScheduleExactAlarms()
}
