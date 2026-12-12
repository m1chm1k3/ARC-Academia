@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.arc.academia.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.arc.academia.data.Derived
import com.arc.academia.data.Quest
import com.arc.academia.data.Store
import com.arc.academia.data.uid
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun HomeScreen(
    dv: Derived,
    onLog: (LogRequest) -> Unit,
    onClaude: () -> Unit,
    onSettings: () -> Unit,
    say: (String) -> Unit
) {
    val d = dv.d
    val t = dv.today
    var manage by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(Modifier.staggerIn(0)) {
                val nm = d.name.trim()
                Text(
                    if (nm.isEmpty()) greeting() else "${greeting()}, $nm",
                    style = MaterialTheme.typography.headlineMedium, color = A.text
                )
                Text(fmtDate(t), style = MaterialTheme.typography.bodyMedium, color = A.textDim)
            }
        }
        item { Box(Modifier.staggerIn(1)) { StreakCard(dv) } }
        item { Box(Modifier.staggerIn(2)) { QuestsCard(dv, { manage = true }, say) } }
        item { Box(Modifier.staggerIn(3)) { TimerCard(dv, onLog, say) } }
        item { Box(Modifier.staggerIn(4)) { TodayCard(dv, onLog) } }
        if (d.academiaUrl.isBlank() || d.scholarUrl.isBlank()) {
            item {
                Box(Modifier.staggerIn(5)) {
                    ArcCard(onClick = onSettings) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = A.accent, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Connect your Claude projects", style = MaterialTheme.typography.titleSmall, color = A.text)
                                Text(
                                    "Paste the Claude Academia and Claude Scholar links once. After that, one tap opens them.",
                                    style = MaterialTheme.typography.bodySmall, color = A.textDim
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            Box(Modifier.staggerIn(6)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(A.accentSoft, A.surface)))
                        .border(BorderStroke(1.dp, A.outline), RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Text("Claude Academia", style = MaterialTheme.typography.titleLarge, color = A.text)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Homework, explanations, test prep, and help for your sibling. One tap opens your academic project in Claude.",
                        style = MaterialTheme.typography.bodyMedium, color = A.textDim
                    )
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton("Open Claude Academia", icon = Icons.Rounded.AutoAwesome, onClick = onClaude)
                }
            }
        }
    }

    if (manage) QuestManagerDialog(dv.d.quests, dv.d.subjects, { manage = false })
}

