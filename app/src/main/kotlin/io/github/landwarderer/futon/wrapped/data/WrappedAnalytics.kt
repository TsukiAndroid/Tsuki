package io.github.landwarderer.futon.moonlog.data

import java.util.Calendar

/**
 * Date helpers deliberately use java.util.Calendar so Moonlog works on the
 * app's Android 6+ minimum without requiring newer platform date APIs.
 */
internal object MoonlogAnalytics {
    fun durationWithinYear(startedAt: Long, endedAt: Long, yearStart: Long, yearEnd: Long): Long {
        val clippedStart = maxOf(startedAt, yearStart)
        val clippedEnd = minOf(endedAt, yearEnd)
        return (clippedEnd - clippedStart).coerceAtLeast(0L)
    }

    fun calendarYearBounds(year: Int): Pair<Long, Long> {
        val start = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, Calendar.JANUARY)
            set(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis
        val end = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year + 1)
            set(Calendar.MONTH, Calendar.JANUARY)
            set(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis
        return start to end
    }
}
