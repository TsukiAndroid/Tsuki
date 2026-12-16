package io.github.landwarderer.futon.core.model

import android.content.Context
import android.os.Build
import android.text.SpannableStringBuilder
import android.text.style.ImageSpan
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.text.inSpans
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.parser.AppParsers
import io.github.landwarderer.futon.core.parser.external.ExternalMangaSource
import io.github.landwarderer.futon.customsource.data.CustomSourcesRepository
import io.github.landwarderer.futon.customsource.domain.CustomMangaSource
import io.github.landwarderer.futon.core.util.ext.getDisplayName
import io.github.landwarderer.futon.core.util.ext.toLocale
import io.github.landwarderer.futon.core.util.ext.toLocaleOrNull
import io.github.landwarderer.futon.extensions.data.ExtensionMangaSource
import io.github.landwarderer.futon.extensions.data.ExtensionRepository
import io.github.landwarderer.futon.mihon.model.MihonMangaSource
import io.github.landwarderer.futon.mihon.parsers.model.ContentType as MihonContentType
import org.koitharu.kotatsu.parsers.model.ContentType
import org.koitharu.kotatsu.parsers.model.ParserMangaSource
import org.koitharu.kotatsu.parsers.model.MangaSource
import org.koitharu.kotatsu.parsers.util.splitTwoParts
import java.util.Locale

data object LocalMangaSource : MangaSource {
        override val name = "LOCAL"
}

data object LocalNovelSource : MangaSource {
        override val name = "LOCAL_NOVEL"
        val contentType = ContentType.NOVEL
}

data object UnknownMangaSource : MangaSource {
        override val name = "UNKNOWN"
}

data object TestMangaSource : MangaSource {
        override val name = "TEST"
}

fun MangaSource(name: String?): MangaSource {
        when (name ?: return UnknownMangaSource) {
                UnknownMangaSource.name -> return UnknownMangaSource
                LocalMangaSource.name -> return LocalMangaSource
                LocalNovelSource.name -> return LocalNovelSource
                TestMangaSource.name -> return TestMangaSource
        }
        if (name.startsWith("content:")) {
                val parts = name.substringAfter(':').splitTwoParts('/') ?: return UnknownMangaSource
                return ExternalMangaSource(packageName = parts.first, authority = parts.second)
        }
        if (name.startsWith("mihon:") || name.startsWith("MIHON_")) {
                return AnonymousMangaSource(name)
        }
        if (name.startsWith(CustomMangaSource.NAME_PREFIX)) {
                val id = CustomMangaSource.extractId(name)
                val cs = id?.let { CustomSourcesRepository.peekById(it) }
                if (cs != null) return CustomMangaSource(cs)
                return AnonymousMangaSource(name)
        }
        if (name.startsWith(ExtensionMangaSource.NAME_PREFIX)) {
                val id = ExtensionMangaSource.extractId(name)
                val ext = id?.let { ExtensionRepository.peekById(it) }
                if (ext != null) return ExtensionMangaSource(ext)
                return AnonymousMangaSource(name)
        }
        if (name.startsWith(io.github.landwarderer.futon.plugins.domain.PluginMangaSource.NAME_PREFIX)) {
                // Preserve the serialised name so MangaRepository.Factory can reconstruct
                // a PluginMangaRepository from pluginManager.pluginSources at call time.
                return AnonymousMangaSource(name)
        }
        AppParsers.bundle.findSource(name)?.let { return it }
        io.github.landwarderer.futon.novel.data.source.NovelParserSource.fromName(name)?.let { return it }
        return UnknownMangaSource
}

private data class AnonymousMangaSource(override val name: String) : MangaSource

fun Collection<String>.toMangaSources() = map(::MangaSource)

fun MangaSource.isNsfw(): Boolean = when (val source = unwrap()) {
        is MangaSourceInfo -> source.mangaSource.isNsfw()
        is ParserMangaSource -> source.contentType == ContentType.HENTAI
        is MihonMangaSource -> source.isNsfw
        is CustomMangaSource -> false
        else -> false
}

@get:StringRes
val ContentType.titleResId
        get() = when (this) {
                ContentType.MANGA -> R.string.content_type_manga
                ContentType.HENTAI -> R.string.content_type_hentai
                ContentType.COMICS -> R.string.content_type_comics
                ContentType.OTHER -> R.string.content_type_other
                ContentType.MANHWA -> R.string.content_type_manhwa
                ContentType.MANHUA -> R.string.content_type_manhua
                ContentType.NOVEL -> R.string.content_type_novel
                ContentType.ONE_SHOT -> R.string.content_type_one_shot
                ContentType.DOUJINSHI -> R.string.content_type_doujinshi
                ContentType.IMAGE_SET -> R.string.content_type_image_set
                ContentType.ARTIST_CG -> R.string.content_type_artist_cg
                ContentType.GAME_CG -> R.string.content_type_game_cg
                // Keep newly introduced parser categories displayable without mislabeling them.
                ContentType.BOOK -> R.string.content_type_other
        }

