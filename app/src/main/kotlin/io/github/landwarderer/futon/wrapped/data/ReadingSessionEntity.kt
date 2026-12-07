package io.github.landwarderer.futon.wrapped.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One reader-lifecycle session. Duration is measured only while the reader is
 * open; it is not intended to claim foreground attention during inactivity.
 */
@Entity(
    tableName = "wrapped_reading_sessions",
    indices = [
        Index(value = ["started_at"]),
        Index(value = ["manga_id", "started_at"]),
        Index(value = ["legacy_key"], unique = true),
    ],
)
data class ReadingSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "manga_id") val mangaId: Long,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "ended_at") val endedAt: Long,
    @ColumnInfo(name = "duration_ms") val durationMs: Long,
    @ColumnInfo(name = "pages_read") val pagesRead: Int,
    @ColumnInfo(name = "chapters_completed") val chaptersCompleted: Int,
    @ColumnInfo(name = "series_title") val seriesTitle: String,
    @ColumnInfo(name = "source_title") val sourceTitle: String,
    @ColumnInfo(name = "is_nsfw") val isNsfw: Boolean,
    @ColumnInfo(name = "content_type") val contentType: String = "UNKNOWN",
    @ColumnInfo(name = "legacy_key") val legacyKey: String? = null,
)
