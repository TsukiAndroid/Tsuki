package io.github.landwarderer.futon.moonlog.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class MoonlogAnalyticsTest {

    @Test
    fun sessionDurationIsClippedToSelectedCalendarYear() {
        assertEquals(30_000L, MoonlogAnalytics.durationWithinYear(90_000L, 150_000L, 120_000L, 200_000L))
        assertEquals(0L, MoonlogAnalytics.durationWithinYear(10L, 20L, 30L, 40L))
    }

    @Test
    fun calendarYearBoundsAreHalfOpenAndUseLocalCalendarYear() {
        val (start, end) = MoonlogAnalytics.calendarYearBounds(2024)
        val startCalendar = Calendar.getInstance().apply { timeInMillis = start }
        val endCalendar = Calendar.getInstance().apply { timeInMillis = end }

        assertEquals(2024, startCalendar.get(Calendar.YEAR))
        assertEquals(Calendar.JANUARY, startCalendar.get(Calendar.MONTH))
        assertEquals(1, startCalendar.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, startCalendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(2025, endCalendar.get(Calendar.YEAR))
        assertEquals(Calendar.JANUARY, endCalendar.get(Calendar.MONTH))
        assertEquals(1, endCalendar.get(Calendar.DAY_OF_MONTH))
    }
}
