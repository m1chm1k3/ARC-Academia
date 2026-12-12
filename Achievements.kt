package com.arc.academia.data

data class AchievementDef(
    val id: String,
    val title: String,
    val desc: String,
    val target: Int,
    val icon: String,
    val progress: (Derived) -> Int
)

object Achievements {
    val all: List<AchievementDef> = listOf(
        AchievementDef("first", "First Step", "Log your first study session", 1, "start") { it.d.sessions.size },
        AchievementDef("s10", "Getting Warm", "Log 10 study sessions", 10, "book") { it.d.sessions.size },
        AchievementDef("s50", "Regular", "Log 50 study sessions", 50, "book") { it.d.sessions.size },
        AchievementDef("s200", "Veteran", "Log 200 study sessions", 200, "trophy") { it.d.sessions.size },
        AchievementDef("st3", "Spark", "Reach a 3-day streak", 3, "fire") { it.longestStreak },
        AchievementDef("st7", "One Week Strong", "Reach a 7-day streak", 7, "fire") { it.longestStreak },
        AchievementDef("st14", "Fortnight", "Reach a 14-day streak", 14, "fire") { it.longestStreak },
        AchievementDef("st30", "Monthly Master", "Reach a 30-day streak", 30, "fire") { it.longestStreak },
        AchievementDef("st60", "Unstoppable", "Reach a 60-day streak", 60, "bolt") { it.longestStreak },
        AchievementDef("st100", "Centurion", "Reach a 100-day streak", 100, "trophy") { it.longestStreak },
        AchievementDef("st365", "A Full Year", "Reach a 365-day streak", 365, "trophy") { it.longestStreak },
        AchievementDef("h5", "Five Hours In", "Study 5 hours in total", 5, "clock") { it.totalMin / 60 },
        AchievementDef("h25", "Quarter Century", "Study 25 hours in total", 25, "clock") { it.totalMin / 60 },
        AchievementDef("h100", "Hundred Hours", "Study 100 hours in total", 100, "clock") { it.totalMin / 60 },
        AchievementDef("h250", "Deep Diver", "Study 250 hours in total", 250, "clock") { it.totalMin / 60 },
        AchievementDef("h500", "Scholar", "Study 500 hours in total", 500, "trophy") { it.totalMin / 60 },
        AchievementDef("marathon", "Marathon", "Finish a single session of 2 hours or more", 120, "bolt") {
            it.d.sessions.maxOfOrNull { s -> s.durationMin } ?: 0
        },
        AchievementDef("early", "Early Bird", "Start a session before 06:00", 1, "sun") {
            it.d.sessions.count { s -> s.startMin < 360 }
        },
        AchievementDef("owl", "Night Owl", "Finish a session at 22:00 or later", 1, "moon") {
            it.d.sessions.count { s -> s.endMin >= 1320 || s.endMin < s.startMin }
        },
        AchievementDef("subjects5", "Well Rounded", "Study 5 different subjects", 5, "target") {
            it.d.sessions.map { s -> s.subject.lowercase() }.toSet().size
        },
        AchievementDef("eng10", "English Explorer", "Study English for 10 hours", 10, "globe") {
            it.d.sessions.filter { s -> s.subject.equals("English", true) }.sumOf { s -> s.durationMin } / 60
        },
        AchievementDef("eng50", "English Fluent Path", "Study English for 50 hours", 50, "globe") {
            it.d.sessions.filter { s -> s.subject.equals("English", true) }.sumOf { s -> s.durationMin } / 60
        },
        AchievementDef("words50", "Word Collector", "Save 50 words in your word bank", 50, "word") { it.d.words.size },
        AchievementDef("words200", "Walking Dictionary", "Save 200 words in your word bank", 200, "word") { it.d.words.size },
        AchievementDef("focus10", "Laser Focus", "Rate 10 sessions with five stars", 10, "target") {
            it.d.sessions.count { s -> s.rating == 5 }
        },
        AchievementDef("quest10", "Quest Hunter", "Complete daily quests on 10 different days", 10, "target") { it.qualifying.size },
        AchievementDef("quest50", "Quest Master", "Complete daily quests on 50 different days", 50, "trophy") { it.qualifying.size },
        AchievementDef("planner", "Planner", "Complete 5 planned sessions", 5, "clock") { it.d.planned.count { p -> p.done } },
        AchievementDef("scholar3", "Dream Big", "Shortlist 3 scholarships", 3, "star") { it.d.scholarTracks.count { t -> t.favorite } },
        AchievementDef("prep10", "Prepared", "Check off 10 items in the prep plan", 10, "star") { it.d.prepChecked.size }
    )

    fun earned(dv: Derived): Set<String> = all.filter { it.progress(dv) >= it.target }.map { it.id }.toSet()
}
