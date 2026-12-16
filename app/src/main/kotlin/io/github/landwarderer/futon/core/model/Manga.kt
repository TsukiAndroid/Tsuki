package io.github.landwarderer.futon.core.model

import android.content.res.Resources
import android.net.Uri
import android.text.SpannableStringBuilder
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.collection.MutableObjectIntMap
import androidx.core.os.LocaleListCompat
import androidx.core.text.buildSpannedString
import androidx.core.text.strikeThrough
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.ui.model.MangaOverride
import io.github.landwarderer.futon.core.util.ext.iterator
import io.github.landwarderer.futon.details.ui.model.ChapterListItem
import org.koitharu.kotatsu.parsers.model.ContentRating
import org.koitharu.kotatsu.parsers.model.Demographic
import org.koitharu.kotatsu.parsers.model.Manga
import org.koitharu.kotatsu.parsers.model.MangaChapter
import org.koitharu.kotatsu.parsers.model.MangaListFilter
import org.koitharu.kotatsu.parsers.model.ParserMangaSource
import org.koitharu.kotatsu.parsers.model.MangaSource
import org.koitharu.kotatsu.parsers.model.MangaState
import org.koitharu.kotatsu.parsers.util.findById
import org.koitharu.kotatsu.parsers.util.ifNullOrEmpty
import org.koitharu.kotatsu.parsers.util.mapToSet
import com.google.android.material.R as materialR

@JvmName("mangaIds")
fun Collection<Manga>.ids() = mapToSet { it.id }

fun Collection<Manga>.distinctById() = distinctBy { it.id }

@JvmName("chaptersIds")
fun Collection<MangaChapter>.ids() = mapToSet { it.id }

fun Collection<ChapterListItem>.countChaptersByBranch(): Int {
        if (size <= 1) {
                return size
        }
        val acc = MutableObjectIntMap<String?>()
        for (item in this) {
                val branch = item.chapter.branch
                acc[branch] = acc.getOrDefault(branch, 0) + 1
        }
        var max = 0
        acc.forEachValue { x -> if (x > max) max = x }
        return max
}

@get:StringRes
val MangaState.titleResId: Int
        get() = when (this) {
                MangaState.ONGOING -> R.string.state_ongoing
                MangaState.FINISHED -> R.string.state_finished
                MangaState.ABANDONED -> R.string.state_abandoned
                MangaState.PAUSED -> R.string.state_paused
                MangaState.UPCOMING -> R.string.state_upcoming
                MangaState.RESTRICTED -> R.string.unavailable
        }

@get:DrawableRes
val MangaState.iconResId: Int
        get() = when (this) {
                MangaState.ONGOING -> R.drawable.ic_play
                MangaState.FINISHED -> R.drawable.ic_state_finished
                MangaState.ABANDONED -> R.drawable.ic_state_abandoned
                MangaState.PAUSED -> R.drawable.ic_action_pause
                MangaState.UPCOMING -> materialR.drawable.ic_clock_black_24dp
                MangaState.RESTRICTED -> R.drawable.ic_disable
        }

@get:StringRes
val ContentRating.titleResId: Int
        get() = when (this) {
                ContentRating.SAFE -> R.string.rating_safe
                ContentRating.SUGGESTIVE -> R.string.rating_suggestive
                ContentRating.ADULT -> R.string.rating_adult
        }

@get:StringRes
val Demographic.titleResId: Int
        get() = when (this) {
                Demographic.SHOUNEN -> R.string.demographic_shounen
                Demographic.SHOUJO -> R.string.demographic_shoujo
                Demographic.SEINEN -> R.string.demographic_seinen
                Demographic.JOSEI -> R.string.demographic_josei
                Demographic.KODOMO -> R.string.demographic_kodomo
                Demographic.NONE -> R.string.none
        }

fun Manga.getPreferredBranch(history: MangaHistory?): String? {
        val ch = chapters
        if (ch.isNullOrEmpty()) {
                return null
        }
        if (history != null) {
                val currentChapter = ch.findById(history.chapterId)
                if (currentChapter != null) {
                        return currentChapter.branch
                }
        }
        val groups = ch.groupBy { it.branch }
        if (groups.size == 1) {
                return groups.keys.first()
        }
        for (locale in LocaleListCompat.getAdjustedDefault()) {
                val displayLanguage = locale.getDisplayLanguage(locale)
                val displayName = locale.getDisplayName(locale)
                val candidates = HashMap<String?, List<MangaChapter>>(3)
                for (branch in groups.keys) {
                        if (branch != null && (
                                        branch.contains(displayLanguage, ignoreCase = true) ||
                                                branch.contains(displayName, ignoreCase = true)
                                        )
                        ) {
                                candidates[branch] = groups[branch] ?: continue
                        }
                }
                if (candidates.isNotEmpty()) {
                        return candidates.maxBy { it.value.size }.key
                }
        }
        return groups.maxByOrNull { it.value.size }?.key
}

val Manga.isLocal: Boolean
        get() = source == LocalMangaSource || source == LocalNovelSource

val MangaSource.isNovelSource: Boolean
        get() = when (val unwrapped = unwrap()) {
                LocalNovelSource -> true
                is io.github.landwarderer.futon.novel.data.source.NovelParserSource -> true
                is ParserMangaSource -> unwrapped.contentType == org.koitharu.kotatsu.parsers.model.ContentType.NOVEL
                is io.github.landwarderer.futon.mihon.model.MihonMangaSource ->
                        unwrapped.contentType == io.github.landwarderer.futon.mihon.parsers.model.ContentType.NOVEL
                else -> io.github.landwarderer.futon.novel.data.source.NovelParserSource.fromName(unwrapped.name) != null
        }

