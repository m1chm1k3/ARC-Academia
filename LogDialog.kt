@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.arc.academia.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.arc.academia.data.AppData
import com.arc.academia.data.StudySession
import com.arc.academia.data.Store
import com.arc.academia.data.uid
import com.arc.academia.data.today

data class LogRequest(
    val session: StudySession? = null,
    val subject: String? = null,
    val epochDay: Long? = null,
    val startMin: Int? = null,
    val endMin: Int? = null
)

@Composable
fun SubjectPicker(subjects: List<String>, selected: String, onSelect: (String) -> Unit, onAddNew: ((String) -> Unit)?) {
    var adding by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        subjects.forEach { s -> ArcChip(s, s.equals(selected, true)) { onSelect(s) } }
        if (onAddNew != null) ArcChip("+ New", false) { adding = !adding }
    }
    if (adding && onAddNew != null) {
        Spacer(Modifier.height(10.dp))
        ArcTextField(newName, { newName = it.take(24) }, "New subject name", trailing = {
            TextButton(onClick = {
                val n = newName.trim()
                if (n.isNotEmpty()) {
                    onAddNew(n)
                    newName = ""
                    adding = false
                }
            }) { Text("Add", color = A.accent) }
        })
    }
}

@Composable
private fun PickerField(label: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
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

@Composable
fun LogDialog(
    req: LogRequest,
    data: AppData,
    onDismiss: () -> Unit,
    onDone: (String) -> Unit
) {
    val editing = req.session
    val now = nowMin()
    val defEnd = req.endMin ?: if ((req.epochDay ?: today()) == today()) now else 19 * 60 + 30
    val defStart = req.startMin ?: ((defEnd - 30 + 1440) % 1440)

    var day by remember { mutableLongStateOf(editing?.epochDay ?: req.epochDay ?: today()) }
    var start by remember { mutableIntStateOf(editing?.startMin ?: defStart) }
    var end by remember { mutableIntStateOf(editing?.endMin ?: defEnd) }
    var subject by remember { mutableStateOf(editing?.subject ?: req.subject ?: data.subjects.first()) }
    var focus by remember { mutableStateOf(editing?.focus ?: "") }
    var note by remember { mutableStateOf(editing?.note ?: "") }
    var rating by remember { mutableIntStateOf(editing?.rating ?: 0) }
    var pickStart by remember { mutableStateOf(false) }
    var pickEnd by remember { mutableStateOf(false) }
    var pickDate by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var extraSubjects by remember { mutableStateOf(listOf<String>()) }

    val dur = if (end >= start) end - start else end + 1440 - start
    val valid = dur in 1..1439
    val allSubjects = (data.subjects + extraSubjects + listOfNotNull(editing?.subject)).distinctBy { it.lowercase() }

    ArcDialog(
        title = if (editing == null) "Log study session" else "Edit session",
        onDismiss = onDismiss,
        confirmText = if (editing == null) "Save" else "Update",
        confirmEnabled = valid,
        onConfirm = {
            val s = StudySession(
                id = editing?.id ?: uid(), epochDay = day, startMin = start, endMin = end,
                subject = subject, focus = focus.trim(), note = note.trim(), rating = rating,
                createdAt = editing?.createdAt ?: System.currentTimeMillis()
            )
            Store.update { d ->
                val list = if (editing == null) d.sessions + s else d.sessions.map { if (it.id == s.id) s else it }
                val subs = if (d.subjects.any { it.equals(subject, true) }) d.subjects else d.subjects + subject
                d.copy(sessions = list, subjects = subs)
            }
            onDone("Saved ${fmtDur(dur)} of $subject")
        }
    ) {
        PickerField("Date", fmtDate(day), Modifier.fillMaxWidth()) { pickDate = true }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PickerField("From", fmtTime(start), Modifier.weight(1f)) { pickStart = true }
            PickerField("To", fmtTime(end), Modifier.weight(1f)) { pickEnd = true }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (valid) "Duration: ${fmtDur(dur)}" + (if (end < start) "  (ends the next day)" else "") else "Choose different times",
            style = MaterialTheme.typography.labelLarge, color = if (valid) A.accent else A.textDim
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15, 30, 45, 60, 90, 120).forEach { m ->
                ArcChip(fmtDur(m), dur == m) { end = (start + m) % 1440 }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Subject", style = MaterialTheme.typography.labelLarge, color = A.textDim)
        Spacer(Modifier.height(8.dp))
        SubjectPicker(allSubjects, subject, { subject = it }) { n ->
            extraSubjects = extraSubjects + n
            subject = n
        }
        Spacer(Modifier.height(16.dp))
        ArcTextField(focus, { focus = it.take(60) }, "Focus (e.g. Photosynthesis, Past tense)")
        Spacer(Modifier.height(12.dp))
        Text("How focused were you?", style = MaterialTheme.typography.labelLarge, color = A.textDim)
        Spacer(Modifier.height(6.dp))
        StarRating(rating, { rating = it })
        Spacer(Modifier.height(12.dp))
        ArcTextField(note, { note = it.take(300) }, "Notes (optional)", singleLine = false, minLines = 2)
        if (editing != null) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).bounceClick { confirmDelete = true }.padding(6.dp)) {
                androidx.compose.material3.Icon(Icons.Rounded.Delete, null, tint = A.textDim)
                Spacer(Modifier.width(8.dp))
                Text("Delete this session", color = A.textDim, style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (pickDate) ArcDatePicker(day, { pickDate = false }) { day = it; pickDate = false }
    if (pickStart) ArcTimePicker(start, "Start time", { pickStart = false }) { start = it; pickStart = false }
    if (pickEnd) ArcTimePicker(end, "End time", { pickEnd = false }) { end = it; pickEnd = false }
    if (confirmDelete && editing != null) {
        ArcDialog(
            title = "Delete session?", onDismiss = { confirmDelete = false }, confirmText = "Delete",
            onConfirm = {
                Store.update { d -> d.copy(sessions = d.sessions.filter { it.id != editing.id }) }
                confirmDelete = false
                onDone("Session deleted")
            }
        ) {
            Text("This removes ${fmtDur(editing.durationMin)} of ${editing.subject} from your history, streak and charts.", color = A.textDim)
        }
    }
}