@Composable
private fun StreakCard(dv: Derived) {
    val t = dv.today
    val dowToday = LocalDate.ofEpochDay(t).dayOfWeek.value - 1
    val monday = t - dowToday
    val inf = rememberInfiniteTransition(label = "flame")
    val pulse by inf.animateFloat(0.92f, 1.1f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "pulse")
    val active = dv.qualifying.contains(t)
    ArcCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(58.dp).clip(CircleShape).background(A.accentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.LocalFireDepartment, null,
                        tint = if (active) A.primary else A.textDim,
                        modifier = Modifier.size(32.dp).graphicsLayer {
                            if (active) {
                                scaleX = pulse; scaleY = pulse
                            }
                        }
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        AnimatedCount(dv.currentStreak, MaterialTheme.typography.displaySmall, A.text)
                        Spacer(Modifier.width(8.dp))
                        Text("day streak", style = MaterialTheme.typography.titleMedium, color = A.textDim, modifier = Modifier.padding(bottom = 7.dp))
                    }
                    Text(
                        if (active) "Today is secured. Keep it going."
                        else if (dv.currentStreak > 0) "Complete a quest today to extend it."
                        else "Complete a quest today to start a streak.",
                        style = MaterialTheme.typography.bodySmall, color = A.textDim
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Best", style = MaterialTheme.typography.labelSmall, color = A.textDim)
                    Text("${dv.longestStreak}", style = MaterialTheme.typography.titleLarge, color = A.primary)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                for (i in 0..6) {
                    val day = monday + i
                    val done = dv.qualifying.contains(day)
                    val isToday = day == t
                    val future = day > t
                    val bg by animateColorAsState(if (done) A.primary else A.surface2, tween(400), label = "wd")
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(DOW_LETTERS[i], style = MaterialTheme.typography.labelSmall, color = A.textDim)
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(bg)
                                .then(if (isToday) Modifier.border(2.dp, A.accent, CircleShape) else Modifier),
                            contentAlignment = Alignment.Center
                        ) {
                            if (done) Icon(Icons.Rounded.Check, null, tint = A.onPrimary, modifier = Modifier.size(18.dp))
                            else Text(
                                LocalDate.ofEpochDay(day).dayOfMonth.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (future) A.textDim.copy(alpha = 0.5f) else A.textDim
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestsCard(dv: Derived, onManage: () -> Unit, say: (String) -> Unit) {
    val quests = dv.d.quests.filter { it.enabled }
    val t = dv.today
    val doneCount = quests.count { dv.questDone(t, it) }
    ArcCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Daily quests", style = MaterialTheme.typography.titleMedium, color = A.text)
                    Text(
                        if (quests.isEmpty()) "No quests yet" else if (doneCount == quests.size) "All complete. Great work." else "$doneCount of ${quests.size} complete",
                        style = MaterialTheme.typography.bodySmall, color = A.textDim
                    )
                }
                Box(
                    Modifier.size(40.dp).clip(CircleShape).bounceClick(onClick = onManage),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Tune, "Manage quests", tint = A.textDim) }
            }
            quests.forEach { q ->
                Spacer(Modifier.height(14.dp))
                val mins = dv.questMinutes(t, q)
                val auto = dv.questAuto(t, q)
                val manual = dv.questManual(t, q)
                val done = auto || manual
                val circle by animateColorAsState(if (done) A.primary else A.surface2, tween(350), label = "qc")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(circle)
                            .border(if (done) BorderStroke(0.dp, A.primary) else BorderStroke(1.dp, A.outline), CircleShape)
                            .bounceClick {
                                if (auto) {
                                    say("Already completed from your logged time")
                                } else {
                                    Store.update { dd ->
                                        val cur = dd.questDone[t] ?: emptySet()
                                        val nxt = if (cur.contains(q.id)) cur - q.id else cur + q.id
                                        dd.copy(questDone = dd.questDone + (t to nxt))
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedVisibility(visible = done) {
                            Icon(Icons.Rounded.Check, null, tint = A.onPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Row {
                            Text(q.title, style = MaterialTheme.typography.titleSmall, color = A.text, modifier = Modifier.weight(1f))
                            Text(
                                if (manual && !auto) "Done" else "${minOf(mins, q.minutes)} / ${q.minutes} min",
                                style = MaterialTheme.typography.labelMedium, color = A.textDim
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        ProgressBarArc(if (done) 1f else mins.toFloat() / q.minutes.coerceAtLeast(1))
                        if (q.subject.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(q.subject, style = MaterialTheme.typography.labelSmall, color = A.textDim)
                        }
                    }
                }
            }
            if (quests.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Studied away from your phone? Log the time afterwards, or tap a circle to mark a quest done.",
                    style = MaterialTheme.typography.bodySmall, color = A.textDim
                )
            }
        }
    }
}

@Composable
private fun TimerCard(dv: Derived, onLog: (LogRequest) -> Unit, say: (String) -> Unit) {
    val d = dv.d
    val running = d.timerStart > 0L
    ArcCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Focus timer", style = MaterialTheme.typography.titleMedium, color = A.text)
                    Text(
                        if (running) "Running: ${d.timerSubject}" else "Optional. You can always log time afterwards.",
                        style = MaterialTheme.typography.bodySmall, color = A.textDim
                    )
                }
                if (running) {
                    val elapsed by produceState(0L, d.timerStart) {
                        while (true) {
                            value = (System.currentTimeMillis() - d.timerStart) / 1000L
                            delay(1000)
                        }
                    }
                    val h = elapsed / 3600
                    val m = (elapsed % 3600) / 60
                    val s = elapsed % 60
                    Text(
                        (if (h > 0) "$h:" else "") + m.toString().padStart(2, '0') + ":" + s.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.headlineSmall, color = A.primary
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (!running) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(d.subjects) { s ->
                        ArcChip(s, s.equals(d.timerSubject, true)) { Store.update { it.copy(timerSubject = s) } }
                    }
                }
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Start", icon = Icons.Rounded.PlayArrow, modifier = Modifier.fillMaxWidth()) {
                    Store.update { it.copy(timerStart = System.currentTimeMillis()) }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton("Stop and log", icon = Icons.Rounded.Stop, modifier = Modifier.weight(1f)) {
                        val zone = ZoneId.systemDefault()
                        val startZ = Instant.ofEpochMilli(d.timerStart).atZone(zone)
                        val nowZ = Instant.now().atZone(zone)
                        val secs = (System.currentTimeMillis() - d.timerStart) / 1000
                        Store.update { it.copy(timerStart = 0L) }
                        if (secs < 60) {
                            say("Under one minute, so nothing was logged")
                        } else {
                            onLog(
                                LogRequest(
                                    subject = d.timerSubject,
                                    epochDay = startZ.toLocalDate().toEpochDay(),
                                    startMin = startZ.hour * 60 + startZ.minute,
                                    endMin = nowZ.hour * 60 + nowZ.minute
                                )
                            )
                        }
                    }
                    SoftButton("Discard") { Store.update { it.copy(timerStart = 0L) } }
                }
            }
        }
    }
}

