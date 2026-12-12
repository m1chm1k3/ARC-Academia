package com.arc.academia.data

import android.content.Context
import com.arc.academia.notify.Scheduler
import com.arc.academia.widget.StudyWidgetProvider
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors

/** Single source of truth. Local JSON file, saved atomically on a background thread. */
object Store {
    private val _data = MutableStateFlow(AppData())
    val data: StateFlow<AppData> = _data.asStateFlow()

    private val _unlocked = MutableSharedFlow<List<String>>(extraBufferCapacity = 8)
    val unlockedEvents: SharedFlow<List<String>> = _unlocked.asSharedFlow()

    private var appCtx: Context? = null
    private var loaded = false
    private val lock = Any()
    private val io = Executors.newSingleThreadExecutor()

    private fun file(ctx: Context) = File(ctx.filesDir, "arc_academia.json")

    fun init(context: Context) {
        if (loaded) return
        synchronized(lock) {
            if (loaded) return
            val ctx = context.applicationContext
            appCtx = ctx
            val f = file(ctx)
            var d: AppData? = null
            for (candidate in listOf(f, File(f.path + ".bak"))) {
                if (d != null) break
                try {
                    if (candidate.exists()) d = AppData.fromJson(JSONObject(candidate.readText()))
                } catch (_: Throwable) {
                }
            }
            val start = d ?: AppData()
            // Make sure achievements already earned never pop up again after a restart.
            val earned = Achievements.earned(Derived(start, today()))
            _data.value = start.copy(unlocked = start.unlocked + earned)
            loaded = true
        }
    }

    private fun save(ctx: Context, d: AppData) {
        try {
            val f = file(ctx)
            val tmp = File(f.path + ".tmp")
            tmp.writeText(d.toJson().toString())
            if (f.exists()) f.copyTo(File(f.path + ".bak"), overwrite = true)
            if (!tmp.renameTo(f)) {
                f.writeText(d.toJson().toString())
                tmp.delete()
            }
        } catch (_: Throwable) {
        }
    }

    fun update(reschedule: Boolean = false, silent: Boolean = false, block: (AppData) -> AppData) {
        val ctx = appCtx ?: return
        val result = synchronized(lock) {
            var nd = block(_data.value)
            val fresh = Achievements.earned(Derived(nd, today())) - nd.unlocked
            if (fresh.isNotEmpty()) nd = nd.copy(unlocked = nd.unlocked + fresh)
            _data.value = nd
            Pair(nd, if (silent) emptyList() else fresh.toList())
        }
        val nd = result.first
        io.execute {
            save(ctx, nd)
            StudyWidgetProvider.refresh(ctx)
            if (reschedule) Scheduler.syncAll(ctx, nd)
        }
        if (result.second.isNotEmpty()) _unlocked.tryEmit(result.second)
    }

    /** Used by restore: replaces everything without celebrating old achievements. */
    fun replaceAll(newData: AppData) {
        update(reschedule = true, silent = true) {
            val earned = Achievements.earned(Derived(newData, today()))
            newData.copy(unlocked = newData.unlocked + earned)
        }
    }
}
