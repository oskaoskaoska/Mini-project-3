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

fun Int.hhmmToMinutes() = (this / 100) * 60 + this % 100
fun Int.minutesToHhmm() = (this / 60) * 100 + this % 60
 
data class TimetableEntry(
    val username: String,
    val module: String,
    val weekday: Int, // Weekday as Int starting from monday = 0
    val start_time: Int, // Start time in minutes since midnight
    val duration: Int // Duration in minutes
) {

    companion object {
        fun fromCSVRaw(raw: String): TimetableEntry {
            val parts = raw.split(",")
            return TimetableEntry(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim().toInt(),
                parts[3].trim().toInt().hhmmToMinutes(),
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

    fun getTimeTableEntriesForUserOnDay(username : String , day : Int) : List<TimetableEntry> {
        val entries = this.getTimeTableEntriesForUser(username)
        return entries.filter { it.weekday == day }
    }
}

fun formatTimeFromMinutes(min : Int) = "%02d:%02d".format(min/60 , min % 60)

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

        return "Next class at ${formatTimeFromMinutes(next.start_time)} on ${
            DayOfWeek.of(next.weekday + 1).getDisplayName(TextStyle.FULL, Locale.getDefault())
        } for ${next.duration} minutes"
    }

    return "No upcoming classes"
}

