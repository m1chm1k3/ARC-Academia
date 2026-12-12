package com.arc.academia.data

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

/**
 * Read-only summary so the ARC hub app can show Academia stats.
 * content://com.arc.academia.provider/summary
 */
class SummaryProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor {
        val ctx = context
        if (ctx != null) Store.init(ctx)
        val dv = Derived(Store.data.value, today())
        val t = dv.today
        val quests = dv.d.quests.filter { it.enabled }
        val cols = arrayOf(
            "app", "today_minutes", "streak", "longest_streak", "week_minutes",
            "total_minutes", "sessions", "quests_done", "quests_total"
        )
        val c = MatrixCursor(cols)
        c.addRow(
            arrayOf<Any>(
                "ARC Academia", dv.minutesOn(t), dv.currentStreak, dv.longestStreak,
                dv.minutesInRange(t - 6, t), dv.totalMin, dv.d.sessions.size,
                quests.count { dv.questDone(t, it) }, quests.size
            )
        )
        return c
    }

    override fun getType(uri: Uri): String = "vnd.android.cursor.item/vnd.com.arc.academia.summary"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
