package com.arc.academia.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.arc.academia.data.Store

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Store.init(context)
        NotificationHelper.ensureChannel(context)
        Scheduler.syncAll(context, Store.data.value)
    }
}
