package com.arc.academia

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arc.academia.data.Store
import com.arc.academia.notify.NotificationHelper
import com.arc.academia.notify.Scheduler
import com.arc.academia.ui.ArcTheme
import com.arc.academia.ui.MainScreen
import com.arc.academia.ui.SplashScreen

object LaunchState {
    /** Set by notification actions; consumed by MainScreen. */
    var pendingOpen by mutableStateOf<String?>(null)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Store.init(applicationContext)
        NotificationHelper.ensureChannel(this)
        Scheduler.syncAll(applicationContext, Store.data.value)
        handleIntent(intent)

        setContent {
            val data by Store.data.collectAsStateWithLifecycle()
            ArcTheme(dark = data.dark) {
                Root()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(i: Intent?) {
        val open = i?.getStringExtra(EXTRA_OPEN)
        if (open != null) LaunchState.pendingOpen = open
    }

    companion object {
        const val EXTRA_OPEN = "open"
    }
}

@Composable
private fun Root() {
    var splashDone by rememberSaveable { mutableStateOf(false) }
    Crossfade(targetState = splashDone, animationSpec = tween(500), label = "root") { done ->
        if (done) MainScreen() else SplashScreen { splashDone = true }
    }
}
