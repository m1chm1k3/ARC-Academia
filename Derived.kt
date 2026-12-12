package com.arc.academia.data

import kotlin.math.roundToInt

data class Efficiency(
    val score: Int,
    val consistency: Float,
    val goals: Float,
    val focus: Float?,
    val depth: Float,
    val tier: String
)

/** Everything computed from [AppData]. Nothing here is stored, so back-dated logs always rebuild streaks and quests. */
class Derived(val d: AppData, val today: Long) {
    val byDay: Map<Long, Int>
    val byDaySubject: Map<Long, Map<String, Int>>
    val totalMin: Int
    val qualifying: Set<Long>
    val currentStreak: Int
    val longestStreak: Int

    init {
        val m = HashMap<Long, Int>()
        val ms = HashMap<Long, HashMap<String, Int>>()
        var tot = 0
        for (s in d.sessions) {
            val dur = s.durationMin
            m[s.epochDay] = (m[s.epochDay] ?: 0) + dur
            val sub = ms.getOrPut(s.epochDay) { HashMap() }
            val key = s.subject.lowercase()
            sub[key] = (sub[key] ?: 0) + dur
            tot += dur
        }
        byDay = m
        byDaySubject = ms
        totalMin = tot

        val candidates = HashSet<Long>()
        candidates.addAll(m.keys)
        candidates.addAll(d.questDone.keys)
        val q = HashSet<Long>()
        for (day in candidates) if (day <= today && dayQualifies(day)) q.add(day)
        qualifying = q

        var cur = 0
        var dd = if (q.contains(today)) today else today - 1
        while (q.contains(dd)) {
            cur++
            dd--
        }
        currentStreak = cur

        var longest = 0
        var run = 0
        var prev = Long.MIN_VALUE
        for (x in q.sorted()) {
            run = if (x == prev + 1) run + 1 else 1
            if (run > longest) longest = run
            prev = x
        }
        longestStreak = longest
    }

    fun minutesOn(day: Long): Int = byDay[day] ?: 0

    fun questMinutes(day: Long, q: Quest): Int =
        if (q.subject.isBlank()) minutesOn(day) else (byDaySubject[day]?.get(q.subject.lowercase()) ?: 0)

    fun questAuto(day: Long, q: Quest): Boolean = questMinutes(day, q) >= q.minutes
    fun questManual(day: Long, q: Quest): Boolean = d.questDone[day]?.contains(q.id) == true
    fun questDone(day: Long, q: Quest): Boolean = questAuto(day, q) || questManual(day, q)

    fun dayQualifies(day: Long): Boolean {
        val qs = d.quests.filter { it.enabled }
        return if (qs.isEmpty()) minutesOn(day) > 0 else qs.any { questDone(day, it) }
    }

    fun sessionsOn(day: Long): List<StudySession> =
        d.sessions.filter { it.epochDay == day }.sortedBy { it.startMin }

    fun minutesInRange(from: Long, to: Long): Int {
        var t = 0
        for ((k, v) in byDay) if (k in from..to) t += v
        return t
    }

    fun efficiency(fromDay: Long, toDay: Long): Efficiency {
        val first = d.sessions.minOfOrNull { it.epochDay } ?: toDay
        val from = maxOf(fromDay, first)
        val days = (toDay - from + 1).coerceAtLeast(1)
        val inRange = d.sessions.filter { it.epochDay in from..toDay }
        val active = inRange.map { it.epochDay }.toSet().size
        val consistency = (active.toFloat() / days).coerceIn(0f, 1f)
        val goals = (qualifying.count { it in from..toDay }.toFloat() / days).coerceIn(0f, 1f)
        val rated = inRange.filter { it.rating > 0 }
        val focus = if (rated.isEmpty()) null else rated.sumOf { it.rating }.toFloat() / rated.size / 5f
        val total = inRange.sumOf { it.durationMin }
        val deep = inRange.filter { it.durationMin >= 25 }.sumOf { it.durationMin }
        val depth = if (total == 0) 0f else deep.toFloat() / total
        var w = 0.35f + 0.35f + 0.10f
        var acc = consistency * 0.35f + goals * 0.35f + depth * 0.10f
        if (focus != null) {
            w += 0.20f
            acc += focus * 0.20f
        }
        val score = ((acc / w) * 100f).roundToInt().coerceIn(0, 100)
        val tier = when {
            inRange.isEmpty() -> "No data yet"
            score < 25 -> "Warming up"
            score < 50 -> "Building"
            score < 75 -> "Strong"
            else -> "Elite"
        }
        return Efficiency(score, consistency, goals, focus, depth, tier)
    }
}
