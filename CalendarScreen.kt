@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.arc.academia.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arc.academia.data.AppData
import com.arc.academia.data.Derived
import com.arc.academia.data.PlannedSession
import com.arc.academia.data.Store
import com.arc.academia.data.uid
import com.arc.academia.notify.Scheduler
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(dv: Derived, onLog: (LogRequest) -> Unit, say: (String) -> Unit) {
    val nowYm = remember { YearMonth.now() }
    var monthIdx by rememberSaveable { mutableIntStateOf(nowYm.year * 12 + nowYm.monthValue - 1) }
    var sel by rememberSaveable { mutableLongStateOf(dv.today) }
    var planDay by remember { mutableStateOf<Long?>(null) }
    val ym = YearMonth.of(monthIdx / 12, monthIdx % 12 + 1)

    val first = ym.atDay(1).toEpochDay()
    val last = ym.atEndOfMonth().toEpochDay()
    val monthMin = dv.minutesInRange(first, last)
    val activeDays = (first..last).count { dv.minutesOn(it) > 0 }
    val streakDays = (first..last).count { dv.qualifying.contains(it) }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth().staggerIn(0), verticalAlignment = Alignment.CenterVertically) {
                Text(fmtMonth(ym), style = MaterialTheme.typography.headlineSmall, color = A.text, modifier = Modifier.weight(1f))
                NavCircle(Icons.Rounded.ChevronLeft) { monthIdx-- }
                Spacer(Modifier.width(6.dp))
                NavCircle(Icons.Rounded.ChevronRight) { monthIdx++ }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().staggerIn(1), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStat("Study time", fmtDur(monthMin), Modifier.weight(1f))
                MiniStat("Active days", "$activeDays", Modifier.weight(1f))
                MiniStat("Streak days", "$streakDays", Modifier.weight(1f))
            }
        }
        item {
            Box(Modifier.staggerIn(2)) {
                ArcCard(contentPadding = 12.dp) {
                    Column {
                        Row(Modifier.fillMaxWidth()) {
                            DOW_LETTERS.forEach {
                                Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, color = A.textDim)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        AnimatedContent(
                            targetState = monthIdx,
                            transitionSpec = {
                                val dir = if (targetState > initialState) 1 else -1
                                (fadeIn(tween(250)) + slideInHorizontally(tween(300)) { dir * it / 6 }) togetherWith
                                    (fadeOut(tween(150)) + slideOutHorizontally(tween(250)) { -dir * it / 6 })
                            },
                            label = "month"
                        ) { mi ->
                            MonthGrid(YearMonth.of(mi / 12, mi % 12 + 1), dv, sel) { sel = it }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Legend(A.primary, "Quest done")
                            Legend(A.accent, "Studied")
                            Legend(A.textDim, "Planned")
                        }
                    }
                }
            }
        }
        item {
            Box(Modifier.staggerIn(3)) {
                DayDetail(dv, sel, onLog, { planDay = it }, say)
            }
        }
    }

    planDay?.let { pd -> PlanDialog(pd, dv.d, { planDay = null }, say) }
}

@Composable
private fun NavCircle(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(CircleShape).background(A.surface2).bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = A.text) }
}

@Composable
fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(A.surface)
            .border(androidx.compose.foundation.BorderStroke(1.dp, A.outline.copy(alpha = 0.6f)), RoundedCornerShape(18.dp))
            .padding(12.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = A.textDim, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = A.text, maxLines = 1)
    }
}

@Composable
private fun Legend(color: androidx.compose.ui.graphics.Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = A.textDim)
    }
}

