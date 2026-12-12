@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.arc.academia.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.arc.academia.data.Achievements
import com.arc.academia.data.Derived
import com.arc.academia.data.StudySession
import java.time.LocalDate
import java.time.YearMonth

private data class Bucket(val label: String, val from: Long, val to: Long, val min: Int)

private val RANGES = listOf("1W", "1M", "3M", "YTD", "1Y", "All")

private fun rangeFrom(dv: Derived, idx: Int): Long {
    val t = dv.today
    return when (idx) {
        0 -> t - 6
        1 -> t - 29
        2 -> t - 89
        3 -> LocalDate.of(LocalDate.ofEpochDay(t).year, 1, 1).toEpochDay()
        4 -> t - 364
        else -> dv.d.sessions.minOfOrNull { it.epochDay } ?: (t - 29)
    }
}

private fun buildBuckets(dv: Derived, from: Long, to: Long): List<Bucket> {
    val span = (to - from + 1).toInt()
    val out = ArrayList<Bucket>()
    if (span <= 31) {
        for (d in from..to) {
            val ld = LocalDate.ofEpochDay(d)
            val label = if (span <= 7) DOW_SHORT[ld.dayOfWeek.value - 1] else ld.dayOfMonth.toString()
            out.add(Bucket(label, d, d, dv.minutesOn(d)))
        }
    } else if (span <= 140) {
        val startDow = LocalDate.ofEpochDay(from).dayOfWeek.value - 1
        var s = from - startDow
        while (s <= to) {
            val e = s + 6
            out.add(Bucket(fmtShort(maxOf(s, from)), maxOf(s, from), minOf(e, to), dv.minutesInRange(maxOf(s, from), minOf(e, to))))
            s += 7
        }
    } else {
        var ym = YearMonth.from(LocalDate.ofEpochDay(from))
        val endYm = YearMonth.from(LocalDate.ofEpochDay(to))
        while (!ym.isAfter(endYm)) {
            val a = maxOf(ym.atDay(1).toEpochDay(), from)
            val b = minOf(ym.atEndOfMonth().toEpochDay(), to)
            out.add(Bucket(ym.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }, a, b, dv.minutesInRange(a, b)))
            ym = ym.plusMonths(1)
        }
    }
    return out
}

@Composable
fun ProgressScreen(dv: Derived, onLog: (LogRequest) -> Unit, say: (String) -> Unit) {
    var sub by rememberSaveable { mutableIntStateOf(0) }
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(Modifier.staggerIn(0)) {
                Text("Progress", style = MaterialTheme.typography.headlineMedium, color = A.text)
                Text("Your effort, measured honestly.", style = MaterialTheme.typography.bodyMedium, color = A.textDim)
            }
        }
        item { SegTabs(listOf("Overview", "Achievements", "History"), sub, { sub = it }, Modifier.staggerIn(1)) }
        item {
            AnimatedContent(
                targetState = sub,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
                label = "progsub"
            ) { s ->
                when (s) {
                    0 -> OverviewPane(dv)
                    1 -> AchievementsPane(dv)
                    else -> HistoryPane(dv, onLog)
                }
            }
        }
    }
}