val Manga.isNovel: Boolean
        get() = source.isNovelSource

/**
 * Moonlog uses only explicit source metadata. Sources with an OTHER or
 * unrecognised content type stay UNKNOWN instead of being guessed as manga.
 */
val Manga.moonlogContentType: String
        get() = when (val unwrapped = source.unwrap()) {
                LocalMangaSource -> "MANGA"
                LocalNovelSource -> "NOVEL"
                is io.github.landwarderer.futon.novel.data.source.NovelParserSource -> "NOVEL"
                is ParserMangaSource -> when (unwrapped.contentType) {
                        org.koitharu.kotatsu.parsers.model.ContentType.NOVEL -> "NOVEL"
                        org.koitharu.kotatsu.parsers.model.ContentType.MANGA,
                        org.koitharu.kotatsu.parsers.model.ContentType.HENTAI,
                        org.koitharu.kotatsu.parsers.model.ContentType.COMICS,
                        org.koitharu.kotatsu.parsers.model.ContentType.MANHWA,
                        org.koitharu.kotatsu.parsers.model.ContentType.MANHUA,
                        org.koitharu.kotatsu.parsers.model.ContentType.ONE_SHOT,
                        org.koitharu.kotatsu.parsers.model.ContentType.DOUJINSHI,
                        org.koitharu.kotatsu.parsers.model.ContentType.IMAGE_SET,
                        org.koitharu.kotatsu.parsers.model.ContentType.ARTIST_CG,
                        org.koitharu.kotatsu.parsers.model.ContentType.GAME_CG -> "MANGA"
                        org.koitharu.kotatsu.parsers.model.ContentType.OTHER,
                        // BOOK is not currently supported by Tsuki's reader/content model.
                        org.koitharu.kotatsu.parsers.model.ContentType.BOOK -> "UNKNOWN"
                }
                is io.github.landwarderer.futon.mihon.model.MihonMangaSource -> when (unwrapped.contentType) {
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.NOVEL,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.HENTAI_NOVEL -> "NOVEL"
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.MANGA,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.MANHWA,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.MANHUA,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.HENTAI_MANGA,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.COMICS,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.ONE_SHOT,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.DOUJINSHI,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.IMAGE_SET,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.ARTIST_CG,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.GAME_CG -> "MANGA"
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.HENTAI_VIDEO,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.VIDEO,
                        io.github.landwarderer.futon.mihon.parsers.model.ContentType.OTHER -> "UNKNOWN"
                }
                else -> "UNKNOWN"
        }

val Manga.isBroken: Boolean
        get() = source == UnknownMangaSource

val Manga.appUrl: Uri
        get() = Uri.Builder()
                .scheme("https")
                .authority("tsukiandroid.github.io")
                .path("/Tsuki/open")
                .appendQueryParameter("source", source.name)
                .appendQueryParameter("name", title)
                .appendQueryParameter("url", url)
                .build()

fun Manga.chaptersCount(): Int {
        if (chapters.isNullOrEmpty()) {
                return 0
        }
        val counters = MutableObjectIntMap<String?>()
        var max = 0
        chapters?.forEach { x ->
                val c = counters.getOrDefault(x.branch, 0) + 1
                counters[x.branch] = c
                if (max < c) {
                        max = c
                }
        }
        return max
}

fun Manga.isNsfw(): Boolean = contentRating == ContentRating.ADULT || source.isNsfw()

fun MangaListFilter.getSummary() = buildSpannedString {
        if (!query.isNullOrEmpty()) {
                append(query)
                if (tags.isNotEmpty() || tagsExclude.isNotEmpty()) {
                        append(' ')
                        append('(')
                        appendTagsSummary(this@getSummary)
                        append(')')
                }
        } else {
                appendTagsSummary(this@getSummary)
        }
}

private fun SpannableStringBuilder.appendTagsSummary(filter: MangaListFilter) {
        var isFirst = true
        val separator = ", "
        for (tag in filter.tags) {
                if (isFirst) {
                        isFirst = false
                } else {
                        append(separator)
                }
                append(tag.title)
        }
        for (tag in filter.tagsExclude) {
                if (isFirst) {
                        isFirst = false
                } else {
                        append(separator)
                }
                strikeThrough {
                        append(tag.title)
                }
        }
}

fun MangaChapter.getLocalizedTitle(resources: Resources, index: Int = -1): String {
        title?.let {
                if (it.isNotBlank()) {
                        return it
                }
        }
        val num = numberString()
        val vol = volumeString()
        return when {
                num != null && vol != null -> resources.getString(R.string.chapter_volume_number, vol, num)
                num != null -> resources.getString(R.string.chapter_number, num)
                index > 0 -> resources.getString(
                        R.string.chapters_time_pattern,
                        resources.getString(R.string.unnamed_chapter),
                        index.toString(),
                )

                else -> resources.getString(R.string.unnamed_chapter)
        }
}

fun Manga.withOverride(override: MangaOverride?) = if (override != null) {
        copy(
                title = override.title.ifNullOrEmpty { title },
                coverUrl = override.coverUrl.ifNullOrEmpty { coverUrl },
                largeCoverUrl = override.coverUrl.ifNullOrEmpty { largeCoverUrl },
                contentRating = override.contentRating ?: contentRating,
        )
} else {
        this
}
