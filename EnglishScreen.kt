@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.arc.academia.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.arc.academia.data.Derived
import com.arc.academia.data.Store
import com.arc.academia.data.UserLink
import com.arc.academia.data.Word
import com.arc.academia.data.uid
import java.util.Random

@Composable
fun SegTabs(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(A.surface)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        labels.forEachIndexed { i, l ->
            val bg by animateColorAsState(if (i == selected) A.primary else androidx.compose.ui.graphics.Color.Transparent, tween(250), label = "segbg")
            val fg by animateColorAsState(if (i == selected) A.onPrimary else A.textDim, tween(250), label = "segfg")
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .bounceClick { onSelect(i) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) { Text(l, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1) }
        }
    }
}

@Composable
fun EnglishScreen(dv: Derived, onLog: (LogRequest) -> Unit, say: (String) -> Unit) {
    var sub by rememberSaveable { mutableIntStateOf(0) }
    val t = dv.today
    val engSessions = dv.d.sessions.filter { it.subject.equals("English", true) }
    val weekMin = engSessions.filter { it.epochDay in (t - 6)..t }.sumOf { it.durationMin }
    val totalMin = engSessions.sumOf { it.durationMin }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(Modifier.staggerIn(0)) {
                Text("English Course", style = MaterialTheme.typography.headlineMedium, color = A.text)
                Text("Your notes, your words, and a rotating library of the best free material.", style = MaterialTheme.typography.bodyMedium, color = A.textDim)
            }
        }
        item {
            Row(Modifier.fillMaxWidth().staggerIn(1), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStat("This week", fmtDur(weekMin), Modifier.weight(1f))
                MiniStat("All time", fmtDur(totalMin), Modifier.weight(1f))
                MiniStat("Words", "${dv.d.words.size}", Modifier.weight(1f))
            }
        }
        item { SegTabs(listOf("Library", "Notes", "Words"), sub, { sub = it }, Modifier.staggerIn(2)) }
        item {
            AnimatedContent(
                targetState = sub,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
                label = "engsub"
            ) { s ->
                when (s) {
                    0 -> LibraryPane(dv, say)
                    1 -> NotesPane(dv, onLog)
                    else -> WordsPane(dv, say)
                }
            }
        }
    }
}

