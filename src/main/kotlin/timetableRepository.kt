package com.example.com

import java.io.File

const val TIMETABLE_ENTRIES_PATH = "./data/timetable_entries.csv"

data class TimetableEntry(val username : String , val module : String , val weekday : Int , val start_time : Int , val duration : Int) {

    companion object {
        fun fromCSVRaw(raw : String) : TimetableEntry {
            val parts = raw.split(",")
            return TimetableEntry(parts[0].trim(), parts[1].trim(), parts[2].trim().toInt(), parts[3].trim().toInt(), parts[4].trim().toInt())
        } 
    }
}

object TimetableRepository {
    private fun readTimetableEntries() : List<TimetableEntry> {
        return File(TIMETABLE_ENTRIES_PATH).readLines().map { line : String -> TimetableEntry.fromCSVRaw(line) }.sortedBy { it.start_time}
    }
    
    fun getTimeTableEntriesForUser(username : String , weekday : Int) : List<TimetableEntry> {
        val timetableEntries = readTimetableEntries()
        return timetableEntries.filter { it.username == username }
    }
} 
