@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.arc.academia.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.arc.academia.data.Derived
import com.arc.academia.data.ScholarTrack
import com.arc.academia.data.Store

private val STATUS = listOf("Not started", "Researching", "Preparing", "Applied")

@Composable
fun ScholarScreen(dv: Derived, onClaudeScholar: () -> Unit, say: (String) -> Unit) {
    var sub by rememberSaveable { mutableIntStateOf(0) }
    val clip = LocalClipboardManager.current

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(Modifier.staggerIn(0)) {
                Text("Scholarship Info", style = MaterialTheme.typography.headlineMedium, color = A.text)
                Text(
                    "Undergraduate funding abroad, aimed at finance, business, IT, actuarial and quantitative fields.",
                    style = MaterialTheme.typography.bodyMedium, color = A.textDim
                )
            }
        }
        item {
            Box(Modifier.staggerIn(1)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(A.accentSoft, A.surface)))
                        .border(androidx.compose.foundation.BorderStroke(1.dp, A.outline), RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Text("Claude Scholar", style = MaterialTheme.typography.titleLarge, color = A.text)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Your personal tutor for scholarships: ask about eligibility, essays, tests and a study plan that fits you.",
                        style = MaterialTheme.typography.bodyMedium, color = A.textDim
                    )
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton("Open Claude Scholar", icon = Icons.Rounded.AutoAwesome, onClick = onClaudeScholar)
                }
            }
        }
        item { SegTabs(listOf("Explore", "Shortlist", "Prep", "Guides"), sub, { sub = it }, Modifier.staggerIn(2)) }
        item {
            AnimatedContent(
                targetState = sub,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
                label = "schsub"
            ) { s ->
                when (s) {
                    0 -> ExplorePane(dv, { n ->
                        clip.setText(AnnotatedString(askPrompt(n)))
                        say("Question copied. Paste it into Claude Scholar.")
                        onClaudeScholar()
                    }, say)
                    1 -> ShortlistPane(dv)
                    2 -> PrepPane(dv)
                    else -> GuidesPane(say)
                }
            }
        }
        item {
            Text(ScholarDb.CHECKED, style = MaterialTheme.typography.bodySmall, color = A.textDim)
        }
    }
}

private fun askPrompt(name: String): String =
    "I am an Indonesian high school student who wants to study finance, business, IT, actuarial science or quantitative fields abroad. " +
        "Please explain $name: how it works, who really gets it, what it covers, and the deadlines. " +
        "Then ask me a few questions about my grades and activities, and build me a realistic preparation plan."

@Composable
private fun ExplorePane(dv: Derived, onAsk: (String) -> Unit, say: (String) -> Unit) {
    val ctx = LocalContext.current
    var region by rememberSaveable { mutableStateOf("All") }
    var open by rememberSaveable { mutableStateOf("") }
    var track by remember { mutableStateOf<Scholarship?>(null) }
    var funding by rememberSaveable { mutableStateOf("All") }
    var seed by rememberSaveable { mutableLongStateOf(0L) }
    val list = ScholarDb.all
        .filter { region == "All" || it.region == region }
        .filter { funding == "All" || (funding == "Fully funded") == it.fully }
        .let { if (seed == 0L) it else it.shuffled(java.util.Random(seed)) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("All") + ScholarDb.regions) { r -> ArcChip(r, region == r) { region = r } }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("All", "Fully funded", "Partially funded")) { f -> ArcChip(f, funding == f) { funding = f } }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${list.size} programs", style = MaterialTheme.typography.labelMedium, color = A.textDim, modifier = Modifier.weight(1f))
            SoftButton("Refresh", icon = Icons.Rounded.Refresh) { seed = System.currentTimeMillis() }
        }
        SoftButton("Search for new 2030 programs", icon = Icons.Rounded.OpenInNew, modifier = Modifier.fillMaxWidth()) {
            if (!openUrl(ctx, googleSearch("fully funded undergraduate scholarship 2030 intake international students"))) say("Could not open search")
        }
        list.forEach { s ->
            val t = dv.d.scholarTracks.firstOrNull { it.id == s.id }
            val expanded = open == s.id
            ArcCard(onClick = { open = if (expanded) "" else s.id }, contentPadding = 16.dp) {
                Column {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Tag(s.region)
                                Tag(s.coverage)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(s.name, style = MaterialTheme.typography.titleMedium, color = A.text)
                            Text("${s.place}  -  ${s.level}", style = MaterialTheme.typography.bodySmall, color = A.textDim)
                        }
                        Icon(
                            if (t?.favorite == true) Icons.Rounded.Star else Icons.Rounded.StarBorder, "Shortlist",
                            tint = if (t?.favorite == true) A.accent else A.textDim,
                            modifier = Modifier.size(28.dp).clip(CircleShape).bounceClick { track = s }
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = A.textDim)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(s.summary, style = MaterialTheme.typography.bodyMedium, color = A.textDim, maxLines = if (expanded) 20 else 3)
                    AnimatedVisibility(
                        visible = expanded,
                        enter = expandVertically(tween(300)) + fadeIn(tween(300)),
                        exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                    ) {
                        Column {
                            Detail("Who can apply", s.eligibility)
                            Detail("What it covers", s.covers)
                            Detail("How to apply", s.how)
                            Detail("Timeline", s.timeline)
                            Detail("Tips", s.tips)
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                PrimaryButton("Official page", icon = Icons.Rounded.OpenInNew, modifier = Modifier.weight(1f)) {
                                    if (!openUrl(ctx, s.url)) say("Could not open the page")
                                }
                                SoftButton("Track", icon = Icons.Rounded.EventAvailable) { track = s }
                            }
                            Spacer(Modifier.height(10.dp))
                            SoftButton("Ask Claude Scholar about this", icon = Icons.Rounded.AutoAwesome, modifier = Modifier.fillMaxWidth()) { onAsk(s.name) }
                        }
                    }
                }
            }
        }
    }
    track?.let { s -> TrackDialog(s, dv.d.scholarTracks.firstOrNull { it.id == s.id }, { track = null }, say) }
}

