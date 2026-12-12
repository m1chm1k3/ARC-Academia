@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.arc.academia.ui

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.arc.academia.data.AppData
import com.arc.academia.data.Backup
import com.arc.academia.data.Derived
import com.arc.academia.data.Reminder
import com.arc.academia.data.Store
import com.arc.academia.data.uid
import com.arc.academia.notify.NotificationHelper
import com.arc.academia.notify.Scheduler
import org.json.JSONObject
import java.time.LocalDate

@Composable
fun SettingsScreen(dv: Derived, onBack: () -> Unit, say: (String) -> Unit) {
    val ctx = LocalContext.current
    val d = dv.d
    var manageQuests by remember { mutableStateOf(false) }

    // Re-check permissions whenever the app comes back to the foreground.
    var tick by remember { mutableIntStateOf(0) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) tick++ }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    val notifOk = remember(tick) { NotificationHelper.hasPermission(ctx) }
    val exactOk = remember(tick) { Scheduler.canExact(ctx) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }

    Column(
        Modifier
            .fillMaxSize()
            .background(A.bg)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
            .statusBarsPadding()
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).bounceClick(onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.ArrowBack, "Back", tint = A.text)
            }
            Spacer(Modifier.width(6.dp))
            Text("Settings", style = MaterialTheme.typography.headlineSmall, color = A.text)
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.navigationBarsPadding()
        ) {
            item { ProfileSection(d) }
            item { AppearanceSection(d) }
            item { Box(Modifier) { RemindersSection(d, say) } }
            item {
                ArcCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Daily quests", style = MaterialTheme.typography.titleMedium, color = A.text)
                            Text(
                                "${d.quests.count { it.enabled }} active. Set short goals in minutes.",
                                style = MaterialTheme.typography.bodySmall, color = A.textDim
                            )
                        }
                        SoftButton("Edit", icon = Icons.Rounded.Tune) { manageQuests = true }
                    }
                }
            }
            item { ClaudeSection(d, say) }
            item {
                ArcCard {
                    Column {
                        Text("Reliable reminders", style = MaterialTheme.typography.titleMedium, color = A.text)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Phones from some brands stop background alarms to save battery. These shortcuts keep your reminders on time.",
                            style = MaterialTheme.typography.bodySmall, color = A.textDim
                        )
                        Spacer(Modifier.height(12.dp))
                        StatusRow("Notifications", if (notifOk) "Allowed" else "Not allowed", notifOk) {
                            if (Build.VERSION.SDK_INT >= 33 && !notifOk) permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            else openNotificationSettings(ctx)
                        }
                        StatusRow("Exact alarms", if (exactOk) "Allowed" else "Needs permission", exactOk) {
                            if (Build.VERSION.SDK_INT >= 31) {
                                try {
                                    ctx.startActivity(
                                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                } catch (e: Exception) {
                                    openAppDetails(ctx)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SoftButton("Battery", modifier = Modifier.weight(1f)) { openBattery(ctx) }
                            SoftButton("Autostart", modifier = Modifier.weight(1f)) { openAutostart(ctx) }
                        }
                        Spacer(Modifier.height(10.dp))
                        SoftButton("Send a test notification", icon = Icons.Rounded.Notifications, modifier = Modifier.fillMaxWidth()) {
                            if (notifOk) {
                                NotificationHelper.show(ctx, 4242, "ARC Academia", "Reminders are working.")
                            } else say("Allow notifications first")
                        }
                    }
                }
            }
            item { BackupSection(d, say) }
            item {
                ArcCard {
                    Column {
                        Text("About", style = MaterialTheme.typography.titleMedium, color = A.text)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "ARC Academia 1.0. Everything is stored on this phone. The ARC hub app can read your summary through content://com.arc.academia.provider/summary.",
                            style = MaterialTheme.typography.bodySmall, color = A.textDim
                        )
                    }
                }
            }
        }
    }
    if (manageQuests) QuestManagerDialog(d.quests, d.subjects, { manageQuests = false })
}

@Composable
private fun ProfileSection(d: AppData) {
    var name by remember { mutableStateOf(d.name) }
    ArcCard {
        Column {
            Text("Profile", style = MaterialTheme.typography.titleMedium, color = A.text)
            Spacer(Modifier.height(10.dp))
            ArcTextField(name, { name = it.take(24); Store.update { s -> s.copy(name = name.trim()) } }, "Your name")
        }
    }
}

@Composable
private fun AppearanceSection(d: AppData) {
    ArcCard {
        Column {
            Text("Appearance", style = MaterialTheme.typography.titleMedium, color = A.text)
            Text("Dark uses deep navy. Light uses white with soft blue.", style = MaterialTheme.typography.bodySmall, color = A.textDim)
            Spacer(Modifier.height(12.dp))
            SegTabs(listOf("Dark", "Light"), if (d.dark) 0 else 1, { i -> Store.update { it.copy(dark = i == 0) } })
        }
    }
}