tailrec fun MangaSource.unwrap(): MangaSource = if (this is MangaSourceInfo) {
        mangaSource.unwrap()
} else {
        this
}

fun MangaSource.getLocale(): Locale? = when (val source = unwrap()) {
        is ParserMangaSource -> source.locale.toLocaleOrNull()
        is io.github.landwarderer.futon.novel.data.source.NovelParserSource -> source.locale.toLocaleOrNull()
        else -> null
}

fun MangaSource.getSummary(context: Context): String? = when (val source = unwrap()) {
        is ParserMangaSource -> {
                val type = context.getString(source.contentType.titleResId)
                val locale = source.locale.toLocale().getDisplayName(context)
                context.getString(R.string.source_summary_pattern, type, locale)
        }

        is io.github.landwarderer.futon.novel.data.source.NovelParserSource -> {
                val type = context.getString(source.contentType.titleResId)
                val locale = source.locale.toLocale().getDisplayName(context)
                context.getString(R.string.source_summary_pattern, type, locale)
        }

        is ExternalMangaSource -> context.getString(R.string.external_source)

        is io.github.landwarderer.futon.plugins.domain.PluginMangaSource -> source.pluginDisplayName

        is CustomMangaSource -> {
                val domain = runCatching {
                        java.net.URI(source.source.baseUrl).host?.removePrefix("www.")
                                ?: source.source.baseUrl
                }.getOrDefault(source.source.baseUrl)
                val typeLabel = when (source.source.type) {
                        io.github.landwarderer.futon.customsource.domain.CustomSourceType.CUSTOM_TEMPLATE -> "Auto-detected"
                        io.github.landwarderer.futon.customsource.domain.CustomSourceType.BROWSER_SOURCE -> "Browser"
                        else -> source.source.type.label
                }
                "$domain · $typeLabel"
        }

        is MihonMangaSource -> {
                val contentType = when (source.contentType) {
                        MihonContentType.MANGA -> ContentType.MANGA
                        MihonContentType.MANHWA -> ContentType.MANHWA
                        MihonContentType.MANHUA -> ContentType.MANHUA
                        MihonContentType.HENTAI_MANGA, MihonContentType.HENTAI_NOVEL, MihonContentType.HENTAI_VIDEO -> ContentType.HENTAI
                        MihonContentType.COMICS -> ContentType.COMICS
                        MihonContentType.VIDEO -> ContentType.OTHER
                        MihonContentType.NOVEL -> ContentType.NOVEL
                        MihonContentType.ONE_SHOT -> ContentType.ONE_SHOT
                        MihonContentType.DOUJINSHI -> ContentType.DOUJINSHI
                        MihonContentType.IMAGE_SET -> ContentType.IMAGE_SET
                        MihonContentType.ARTIST_CG -> ContentType.ARTIST_CG
                        MihonContentType.GAME_CG -> ContentType.GAME_CG
                        MihonContentType.OTHER -> ContentType.OTHER
                }
                val type = context.getString(contentType.titleResId)
                val locale = source.language.toLocaleOrNull()?.getDisplayName(context) ?: source.language
                context.getString(R.string.source_summary_pattern, type, locale)
        }

        else -> null
}

fun MangaSource.getTitle(context: Context): String = when (val source = unwrap()) {
        is ParserMangaSource -> source.title
        is io.github.landwarderer.futon.novel.data.source.NovelParserSource -> source.title
        LocalMangaSource -> context.getString(R.string.local_storage)
        LocalNovelSource -> context.getString(R.string.light_novels)
        TestMangaSource -> context.getString(R.string.test_parser)
        is ExternalMangaSource -> source.resolveName(context)
        is MihonMangaSource -> source.displayName
        is CustomMangaSource -> source.displayTitle
        is ExtensionMangaSource -> source.displayTitle
        is io.github.landwarderer.futon.plugins.domain.PluginMangaSource -> source.displayName
        else -> context.getString(R.string.unknown)
}

val MangaSource.isBroken: Boolean
        get() = (this as? ParserMangaSource)?.isBroken == true

fun SpannableStringBuilder.appendIcon(textView: TextView, @DrawableRes resId: Int): SpannableStringBuilder {
        val icon = ContextCompat.getDrawable(textView.context, resId) ?: return this
        icon.setTintList(textView.textColors)
        val size = textView.lineHeight
        icon.setBounds(0, 0, size, size)
        val alignment = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ImageSpan.ALIGN_CENTER
        } else {
                ImageSpan.ALIGN_BOTTOM
        }
        return inSpans(ImageSpan(icon, alignment)) { append(' ') }
}