@Composable
private fun LibraryPane(dv: Derived, say: (String) -> Unit) {
    val ctx = LocalContext.current
    val d = dv.d
    var cat by rememberSaveable { mutableStateOf("All") }
    var seed by rememberSaveable { mutableLongStateOf(dv.today * 31L) }
    var spins by remember { mutableIntStateOf(0) }
    var addLink by remember { mutableStateOf(false) }
    val rot by animateFloatAsState(spins * 360f, tween(600), label = "rot")

    val mine = d.userLinks.map { Resource("u_" + it.id, it.category, "My link", it.title, it.url, it.url) }
    val pool = (ResourceDb.all + mine).filter {
        when (cat) {
            "All" -> true
            "Saved" -> d.favLinks.contains(it.id)
            "My links" -> it.id.startsWith("u_")
            else -> it.cat == cat
        }
    }
    val picks = if (cat == "Saved" || cat == "My links") pool else pool.shuffled(Random(seed)).take(6)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("All") + ResourceDb.categories + listOf("Saved", "My links")) { c ->
                ArcChip(c, cat == c) { cat = c }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (cat == "Saved" || cat == "My links") "$cat" else "Today's picks",
                    style = MaterialTheme.typography.titleMedium, color = A.text
                )
                Text("${picks.size} of ${pool.size} shown", style = MaterialTheme.typography.bodySmall, color = A.textDim)
            }
            if (cat != "Saved" && cat != "My links") {
                Row(
                    Modifier.clip(RoundedCornerShape(14.dp)).background(A.accentSoft).bounceClick {
                        seed = System.nanoTime()
                        spins++
                    }.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Refresh, null, tint = A.primary, modifier = Modifier.size(18.dp).rotate(rot))
                    Spacer(Modifier.width(8.dp))
                    Text("Refresh", color = A.primary, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        if (picks.isEmpty()) {
            EmptyState(
                if (cat == "Saved") "Nothing saved yet" else "No links yet",
                if (cat == "Saved") "Tap the bookmark on any resource to keep it here." else "Add your own favorite videos and websites."
            )
        }
        AnimatedContent(
            targetState = picks.map { it.id },
            transitionSpec = { fadeIn(tween(280)) togetherWith fadeOut(tween(160)) },
            label = "picks"
        ) { ids ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ids.mapNotNull { id -> pool.firstOrNull { it.id == id } }.forEach { r ->
                    val saved = d.favLinks.contains(r.id)
                    ArcCard(contentPadding = 16.dp) {
                        Column {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Tag(r.cat)
                                Tag(r.kind)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(r.title, style = MaterialTheme.typography.titleMedium, color = A.text)
                            if (r.kind != "My link") {
                                Spacer(Modifier.height(2.dp))
                                Text(r.desc, style = MaterialTheme.typography.bodyMedium, color = A.textDim)
                            } else {
                                Text(r.url, style = MaterialTheme.typography.bodySmall, color = A.textDim, maxLines = 1)
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PrimaryButton("Open", icon = Icons.Rounded.OpenInNew, modifier = Modifier.weight(1f)) {
                                    if (!openUrl(ctx, r.url)) say("Could not open this link")
                                }
                                Spacer(Modifier.width(10.dp))
                                Box(
                                    Modifier.size(46.dp).clip(CircleShape).background(A.accentSoft).bounceClick {
                                        Store.update { dd ->
                                            dd.copy(favLinks = if (saved) dd.favLinks - r.id else dd.favLinks + r.id)
                                        }
                                    },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, "Save", tint = A.primary)
                                }
                                if (r.kind == "My link") {
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        Modifier.size(46.dp).clip(CircleShape).background(A.surface2).bounceClick {
                                            val rid = r.id.removePrefix("u_")
                                            Store.update { dd -> dd.copy(userLinks = dd.userLinks.filter { it.id != rid }, favLinks = dd.favLinks - r.id) }
                                        },
                                        contentAlignment = Alignment.Center
                                    ) { Icon(Icons.Rounded.Close, "Remove", tint = A.textDim) }
                                }
                            }
                        }
                    }
                }
            }
        }
        SoftButton("Add your own link", icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth()) { addLink = true }
    }

    if (addLink) AddLinkDialog({ addLink = false }, say)
}

@Composable
private fun AddLinkDialog(onDismiss: () -> Unit, say: (String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("Listening") }
    val clean = extractUrl(url).ifEmpty { if (url.trim().startsWith("www.")) "https://" + url.trim() else "" }
    ArcDialog(
        title = "Add a link",
        onDismiss = onDismiss,
        confirmEnabled = title.isNotBlank() && clean.isNotEmpty(),
        onConfirm = {
            Store.update { it.copy(userLinks = it.userLinks + UserLink(uid(), title.trim(), clean, cat)) }
            onDismiss()
            say("Link added to My links")
        }
    ) {
        ArcTextField(title, { title = it.take(60) }, "Title")
        Spacer(Modifier.height(10.dp))
        ArcTextField(url, { url = it }, "Link (YouTube or any website)")
        Spacer(Modifier.height(12.dp))
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) { ResourceDb.categories.forEach { c -> ArcChip(c, cat == c) { cat = c } } }
    }
}

