package com.arc.academia.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

fun uid(): String = UUID.randomUUID().toString().replace("-", "").take(12)
fun today(): Long = LocalDate.now().toEpochDay()

data class StudySession(
    val id: String,
    val epochDay: Long,
    val startMin: Int,
    val endMin: Int,
    val subject: String,
    val focus: String = "",
    val note: String = "",
    val rating: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val durationMin: Int
        get() = if (endMin >= startMin) endMin - startMin else endMin + 1440 - startMin
}

data class Reminder(
    val id: String,
    val label: String,
    val hour: Int,
    val minute: Int,
    val days: Int = 127,
    val enabled: Boolean = true,
    val kind: String = KIND_STUDY
) {
    fun firesOn(dow: Int): Boolean = (days and (1 shl dow)) != 0

    companion object {
        const val KIND_STUDY = "STUDY"
        const val KIND_ENGLISH = "ENGLISH"
        const val KIND_GUARD = "STREAK_GUARD"
        const val KIND_CUSTOM = "CUSTOM"
    }
}

data class PlannedSession(
    val id: String,
    val epochDay: Long,
    val startMin: Int,
    val durationMin: Int,
    val subject: String,
    val focus: String = "",
    val notify: Boolean = true,
    val done: Boolean = false
)

data class Quest(
    val id: String,
    val title: String,
    val subject: String,
    val minutes: Int,
    val enabled: Boolean = true
)