@Composable
private fun RemindersSection(d: AppData, say: (String) -> Unit) {
    val ctx = LocalContext.current
    ArcCard {
        Column {
            Text("Daily reminders", style = MaterialTheme.typography.titleMedium, color = A.text)
            Text(
                "They also appear in your calendar. The streak guard only notifies you if today's streak is not secured yet.",
                style = MaterialTheme.typography.bodySmall, color = A.textDim
            )
            d.reminders.forEach { r ->
                Spacer(Modifier.height(14.dp))
                ReminderRow(r, onChange = { nr -> Store.update(reschedule = true) { s -> s.copy(reminders = s.reminders.map { if (it.id == r.id) nr else it }) } },
                    onDelete = {
                        Scheduler.cancel(ctx, "r", r.id)
                        Store.update(reschedule = true) { s -> s.copy(reminders = s.reminders.filter { it.id != r.id }) }
                    })
            }
            Spacer(Modifier.height(14.dp))
            SoftButton("Add reminder", icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth()) {
                Store.update(reschedule = true) { s -> s.copy(reminders = s.reminders + Reminder(uid(), "Study reminder", 17, 0, 127, true, Reminder.KIND_CUSTOM)) }
            }
        }
    }
}

@Composable
private fun ReminderRow(r: Reminder, onChange: (Reminder) -> Unit, onDelete: () -> Unit) {
    var pickTime by remember { mutableStateOf(false) }
    var label by remember(r.id) { mutableStateOf(r.label) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(A.surface2)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.clip(RoundedCornerShape(14.dp)).background(A.accentSoft).bounceClick { pickTime = true }.padding(horizontal = 14.dp, vertical = 8.dp)
            ) { Text(fmtHM(r.hour, r.minute), style = MaterialTheme.typography.titleMedium, color = A.primary) }
            Spacer(Modifier.weight(1f))
            ArcSwitch(r.enabled) { onChange(r.copy(enabled = it)) }
            Spacer(Modifier.width(4.dp))
            Box(Modifier.size(40.dp).clip(CircleShape).bounceClick(onClick = onDelete), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Delete, "Delete reminder", tint = A.textDim)
            }
        }
        Spacer(Modifier.height(10.dp))
        ArcTextField(label, { label = it.take(32); onChange(r.copy(label = label.trim().ifEmpty { "Reminder" })) }, "Label")
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (i in 0..6) {
                val on = r.firesOn(i)
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (on) A.primary else A.surface)
                        .border(BorderStroke(1.dp, if (on) A.primary else A.outline), CircleShape)
                        .bounceClick {
                            val nd = r.days xor (1 shl i)
                            if (nd != 0) onChange(r.copy(days = nd))
                        },
                    contentAlignment = Alignment.Center
                ) { Text(DOW_LETTERS[i], style = MaterialTheme.typography.labelMedium, color = if (on) A.onPrimary else A.textDim) }
            }
        }
    }
    if (pickTime) ArcTimePicker(r.hour * 60 + r.minute, "Reminder time", { pickTime = false }) {
        onChange(r.copy(hour = it / 60, minute = it % 60))
        pickTime = false
    }
}

@Composable
private fun StatusRow(title: String, status: String, ok: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).bounceClick(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(if (ok) A.accent else A.textDim))
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium, color = A.text, modifier = Modifier.weight(1f))
        Text(status, style = MaterialTheme.typography.labelMedium, color = if (ok) A.accent else A.textDim)
    }
}

@Composable
private fun ClaudeSection(d: AppData, say: (String) -> Unit) {
    val ctx = LocalContext.current
    val clip = LocalClipboardManager.current
    var academia by remember { mutableStateOf(d.academiaUrl) }
    var scholar by remember { mutableStateOf(d.scholarUrl) }

    @Composable
    fun linkField(label: String, value: String, onValue: (String) -> Unit) {
        Column {
            ArcTextField(value, onValue, label)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SoftButton("Paste", icon = Icons.Rounded.ContentPaste) {
                    val u = extractUrl(clip.getText()?.text ?: "")
                    if (u.isEmpty()) say("No link found in the clipboard") else onValue(u)
                }
                SoftButton("Test", icon = Icons.Rounded.OpenInNew) {
                    if (value.isBlank()) say("Paste a link first") else if (!openUrl(ctx, value)) say("That link could not be opened")
                }
            }
            if (value.isNotBlank() && !value.startsWith("http")) {
                Spacer(Modifier.height(4.dp))
                Text("The link should start with https://", style = MaterialTheme.typography.bodySmall, color = A.textDim)
            }
        }
    }

    ArcCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = A.accent)
                Spacer(Modifier.width(10.dp))
                Text("Claude projects", style = MaterialTheme.typography.titleMedium, color = A.text)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Open the project in Claude, copy its link from the address bar or Share menu, then tap Paste. After this, the buttons in the app open the project in one tap.",
                style = MaterialTheme.typography.bodySmall, color = A.textDim
            )
            Spacer(Modifier.height(14.dp))
            linkField("Claude Academia project link", academia) {
                academia = it
                Store.update { s -> s.copy(academiaUrl = extractUrl(it).ifEmpty { it.trim() }) }
            }
            Spacer(Modifier.height(16.dp))
            linkField("Claude Scholar project link", scholar) {
                scholar = it
                Store.update { s -> s.copy(scholarUrl = extractUrl(it).ifEmpty { it.trim() }) }
            }
        }
    }
}