@Composable
private fun NotesPane(dv: Derived, onLog: (LogRequest) -> Unit) {
    val sessions = dv.d.sessions.filter { it.subject.equals("English", true) }.sortedWith(compareByDescending<com.arc.academia.data.StudySession> { it.epochDay }.thenByDescending { it.startMin })
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PrimaryButton("Log an English session", icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth()) {
            onLog(LogRequest(subject = "English"))
        }
        Text(
            "Write what you studied in the Focus and Notes fields, for example: past perfect, 12 new words, shadowed a TED talk.",
            style = MaterialTheme.typography.bodySmall, color = A.textDim
        )
        if (sessions.isEmpty()) EmptyState("No English notes yet", "Your English sessions and notes will appear here.")
        sessions.take(60).forEach { s ->
            ArcCard(onClick = { onLog(LogRequest(session = s)) }, contentPadding = 16.dp) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(fmtDate(s.epochDay), style = MaterialTheme.typography.titleSmall, color = A.text, modifier = Modifier.weight(1f))
                        Text(fmtDur(s.durationMin), style = MaterialTheme.typography.labelLarge, color = A.accent)
                    }
                    Text("${fmtTime(s.startMin)} - ${fmtTime(s.endMin)}", style = MaterialTheme.typography.bodySmall, color = A.textDim)
                    if (s.focus.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(s.focus, style = MaterialTheme.typography.bodyLarge, color = A.text)
                    }
                    if (s.note.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(s.note, style = MaterialTheme.typography.bodyMedium, color = A.textDim)
                    }
                    if (s.rating > 0) {
                        Spacer(Modifier.height(8.dp))
                        StarRating(s.rating, null, 16.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WordsPane(dv: Derived, say: (String) -> Unit) {
    val words = dv.d.words.sortedByDescending { it.createdAt }
    var query by remember { mutableStateOf("") }
    var adding by remember { mutableStateOf(false) }
    val shown = if (query.isBlank()) words else words.filter { it.word.contains(query, true) || it.meaning.contains(query, true) }
    val wotd = if (words.isEmpty()) null else words[Random(dv.today).nextInt(words.size)]

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (wotd != null) {
            ArcCard {
                Column {
                    Text("WORD OF THE DAY", style = MaterialTheme.typography.labelSmall, color = A.accent)
                    Spacer(Modifier.height(6.dp))
                    Text(wotd.word, style = MaterialTheme.typography.headlineSmall, color = A.text)
                    Text(wotd.meaning, style = MaterialTheme.typography.bodyMedium, color = A.textDim)
                    if (wotd.example.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(wotd.example, style = MaterialTheme.typography.bodyMedium, color = A.primary)
                    }
                }
            }
        }
        PrimaryButton("Add a word", icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth()) { adding = true }
        if (words.size > 5) ArcTextField(query, { query = it }, "Search your words")
        if (words.isEmpty()) EmptyState("Your word bank is empty", "Save new words with a meaning and an example sentence.")
        shown.forEach { w ->
            ArcCard(contentPadding = 16.dp) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(w.word, style = MaterialTheme.typography.titleMedium, color = A.text)
                        if (w.meaning.isNotBlank()) Text(w.meaning, style = MaterialTheme.typography.bodyMedium, color = A.textDim)
                        if (w.example.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(w.example, style = MaterialTheme.typography.bodySmall, color = A.primary)
                        }
                    }
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).bounceClick {
                            Store.update { dd -> dd.copy(words = dd.words.filter { it.id != w.id }) }
                        },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Close, "Delete word", tint = A.textDim, modifier = Modifier.size(18.dp)) }
                }
            }
        }
    }

    if (adding) {
        var word by remember { mutableStateOf("") }
        var meaning by remember { mutableStateOf("") }
        var example by remember { mutableStateOf("") }
        ArcDialog(
            title = "New word",
            onDismiss = { adding = false },
            confirmEnabled = word.isNotBlank(),
            onConfirm = {
                Store.update { it.copy(words = it.words + Word(uid(), word.trim(), meaning.trim(), example.trim())) }
                adding = false
                say("Saved \"${word.trim()}\"")
            }
        ) {
            ArcTextField(word, { word = it.take(40) }, "Word or phrase")
            Spacer(Modifier.height(10.dp))
            ArcTextField(meaning, { meaning = it.take(160) }, "Meaning")
            Spacer(Modifier.height(10.dp))
            ArcTextField(example, { example = it.take(200) }, "Example sentence", singleLine = false, minLines = 2)
        }
    }
}