@Composable
private fun TodayCard(dv: Derived, onLog: (LogRequest) -> Unit) {
    val t = dv.today
    val sessions = dv.sessionsOn(t)
    val total = dv.minutesOn(t)
    val now = nowMin()
    val dow = LocalDate.ofEpochDay(t).dayOfWeek.value - 1
    data class Up(val time: Int, val label: String, val sub: String)
    val ups = buildList {
        dv.d.reminders.filter { it.enabled && it.firesOn(dow) && it.hour * 60 + it.minute >= now && it.kind != "STREAK_GUARD" }
            .forEach { add(Up(it.hour * 60 + it.minute, it.label, "Reminder")) }
        dv.d.planned.filter { it.epochDay == t && !it.done && it.startMin >= now }
            .forEach { add(Up(it.startMin, it.subject, "Planned ${fmtDur(it.durationMin)}")) }
    }.sortedBy { it.time }.take(3)

    ArcCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Today", style = MaterialTheme.typography.titleMedium, color = A.text)
                    Text(
                        if (sessions.isEmpty()) "Nothing logged yet" else "${sessions.size} session${if (sessions.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodySmall, color = A.textDim
                    )
                }
                Text(fmtDur(total), style = MaterialTheme.typography.headlineSmall, color = A.primary)
            }
            if (sessions.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                sessions.take(4).forEach { s ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).bounceClick { onLog(LogRequest(session = s)) }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(A.accent))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.subject + if (s.focus.isNotBlank()) "  -  ${s.focus}" else "", style = MaterialTheme.typography.titleSmall, color = A.text, maxLines = 1)
                            Text("${fmtTime(s.startMin)} - ${fmtTime(s.endMin)}", style = MaterialTheme.typography.bodySmall, color = A.textDim)
                        }
                        Text(fmtDur(s.durationMin), style = MaterialTheme.typography.labelLarge, color = A.textDim)
                    }
                }
            }
            if (ups.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("UP NEXT", style = MaterialTheme.typography.labelSmall, color = A.textDim)
                Spacer(Modifier.height(4.dp))
                ups.forEach { u ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(fmtTime(u.time), style = MaterialTheme.typography.titleSmall, color = A.accent, modifier = Modifier.width(56.dp))
                        Text(u.label, style = MaterialTheme.typography.bodyMedium, color = A.text, modifier = Modifier.weight(1f), maxLines = 1)
                        Text(u.sub, style = MaterialTheme.typography.bodySmall, color = A.textDim)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            SoftButton("Log a session", icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth()) { onLog(LogRequest()) }
        }
    }
}

@Composable
fun QuestManagerDialog(initial: List<Quest>, subjects: List<String>, onDismiss: () -> Unit) {
    var list by remember { mutableStateOf(initial) }
    ArcDialog(
        title = "Daily quests",
        onDismiss = onDismiss,
        onConfirm = {
            Store.update { it.copy(quests = list.map { q -> q.copy(title = q.title.trim().ifEmpty { "Quest" }) }) }
            onDismiss()
        }
    ) {
        Text(
            "A day counts toward your streak when you complete at least one enabled quest.",
            style = MaterialTheme.typography.bodySmall, color = A.textDim
        )
        list.forEachIndexed { idx, q ->
            Spacer(Modifier.height(14.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(A.surface2)
                    .padding(14.dp)
            ) {
                ArcTextField(q.title, { v -> list = list.toMutableList().also { it[idx] = q.copy(title = v.take(32)) } }, "Quest name")
                Spacer(Modifier.height(10.dp))
                Text("Counts time from", style = MaterialTheme.typography.labelMedium, color = A.textDim)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ArcChip("Any subject", q.subject.isBlank()) { list = list.toMutableList().also { it[idx] = q.copy(subject = "") } }
                    subjects.forEach { s ->
                        ArcChip(s, q.subject.equals(s, true)) { list = list.toMutableList().also { it[idx] = q.copy(subject = s) } }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StepButton(Icons.Rounded.Remove) { list = list.toMutableList().also { it[idx] = q.copy(minutes = (q.minutes - 5).coerceAtLeast(5)) } }
                    Text(
                        "${q.minutes} min", style = MaterialTheme.typography.titleMedium, color = A.text,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                    StepButton(Icons.Rounded.Add) { list = list.toMutableList().also { it[idx] = q.copy(minutes = (q.minutes + 5).coerceAtMost(300)) } }
                    Spacer(Modifier.weight(1f))
                    ArcSwitch(q.enabled) { v -> list = list.toMutableList().also { it[idx] = q.copy(enabled = v) } }
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).bounceClick { list = list.filterIndexed { i, _ -> i != idx } },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Delete, "Delete quest", tint = A.textDim) }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        SoftButton("Add quest", icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth()) {
            list = list + Quest(uid(), "New quest", "", 20, true)
        }
    }
}

@Composable
fun StepButton(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        Modifier.size(38.dp).clip(CircleShape).background(A.accentSoft).bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = A.primary, modifier = Modifier.size(20.dp)) }
}
