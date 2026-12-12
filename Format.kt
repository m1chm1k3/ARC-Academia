package com.arc.academia.ui

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFmt = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)
private val shortFmt = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
private val monthFmt = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

fun fmtDur(min: Int): String = when {
    min <= 0 -> "0 min"
    min < 60 -> "$min min"
    min % 60 == 0 -> "${min / 60}h"
    else -> "${min / 60}h ${(min % 60).toString().padStart(2, '0')}m"
}

fun fmtTime(min: Int): String {
    val m = ((min % 1440) + 1440) % 1440
    return "${(m / 60).toString().padStart(2, '0')}:${(m % 60).toString().padStart(2, '0')}"
}

fun fmtHM(h: Int, m: Int): String = "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
fun fmtDate(day: Long): String = LocalDate.ofEpochDay(day).format(dateFmt)
fun fmtShort(day: Long): String = LocalDate.ofEpochDay(day).format(shortFmt)
fun fmtMonth(ym: java.time.YearMonth): String = ym.atDay(1).format(monthFmt)

fun greeting(): String {
    val h = LocalTime.now().hour
    return when {
        h < 5 -> "Good night"
        h < 12 -> "Good morning"
        h < 17 -> "Good afternoon"
        h < 22 -> "Good evening"
        else -> "Good night"
    }
}

fun nowMin(): Int = LocalTime.now().let { it.hour * 60 + it.minute }

val DOW_LETTERS = listOf("M", "T", "W", "T", "F", "S", "S")
val DOW_SHORT = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
