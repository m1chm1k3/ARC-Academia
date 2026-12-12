package com.arc.academia.notify

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.arc.academia.MainActivity
import com.arc.academia.R
import com.arc.academia.data.AppData
import com.arc.academia.data.Derived
import com.arc.academia.data.PlannedSession
import com.arc.academia.data.Reminder
import com.arc.academia.data.today

object NotificationHelper {
    const val CHANNEL_ID = "arc_academia_reminders"

    private val studyLines = listOf(
        "A short session now keeps your streak alive.",
        "Open a book for just a few minutes. Momentum does the rest.",
        "Small steps every day beat big pushes once a week.",
        "Your future self will thank you for this session."
    )
    private val englishLines = listOf(
        "Ten minutes of English today moves you closer to your goal.",
        "Watch, read or write something in English right now.",
        "Learn one new word today and add it to your word bank."
    )

    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return
        val ch = NotificationChannel(CHANNEL_ID, "Study reminders", NotificationManager.IMPORTANCE_HIGH)
        ch.description = "Daily study, English and streak reminders"
        ch.enableVibration(true)
        nm.createNotificationChannel(ch)
    }

    fun hasPermission(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun openApp(ctx: Context, code: Int, open: String?): PendingIntent {
        val i = Intent(ctx, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        if (open != null) i.putExtra(MainActivity.EXTRA_OPEN, open)
        return PendingIntent.getActivity(ctx, code, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    @SuppressLint("MissingPermission")
    fun show(ctx: Context, notifId: Int, title: String, body: String) {
        if (!hasPermission(ctx)) return
        ensureChannel(ctx)
        val n = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_arc)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setColor(0xFF5AA7FF.toInt())
            .setContentIntent(openApp(ctx, notifId, null))
            .addAction(0, "Log session", openApp(ctx, notifId + 1, "log"))
            .build()
        try {
            NotificationManagerCompat.from(ctx).notify(notifId, n)
        } catch (_: SecurityException) {
        }
    }

    fun showReminder(ctx: Context, r: Reminder, d: AppData) {
        val id = ("r:" + r.id).hashCode() and 0x7fffffff
        when (r.kind) {
            Reminder.KIND_GUARD -> {
                val dv = Derived(d, today())
                if (dv.qualifying.contains(dv.today)) return
                val body = if (dv.currentStreak > 0)
                    "Your ${dv.currentStreak}-day streak ends tonight. Log a short session to keep it."
                else "Study a few minutes today to start a new streak."
                show(ctx, id, r.label, body)
            }
            Reminder.KIND_ENGLISH -> show(ctx, id, r.label, englishLines.random())
            Reminder.KIND_STUDY -> show(ctx, id, r.label, studyLines.random())
            else -> show(ctx, id, r.label, "Time for your scheduled study.")
        }
    }

    fun showPlanned(ctx: Context, p: PlannedSession) {
        val id = ("p:" + p.id).hashCode() and 0x7fffffff
        val extra = if (p.focus.isBlank()) "" else " - ${p.focus}"
        show(ctx, id, "Planned session: ${p.subject}", "${p.durationMin} min$extra. Ready when you are.")
    }
}
