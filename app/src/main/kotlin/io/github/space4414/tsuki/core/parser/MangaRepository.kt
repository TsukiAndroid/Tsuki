package io.github.space4414.tsuki.core.parser

import android.content.Context
import androidx.annotation.AnyThread
import androidx.collection.ArrayMap
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.space4414.tsuki.core.cache.MemoryContentCache
import io.github.space4414.tsuki.core.model.LocalMangaSource
import io.github.space4414.tsuki.core.model.LocalNovelSource
import io.github.space4414.tsuki.core.model.MangaSourceInfo
import io.github.space4414.tsuki.core.model.TestMangaSource
import io.github.space4414.tsuki.core.model.UnknownMangaSource
import io.github.space4414.tsuki.core.parser.bundle.LiveMangaParser
import io.github.space4414.tsuki.core.parser.bundle.ParsersUpdater
import io.github.space4414.tsuki.core.parser.external.ExternalMangaRepository
import io.github.space4414.tsuki.core.parser.TestMangaRepository
import io.github.space4414.tsuki.core.parser.external.ExternalMangaSource
import io.github.space4414.tsuki.customsource.data.CustomMangaRepository
import io.github.space4414.tsuki.customsource.data.CustomSourcesRepository
import io.github.space4414.tsuki.customsource.domain.CustomMangaSource
import io.github.space4414.tsuki.customsource.domain.CustomSourceType
import io.github.space4414.tsuki.local.data.LocalMangaRepository
import io.github.space4414.tsuki.extensions.data.ExtensionMangaRepository
import io.github.space4414.tsuki.extensions.data.ExtensionMangaSource
import io.github.space4414.tsuki.extensions.data.ExtensionRepository
import io.github.space4414.tsuki.extensions.data.runner.DartExtensionRunner
import io.github.space4414.tsuki.extensions.data.runner.JsExtensionRunner
import io.github.space4414.tsuki.extensions.data.runner.JsonTemplateExtensionRunner
import io.github.space4414.tsuki.extensions.data.runner.MihonBridgeExtensionRunner
import io.github.space4414.tsuki.mihon.MihonExtensionManager
import io.github.space4414.tsuki.mihon.MihonMangaRepository
import io.github.space4414.tsuki.mihon.model.MihonMangaSource
import org.koitharu.kotatsu.parsers.MangaLoaderContext
import org.koitharu.kotatsu.parsers.model.Manga
import org.koitharu.kotatsu.parsers.model.MangaChapter
import org.koitharu.kotatsu.parsers.model.MangaListFilter
import org.koitharu.kotatsu.parsers.model.MangaListFilterCapabilities
import org.koitharu.kotatsu.parsers.model.MangaListFilterOptions
import org.koitharu.kotatsu.parsers.model.MangaPage
import org.koitharu.kotatsu.parsers.model.ParserMangaSource
import org.koitharu.kotatsu.parsers.model.MangaSource
import org.koitharu.kotatsu.parsers.model.SortOrder
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

interface MangaRepository {

        val source: MangaSource

        val sortOrders: Set<SortOrder>

        var defaultSortOrder: SortOrder

        val filterCapabilities: MangaListFilterCapabilities

        suspend fun getList(offset: Int, order: SortOrder?, filter: MangaListFilter?): List<Manga>

        suspend fun getDetails(manga: Manga): Manga

        suspend fun getPages(chapter: MangaChapter): List<MangaPage>

        suspend fun getPageUrl(page: MangaPage): String

        suspend fun getFilterOptions(): MangaListFilterOptions

        suspend fun getRelated(seed: Manga): List<Manga>

        suspend fun find(manga: Manga): Manga? {
                val list = getList(0, SortOrder.RELEVANCE, MangaListFilter(query = manga.title))
                return list.find { x -> x.id == manga.id }
        }

