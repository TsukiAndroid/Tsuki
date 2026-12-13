package io.github.landwarderer.futon.achievements.domain

import io.github.landwarderer.futon.achievements.data.AchievementStore
import io.github.landwarderer.futon.achievements.data.ProfileStore
import io.github.landwarderer.futon.core.db.MangaDatabase
import io.github.landwarderer.futon.customsource.data.CustomSourcesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Works out achievements from data that already lives on the device (the
 * Moonlog reading sessions and events, library, bookmarks and sources) and
 * remembers when each one was unlocked.
 */
@Singleton
class AchievementsRepository @Inject constructor(
    private val db: MangaDatabase,
    private val customSources: CustomSourcesRepository,
    private val store: AchievementStore,
    private val profileStore: ProfileStore,
) {

    private val mutex = Mutex()

    /** Full picture for the Profile screen. Also records newly unlocked achievements. */
    suspend fun snapshot(): AchievementSnapshot = mutex.withLock {
        withContext(Dispatchers.IO) { buildSnapshot() }
    }

    /** Silently checks for new unlocks and returns only the ones that are new. */
    suspend fun checkUnlocks(): List<Achievement> = snapshot().newlyUnlocked

    private suspend fun buildSnapshot(): AchievementSnapshot {
        val stats = loadStats()
        val catalog = AchievementCatalog.all

        // Regular achievements first, then meta ones that depend on the unlocked count.
        val regular = catalog.filter { it.metric != AchievementMetric.UNLOCKED_COUNT }
        val regularUnlocked = regular.count { stats.valueOf(it.metric, 0) >= it.target }
        val currentValues = catalog.associate { it.id to stats.valueOf(it.metric, regularUnlocked) }
        val unlockedNow = catalog.filter { (currentValues[it.id] ?: 0) >= it.target }

        val saved = store.unlocked().toMutableMap()
        val now = System.currentTimeMillis()
        val isFirstRun = !store.isInitialized
        val newlyUnlocked = ArrayList<Achievement>()
        var changed = false
        for (achievement in unlockedNow) {
            if (achievement.id !in saved) {
                saved[achievement.id] = now
                changed = true
                if (!isFirstRun) newlyUnlocked += achievement
            }
        }
        if (changed) store.saveUnlocked(saved)
        if (isFirstRun) store.isInitialized = true

        val items = catalog.map { achievement ->
            AchievementProgress(
                achievement = achievement,
                current = currentValues[achievement.id] ?: 0,
                unlockedAt = saved[achievement.id],
            )
        }
        val unlockedXp = items.filter { it.isUnlocked }.sumOf { it.achievement.xp.toLong() }
        val xp = stats.chapters * 5L + stats.pages / 10L + stats.minutes + unlockedXp
        return AchievementSnapshot(
            stats = stats,
            items = items,
            xp = xp,
            level = LevelSystem.forXp(xp),
            newlyUnlocked = newlyUnlocked,
        )
    }

    private suspend fun loadStats(): AchievementStats {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val sessions = runCatching { db.getMoonlogDao().getSessionsForYear(0L, Long.MAX_VALUE) }
            .getOrDefault(emptyList())
        val events = runCatching { db.getMoonlogDao().getEventsForYear(0L, Long.MAX_VALUE) }
            .getOrDefault(emptyList())

        val days = HashSet<LocalDate>()
        val seriesIds = HashSet<Long>()
        val sources = HashSet<String>()
        var night = 0
        var early = 0
        var witching = 0
        var pages = 0
        var totalMs = 0L
        var longestMs = 0L
        var firstTimestamp = Long.MAX_VALUE

        for (session in sessions) {
            val start = Instant.ofEpochMilli(session.startedAt).atZone(zone)
            days += start.toLocalDate()
            val hour = start.hour
            if (hour in 0..4) night++
            if (hour in 5..7) early++
            if (hour == 3) witching++
            pages += session.pagesRead
            totalMs += session.durationMs
            if (session.durationMs > longestMs) longestMs = session.durationMs
            if (session.startedAt < firstTimestamp) firstTimestamp = session.startedAt
            seriesIds += session.mangaId
            if (session.sourceTitle.isNotBlank()) sources += session.sourceTitle
        }
        for (event in events) {
            seriesIds += event.mangaId
            if (event.sourceTitle.isNotBlank()) sources += event.sourceTitle
            if (event.occurredAt < firstTimestamp) firstTimestamp = event.occurredAt
        }

        val streak = StreakCalculator.compute(days, today)
        val daysSinceFirst = if (firstTimestamp == Long.MAX_VALUE) {
            0
        } else {
            ChronoUnit.DAYS.between(Instant.ofEpochMilli(firstTimestamp).atZone(zone).toLocalDate(), today)
                .toInt().coerceAtLeast(0)
        }

        val library = runCatching { db.getFavouritesDao().observeMangaCount().first() }.getOrDefault(0)
        val bookmarks = runCatching {
            db.getBookmarksDao().observe().first().values.sumOf { it.size }
        }.getOrDefault(0)
        val history = runCatching { db.getHistoryDao().getCount() }.getOrDefault(0)
        val custom = runCatching { customSources.getAll().size }.getOrDefault(0)

        return AchievementStats(
            chapters = events.size,
            pages = pages,
            minutes = (totalMs / 60_000L).toInt(),
            currentStreak = streak.current,
            bestStreak = streak.best,
            nightSessions = night,
            earlySessions = early,
            witchingSessions = witching,
            longestSessionMinutes = (longestMs / 60_000L).toInt(),
            activeDays = days.size,
            daysSinceFirstRead = daysSinceFirst,
            series = seriesIds.size,
            sources = sources.size,
            customSources = custom,
            library = library,
            bookmarks = bookmarks,
            history = history,
            profileComplete = profileStore.displayName.isNotBlank() && profileStore.hasAvatar,
        )
    }
}