@Composable
private fun Detail(title: String, body: String) {
    Column(Modifier.padding(top = 12.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = A.accent)
        Spacer(Modifier.height(2.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = A.text)
    }
}

@Composable
private fun TrackDialog(s: Scholarship, t: ScholarTrack?, onDismiss: () -> Unit, say: (String) -> Unit) {
    var fav by remember { mutableStateOf(t?.favorite ?: true) }
    var status by remember { mutableIntStateOf(t?.status ?: 0) }
    var deadline by remember { mutableLongStateOf(t?.deadlineDay ?: -1L) }
    var note by remember { mutableStateOf(t?.note ?: "") }
    var pick by remember { mutableStateOf(false) }
    ArcDialog(
        title = "Track scholarship",
        onDismiss = onDismiss,
        onConfirm = {
            val nt = ScholarTrack(s.id, fav, status, deadline, note.trim())
            Store.update { d ->
                val rest = d.scholarTracks.filter { it.id != s.id }
                d.copy(scholarTracks = if (!nt.favorite && nt.status == 0 && nt.deadlineDay < 0 && nt.note.isEmpty()) rest else rest + nt)
            }
            onDismiss()
            say("Saved to your shortlist")
        }
    ) {
        Text(s.name, style = MaterialTheme.typography.titleMedium, color = A.text)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("On my shortlist", style = MaterialTheme.typography.bodyMedium, color = A.text, modifier = Modifier.weight(1f))
            ArcSwitch(fav) { fav = it }
        }
        Spacer(Modifier.height(12.dp))
        Text("Status", style = MaterialTheme.typography.labelLarge, color = A.textDim)
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            STATUS.forEachIndexed { i, l -> ArcChip(l, status == i) { status = i } }
        }
        Spacer(Modifier.height(14.dp))
        Text("My deadline", style = MaterialTheme.typography.labelLarge, color = A.textDim)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SoftButton(if (deadline < 0) "Pick a date" else fmtDate(deadline), icon = Icons.Rounded.EventAvailable) { pick = true }
            if (deadline >= 0) SoftButton("Clear") { deadline = -1L }
        }
        Spacer(Modifier.height(14.dp))
        ArcTextField(note, { note = it.take(200) }, "Notes", singleLine = false, minLines = 2)
    }
    if (pick) ArcDatePicker(if (deadline >= 0) deadline else com.arc.academia.data.today(), { pick = false }) { deadline = it; pick = false }
}

