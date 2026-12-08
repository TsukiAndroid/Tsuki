package io.github.landwarderer.futon.moonlog.data

import java.util.Calendar

internal data class MoonlogPersonality(
    val name: String,
    val description: String,
    val stat: String,
)

internal object MoonlogPersonalityPicker {
    fun choose(
        events: List<ReadingEventEntity>,
        sessions: List<ReadingSessionEntity>,
        seriesCount: Int,
    ): MoonlogPersonality {
        val explorer = MoonlogPersonality(
            "Explorer",
            "Your library is a map and you're still drawing it. Always one more series to try before settling on a favorite.",
            "You sampled $seriesCount different series this year.",
        )
        val candidates = mutableListOf<Pair<Double, MoonlogPersonality>>()

        if (events.isNotEmpty()) {
            val night = events.count {
                val hour = Calendar.getInstance().apply { timeInMillis = it.occurredAt }.get(Calendar.HOUR_OF_DAY)
                hour >= 23 || hour in 0..4
            }
            val afterMidnight = events.count {
                Calendar.getInstance().apply { timeInMillis = it.occurredAt }.get(Calendar.HOUR_OF_DAY) in 0..4
            }
            val nightRatio = night.toDouble() / events.size
            if (nightRatio > 0.5) {
                candidates += nightRatio to MoonlogPersonality(
                    "Night Owl",
                    "The moon is your reading lamp. While everyone sleeps, you're three chapters deep and not planning to stop.",
                    "${(afterMidnight * 100.0 / events.size).toInt()}% of your chapters were read after midnight.",
                )
            }

            val dailyCounts = events.groupingBy { dayKey(it.occurredAt) }.eachCount()
            val biggestDay = dailyCounts.maxOfOrNull { it.value } ?: 0
            if (biggestDay >= 10) {
                candidates += minOf(1.0, biggestDay / 20.0) to MoonlogPersonality(
                    "Binge Reader",
                    "You don't read manga, you disappear into it. One chapter turns into twenty, and the snacks run out before the story does.",
                    "Your biggest binge: $biggestDay chapters in one day.",
                )
            }

            val startedIds = (events.map { it.mangaId } + sessions.map { it.mangaId }).distinct()
            val started = startedIds.size
            val finishedIds = events.groupBy { it.mangaId }.filterValues { rows ->
                rows.maxByOrNull { it.occurredAt }?.seriesState == "FINISHED"
            }.keys
            val finished = finishedIds.intersect(startedIds.toSet()).size
            val completionRate = if (started == 0) 0.0 else finished.toDouble() / started
            if (started >= 3 && completionRate >= 0.75) {
                candidates += completionRate to MoonlogPersonality(
                    "Completionist",
                    "You start it, you finish it. Dropped series keep you up at night, and you've left almost nothing behind.",
                    "You finished $finished of the $started series you started.",
                )
            }
        }

        if (seriesCount >= 8 && sessions.isNotEmpty()) {
            val timeBySeries = sessions.groupBy { it.mangaId }.mapValues { (_, rows) ->
                rows.sumOf { it.durationMs.coerceAtLeast(0L) }
            }
            val averageMinutes = if (timeBySeries.isEmpty()) Double.MAX_VALUE else timeBySeries.values.average() / 60_000.0
            if (timeBySeries.size >= 8 && averageMinutes <= 45.0) {
                val breadth = (seriesCount / 20.0).coerceIn(0.0, 1.0)
                val shortness = (1.0 - averageMinutes / 45.0).coerceIn(0.0, 1.0)
                candidates += (0.5 + breadth * 0.5) * (0.5 + shortness * 0.5) to explorer
            }
        }

        val totalTime = sessions.sumOf { it.durationMs.coerceAtLeast(0L) }
        if (totalTime > 0L) {
            val timeBySeries = sessions.groupBy { it.mangaId }.mapValues { (_, rows) ->
                rows.sumOf { it.durationMs.coerceAtLeast(0L) }
            }
            val sortedTime = timeBySeries.entries.sortedByDescending { it.value }
            val topTwoShare = sortedTime.take(2).sumOf { it.value }.toDouble() / totalTime
            if (topTwoShare >= 0.60) {
                val topSeries = sortedTime.firstOrNull()
                val topId = topSeries?.key
                val topShare = (topSeries?.value ?: 0L).toDouble() / totalTime
                val title = sessions.firstOrNull { it.mangaId == topId }?.seriesTitle ?: "your favorite series"
                candidates += topTwoShare to MoonlogPersonality(
                    "Loyalist",
                    "You found your story and stayed. Other series come and go, but you never miss a new chapter of your favorite.",
                    "${(topShare * 100).toInt()}% of your reading time went to $title.",
                )
            }
        }

        if (sessions.size >= 5) {
            val shortRatio = sessions.count { it.durationMs in 1L..900_000L }.toDouble() / sessions.size
            val hours = sessions.groupingBy {
                Calendar.getInstance().apply { timeInMillis = it.startedAt }.get(Calendar.HOUR_OF_DAY)
            }.eachCount()
            val peak = hours.maxByOrNull { it.value }
            val peakRatio = (peak?.value ?: 0).toDouble() / sessions.size
            val days = sessions.map { dayKey(it.startedAt) }.distinct().size
            if (shortRatio >= 0.60 && peakRatio >= 0.40 && days >= 5) {
                val hour = peak?.key ?: 12
                val displayHour = if (hour % 12 == 0) 12 else hour % 12
                val suffix = if (hour < 12) "AM" else "PM"
                candidates += ((shortRatio + peakRatio) / 2.0) to MoonlogPersonality(
                    "Commuter",
                    "Quick chapters between stops, steady as a train timetable. You turn spare minutes into a whole reading life.",
                    "You read at around $displayHour $suffix on $days days this year.",
                )
            }
        }

        return candidates.maxByOrNull { it.first }?.second ?: explorer
    }

    private fun dayKey(timestamp: Long): Long = Calendar.getInstance().apply {
        timeInMillis = timestamp
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
