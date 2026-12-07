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
        WHERE started_at < :endExclusive AND ended_at >= :startInclusive
        ORDER BY started_at ASC
    """)
    abstract suspend fun getSessionsForYear(startInclusive: Long, endExclusive: Long): List<ReadingSessionEntity>

    @Query("SELECT COUNT(*) FROM wrapped_reading_events")
    abstract fun observeEventCount(): Flow<Int>

    @Query("DELETE FROM wrapped_reading_events")
    abstract suspend fun clearEvents()

    @Query("DELETE FROM wrapped_reading_sessions")
    abstract suspend fun clearSessions()
}