@Composable
private fun BackupSection(d: AppData, say: (String) -> Unit) {
    val ctx = LocalContext.current
    var askPassOut by remember { mutableStateOf(false) }
    var pendingBytes by remember { mutableStateOf<ByteArray?>(null) }
    var pendingIn by remember { mutableStateOf<ByteArray?>(null) }
    var askPassIn by remember { mutableStateOf(false) }
    var confirmRestore by remember { mutableStateOf<AppData?>(null) }

    val createLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val bytes = pendingBytes
        if (uri != null && bytes != null) {
            try {
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                say("Backup saved")
            } catch (e: Exception) {
                say("Could not save the backup")
            }
        }
        pendingBytes = null
    }
    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val bytes = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes == null) {
                    say("Could not read that file")
                } else {
                    pendingIn = bytes
                    if (Backup.isEncrypted(bytes)) askPassIn = true else tryRestore(bytes, "", say) { confirmRestore = it }
                }
            } catch (e: Exception) {
                say("Could not read that file")
            }
        }
    }

    ArcCard {
        Column {
            Text("Backup and restore", style = MaterialTheme.typography.titleMedium, color = A.text)
            Spacer(Modifier.height(4.dp))
            Text(
                "Save a backup file to Google Drive or anywhere you like. Add a password to encrypt it. On a new phone, choose Restore and pick the file.",
                style = MaterialTheme.typography.bodySmall, color = A.textDim
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton("Back up", modifier = Modifier.weight(1f)) { askPassOut = true }
                SoftButton("Restore", modifier = Modifier.weight(1f)) { openLauncher.launch(arrayOf("*/*")) }
            }
        }
    }

    if (askPassOut) PasswordDialog("Encrypt backup", "Password (leave empty for none)", "Back up", { askPassOut = false }) { pw ->
        askPassOut = false
        pendingBytes = Backup.encode(Store.data.value.toJson().toString(), pw)
        createLauncher.launch("ARC-Academia-backup-${LocalDate.now()}.arcbak")
    }
    if (askPassIn) PasswordDialog("Backup password", "Password", "Restore", { askPassIn = false; pendingIn = null }) { pw ->
        askPassIn = false
        val b = pendingIn
        if (b != null) tryRestore(b, pw, say) { confirmRestore = it }
    }
    confirmRestore?.let { nd ->
        ArcDialog(
            title = "Replace current data?",
            onDismiss = { confirmRestore = null },
            confirmText = "Restore",
            onConfirm = {
                Store.replaceAll(nd)
                confirmRestore = null
                say("Backup restored")
            }
        ) {
            Text(
                "This backup has ${nd.sessions.size} sessions, ${nd.words.size} words and ${nd.reminders.size} reminders. Your current data on this phone will be replaced.",
                color = A.textDim
            )
        }
    }
}

private fun tryRestore(bytes: ByteArray, pw: String, say: (String) -> Unit, onParsed: (AppData) -> Unit) {
    val txt = Backup.decode(bytes, pw)
    if (txt == null) {
        say("Wrong password or damaged file")
        return
    }
    try {
        onParsed(AppData.fromJson(JSONObject(txt)))
    } catch (e: Exception) {
        say("This file is not an ARC Academia backup")
    }
}

@Composable
private fun PasswordDialog(title: String, label: String, confirm: String, onDismiss: () -> Unit, onOk: (String) -> Unit) {
    var pw by remember { mutableStateOf("") }
    ArcDialog(title = title, onDismiss = onDismiss, confirmText = confirm, onConfirm = { onOk(pw) }) {
        ArcTextField(
            pw, { pw = it }, label,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        Spacer(Modifier.height(8.dp))
        Text("Keep this password safe. Without it an encrypted backup cannot be opened.", style = MaterialTheme.typography.bodySmall, color = A.textDim)
    }
}

private fun openAppDetails(ctx: Context) {
    try {
        ctx.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) {
    }
}

private fun openNotificationSettings(ctx: Context) {
    try {
        ctx.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (e: Exception) {
        openAppDetails(ctx)
    }
}

private fun openBattery(ctx: Context) {
    try {
        ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATIONS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        openAppDetails(ctx)
    }
}

private fun openAutostart(ctx: Context) {
    try {
        val i = Intent().setComponent(
            ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
    } catch (e: Exception) {
        openAppDetails(ctx)
    }
}