@Composable
private fun OverviewPane(dv: Derived) {
    var ri by rememberSaveable { mutableIntStateOf(1) }
    val to = dv.today
    val from = rangeFrom(dv, ri)
    val sessions = dv.d.sessions.filter { it.epochDay in from..to }
    val total = sessions.sumOf { it.durationMin }
    val activeDays = sessions.map { it.epochDay }.toSet().size
    val bestDay = (from..to).maxByOrNull { dv.minutesOn(it) }
    val bestMin = bestDay?.let { dv.minutesOn(it) } ?: 0
    val longest = sessions.maxOfOrNull { it.durationMin } ?: 0
    val eff = dv.efficiency(from, to)
    val buckets = buildBuckets(dv, from, to)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(RANGES.size) { i -> ArcChip(RANGES[i], ri == i) { ri = i } }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MiniStat("Total time", fmtDur(total), Modifier.weight(1f))
            MiniStat("Sessions", "${sessions.size}", Modifier.weight(1f))
            MiniStat("Active days", "$activeDays", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MiniStat("Avg per active day", if (activeDays == 0) "-" else fmtDur(total / activeDays), Modifier.weight(1f))
            MiniStat("Best day", if (bestMin == 0) "-" else fmtDur(bestMin), Modifier.weight(1f))
            MiniStat("Longest session", if (longest == 0) "-" else fmtDur(longest), Modifier.weight(1f))
        }

        ArcCard {
            Column {
                Text("Study time", style = MaterialTheme.typography.titleMedium, color = A.text)
                Text("Tap a bar for details", style = MaterialTheme.typography.bodySmall, color = A.textDim)
                Spacer(Modifier.height(12.dp))
                BarChart(buckets)
            }
        }

        EfficiencyCard(eff)

        val bySubject = sessions.groupBy { it.subject.lowercase() }
            .map { (_, v) -> v.first().subject to v.sumOf { it.durationMin } }
            .sortedByDescending { it.second }
        ArcCard {
            Column {
                Text("By subject", style = MaterialTheme.typography.titleMedium, color = A.text)
                Spacer(Modifier.height(10.dp))
                if (bySubject.isEmpty()) {
                    Text("No sessions in this range.", style = MaterialTheme.typography.bodyMedium, color = A.textDim)
                }
                bySubject.take(8).forEach { (name, m) ->
                    Column(Modifier.padding(vertical = 6.dp)) {
                        Row {
                            Text(name, style = MaterialTheme.typography.bodyMedium, color = A.text, modifier = Modifier.weight(1f))
                            Text("${fmtDur(m)}  ${if (total == 0) 0 else m * 100 / total}%", style = MaterialTheme.typography.labelMedium, color = A.textDim)
                        }
                        Spacer(Modifier.height(5.dp))
                        ProgressBarArc(if (total == 0) 0f else m.toFloat() / bySubject.first().second)
                    }
                }
            }
        }

        val tod = listOf("Morning" to 0, "Afternoon" to 0, "Evening" to 0, "Night" to 0).map { it.first }
            .associateWith { 0 }.toMutableMap()
        sessions.forEach { s ->
            val h = s.startMin / 60
            val k = when {
                h in 5..11 -> "Morning"
                h in 12..16 -> "Afternoon"
                h in 17..21 -> "Evening"
                else -> "Night"
            }
            tod[k] = (tod[k] ?: 0) + s.durationMin
        }
        val best = tod.maxByOrNull { it.value }
        ArcCard {
            Column {
                Text("Best time of day", style = MaterialTheme.typography.titleMedium, color = A.text)
                Text(
                    if ((best?.value ?: 0) == 0) "Log a few sessions to see your pattern." else "You study most in the ${best!!.key.lowercase()}.",
                    style = MaterialTheme.typography.bodySmall, color = A.textDim
                )
                Spacer(Modifier.height(10.dp))
                val mx = (tod.values.maxOrNull() ?: 0).coerceAtLeast(1)
                tod.forEach { (k, v) ->
                    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(k, style = MaterialTheme.typography.labelMedium, color = A.textDim, modifier = Modifier.width(78.dp))
                        Box(Modifier.weight(1f)) { ProgressBarArc(v.toFloat() / mx) }
                        Text(fmtDur(v), style = MaterialTheme.typography.labelMedium, color = A.textDim, modifier = Modifier.width(64.dp).padding(start = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun BarChart(buckets: List<Bucket>) {
    val prog = remember(buckets.map { it.min }) { Animatable(0f) }
    LaunchedEffect(buckets.map { it.min }) { prog.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
    var selected by remember(buckets.size) { mutableIntStateOf(-1) }
    val mx = (buckets.maxOfOrNull { it.min } ?: 0).coerceAtLeast(30)
    val barTop = A.primary
    val barBottom = A.accent
    val sel = A.text
    val grid = A.outline.copy(alpha = 0.5f)
    val sb = buckets.getOrNull(selected)

    Text(
        if (sb == null) "Peak: ${fmtDur(buckets.maxOfOrNull { it.min } ?: 0)}" else "${sb.label}: ${fmtDur(sb.min)}",
        style = MaterialTheme.typography.labelLarge, color = A.accent
    )
    Spacer(Modifier.height(6.dp))
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(170.dp)
            .pointerInput(buckets.size) {
                detectTapGestures { off ->
                    if (buckets.isNotEmpty()) {
                        val i = (off.x / size.width * buckets.size).toInt().coerceIn(0, buckets.size - 1)
                        selected = if (selected == i) -1 else i
                    }
                }
            }
    ) {
        for (g in 0..3) {
            val y = size.height * g / 3f
            drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }
        val n = buckets.size.coerceAtLeast(1)
        val slot = size.width / n
        val bw = (slot * 0.62f).coerceAtMost(46f)
        buckets.forEachIndexed { i, b ->
            val h = size.height * (b.min.toFloat() / mx) * prog.value
            val x = i * slot + (slot - bw) / 2f
            if (h > 0.5f) {
                drawRoundRect(
                    Brush.verticalGradient(
                        listOf(if (i == selected) sel else barTop, barBottom),
                        startY = size.height - h, endY = size.height
                    ),
                    Offset(x, size.height - h), Size(bw, h), CornerRadius(bw / 3f, bw / 3f)
                )
            } else {
                drawRoundRect(grid, Offset(x, size.height - 3f), Size(bw, 3f), CornerRadius(2f, 2f))
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    if (buckets.isNotEmpty()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val idxs = if (buckets.size <= 7) buckets.indices.toList() else listOf(0, buckets.size / 2, buckets.size - 1)
            idxs.forEach { Text(buckets[it].label, style = MaterialTheme.typography.labelSmall, color = A.textDim) }
        }
    }
}

@Composable
private fun EfficiencyCard(e: com.arc.academia.data.Efficiency) {
    ArcCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(e.score / 100f, size = 92.dp, stroke = 9.dp) {
                    AnimatedCount(e.score, MaterialTheme.typography.headlineSmall, A.text)
                }
                Spacer(Modifier.width(18.dp))
                Column(Modifier.weight(1f)) {
                    Text("Study efficiency", style = MaterialTheme.typography.titleMedium, color = A.text)
                    Text(e.tier, style = MaterialTheme.typography.titleLarge, color = A.primary)
                    Text("For the selected range", style = MaterialTheme.typography.bodySmall, color = A.textDim)
                }
            }
            Spacer(Modifier.height(14.dp))
            EffRow("Consistency", "Days you studied", e.consistency)
            EffRow("Quest completion", "Days you hit a quest", e.goals)
            EffRow("Session depth", "Time in sessions of 25 min or more", e.depth)
            if (e.focus != null) EffRow("Focus quality", "Your own star ratings", e.focus)
            else Text("Rate your sessions with stars to add focus quality to this score.", style = MaterialTheme.typography.bodySmall, color = A.textDim, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
private fun EffRow(title: String, sub: String, v: Float) {
    Column(Modifier.padding(vertical = 6.dp)) {
        Row {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = A.text, modifier = Modifier.weight(1f))
            Text("${(v * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = A.textDim)
        }
        Text(sub, style = MaterialTheme.typography.labelSmall, color = A.textDim)
        Spacer(Modifier.height(4.dp))
        ProgressBarArc(v)
    }
}

@Composable
private fun AchievementsPane(dv: Derived) {
    val all = Achievements.all
    val unlocked = dv.d.unlocked
    val sorted = all.sortedByDescending { unlocked.contains(it.id) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ArcCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(unlocked.size.toFloat() / all.size, size = 74.dp, stroke = 8.dp) {
                    Text("${unlocked.size}", style = MaterialTheme.typography.titleLarge, color = A.text)
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("${unlocked.size} of ${all.size} unlocked", style = MaterialTheme.typography.titleMedium, color = A.text)
                    Text("Back-dated logs unlock achievements too.", style = MaterialTheme.typography.bodySmall, color = A.textDim)
                }
            }
        }
        sorted.forEachIndexed { i, a ->
            val done = unlocked.contains(a.id)
            val p = a.progress(dv)
            Box(Modifier.staggerIn(i / 2)) {
                ArcCard(contentPadding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(50.dp).clip(CircleShape).background(if (done) A.primary else A.surface2),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (done) achIcon(a.icon) else Icons.Rounded.Lock, null,
                                tint = if (done) A.onPrimary else A.textDim, modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(a.title, style = MaterialTheme.typography.titleSmall, color = if (done) A.text else A.textDim)
                            Text(a.desc, style = MaterialTheme.typography.bodySmall, color = A.textDim)
                            if (!done) {
                                Spacer(Modifier.height(6.dp))
                                ProgressBarArc(p.toFloat() / a.target, height = 6.dp)
                                Text("${minOf(p, a.target)} / ${a.target}", style = MaterialTheme.typography.labelSmall, color = A.textDim)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryPane(dv: Derived, onLog: (LogRequest) -> Unit) {
    var subject by rememberSaveable { mutableStateOf("All") }
    var query by rememberSaveable { mutableStateOf("") }
    var limit by rememberSaveable { mutableIntStateOf(40) }
    val subjects = dv.d.sessions.map { it.subject }.distinctBy { it.lowercase() }.sorted()
    val list = dv.d.sessions
        .filter { subject == "All" || it.subject.equals(subject, true) }
        .filter { query.isBlank() || it.focus.contains(query, true) || it.note.contains(query, true) || it.subject.contains(query, true) }
        .sortedWith(compareByDescending<StudySession> { it.epochDay }.thenByDescending { it.startMin })

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ArcTextField(query, { query = it }, "Search history")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("All") + subjects) { s -> ArcChip(s, subject.equals(s, true)) { subject = s } }
        }
        Text("${list.size} sessions  -  ${fmtDur(list.sumOf { it.durationMin })}", style = MaterialTheme.typography.labelMedium, color = A.textDim)
        if (list.isEmpty()) EmptyState("No history yet", "Every session you log is kept here, safe and editable.")
        var lastDay = Long.MIN_VALUE
        list.take(limit).forEach { s ->
            if (s.epochDay != lastDay) {
                lastDay = s.epochDay
                Text(fmtDate(s.epochDay), style = MaterialTheme.typography.labelLarge, color = A.accent, modifier = Modifier.padding(top = 8.dp))
            }
            ArcCard(onClick = { onLog(LogRequest(session = s)) }, contentPadding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.subject, style = MaterialTheme.typography.titleSmall, color = A.text)
                        if (s.focus.isNotBlank()) Text(s.focus, style = MaterialTheme.typography.bodyMedium, color = A.textDim, maxLines = 1)
                        Text("${fmtTime(s.startMin)} - ${fmtTime(s.endMin)}", style = MaterialTheme.typography.bodySmall, color = A.textDim)
                        if (s.rating > 0) {
                            Spacer(Modifier.height(4.dp))
                            StarRating(s.rating, null, 14.dp)
                        }
                    }
                    Text(fmtDur(s.durationMin), style = MaterialTheme.typography.titleSmall, color = A.primary)
                }
            }
        }
        if (list.size > limit) SoftButton("Show more", modifier = Modifier.fillMaxWidth()) { limit += 40 }
    }
}
