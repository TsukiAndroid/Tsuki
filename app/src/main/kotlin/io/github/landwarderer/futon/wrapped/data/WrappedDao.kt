package io.github.landwarderer.futon.wrapped.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
abstract class WrappedDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertCompletedChapter(event: ReadingEventEntity): Long

    @Insert
    abstract suspend fun insertSession(session: ReadingSessionEntity): Long

    @Query("""
        SELECT * FROM wrapped_reading_events
        WHERE occurred_at >= :startInclusive AND occurred_at < :endExclusive
        ORDER BY occurred_at ASC
    """)
    abstract suspend fun getEventsForYear(startInclusive: Long, endExclusive: Long): List<ReadingEventEntity>

    @Query("""
        SELECT * FROM wrapped_reading_sessions
        WHERE started_at >= :startInclusive AND started_at < :endExclusive
        ORDER BY started_at ASC
    """)
    abstract suspend fun getSessionsForYear(startInclusive: Long, endExclusive: Long): List<ReadingSessionEntity>

    @Query("SELECT COUNT(*) FROM wrapped_reading_events")
    abstract fun observeEventCount(): Flow<Int>

    @Query("DELETE FROM wrapped_reading_events")
    abstract suspend fun clearEvents()

    @Query("DELETE FROM wrapped_reading_sessions")
    abstract suspend fun clearSessions()

    @Query("DELETE FROM wrapped_reading_events WHERE occurred_at >= :timestamp")
    abstract suspend fun deleteEventsAfter(timestamp: Long)

    @Query("DELETE FROM wrapped_reading_sessions WHERE ended_at >= :timestamp")
    abstract suspend fun deleteSessionsEndingAfter(timestamp: Long)

    @Query("DELETE FROM wrapped_reading_events WHERE manga_id NOT IN (SELECT DISTINCT manga_id FROM favourites WHERE deleted_at = 0)")
    abstract suspend fun deleteEventsForNonFavorites()

    @Query("DELETE FROM wrapped_reading_sessions WHERE manga_id NOT IN (SELECT DISTINCT manga_id FROM favourites WHERE deleted_at = 0)")
    abstract suspend fun deleteSessionsForNonFavorites()
}
