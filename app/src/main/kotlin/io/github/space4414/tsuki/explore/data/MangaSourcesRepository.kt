package io.github.space4414.tsuki.explore.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.room.withTransaction
import io.github.space4414.tsuki.BuildConfig
import io.github.space4414.tsuki.core.LocalizedAppContext
import io.github.space4414.tsuki.core.db.MangaDatabase
import io.github.space4414.tsuki.core.db.dao.MangaSourcesDao
import io.github.space4414.tsuki.core.db.entity.MangaSourceEntity
import io.github.space4414.tsuki.core.model.MangaSourceInfo
import io.github.space4414.tsuki.core.model.getTitle
import io.github.space4414.tsuki.core.model.isBroken
import io.github.space4414.tsuki.core.model.isNsfw
import io.github.space4414.tsuki.core.model.isNovelSource
import io.github.space4414.tsuki.core.parser.external.ExternalMangaSource
import io.github.space4414.tsuki.customsource.data.CustomSourcesRepository
import io.github.space4414.tsuki.customsource.domain.CustomMangaSource
import io.github.space4414.tsuki.extensions.data.ExtensionMangaSource
import io.github.space4414.tsuki.extensions.data.ExtensionRepository
import io.github.space4414.tsuki.core.prefs.AppSettings
import io.github.space4414.tsuki.core.prefs.observeAsFlow
import io.github.space4414.tsuki.core.ui.util.ReversibleHandle
import io.github.space4414.tsuki.core.util.ext.flattenLatest
import io.github.space4414.tsuki.mihon.MihonExtensionManager
import io.github.space4414.tsuki.mihon.model.MihonMangaSource
import io.github.space4414.tsuki.novel.data.source.NovelParserSource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import org.koitharu.kotatsu.parsers.model.ContentType
import io.github.space4414.tsuki.core.parser.AppParsers
import org.koitharu.kotatsu.parsers.model.ParserMangaSource
import org.koitharu.kotatsu.parsers.model.MangaSource
import org.koitharu.kotatsu.parsers.network.CloudFlareHelper
import org.koitharu.kotatsu.parsers.util.mapNotNullToSet
import org.koitharu.kotatsu.parsers.util.mapToSet
import java.util.Collections
import java.util.EnumSet
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MangaSourcesRepository @Inject constructor(
    @LocalizedAppContext private val context: Context,
    private val db: MangaDatabase,
    private val settings: AppSettings,
    private val mihonExtensionManager: MihonExtensionManager,
    private val customSourcesRepository: CustomSourcesRepository,
    private val extensionRepository: ExtensionRepository? = null,
    private val pluginManager: io.github.space4414.tsuki.plugins.data.PluginManager? = null,
) {

        private val lastAssimilatedParsersVersion = AtomicLong(Long.MIN_VALUE)
        private val dao: MangaSourcesDao
                get() = db.getSourcesDao()

        val allMangaSources: Set<ParserMangaSource>
                get() = Collections.unmodifiableSet(
                        AppParsers.bundle.sources.filterNotTo(LinkedHashSet<ParserMangaSource>()) { it.isBroken }
                )

        suspend fun getEnabledSources(): List<MangaSource> {
                assimilateNewSources()
                val order = settings.sourcesSortOrder
                val langFilter = settings.sourcesLanguageFilter
                return dao.findAll(!settings.isAllSourcesEnabled, order).toSources(settings.isNsfwContentDisabled, order)
                        .let { enabled ->
                                val filtered = if (langFilter.isEmpty()) enabled
                                else enabled.filter { passesLanguageFilter(it.mangaSource, langFilter) }
                                val external = getExternalSources()
                                val list = ArrayList<MangaSourceInfo>(filtered.size + external.size)
                                external.mapTo(list) { MangaSourceInfo(it, isEnabled = true, isPinned = true) }
                                list.addAll(filtered)
                                list
                        }
        }

        suspend fun getPinnedSources(): Set<MangaSource> {
                assimilateNewSources()
                val skipNsfw = settings.isNsfwContentDisabled
                return dao.findAllPinned().mapNotNullToSet {
                        it.source.toMangaSourceOrNull()?.takeUnless { x -> skipNsfw && x.isNsfw() }
                }
        }

        suspend fun getTopSources(limit: Int): List<MangaSource> {
                assimilateNewSources()
                return dao.findLastUsed(limit).toSources(settings.isNsfwContentDisabled, null)
        }

        suspend fun getDisabledSources(): Set<MangaSource> {
                assimilateNewSources()
                if (settings.isAllSourcesEnabled) {
                        return emptySet()
                }
                val result = HashSet<MangaSource>(allMangaSources)
                result.addAll(NovelParserSource.entries)
                val enabled = dao.findAllEnabledNames()
                for (name in enabled) {
                        val source = name.toMangaSourceOrNull() ?: continue
                        result.remove(source)
                }
                return result
        }

        suspend fun queryParserSources(
                isDisabledOnly: Boolean,
                isNewOnly: Boolean,
                excludeBroken: Boolean,
                types: Set<ContentType>,
                query: String?,
                locale: String?,
                sortOrder: SourcesSortOrder?,
        ): List<MangaSource> {
                assimilateNewSources()
                val entities = dao.findAll().toMutableList()
                if (isDisabledOnly && !settings.isAllSourcesEnabled) {
                        entities.removeAll { it.isEnabled }
                }
                if (isNewOnly) {
                        entities.retainAll { it.addedIn == BuildConfig.VERSION_CODE }
                }
                val sources = entities.toSources(
                        skipNsfwSources = settings.isNsfwContentDisabled,
                        sortOrder = sortOrder,
                ).run {
                        mapTo(ArrayList(size)) { it.mangaSource }
                }

                if (isDisabledOnly) {
                        val external = getExternalSources()
                        // For now, we assume external sources are always "enabled" in the sense of being present,
                        // but if they are not in the database, they are "new" to the app.
                        // Actually, let's just add them if they match the query.
                        sources.addAll(external)
                }

                if (locale != null) {
                        sources.retainAll { 
                                when (it) {
                                        is ParserMangaSource -> it.locale == locale
                                        is NovelParserSource -> it.locale == locale
                                        is io.github.space4414.tsuki.mihon.parsers.model.ContentSource -> it.locale == locale
                                        else -> true
                                }
                        }
                }
                if (excludeBroken) {
                        sources.removeAll { (it as? ParserMangaSource)?.isBroken == true }
                }
                if (types.isNotEmpty()) {
                        sources.retainAll { 
                                when (it) {
                                        is ParserMangaSource -> it.contentType in types
                                        is NovelParserSource -> it.contentType in types
                                        is io.github.space4414.tsuki.mihon.model.MihonMangaSource -> {
                                                val mihonType = it.contentType
                                                types.any { kotatsuType ->
                                                        when (kotatsuType) {
                                                                org.koitharu.kotatsu.parsers.model.ContentType.MANGA -> mihonType == io.github.space4414.tsuki.mihon.parsers.model.ContentType.MANGA
                                                                org.koitharu.kotatsu.parsers.model.ContentType.HENTAI -> mihonType == io.github.space4414.tsuki.mihon.parsers.model.ContentType.HENTAI_MANGA
                                                                org.koitharu.kotatsu.parsers.model.ContentType.COMICS -> mihonType == io.github.space4414.tsuki.mihon.parsers.model.ContentType.COMICS
                                                                org.koitharu.kotatsu.parsers.model.ContentType.MANHWA -> mihonType == io.github.space4414.tsuki.mihon.parsers.model.ContentType.MANHWA
                                                                org.koitharu.kotatsu.parsers.model.ContentType.MANHUA -> mihonType == io.github.space4414.tsuki.mihon.parsers.model.ContentType.MANHUA
                                                                org.koitharu.kotatsu.parsers.model.ContentType.NOVEL -> mihonType == io.github.space4414.tsuki.mihon.parsers.model.ContentType.NOVEL
                                                                org.koitharu.kotatsu.parsers.model.ContentType.ONE_SHOT -> mihonType == io.github.space4414.tsuki.mihon.parsers.model.ContentType.ONE_SHOT
                                                                org.koitharu.kotatsu.parsers.model.ContentType.DOUJINSHI -> mihonType == io.github.space4414.tsuki.mihon.parsers.model.ContentType.DOUJINSHI
                                                                org.koitharu.kotatsu.parsers.model.ContentType.IMAGE_SET -> mihonType == io.github.space4414.tsuki.mihon.parsers.model.ContentType.IMAGE_SET
                                                                org.koitharu.kotatsu.parsers.model.ContentType.ARTIST_CG -> mihonType == io.github.space4414.tsuki.mihon.parsers.model.ContentType.ARTIST_CG
                                                                org.koitharu.kotatsu.parsers.model.ContentType.GAME_CG -> mihonType == io.github.space4414.tsuki.mihon.parsers.model.ContentType.GAME_CG
                                                                else -> false
                                                        }
                                                }
                                        }
                                        else -> true
                                }
                        }
                }
                if (!query.isNullOrEmpty()) {
                        sources.retainAll {
                                it.getTitle(context).contains(query, ignoreCase = true) || it.name.contains(query, ignoreCase = true)
                        }
                }
                return sources
        }

        fun observeIsEnabled(source: MangaSource): Flow<Boolean> {
                return dao.observeIsEnabled(source.name).onStart { assimilateNewSources() }
        }

        fun observeEnabledSourcesCount(): Flow<Int> {
                return combine(
                        observeIsNsfwDisabled(),
                        observeAllEnabled().flatMapLatest { isAllSourcesEnabled ->
                                dao.observeAll(!isAllSourcesEnabled, SourcesSortOrder.MANUAL)
                        },
                ) { skipNsfw, sources ->
                        sources.count {
                                it.source.toMangaSourceOrNull()?.let { s -> !skipNsfw || !s.isNsfw() } == true
                        }
                }.distinctUntilChanged().onStart { assimilateNewSources() }
        }

        fun observeAvailableSourcesCount(): Flow<Int> {
                return combine(
                        observeIsNsfwDisabled(),
                        observeAllEnabled().flatMapLatest { isAllSourcesEnabled ->
                                dao.observeAll(!isAllSourcesEnabled, SourcesSortOrder.MANUAL)
                        },
                ) { skipNsfw, enabledSources ->
                        val enabled = enabledSources.mapToSet { it.source }
                        (allMangaSources + NovelParserSource.entries).count { x ->
                                x.name !in enabled && (!skipNsfw || !x.isNsfw())
                        }
                }.distinctUntilChanged().onStart { assimilateNewSources() }
        }

        fun observeEnabledSources(): Flow<List<MangaSourceInfo>> = combine(
                observeIsNsfwDisabled(),
                observeAllEnabled(),
                observeSortOrder(),
        ) { skipNsfw, allEnabled, order ->
                dao.observeAll(!allEnabled, order).map {
                        it.toSources(skipNsfw, order)
                }
        }.flattenLatest()
                .onStart { assimilateNewSources() }
                .combine(observeExternalSources()) { enabled, external ->
                        val list = ArrayList<MangaSourceInfo>(enabled.size + external.size)
                        external.mapTo(list) { MangaSourceInfo(it, isEnabled = true, isPinned = true) }
                        list.addAll(enabled)
                        list
                }
                .combine(pluginManager?.pluginSources ?: kotlinx.coroutines.flow.MutableStateFlow(emptyList())) { sources, pluginSources ->
                        val list = ArrayList<MangaSourceInfo>(sources.size + pluginSources.size)
                        pluginSources.mapTo(list) { MangaSourceInfo(it, isEnabled = true, isPinned = true) }
                        list.addAll(sources)
                        list
                }
                .combine(observeLanguageFilter()) { sources, langFilter ->
                        if (langFilter.isEmpty()) sources
                        else sources.filter { passesLanguageFilter(it.mangaSource, langFilter) }
                }

        fun observeAll(): Flow<List<Pair<MangaSource, Boolean>>> = dao.observeAll().map { entities ->
                val result = ArrayList<Pair<MangaSource, Boolean>>(entities.size)
                for (entity in entities) {
                        val source = entity.source.toMangaSourceOrNull() ?: continue
                        if (source in allMangaSources || source is NovelParserSource) {
                                result.add(source to entity.isEnabled)
                        }
                }
                result
        }.onStart { assimilateNewSources() }

        suspend fun setSourcesEnabled(sources: Collection<MangaSource>, isEnabled: Boolean): ReversibleHandle {
                setSourcesEnabledImpl(sources, isEnabled)
                return ReversibleHandle {
                        setSourcesEnabledImpl(sources, !isEnabled)
                }
        }

        suspend fun setSourcesEnabledExclusive(sources: Set<MangaSource>) {
                db.withTransaction {
                        assimilateNewSources()
                        for (s in allMangaSources + NovelParserSource.entries) {
                                dao.setEnabled(s.name, s in sources)
                        }
                }
        }

        suspend fun disableAllSources() {
                db.withTransaction {
                        assimilateNewSources()
                        dao.disableAllSources()
                }
        }

        suspend fun setPositions(sources: List<MangaSource>) {
                db.withTransaction {
                        for ((index, item) in sources.withIndex()) {
                                dao.setSortKey(item.name, index)
                        }
                }
        }

        fun observeHasNewSources(): Flow<Boolean> = observeIsNsfwDisabled().map { skipNsfw ->
                val sources = dao.findAllFromVersion(BuildConfig.VERSION_CODE).toSources(skipNsfw, null)
                sources.isNotEmpty() && sources.size != allMangaSources.size + NovelParserSource.entries.size
        }.onStart { assimilateNewSources() }

        fun observeHasNewSourcesForBadge(): Flow<Boolean> = combine(
                settings.observeAsFlow(AppSettings.KEY_SOURCES_VERSION) { sourcesVersion },
                observeIsNsfwDisabled(),
        ) { version, skipNsfw ->
                if (version < BuildConfig.VERSION_CODE) {
                        val sources = dao.findAllFromVersion(version).toSources(skipNsfw, null)
                        sources.isNotEmpty()
                } else {
                        false
                }
        }.onStart { assimilateNewSources() }

        fun clearNewSourcesBadge() {
                settings.sourcesVersion = BuildConfig.VERSION_CODE
        }

        private suspend fun assimilateNewSources(): Boolean {
                val parserVersion = AppParsers.bundle.version
                if (lastAssimilatedParsersVersion.get() == parserVersion) {
                        return false
                }
                val new = getNewSources()
                if (new.isEmpty()) {
                        lastAssimilatedParsersVersion.set(parserVersion)
                        return false
                }
                var maxSortKey = dao.getMaxSortKey()
                val isAllEnabled = settings.isAllSourcesEnabled
                val entities = new.map { x ->
                        MangaSourceEntity(
                                source = x.name,
                                isEnabled = isAllEnabled || x is NovelParserSource,
                                sortKey = ++maxSortKey,
                                addedIn = BuildConfig.VERSION_CODE,
                                lastUsedAt = 0,
                                isPinned = false,
                                cfState = CloudFlareHelper.PROTECTION_NOT_DETECTED,
                        )
                }
                dao.insertIfAbsent(entities)
                lastAssimilatedParsersVersion.set(parserVersion)
                return true
        }

        suspend fun isSetupRequired(): Boolean {
                return settings.sourcesVersion == 0 && dao.findAllEnabledNames().isEmpty()
        }

        suspend fun setIsPinned(sources: Collection<MangaSource>, isPinned: Boolean): ReversibleHandle {
                setSourcesPinnedImpl(sources, isPinned)
                return ReversibleHandle {
                        setSourcesEnabledImpl(sources, !isPinned)
                }
        }

        suspend fun trackUsage(source: MangaSource) {
                if (!settings.isIncognitoModeEnabled(source.isNsfw())) {
                        dao.setLastUsed(source.name, System.currentTimeMillis())
                }
        }

        private suspend fun setSourcesEnabledImpl(sources: Collection<MangaSource>, isEnabled: Boolean) {
                if (sources.size == 1) { // fast path
                        dao.setEnabled(sources.first().name, isEnabled)
                        return
                }
                db.withTransaction {
                        for (source in sources) {
                                dao.setEnabled(source.name, isEnabled)
                        }
                }
        }

        private suspend fun getNewSources(): MutableSet<out MangaSource> {
                val entities = dao.findAll()
                val result = HashSet<MangaSource>()
        result.addAll(AppParsers.bundle.sources)
        result.addAll(NovelParserSource.entries)
        result.addAll(mihonExtensionManager.getMihonMangaSources())
                for (e in entities) {
                        result.remove(e.source.toMangaSourceOrNull() ?: continue)
                }
                return result
        }

        private suspend fun setSourcesPinnedImpl(sources: Collection<MangaSource>, isPinned: Boolean) {
                if (sources.size == 1) { // fast path
                        dao.setPinned(sources.first().name, isPinned)
                        return
                }
                db.withTransaction {
                        for (source in sources) {
                                dao.setPinned(source.name, isPinned)
                        }
                }
        }

        private fun observeExternalSources(): Flow<List<MangaSource>> {
                val packageChanges = callbackFlow {
                        val receiver = object : BroadcastReceiver() {
                                override fun onReceive(context: Context?, intent: Intent?) {
                                        trySendBlocking(intent)
                                }
                        }
                        ContextCompat.registerReceiver(
                                context,
                                receiver,
                                IntentFilter().apply {
                                        addAction(Intent.ACTION_PACKAGE_ADDED)
                                        addAction(Intent.ACTION_PACKAGE_VERIFIED)
                                        addAction(Intent.ACTION_PACKAGE_REPLACED)
                                        addAction(Intent.ACTION_PACKAGE_REMOVED)
                                        addAction(Intent.ACTION_PACKAGE_FULLY_REMOVED)
                                        addDataScheme("package")
                                },
                                ContextCompat.RECEIVER_EXPORTED,
                        )
                        awaitClose { context.unregisterReceiver(receiver) }
                }.onStart {
                        emit(null)
                }
                
                return combine(
                        packageChanges,
                        mihonExtensionManager.installedExtensions,
                        mihonExtensionManager.failedExtensions,
                        customSourcesRepository.sources,
                        extensionRepository?.extensions ?: kotlinx.coroutines.flow.MutableStateFlow(emptyList()),
                ) { _, _, _, _, _ ->
                        getExternalSources()
                }.distinctUntilChanged()
                        .conflate()
        }

        fun getExternalSources(): List<MangaSource> {
                val external = context.packageManager.queryIntentContentProviders(
                        Intent("app.futon.parser.PROVIDE_MANGA"), 0,
                ).map { resolveInfo ->
                        ExternalMangaSource(
                                packageName = resolveInfo.providerInfo.packageName,
                                authority = resolveInfo.providerInfo.authority,
                        )
                }
                val mihon = mihonExtensionManager.getMihonMangaSources()
                val custom = getCustomSources()
                val extensions = getExtensionSources()
                val plugins = pluginManager?.pluginSources?.value ?: emptyList()
                return external + mihon + custom + extensions + plugins
        }

        /** Enabled multi-language extensions surfaced as first-class [MangaSource]s. */
        fun getExtensionSources(): List<MangaSource> =
                extensionRepository?.getEnabled()?.map { ExtensionMangaSource(it) } ?: emptyList()

        /** User-defined sources surfaced as first-class [MangaSource]s. Only enabled sources are included. */
        fun getCustomSources(): List<MangaSource> =
                customSourcesRepository.getEnabled().map { CustomMangaSource(it) }

        private fun List<MangaSourceEntity>.toSources(
                skipNsfwSources: Boolean,
                sortOrder: SourcesSortOrder?,
        ): MutableList<MangaSourceInfo> {
                val isAllEnabled = settings.isAllSourcesEnabled
                val result = ArrayList<MangaSourceInfo>(size)
                for (entity in this) {
                        val source = entity.source.toMangaSourceOrNull() ?: continue
                        if (skipNsfwSources && source.isNsfw()) {
                                continue
                        }
                        if (source.isBroken) {
                                continue
                        }
                        if (source is ParserMangaSource || source is NovelParserSource || source.name.startsWith("mihon:") || source.name.startsWith("MIHON_")) {
                                result.add(
                                        MangaSourceInfo(
                                                mangaSource = source,
                                                isEnabled = entity.isEnabled || isAllEnabled,
                                                isPinned = entity.isPinned,
                                        ),
                                )
                        }
                }
                if (sortOrder == SourcesSortOrder.ALPHABETIC) {
                        result.sortWith(compareBy<MangaSourceInfo> { !it.isPinned }.thenBy { it.getTitle(context) })
                }
                return result
        }

        private fun observeIsNsfwDisabled() = settings.observeAsFlow(AppSettings.KEY_DISABLE_NSFW) {
                isNsfwContentDisabled
        }

        private fun observeSortOrder() = settings.observeAsFlow(AppSettings.KEY_SOURCES_ORDER) {
                sourcesSortOrder
        }

        private fun observeAllEnabled() = settings.observeAsFlow(AppSettings.KEY_SOURCES_ENABLED_ALL) {
                isAllSourcesEnabled
        }

        private fun observeLanguageFilter() = settings.observeAsFlow(AppSettings.KEY_SOURCES_LANGUAGE_FILTER) {
                sourcesLanguageFilter
        }

        private fun passesLanguageFilter(source: MangaSource, filter: Set<String>): Boolean {
                if (filter.isEmpty()) return true
                val localeTag: String? = when (source) {
                        is ParserMangaSource -> source.locale.takeIf { it.isNotEmpty() }
                        is NovelParserSource -> source.locale.takeIf { it.isNotEmpty() }
                        is MihonMangaSource -> source.language.takeIf { it.isNotEmpty() }
                        else -> null
                }
                return localeTag == null || localeTag in filter
        }

        private fun String.toMangaSourceOrNull(): MangaSource? {
                if (startsWith("mihon:") || startsWith("MIHON_")) {
            return mihonExtensionManager.getMihonMangaSourceByName(this) ?: io.github.space4414.tsuki.core.model.MangaSource(this)
        }
                return AppParsers.bundle.findSource(this) ?: NovelParserSource.fromName(this)
        }
}