@Composable
private fun ShortlistPane(dv: Derived) {
    var track by remember { mutableStateOf<Scholarship?>(null) }
    val items = dv.d.scholarTracks.filter { it.favorite }
        .sortedWith(compareBy({ if (it.deadlineDay < 0) Long.MAX_VALUE else it.deadlineDay }, { it.id }))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (items.isEmpty()) EmptyState("Your shortlist is empty", "Tap the star on any program to track its status and your own deadline.")
        items.forEach { t ->
            val s = ScholarDb.all.firstOrNull { it.id == t.id } ?: return@forEach
            ArcCard(onClick = { track = s }, contentPadding = 16.dp) {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Tag(STATUS[t.status.coerceIn(0, 3)])
                        Tag(s.region)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(s.name, style = MaterialTheme.typography.titleMedium, color = A.text)
                    if (t.deadlineDay >= 0) {
                        val left = t.deadlineDay - dv.today
                        Text(
                            fmtDate(t.deadlineDay) + when {
                                left > 1 -> "  -  in $left days"
                                left == 1L -> "  -  tomorrow"
                                left == 0L -> "  -  today"
                                else -> "  -  passed"
                            },
                            style = MaterialTheme.typography.bodyMedium, color = A.accent
                        )
                    }
                    if (t.note.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(t.note, style = MaterialTheme.typography.bodyMedium, color = A.textDim)
                    }
                }
            }
        }
    }
    track?.let { s -> TrackDialog(s, dv.d.scholarTracks.firstOrNull { it.id == s.id }, { track = null }, {}) }
}

@Composable
private fun PrepPane(dv: Derived) {
    val total = ScholarDb.prep.sumOf { it.items.size }
    val done = ScholarDb.prep.sumOf { p -> p.items.count { dv.d.prepChecked.contains(it.id) } }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ArcCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(done.toFloat() / total, size = 74.dp, stroke = 8.dp) {
                    Text("${done * 100 / total}%", style = MaterialTheme.typography.titleMedium, color = A.text)
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Preparation plan", style = MaterialTheme.typography.titleMedium, color = A.text)
                    Text("$done of $total steps done", style = MaterialTheme.typography.bodySmall, color = A.textDim)
                }
            }
        }
        ScholarDb.prep.forEach { phase ->
            ArcCard(contentPadding = 16.dp) {
                Column {
                    Text(phase.title, style = MaterialTheme.typography.titleSmall, color = A.accent)
                    phase.items.forEach { it0 ->
                        val on = dv.d.prepChecked.contains(it0.id)
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).bounceClick {
                                Store.update { d -> d.copy(prepChecked = if (on) d.prepChecked - it0.id else d.prepChecked + it0.id) }
                            }.padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(24.dp).clip(CircleShape).background(if (on) A.primary else A.surface2)
                                    .border(androidx.compose.foundation.BorderStroke(1.dp, if (on) A.primary else A.outline), CircleShape),
                                contentAlignment = Alignment.Center
                            ) { if (on) Icon(Icons.Rounded.Check, null, tint = A.onPrimary, modifier = Modifier.size(15.dp)) }
                            Spacer(Modifier.width(12.dp))
                            Text(it0.text, style = MaterialTheme.typography.bodyMedium, color = if (on) A.textDim else A.text)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidesPane(say: (String) -> Unit) {
    val ctx = LocalContext.current
    var openMajor by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle("Majors worth knowing")
        ScholarDb.majors.forEach { m ->
            val ex = openMajor == m.name
            ArcCard(onClick = { openMajor = if (ex) "" else m.name }, contentPadding = 16.dp) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(m.name, style = MaterialTheme.typography.titleMedium, color = A.text, modifier = Modifier.weight(1f))
                        Icon(if (ex) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = A.textDim)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(m.about, style = MaterialTheme.typography.bodyMedium, color = A.textDim)
                    AnimatedVisibility(visible = ex, enter = expandVertically(tween(280)) + fadeIn(tween(280)), exit = shrinkVertically(tween(180)) + fadeOut(tween(120))) {
                        Column {
                            Detail("Build now", m.build)
                            Detail("Careers", m.careers)
                            Detail("Examples", m.examples)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        SectionTitle("Tests")
        ScholarDb.tests.forEach { g -> LinkCard(g) { if (!openUrl(ctx, g.url)) say("Could not open the page") } }
        Spacer(Modifier.height(6.dp))
        SectionTitle("Official portals and trusted sources")
        ScholarDb.portals.forEach { g -> LinkCard(g) { if (!openUrl(ctx, g.url)) say("Could not open the page") } }
    }
}

@Composable
private fun LinkCard(g: GuideLink, onOpen: () -> Unit) {
    ArcCard(onClick = onOpen, contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(g.title, style = MaterialTheme.typography.titleSmall, color = A.text)
                Text(g.desc, style = MaterialTheme.typography.bodySmall, color = A.textDim)
            }
            Spacer(Modifier.width(10.dp))
            Icon(Icons.Rounded.OpenInNew, null, tint = A.accent, modifier = Modifier.size(20.dp))
        }
    }
}
