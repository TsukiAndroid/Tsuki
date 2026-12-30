package io.github.space4414.tsuki.tracker.data

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import io.github.space4414.tsuki.core.db.entity.MangaEntity
import io.github.space4414.tsuki.core.db.entity.MangaTagsEntity
import io.github.space4414.tsuki.core.db.entity.TagEntity

class TrackLogWithManga(
	@Embedded val trackLog: TrackLogEntity,
	@Relation(
		parentColumn = "manga_id",
		entityColumn = "manga_id"
	)
	val manga: MangaEntity,
	@Relation(
		parentColumn = "manga_id",
		entityColumn = "tag_id",
		associateBy = Junction(MangaTagsEntity::class)
	)
	val tags: List<TagEntity>,
)