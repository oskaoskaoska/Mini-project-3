package com.example.com

import kotlinx.coroutines.selects.select
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale
import java.time.format.TextStyle
import java.time.format.DateTimeFormatter

const val TIMETABLE_ENTRIES_PATH = "./data/timetable_entries.csv"

data class TimetableEntry(
    val username: String,
    val module: String,
    val weekday: Int,
    val start_time: Int,
    val duration: Int
) {

    companion object {
        fun fromCSVRaw(raw: String): TimetableEntry {
            val parts = raw.split(",")
            return TimetableEntry(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim().toInt(),
                parts[3].trim().toInt(),
                parts[4].trim().toInt()
            )
        }
    }
}

object TimetableRepository {
    private fun readTimetableEntries(): List<TimetableEntry> {
        return File(TIMETABLE_ENTRIES_PATH).readLines().drop(1).map { line: String -> TimetableEntry.fromCSVRaw(line) }
            .sortedBy { it.start_time }
    }

    fun getTimeTableEntriesForUser(username: String): List<TimetableEntry> {
        val timetableEntries = readTimetableEntries()
        return timetableEntries.filter { it.username == username }
    }
}

fun formatMilitaryInt(hhmm: Int): String {
    val time = LocalTime.parse(String.format("%04d", hhmm), DateTimeFormatter.ofPattern("HHmm"))
    return time.format(DateTimeFormatter.ofPattern("HH:mm"))
}

fun formatDurationInt(duration: Int): String {
    val hours: Int = duration / 60
    val minutes: Int = duration - (hours * 60)
    return "${hours}hrs ${if (minutes == 0) "" else "and ${minutes}min"}"
}

fun getNextClass(username: String): String {
    val classes = TimetableRepository.getTimeTableEntriesForUser(username).listIterator()
    val now = LocalDateTime.now()
    var weekday = now.dayOfWeek.value - 1
    var hhmm = now.hour * 100 + now.minute

    while (true) {
        if (!classes.hasNext()) break

        val next = classes.next()
        if (next.weekday <= weekday && (next.start_time) <= hhmm) {
            continue
        }

        return "Next class at ${formatMilitaryInt(next.start_time)} on ${
            DayOfWeek.of(next.weekday + 1).getDisplayName(TextStyle.FULL, Locale.getDefault())
        } for ${formatDurationInt(next.duration)}"
    }

    return "No upcoming classes"
}