@Composable
private fun MonthGrid(ym: YearMonth, dv: Derived, sel: Long, onSelect: (Long) -> Unit) {
    val first = ym.atDay(1)
    val lead = first.dayOfWeek.value - 1
    val days = ym.lengthOfMonth()
    val rows = (lead + days + 6) / 7
    val primary = A.primary
    val band = A.accentSoft
    val accent = A.accent
    val d = dv.d
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0..6) {
                    val dn = r * 7 + c - lead + 1
                    if (dn < 1 || dn > days) {
                        Spacer(Modifier.weight(1f).aspectRatio(1f))
                    } else {
                        val day = ym.atDay(dn).toEpochDay()
                        val q = dv.qualifying.contains(day)
                        val prevQ = c > 0 && dn > 1 && dv.qualifying.contains(day - 1)
                        val nextQ = c < 6 && dn < days && dv.qualifying.contains(day + 1)
                        val studied = dv.minutesOn(day) > 0
                        val isToday = day == dv.today
                        val selected = day == sel
                        val hasPlan = d.planned.any { it.epochDay == day && !it.done } ||
                            d.scholarTracks.any { it.deadlineDay == day }
                        val bg by animateColorAsState(if (selected) A.surface2 else androidx.compose.ui.graphics.Color.Transparent, tween(200), label = "sel")
                        Box(
                            Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(1.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(bg)
                                .drawBehind {
                                    if (q) {
                                        val h = size.height * 0.66f
                                        val top = (size.height - h) / 2f
                                        val left = if (prevQ) 0f else size.width * 0.12f
                                        val right = if (nextQ) size.width else size.width * 0.88f
                                        drawRoundRect(
                                            band, Offset(left, top), Size(right - left, h),
                                            CornerRadius(if (prevQ) 0f else h / 2f, h / 2f)
                                        )
                                    }
                                }
                                .bounceClick { onSelect(day) },
                            contentAlignment = Alignment.Center
                        ) {
                            val circleBg = when {
                                q -> primary
                                else -> androidx.compose.ui.graphics.Color.Transparent
                            }
                            Box(
                                Modifier
                                    .fillMaxWidth(0.66f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(circleBg)
                                    .then(
                                        if (isToday) Modifier.border(2.dp, accent, CircleShape)
                                        else if (studied && !q) Modifier.border(1.5.dp, accent.copy(alpha = 0.7f), CircleShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    dn.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (q) A.onPrimary else A.text
                                )
                            }
                            if (hasPlan) {
                                Box(
                                    Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 3.dp)
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(A.textDim)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayDetail(dv: Derived, day: Long, onLog: (LogRequest) -> Unit, onPlan: (Long) -> Unit, say: (String) -> Unit) {
    val ctx = LocalContext.current
    val d = dv.d
    val sessions = dv.sessionsOn(day)
    val total = dv.minutesOn(day)
    val dow = LocalDate.ofEpochDay(day).dayOfWeek.value - 1
    val planned = d.planned.filter { it.epochDay == day }.sortedBy { it.startMin }
    val reminders = d.reminders.filter { it.enabled && it.firesOn(dow) && it.kind != "STREAK_GUARD" }.sortedBy { it.hour * 60 + it.minute }
    val deadlines = d.scholarTracks.filter { it.deadlineDay == day }
    val quests = d.quests.filter { it.enabled }

    ArcCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(fmtDate(day), style = MaterialTheme.typography.titleMedium, color = A.text)
                    Text(
                        if (total > 0) "${fmtDur(total)} studied" else if (day > dv.today) "Upcoming day" else "No study logged",
                        style = MaterialTheme.typography.bodySmall, color = A.textDim
                    )
                }
                if (dv.qualifying.contains(day)) Tag("Streak day")
            }

            if (sessions.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                sessions.forEach { s ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).bounceClick { onLog(LogRequest(session = s)) }.padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(fmtTime(s.startMin), style = MaterialTheme.typography.titleSmall, color = A.accent, modifier = Modifier.width(56.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.subject, style = MaterialTheme.typography.titleSmall, color = A.text)
                            if (s.focus.isNotBlank()) Text(s.focus, style = MaterialTheme.typography.bodySmall, color = A.textDim, maxLines = 1)
                        }
                        Text(fmtDur(s.durationMin), style = MaterialTheme.typography.labelLarge, color = A.textDim)
                    }
                }
            }

            if (day <= dv.today && quests.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("QUESTS", style = MaterialTheme.typography.labelSmall, color = A.textDim)
                Spacer(Modifier.height(4.dp))
                quests.forEach { q ->
                    val auto = dv.questAuto(day, q)
                    val manual = dv.questManual(day, q)
                    val done = auto || manual
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).bounceClick {
                            if (auto) say("Completed from logged time")
                            else Store.update { dd ->
                                val cur = dd.questDone[day] ?: emptySet()
                                val nxt = if (cur.contains(q.id)) cur - q.id else cur + q.id
                                dd.copy(questDone = dd.questDone + (day to nxt))
                            }
                        }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(24.dp).clip(CircleShape).background(if (done) A.primary else A.surface2),
                            contentAlignment = Alignment.Center
                        ) { if (done) Icon(Icons.Rounded.Check, null, tint = A.onPrimary, modifier = Modifier.size(15.dp)) }
                        Spacer(Modifier.width(12.dp))
                        Text(q.title, style = MaterialTheme.typography.bodyMedium, color = A.text, modifier = Modifier.weight(1f))
                        Text("${minOf(dv.questMinutes(day, q), q.minutes)}/${q.minutes} min", style = MaterialTheme.typography.labelMedium, color = A.textDim)
                    }
                }
            }

            if (planned.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("PLANNED", style = MaterialTheme.typography.labelSmall, color = A.textDim)
                Spacer(Modifier.height(4.dp))
                planned.forEach { p ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(28.dp).clip(CircleShape).background(if (p.done) A.primary else A.surface2)
                                .bounceClick {
                                    Store.update(reschedule = true) { dd ->
                                        dd.copy(planned = dd.planned.map { if (it.id == p.id) it.copy(done = !it.done) else it })
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) { if (p.done) Icon(Icons.Rounded.Check, null, tint = A.onPrimary, modifier = Modifier.size(16.dp)) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${p.subject}  ${fmtTime(p.startMin)}", style = MaterialTheme.typography.titleSmall, color = A.text)
                            Text(
                                fmtDur(p.durationMin) + if (p.focus.isNotBlank()) "  -  ${p.focus}" else "",
                                style = MaterialTheme.typography.bodySmall, color = A.textDim, maxLines = 1
                            )
                        }
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).bounceClick {
                                Scheduler.cancel(ctx, "p", p.id)
                                Store.update(reschedule = true) { dd -> dd.copy(planned = dd.planned.filter { it.id != p.id }) }
                            },
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Rounded.Close, "Remove", tint = A.textDim, modifier = Modifier.size(18.dp)) }
                    }
                }
            }

            if (reminders.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("REMINDERS", style = MaterialTheme.typography.labelSmall, color = A.textDim)
                Spacer(Modifier.height(4.dp))
                reminders.forEach { r ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(fmtHM(r.hour, r.minute), style = MaterialTheme.typography.titleSmall, color = A.accent, modifier = Modifier.width(56.dp))
                        Text(r.label, style = MaterialTheme.typography.bodyMedium, color = A.text)
                    }
                }
            }

            if (deadlines.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("SCHOLARSHIP DEADLINES", style = MaterialTheme.typography.labelSmall, color = A.textDim)
                Spacer(Modifier.height(4.dp))
                deadlines.forEach { t ->
                    val name = com.arc.academia.ui.ScholarDb.all.firstOrNull { it.id == t.id }?.name ?: t.id
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EventAvailable, null, tint = A.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(name, style = MaterialTheme.typography.bodyMedium, color = A.text)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SoftButton("Log study", icon = Icons.Rounded.Add, modifier = Modifier.weight(1f)) {
                    if (day > dv.today) say("You can only log time for today or earlier") else onLog(LogRequest(epochDay = day))
                }
                SoftButton("Plan session", icon = Icons.Rounded.EventAvailable, modifier = Modifier.weight(1f)) { onPlan(day) }
            }
        }
    }
}