        @Singleton
        class Factory @Inject constructor(
                @ApplicationContext private val context: Context,
                private val localMangaRepository: LocalMangaRepository,
                private val localNovelRepository: javax.inject.Provider<io.github.space4414.tsuki.novel.data.LocalNovelRepository>,
                private val loaderContext: MangaLoaderContext,
                private val contentCache: MemoryContentCache,
                private val mirrorSwitcher: MirrorSwitcher,
                private val parsersUpdater: ParsersUpdater,
                private val mihonExtensionManager: MihonExtensionManager,
                @Suppress("unused") customSourcesRepository: CustomSourcesRepository,
                private val extensionRepository: ExtensionRepository,
                private val jsExtensionRunner: JsExtensionRunner,
                private val dartExtensionRunner: DartExtensionRunner,
                private val mihonBridgeExtensionRunner: MihonBridgeExtensionRunner,
                private val jsonTemplateExtensionRunner: JsonTemplateExtensionRunner,
                private val pluginManager: io.github.space4414.tsuki.plugins.data.PluginManager? = null,
        ) {

                private val cache = ArrayMap<MangaSource, WeakReference<MangaRepository>>()

                /**
         * Evicts every cached [MangaRepository] whose underlying [CustomMangaSource]
         * has the given [id].  Call this after changing a custom source's parser type
         * so the next [create] call builds a fresh repository instead of returning
         * the stale cached instance.
         */
        @AnyThread
        fun invalidateBySourceId(id: Long) {
            synchronized(cache) {
                val toRemove = cache.keys
                    .filterIsInstance<CustomMangaSource>()
                    .filter { it.source.id == id }
                toRemove.forEach { cache.remove(it) }
            }
        }

        @AnyThread
                fun create(source: MangaSource): MangaRepository {
                        when (source) {
                                is MangaSourceInfo -> return create(source.mangaSource)
                                LocalMangaSource -> return localMangaRepository
                                LocalNovelSource -> return localNovelRepository.get()
                                UnknownMangaSource -> return EmptyMangaRepository(source)
                        }
                        cache[source]?.get()?.let { return it }
                        return synchronized(cache) {
                                cache[source]?.get()?.let { return it }
                                val repository = createRepository(source)
                                if (repository != null) {
                                        cache[source] = WeakReference(repository)
                                        repository
                                } else {
                                        EmptyMangaRepository(source)
                                }
                        }
                }

                private fun createRepository(source: MangaSource): MangaRepository? {
                return when (source) {
                        is ParserMangaSource -> ParserMangaRepository(
                                parser = LiveMangaParser(source.name, loaderContext, parsersUpdater),
                                cache = contentCache,
                                mirrorSwitcher = mirrorSwitcher,
                        )

                        is io.github.space4414.tsuki.novel.data.source.NovelParserSource -> when (source) {
                                io.github.space4414.tsuki.novel.data.source.NovelParserSource.FREEWEBNOVEL ->
                                        io.github.space4414.tsuki.novel.data.source.FreeWebNovelRepository(contentCache, loaderContext.httpClient)
                                io.github.space4414.tsuki.novel.data.source.NovelParserSource.LNORI ->
                                        io.github.space4414.tsuki.novel.data.source.LnoriRepository(contentCache, loaderContext.httpClient)
                                io.github.space4414.tsuki.novel.data.source.NovelParserSource.ROYALROAD ->
                                        io.github.space4414.tsuki.novel.data.source.RoyalRoadRepository(contentCache, loaderContext.httpClient)
                                io.github.space4414.tsuki.novel.data.source.NovelParserSource.SCRIBBLEHUB ->
                                        io.github.space4414.tsuki.novel.data.source.ScribbleHubRepository(contentCache, loaderContext.httpClient)
                                io.github.space4414.tsuki.novel.data.source.NovelParserSource.RANOBES ->
                                        io.github.space4414.tsuki.novel.data.source.RanobesRepository(contentCache, loaderContext.httpClient)
                                io.github.space4414.tsuki.novel.data.source.NovelParserSource.WUXIAWORLD ->
                                        io.github.space4414.tsuki.novel.data.source.WuxiaworldRepository(contentCache, loaderContext.httpClient)
                                io.github.space4414.tsuki.novel.data.source.NovelParserSource.LNCRAWLER ->
                                        io.github.space4414.tsuki.novel.data.source.LNCrawlerRepository(contentCache, loaderContext.httpClient)
                        }

                        TestMangaSource -> TestMangaRepository(
                                loaderContext = loaderContext,
                                cache = contentCache,
                        )

                        is ExternalMangaSource -> if (source.isAvailable(context)) {
                                ExternalMangaRepository(
                                        contentResolver = context.contentResolver,
                                        source = source,
                                        cache = contentCache,
                                )
                        } else {
                                EmptyMangaRepository(source)
                        }

                        is MihonMangaSource -> MihonMangaRepository(
                                source = source,
                                cache = contentCache,
                        )

                        is ExtensionMangaSource -> {
                                val extension = extensionRepository.findById(source.extension.id)
                                        ?: return EmptyMangaRepository(source)
                                ExtensionMangaRepository(
                                        source = source,
                                        extension = extension,
                                        jsRunner = jsExtensionRunner,
                                        dartRunner = dartExtensionRunner,
                                        mihonBridgeRunner = mihonBridgeExtensionRunner,
                                        jsonTemplateRunner = jsonTemplateExtensionRunner,
                                        cache = contentCache,
                                )
                        }

                        is CustomMangaSource -> {
                                // If the source was auto-matched to a Kotatsu parser, route it to
                                // ParserMangaRepository for full inbuilt-source quality.
                                if (source.source.type == CustomSourceType.KOTATSU_PARSER) {
                                        val parserName = source.source.parserSourceName
                                        val parserSource = parserName?.let { n ->
                                                AppParsers.bundle.findSource(n)
                                        }
                                        if (parserSource != null) {
                                                // When the user's URL is on a different domain than
                                                // the template parser's hardcoded default (fingerprint
                                                // match — e.g. a mirror / totally new site), wrap the
                                                // loader context so the parser talks to the user's
                                                // domain instead.
                                                val templateParser = LiveMangaParser(
                                                        sourceName = parserSource.name,
                                                        context = loaderContext,
                                                        updater = parsersUpdater,
                                                )
                                                val customHost = runCatching {
                                                        java.net.URI(source.source.baseUrl)
                                                                .host?.lowercase()?.removePrefix("www.")
                                                }.getOrNull()
                                                val parserHost = templateParser.domain
                                                        .lowercase().removePrefix("www.")

                                                val finalParser = if (
                                                        customHost != null && customHost != parserHost
                                                ) {
                                                        LiveMangaParser(
                                                                sourceName = parserSource.name,
                                                                context = DomainOverrideLoaderContext(
                                                                        delegate = loaderContext,
                                                                        templateSource = parserSource,
                                                                        customDomain = customHost,
                                                                ),
                                                                updater = parsersUpdater,
                                                        )
                                                } else {
                                                        templateParser
                                                }

                                                // Wrap in a fallback so that if the upstream parser's
                                                // selectors are stale (getList returns empty),
                                                // CmsTypeDetector auto-detects the real CMS type
                                                // and a CustomMangaRepository retries transparently.
                                                return KotatsuParserFallbackRepository(
                                                        primary = ParserMangaRepository(
                                                                parser = finalParser,
                                                                cache = contentCache,
                                                                mirrorSwitcher = mirrorSwitcher,
                                                        ),
                                                        customSource = source,
                                                )
                                        }
                                }
                                CustomMangaRepository(customSource = source)
                        }

                        is io.github.space4414.tsuki.plugins.domain.PluginMangaSource -> {
                                pluginManager?.createRepositoryForSource(source)
                        }

                        else -> {
                                if (source.name.startsWith("mihon:") || source.name.startsWith("MIHON_")) {
                                        mihonExtensionManager.getMihonMangaSourceByName(source.name)?.let {
                                                return MihonMangaRepository(
                                                        source = it,
                                                        cache = contentCache,
                                                )
                                        }
                                }
                                // Source was serialised by name (e.g. via Intent extra) and
                                // reconstructed as AnonymousMangaSource. Try to find the live
                                // PluginMangaSource from pluginManager so we can serve it properly.
                                if (io.github.space4414.tsuki.plugins.domain.PluginMangaSource.isPluginSourceName(source.name)) {
                                        val liveSource = pluginManager?.pluginSources?.value
                                                ?.firstOrNull { it.name == source.name }
                                        if (liveSource != null) {
                                                return pluginManager?.createRepositoryForSource(liveSource)
                                                        ?: EmptyMangaRepository(source)
                                        }
                                        return EmptyMangaRepository(source)
                                }
                                null
                        }
                }
                }
        }
}