data class Word(
    val id: String,
    val word: String,
    val meaning: String,
    val example: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class UserLink(
    val id: String,
    val title: String,
    val url: String,
    val category: String
)

data class ScholarTrack(
    val id: String,
    val favorite: Boolean = false,
    val status: Int = 0,
    val deadlineDay: Long = -1L,
    val note: String = ""
)

val DEFAULT_SUBJECTS = listOf(
    "Mathematics", "Science", "Physics", "Chemistry", "Biology", "English",
    "Indonesian", "History", "Geography", "Economics", "Programming", "Other"
)

fun defaultReminders(): List<Reminder> = listOf(
    Reminder("r_study", "Study time", 16, 0, 127, true, Reminder.KIND_STUDY),
    Reminder("r_english", "English practice", 19, 30, 127, true, Reminder.KIND_ENGLISH),
    Reminder("r_guard", "Streak guard", 21, 0, 127, true, Reminder.KIND_GUARD)
)

fun defaultQuests(): List<Quest> = listOf(
    Quest("q_study", "Study session", "", 30, true),
    Quest("q_english", "English practice", "English", 15, true)
)

data class AppData(
    val sessions: List<StudySession> = emptyList(),
    val reminders: List<Reminder> = defaultReminders(),
    val planned: List<PlannedSession> = emptyList(),
    val quests: List<Quest> = defaultQuests(),
    val questDone: Map<Long, Set<String>> = emptyMap(),
    val words: List<Word> = emptyList(),
    val userLinks: List<UserLink> = emptyList(),
    val favLinks: Set<String> = emptySet(),
    val scholarTracks: List<ScholarTrack> = emptyList(),
    val prepChecked: Set<String> = emptySet(),
    val unlocked: Set<String> = emptySet(),
    val subjects: List<String> = DEFAULT_SUBJECTS,
    val name: String = "",
    val dark: Boolean = true,
    val academiaUrl: String = "",
    val scholarUrl: String = "",
    val askedNotif: Boolean = false,
    val timerStart: Long = 0L,
    val timerSubject: String = "Mathematics"
) {
    fun toJson(): JSONObject {
        val o = JSONObject()
        o.put("v", 1)
        o.put("sessions", JSONArray().also { a ->
            sessions.forEach { s ->
                a.put(JSONObject().put("id", s.id).put("day", s.epochDay).put("start", s.startMin)
                    .put("end", s.endMin).put("subject", s.subject).put("focus", s.focus)
                    .put("note", s.note).put("rating", s.rating).put("created", s.createdAt))
            }
        })
        o.put("reminders", JSONArray().also { a ->
            reminders.forEach { r ->
                a.put(JSONObject().put("id", r.id).put("label", r.label).put("h", r.hour)
                    .put("m", r.minute).put("days", r.days).put("on", r.enabled).put("kind", r.kind))
            }
        })
        o.put("planned", JSONArray().also { a ->
            planned.forEach { p ->
                a.put(JSONObject().put("id", p.id).put("day", p.epochDay).put("start", p.startMin)
                    .put("dur", p.durationMin).put("subject", p.subject).put("focus", p.focus)
                    .put("notify", p.notify).put("done", p.done))
            }
        })
        o.put("quests", JSONArray().also { a ->
            quests.forEach { q ->
                a.put(JSONObject().put("id", q.id).put("title", q.title).put("subject", q.subject)
                    .put("min", q.minutes).put("on", q.enabled))
            }
        })
        o.put("questDone", JSONArray().also { a ->
            questDone.forEach { (day, ids) ->
                a.put(JSONObject().put("day", day).put("ids", JSONArray(ids.toList())))
            }
        })
        o.put("words", JSONArray().also { a ->
            words.forEach { w ->
                a.put(JSONObject().put("id", w.id).put("word", w.word).put("meaning", w.meaning)
                    .put("example", w.example).put("created", w.createdAt))
            }
        })
        o.put("userLinks", JSONArray().also { a ->
            userLinks.forEach { l ->
                a.put(JSONObject().put("id", l.id).put("title", l.title).put("url", l.url)
                    .put("cat", l.category))
            }
        })
        o.put("favLinks", JSONArray(favLinks.toList()))
        o.put("scholarTracks", JSONArray().also { a ->
            scholarTracks.forEach { t ->
                a.put(JSONObject().put("id", t.id).put("fav", t.favorite).put("status", t.status)
                    .put("deadline", t.deadlineDay).put("note", t.note))
            }
        })
        o.put("prep", JSONArray(prepChecked.toList()))
        o.put("unlocked", JSONArray(unlocked.toList()))
        o.put("subjects", JSONArray(subjects))
        o.put("name", name)
        o.put("dark", dark)
        o.put("academiaUrl", academiaUrl)
        o.put("scholarUrl", scholarUrl)
        o.put("askedNotif", askedNotif)
        o.put("timerStart", timerStart)
        o.put("timerSubject", timerSubject)
        return o
    }

    companion object {
        private fun JSONArray?.objs(): List<JSONObject> {
            if (this == null) return emptyList()
            val l = ArrayList<JSONObject>(length())
            for (i in 0 until length()) optJSONObject(i)?.let { l.add(it) }
            return l
        }

        private fun JSONArray?.strs(): List<String> {
            if (this == null) return emptyList()
            val l = ArrayList<String>(length())
            for (i in 0 until length()) l.add(optString(i))
            return l
        }

        fun fromJson(o: JSONObject): AppData {
            val sessions = o.optJSONArray("sessions").objs().map {
                StudySession(
                    it.optString("id", uid()), it.optLong("day"), it.optInt("start"), it.optInt("end"),
                    it.optString("subject", "Other"), it.optString("focus"), it.optString("note"),
                    it.optInt("rating"), it.optLong("created")
                )
            }
            val reminders = if (o.has("reminders")) o.optJSONArray("reminders").objs().map {
                Reminder(
                    it.optString("id", uid()), it.optString("label", "Reminder"), it.optInt("h", 16),
                    it.optInt("m", 0), it.optInt("days", 127), it.optBoolean("on", true),
                    it.optString("kind", Reminder.KIND_CUSTOM)
                )
            } else defaultReminders()
            val planned = o.optJSONArray("planned").objs().map {
                PlannedSession(
                    it.optString("id", uid()), it.optLong("day"), it.optInt("start"), it.optInt("dur", 30),
                    it.optString("subject", "Other"), it.optString("focus"),
                    it.optBoolean("notify", true), it.optBoolean("done", false)
                )
            }
            val quests = if (o.has("quests")) o.optJSONArray("quests").objs().map {
                Quest(
                    it.optString("id", uid()), it.optString("title", "Quest"), it.optString("subject"),
                    it.optInt("min", 15), it.optBoolean("on", true)
                )
            } else defaultQuests()
            val qd = HashMap<Long, Set<String>>()
            o.optJSONArray("questDone").objs().forEach {
                qd[it.optLong("day")] = it.optJSONArray("ids").strs().toSet()
            }
            val words = o.optJSONArray("words").objs().map {
                Word(
                    it.optString("id", uid()), it.optString("word"), it.optString("meaning"),
                    it.optString("example"), it.optLong("created")
                )
            }
            val links = o.optJSONArray("userLinks").objs().map {
                UserLink(it.optString("id", uid()), it.optString("title"), it.optString("url"), it.optString("cat", "General"))
            }
            val tracks = o.optJSONArray("scholarTracks").objs().map {
                ScholarTrack(
                    it.optString("id"), it.optBoolean("fav"), it.optInt("status"),
                    it.optLong("deadline", -1L), it.optString("note")
                )
            }
            val subj = o.optJSONArray("subjects").strs().filter { it.isNotBlank() }
            return AppData(
                sessions = sessions,
                reminders = reminders,
                planned = planned,
                quests = quests,
                questDone = qd,
                words = words,
                userLinks = links,
                favLinks = o.optJSONArray("favLinks").strs().toSet(),
                scholarTracks = tracks,
                prepChecked = o.optJSONArray("prep").strs().toSet(),
                unlocked = o.optJSONArray("unlocked").strs().toSet(),
                subjects = if (subj.isEmpty()) DEFAULT_SUBJECTS else subj,
                name = o.optString("name"),
                dark = o.optBoolean("dark", true),
                academiaUrl = o.optString("academiaUrl"),
                scholarUrl = o.optString("scholarUrl"),
                askedNotif = o.optBoolean("askedNotif", false),
                timerStart = o.optLong("timerStart", 0L),
                timerSubject = o.optString("timerSubject", "Mathematics")
            )
        }
    }
}
