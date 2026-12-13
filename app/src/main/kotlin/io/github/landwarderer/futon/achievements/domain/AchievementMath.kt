package io.github.landwarderer.futon.achievements.domain

import java.time.LocalDate
import kotlin.math.sqrt

/** Pure helpers (no Android dependencies) so they can be unit tested. */
object StreakCalculator {

    data class Result(val current: Int, val best: Int)

    /**
     * @param days every distinct local day on which something was read
     * @param today the current local day
     *
     * The current streak is still alive if you read today OR yesterday, so a
     * streak is not shown as broken before you had a chance to read today.
     */
    fun compute(days: Collection<LocalDate>, today: LocalDate): Result {
        if (days.isEmpty()) return Result(0, 0)
        val sorted = days.toSortedSet()
        var best = 0
        var run = 0
        var previous: LocalDate? = null
        for (day in sorted) {
            run = if (previous != null && previous.plusDays(1) == day) run + 1 else 1
            if (run > best) best = run
            previous = day
        }
        var current = 0
        var cursor = if (sorted.contains(today)) today else today.minusDays(1)
        while (sorted.contains(cursor)) {
            current++
            cursor = cursor.minusDays(1)
        }
        return Result(current, best)
    }
}

/** XP to level mapping. Level n needs 50 * (n - 1)^2 XP in total. */
object LevelSystem {

    const val RANK_COUNT = 6

    data class Level(
        val level: Int,
        val xpIntoLevel: Long,
        val xpForLevel: Long,
        val rankIndex: Int,
    ) {
        val progress: Float
            get() = if (xpForLevel <= 0L) 1f else (xpIntoLevel.toFloat() / xpForLevel).coerceIn(0f, 1f)
    }

    fun xpToReach(level: Int): Long {
        val n = (level - 1).coerceAtLeast(0).toLong()
        return 50L * n * n
    }

    fun forXp(xp: Long): Level {
        val safe = xp.coerceAtLeast(0L)
        var level = sqrt(safe / 50.0).toInt() + 1
        while (xpToReach(level + 1) <= safe) level++
        while (level > 1 && xpToReach(level) > safe) level--
        val start = xpToReach(level)
        val next = xpToReach(level + 1)
        return Level(level, safe - start, next - start, rankFor(level))
    }

    /** 0 = New Moon ... 5 = Supermoon. */
    fun rankFor(level: Int): Int = when {
        level >= 25 -> 5
        level >= 15 -> 4
        level >= 10 -> 3
        level >= 6 -> 2
        level >= 3 -> 1
        else -> 0
    }
}