@Composable
fun PlanDialog(day: Long, data: AppData, onDismiss: () -> Unit, say: (String) -> Unit) {
    var date by remember { mutableLongStateOf(maxOf(day, com.arc.academia.data.today())) }
    var start by remember { mutableIntStateOf(((nowMin() / 30) * 30 + 60) % 1440) }
    var dur by remember { mutableIntStateOf(45) }
    var subject by remember { mutableStateOf(data.subjects.first()) }
    var focus by remember { mutableStateOf("") }
    var notify by remember { mutableStateOf(true) }
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }

    ArcDialog(
        title = "Plan a session",
        onDismiss = onDismiss,
        onConfirm = {
            val p = PlannedSession(uid(), date, start, dur, subject, focus.trim(), notify, false)
            Store.update(reschedule = true) { it.copy(planned = it.planned + p) }
            onDismiss()
            say("Planned ${p.subject} on ${fmtShort(date)} at ${fmtTime(start)}")
        }
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PlanField("Date", fmtShort(date), Modifier.weight(1f)) { pickDate = true }
            PlanField("Start", fmtTime(start), Modifier.weight(1f)) { pickTime = true }
        }
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15, 30, 45, 60, 90, 120).forEach { m -> ArcChip(fmtDur(m), dur == m) { dur = m } }
        }
        Spacer(Modifier.height(14.dp))
        SubjectPicker(data.subjects, subject, { subject = it }, null)
        Spacer(Modifier.height(14.dp))
        ArcTextField(focus, { focus = it.take(60) }, "Focus (optional)")
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Notify me at start time", style = MaterialTheme.typography.bodyMedium, color = A.text, modifier = Modifier.weight(1f))
            ArcSwitch(notify) { notify = it }
        }
    }
    if (pickDate) ArcDatePicker(date, { pickDate = false }) { date = it; pickDate = false }
    if (pickTime) ArcTimePicker(start, "Start time", { pickTime = false }) { start = it; pickTime = false }
}

@Composable
private fun PlanField(label: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(A.surface2)
            .border(androidx.compose.foundation.BorderStroke(1.dp, A.outline), RoundedCornerShape(16.dp))
            .bounceClick(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = A.textDim)
        Text(value, style = MaterialTheme.typography.titleMedium, color = A.text)
    }
}
