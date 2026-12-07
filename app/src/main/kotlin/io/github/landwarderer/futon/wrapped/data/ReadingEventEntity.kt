package io.github.landwarderer.futon.wrapped.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Durable, local record of a completed chapter.
 *
 * Intentionally has no foreign key to history or manga: Wrapped history must
 * survive removal from the user's reading list. Snapshot fields preserve the
 * labels needed by a future recap even if source metadata changes.
 */
@Entity(
    tableName = "wrapped_reading_events",
    indices = [
        Index(value = ["occurred_at"]),
        Index(value = ["manga_id", "occurred_at"]),
        Index(value = ["chapter_id", "manga_id"]),
    ],
)
data class ReadingEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "manga_id") val mangaId: Long,
    @ColumnInfo(name = "chapter_id") val chapterId: Long,
    @ColumnInfo(name = "occurred_at") val occurredAt: Long,
    @ColumnInfo(name = "series_title") val seriesTitle: String,
    @ColumnInfo(name = "source_title") val sourceTitle: String,
    @ColumnInfo(name = "is_nsfw") val isNsfw: Boolean,
    @ColumnInfo(name = "content_type") val contentType: String = "UNKNOWN",
    @ColumnInfo(name = "chapter_number") val chapterNumber: Float? = null,
    @ColumnInfo(name = "genre_tags", defaultValue = "''") val genreTags: String = "",
    @ColumnInfo(name = "series_state", defaultValue = "'UNKNOWN'") val seriesState: String = "UNKNOWN",
)
