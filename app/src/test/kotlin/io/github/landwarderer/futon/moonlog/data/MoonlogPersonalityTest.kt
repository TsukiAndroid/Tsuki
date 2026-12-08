package io.github.landwarderer.futon.moonlog.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class MoonlogPersonalityTest {

    @Test
    fun nightOwlWinsWhenMostChaptersAreReadLateAtNight() {
        val events = listOf(
            event(1, 1, 1, 1),
            event(2, 2, 1, 2),
            event(3, 3, 1, 3),
            event(4, 4, 1, 4),
            event(5, 5, 1, 10),
        )
        val result = MoonlogPersonalityPicker.choose(events, emptyList(), 1)
        assertEquals("Night Owl", result.name)
        assertEquals("80% of your chapters were read after midnight.", result.stat)
    }

    @Test
    fun bingeReaderUsesLargestCalendarDay() {
        val events = (1..12).map { event(it.toLong(), it.toLong(), 1, 10) }
        val result = MoonlogPersonalityPicker.choose(events, emptyList(), 1)
        assertEquals("Binge Reader", result.name)
        assertEquals("Your biggest binge: 12 chapters in one day.", result.stat)
    }

    @Test
    fun completionistUsesSourceReportedFinishedState() {
        val events = (1..3).map { event(it.toLong(), it.toLong(), it.toLong(), 10, "FINISHED") }
        val result = MoonlogPersonalityPicker.choose(events, emptyList(), 3)
        assertEquals("Completionist", result.name)
        assertEquals("You finished 3 of the 3 series you started.", result.stat)
    }

    @Test
    fun loyalistUsesTheTopTwoSeriesReadingTimeShare() {
        val sessions = listOf(
            session(1, 1, 60 * 60_000L),
            session(2, 1, 30 * 60_000L),
            session(3, 2, 10 * 60_000L),
        )
        val result = MoonlogPersonalityPicker.choose(emptyList(), sessions, 2)
        assertEquals("Loyalist", result.name)
        assertTrue(result.stat.startsWith("100% of your reading time went to"))
    }

    @Test
    fun commuterUsesShortRegularSessions() {
        val sessions = (1..5).map { day ->
            session(day.toLong(), day.toLong(), 10 * 60_000L, day)
        }
        val result = MoonlogPersonalityPicker.choose(emptyList(), sessions, 5)
        assertEquals("Commuter", result.name)
        assertTrue(result.stat.contains("on 5 days this year."))
    }

    @Test
    fun fallbackIsExplorerWhenNoPatternIsStrongEnough() {
        val result = MoonlogPersonalityPicker.choose(emptyList(), emptyList(), 0)
        assertEquals("Explorer", result.name)
    }

    private fun event(
        id: Long,
        chapterId: Long,
        mangaId: Long,
        hour: Int,
        state: String = "UNKNOWN",
    ) = ReadingEventEntity(
        id = id,
        mangaId = mangaId,
        chapterId = chapterId,
        occurredAt = timestamp(2026, 0, 12, hour),
        seriesTitle = "Series $mangaId",
        sourceTitle = "Test source",
        isNsfw = false,
        seriesState = state,
    )

    private fun session(
        id: Long,
        mangaId: Long,
        duration: Long,
        day: Int = 1,
    ) = ReadingSessionEntity(
        id = id,
        mangaId = mangaId,
        startedAt = timestamp(2026, 0, day, 8),
        endedAt = timestamp(2026, 0, day, 8) + duration,
        durationMs = duration,
        pagesRead = 1,
        chaptersCompleted = 1,
        seriesTitle = "Series $mangaId",
        sourceTitle = "Test source",
        isNsfw = false,
    )

    private fun timestamp(year: Int, month: Int, day: Int, hour: Int) =
        Calendar.getInstance().apply {
            clear()
            set(year, month, day, hour, 30, 0)
        }.timeInMillis
}
