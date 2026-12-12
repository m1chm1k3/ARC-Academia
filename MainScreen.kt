@file:OptIn(ExperimentalMaterial3Api::class)

package com.arc.academia.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arc.academia.LaunchState
import com.arc.academia.data.Derived
import com.arc.academia.data.Store
import com.arc.academia.data.today
import com.arc.academia.notify.NotificationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class NavItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun MainScreen() {
    val ctx = LocalContext.current
    val data by Store.data.collectAsStateWithLifecycle()
    val todayState by produceState(initialValue = today()) {
        while (true) {
            delay(30_000)
            value = today()
        }
    }
    val dv = remember(data, todayState) { Derived(data, todayState) }

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var logReq by remember { mutableStateOf<LogRequest?>(null) }
    var unlocked by remember { mutableStateOf<List<String>>(emptyList()) }
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val say: (String) -> Unit = { m ->
        scope.launch {
            snack.currentSnackbarData?.dismiss()
            snack.showSnackbar(m)
        }
    }

    // Notification permission, asked once.
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && !NotificationHelper.hasPermission(ctx) && !Store.data.value.askedNotif) {
            delay(600)
            Store.update { it.copy(askedNotif = true) }
            permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Notification action "Log session".
    val pending = LaunchState.pendingOpen
    LaunchedEffect(pending) {
        if (pending == "log") {
            logReq = LogRequest()
            LaunchState.pendingOpen = null
        }
    }

    // Achievement celebrations.
    LaunchedEffect(Unit) {
        Store.unlockedEvents.collect { unlocked = it }
    }

    fun openClaude(academia: Boolean) {
        val url = if (academia) data.academiaUrl else data.scholarUrl
        val name = if (academia) "Claude Academia" else "Claude Scholar"
        if (url.isBlank()) {
            openUrl(ctx, CLAUDE_PROJECTS_URL)
            scope.launch {
                snack.currentSnackbarData?.dismiss()
                val r = snack.showSnackbar("Add your $name project link once and it opens in one tap.", actionLabel = "Set link")
                if (r == SnackbarResult.ActionPerformed) showSettings = true
            }
        } else if (!openUrl(ctx, url)) {
            say("Could not open the link. Check it in Settings.")
        }
    }

    val items = listOf(
        NavItem("Home", Icons.Rounded.Home),
        NavItem("Calendar", Icons.Rounded.CalendarMonth),
        NavItem("English", Icons.Rounded.Translate),
        NavItem("Progress", Icons.Rounded.BarChart),
        NavItem("Scholar", Icons.Rounded.School)
    )

    BackHandler(enabled = showSettings) { showSettings = false }
    BackHandler(enabled = !showSettings && tab != 0) { tab = 0 }

    Box(Modifier.fillMaxSize().background(A.bg)) {
        Scaffold(
            containerColor = A.bg,
            snackbarHost = { SnackbarHost(snack) },
            topBar = {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GradCap(Modifier.size(30.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("ARC Academia", style = MaterialTheme.typography.titleLarge, color = A.text, modifier = Modifier.weight(1f))
                    TopIcon(Icons.Rounded.AutoAwesome) { openClaude(true) }
                    TopIcon(Icons.Rounded.Settings) { showSettings = true }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = A.surface, tonalElevation = 0.dp) {
                    items.forEachIndexed { i, it ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Icon(it.icon, it.label) },
                            label = { Text(it.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = A.text,
                                selectedTextColor = A.text,
                                unselectedIconColor = A.textDim,
                                unselectedTextColor = A.textDim,
                                indicatorColor = A.accentSoft
                            )
                        )
                    }
                }
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = tab in 0..3 && !showSettings,
                    enter = scaleIn(tween(250)) + fadeIn(tween(250)),
                    exit = scaleOut(tween(150)) + fadeOut(tween(150))
                ) {
                    FloatingActionButton(
                        onClick = { logReq = LogRequest(subject = if (tab == 2) "English" else null) },
                        containerColor = A.primary,
                        contentColor = A.onPrimary,
                        shape = RoundedCornerShape(20.dp)
                    ) { Icon(Icons.Rounded.Add, "Log study session") }
                }
            }
        ) { inner ->
            Box(Modifier.fillMaxSize().padding(inner)) {
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (fadeIn(tween(260)) + slideInHorizontally(tween(300)) { dir * it / 10 }) togetherWith
                            (fadeOut(tween(140)) + slideOutHorizontally(tween(200)) { -dir * it / 12 })
                    },
                    label = "tabs"
                ) { t ->
                    when (t) {
                        0 -> HomeScreen(dv, { logReq = it }, { openClaude(true) }, { showSettings = true }, say)
                        1 -> CalendarScreen(dv, { logReq = it }, say)
                        2 -> EnglishScreen(dv, { logReq = it }, say)
                        3 -> ProgressScreen(dv, { logReq = it }, say)
                        else -> ScholarScreen(dv, { openClaude(false) }, say)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showSettings,
            enter = slideInHorizontally(tween(320)) { it } + fadeIn(tween(320)),
            exit = slideOutHorizontally(tween(260)) { it } + fadeOut(tween(260))
        ) {
            SettingsScreen(dv, { showSettings = false }, say)
        }
    }

    logReq?.let { r ->
        LogDialog(req = r, data = data, onDismiss = { logReq = null }, onDone = { m ->
            logReq = null
            say(m)
        })
    }
    if (unlocked.isNotEmpty()) AchievementDialog(unlocked) { unlocked = emptyList() }
}

@Composable
private fun TopIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(CircleShape).bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = A.text, modifier = Modifier.size(24.dp)) }
}
