package io.github.landwarderer.futon.achievements.domain

import androidx.annotation.StringRes
import io.github.landwarderer.futon.R

enum class AchievementCategory(@StringRes val titleRes: Int) {
    READING(R.string.ach_cat_reading),
    STREAKS(R.string.ach_cat_streaks),
    HABITS(R.string.ach_cat_habits),
    EXPLORER(R.string.ach_cat_explorer),
    LIBRARY(R.string.ach_cat_library),
    SPECIAL(R.string.ach_cat_special),
}

/** What an achievement measures. Each one maps to a number in [AchievementStats]. */
enum class AchievementMetric {
    CHAPTERS,
    MINUTES,
    BEST_STREAK,
    NIGHT_SESSIONS,
    EARLY_SESSIONS,
    WITCHING_SESSIONS,
    LONGEST_SESSION_MINUTES,
    ACTIVE_DAYS,
    DAYS_SINCE_FIRST_READ,
    SERIES,
    SOURCES,
    CUSTOM_SOURCES,
    LIBRARY,
    BOOKMARKS,
    PROFILE_COMPLETE,

    /** Meta metric: how many other achievements are unlocked. */
    UNLOCKED_COUNT,
}

/** Everything the achievement rules look at, gathered from local data only. */
data class AchievementStats(
    val chapters: Int = 0,
    val pages: Int = 0,
    val minutes: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val nightSessions: Int = 0,
    val earlySessions: Int = 0,
    val witchingSessions: Int = 0,
    val longestSessionMinutes: Int = 0,
    val activeDays: Int = 0,
    val daysSinceFirstRead: Int = 0,
    val series: Int = 0,
    val sources: Int = 0,
    val customSources: Int = 0,
    val library: Int = 0,
    val bookmarks: Int = 0,
    val history: Int = 0,
    val profileComplete: Boolean = false,
) {

    fun valueOf(metric: AchievementMetric, unlockedCount: Int): Int = when (metric) {
        AchievementMetric.CHAPTERS -> chapters
        AchievementMetric.MINUTES -> minutes
        AchievementMetric.BEST_STREAK -> bestStreak
        AchievementMetric.NIGHT_SESSIONS -> nightSessions
        AchievementMetric.EARLY_SESSIONS -> earlySessions
        AchievementMetric.WITCHING_SESSIONS -> witchingSessions
        AchievementMetric.LONGEST_SESSION_MINUTES -> longestSessionMinutes
        AchievementMetric.ACTIVE_DAYS -> activeDays
        AchievementMetric.DAYS_SINCE_FIRST_READ -> daysSinceFirstRead
        AchievementMetric.SERIES -> series
        AchievementMetric.SOURCES -> sources
        AchievementMetric.CUSTOM_SOURCES -> customSources
        AchievementMetric.LIBRARY -> library
        AchievementMetric.BOOKMARKS -> bookmarks
        AchievementMetric.PROFILE_COMPLETE -> if (profileComplete) 1 else 0
        AchievementMetric.UNLOCKED_COUNT -> unlockedCount
    }
}

data class Achievement(
    val id: String,
    val category: AchievementCategory,
    val metric: AchievementMetric,
    val target: Int,
    val xp: Int,
    val emoji: String,
    val isHidden: Boolean,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
)

data class AchievementProgress(
    val achievement: Achievement,
    val current: Int,
    /** Epoch millis, or null while locked. */
    val unlockedAt: Long?,
) {
    val isUnlocked: Boolean
        get() = current >= achievement.target

    val shownValue: Int
        get() = current.coerceAtMost(achievement.target)

    val fraction: Float
        get() = if (achievement.target <= 0) 1f else (shownValue.toFloat() / achievement.target).coerceIn(0f, 1f)
}

data class AchievementSnapshot(
    val stats: AchievementStats,
    val items: List<AchievementProgress>,
    val xp: Long,
    val level: LevelSystem.Level,
    val newlyUnlocked: List<Achievement>,
) {
    val unlockedCount: Int
        get() = items.count { it.isUn
          locked }
}
