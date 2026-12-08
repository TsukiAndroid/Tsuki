package io.github.landwarderer.futon.wrapped.data
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
/** One-time estimate of pre-Wrapped progress, kept separate from dated chapter events. */
@Entity(tableName = "wrapped_legacy_progress")
data class LegacyProgressEntity(
    @PrimaryKey @ColumnInfo(name = "manga_id") val mangaId: Long,
    @ColumnInfo(name = "estimated_chapters") val estimatedChapters: Int,
    @ColumnInfo(name = "series_title") val seriesTitle: String,
    @ColumnInfo(name = "source_title") val sourceTitle: String,
    @ColumnInfo(name = "is_nsfw") val isNsfw: Boolean,
    @ColumnInfo(name = "last_read_at") val lastReadAt: Long,
)
