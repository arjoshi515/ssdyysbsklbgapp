package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa

import java.util.Calendar

object KotiJapaWeeks {

    val weekStartDates: List<Calendar> =
        ParticipantJapaEntity.WEEK_COLUMN_NAMES.map { parseWeekStart(it) }

    private fun parseWeekStart(columnName: String): Calendar {
        val parts = columnName.split('_')
        require(parts.size >= 4) { "Invalid week column: $columnName" }
        val day = parts[parts.size - 3].toInt()
        val month = parts[parts.size - 2].toInt() - 1
        val year = parts[parts.size - 1].toInt()
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    private fun startOfToday(): Calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    /** Index 0 = w01 … 15 = w16 for the yagna week that contains today. */
    fun currentWeekIndex(): Int {
        val today = startOfToday()
        var index = 0
        for (i in weekStartDates.indices) {
            if (!today.before(weekStartDates[i])) {
                index = i
            }
        }
        return index.coerceIn(0, weekStartDates.lastIndex)
    }

    fun labelForIndex(index: Int): String =
        ParticipantJapaEntity.WEEK_LABELS.getOrElse(index) { "Week ${index + 1}" }

    /** Week 1 through the current yagna week (no future weeks). */
    fun trackerVisibleWeekIndices(): List<Int> {
        val current = currentWeekIndex()
        return (0..current).toList()
    }
}