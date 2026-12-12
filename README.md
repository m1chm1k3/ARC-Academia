# ARC Academia

Study reminders, streaks, session log, English course notes, scholarship info.
Kotlin + Jetpack Compose. Fully local data. No ads, no accounts.

## Build
Push this folder to GitHub. The workflow in `.github/workflows/build.yml` builds the APK.
Open the Actions tab, pick the latest run, and download the artifact `ARC-Academia-APK`.

## First setup in the app
1. Allow notifications when asked.
2. Settings > Claude projects: paste your Claude Academia and Claude Scholar project links.
3. Settings > Reliable reminders: open Battery and Autostart and allow the app (Xiaomi and similar phones).

## ARC hub integration
Read-only summary: content://com.arc.academia.provider/summary
Columns: app, today_minutes, streak, longest_streak, week_minutes, total_minutes, sessions, quests_done, quests_total
Deep link: arcacademia://open
