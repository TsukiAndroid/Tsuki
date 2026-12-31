package io.github.space4414.tsuki.customsource.data

  import io.github.space4414.tsuki.core.parser.MangaRepository
  import io.github.space4414.tsuki.customsource.domain.CustomMangaSource
  import io.github.space4414.tsuki.customsource.domain.CustomSource
  import io.github.space4414.tsuki.customsource.domain.CustomSourceType
  import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Response
  import okhttp3.Request
  import org.json.JSONArray
  import io.github.space4414.tsuki.browsersource.data.BrowserSourcePageStore
import org.json.JSONObject
  import org.koitharu.kotatsu.parsers.model.ContentRating
  import org.koitharu.kotatsu.parsers.model.Manga
  import org.koitharu.kotatsu.parsers.model.MangaChapter
  import org.koitharu.kotatsu.parsers.model.MangaListFilter
  import org.koitharu.kotatsu.parsers.model.MangaListFilterCapabilities
  import org.koitharu.kotatsu.parsers.model.MangaListFilterOptions
  import org.koitharu.kotatsu.parsers.model.MangaPage
  import org.koitharu.kotatsu.parsers.model.MangaState
  import org.koitharu.kotatsu.parsers.model.SortOrder
  import java.util.EnumSet
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import java.io.IOException
  import java.util.concurrent.TimeUnit

  /**
   * MangaRepository implementation backed by user-defined [CustomSource]s.
   *
   * All parser types (except [CustomSourceType.WEBVIEW]) support the full
   * manga experience inside the app: browse list, chapter list, and page
   * images. Every type also participates in CMS auto-detection.
   *
   * Designed to fail soft: any HTTP/parsing error returns an empty list so the
   * source still renders in the Sources tab without crashing the app.
   */
  class CustomMangaRepository(
      private val customSource: CustomMangaSource,
  ) : MangaRepository {

      override val source: CustomMangaSource = customSource

      override val sortOrders: Set<SortOrder> = EnumSet.of(
          SortOrder.UPDATED,
          SortOrder.POPULARITY,
          SortOrder.NEWEST,
          SortOrder.RATING,
          SortOrder.RELEVANCE,
      )

      override var defaultSortOrder: SortOrder = SortOrder.UPDATED

      override val filterCapabilities: MangaListFilterCapabilities
          get() = when (customSource.source.type) {
              CustomSourceType.MADARA,
              CustomSourceType.MANGATHEMESIA,
              CustomSourceType.MANGASTREAM,
              CustomSourceType.COMIXTO,
              CustomSourceType.BATO,
              CustomSourceType.MANGAHOST,
              CustomSourceType.MANGAREADER,
              CustomSourceType.MANGAFOX,
              CustomSourceType.MANGANATO,
              CustomSourceType.KISSMANGA,
              CustomSourceType.MANGAPILL,
              CustomSourceType.MANGAHUB,
              CustomSourceType.MANGAHERE,
              CustomSourceType.MANGAGO,
              CustomSourceType.MANGAFREAK,
              CustomSourceType.MANGAOWL,
              CustomSourceType.NETTRUYEN,
              CustomSourceType.TRUYENQQ,
              CustomSourceType.MANGAKATANA,
              CustomSourceType.ZEISTMANGA,
              CustomSourceType.KEYOAPP,
              CustomSourceType.HEANCMS,
              CustomSourceType.WPCOMICS,
              CustomSourceType.MMRCMS,
              CustomSourceType.MADTHEME,
              CustomSourceType.MANGABOX,
              CustomSourceType.IKEN,
              CustomSourceType.SCAN,
              CustomSourceType.FMREADER,
              CustomSourceType.GATTSU,
              CustomSourceType.ANIMEBOOTSTRAP -> MangaListFilterCapabilities(
                  isSearchSupported = true,
                  isSearchWithFiltersSupported = true,
                  isMultipleTagsSupported = false,
                  isTagsExclusionSupported = false,
              )
              CustomSourceType.LILIANA -> MangaListFilterCapabilities(
                  isSearchSupported = true,
                  isSearchWithFiltersSupported = true,
                  isMultipleTagsSupported = true,
                  isTagsExclusionSupported = true,
              )
              CustomSourceType.PIZZAREADER -> MangaListFilterCapabilities(
                  isSearchSupported = true,
                  isSearchWithFiltersSupported = true,
                  isMultipleTagsSupported = true,
                  isTagsExclusionSupported = true,
              )
              else -> MangaListFilterCapabilities(
                  isSearchSupported = true,
                  isSearchWithFiltersSupported = false,
                  isMultipleTagsSupported = false,
                  isTagsExclusionSupported = false,
              )
          }

      // ── Parser instances (lazy, one per type) ─────────────────────────────────

      private val madaraParser: MadaraHtmlParser by lazy { MadaraHtmlParser(customSource) }
      private val mangaThemesiaParser: MangaThemesiaHtmlParser by lazy { MangaThemesiaHtmlParser(customSource) }
      private val mangaStreamParser: MangaStreamHtmlParser by lazy { MangaStreamHtmlParser(customSource) }
      private val genkanParser: GenkanHtmlParser by lazy { GenkanHtmlParser(customSource) }
      private val foolSlide2Parser: FoolSlide2HtmlParser by lazy { FoolSlide2HtmlParser(customSource) }
      private val manganeloParser: ManganeloHtmlParser by lazy { ManganeloHtmlParser(customSource) }
      private val zeroscansParser: ZeroscansParser by lazy { ZeroscansParser(customSource) }
      private val lhTranslationParser: LightNovelPubHtmlParser by lazy { LightNovelPubHtmlParser(customSource) }
      private val mangaSeeParser: MangaSeeHtmlParser by lazy { MangaSeeHtmlParser(customSource) }
      private val guyaParser: GuyaApiParser by lazy { GuyaApiParser(customSource) }
      private val mangaFireParser: MangaFireHtmlParser by lazy { MangaFireHtmlParser(customSource) }
      private val mangaParkParser: MangaParkHtmlParser by lazy { MangaParkHtmlParser(customSource) }

      // ── New parsers (batch 1) ─────────────────────────────────────────────────
      private val comixToParser: ComixToHtmlParser by lazy { ComixToHtmlParser(customSource) }
      private val comicKParser: ComicKApiParser by lazy { ComicKApiParser(customSource) }
      private val batoParser: BatoHtmlParser by lazy { BatoHtmlParser(customSource) }
      private val nineMangaParser: NineMangaHtmlParser by lazy { NineMangaHtmlParser(customSource) }
      private val mangaHostParser: MangaHostHtmlParser by lazy { MangaHostHtmlParser(customSource) }
      private val mangaReaderParser: MangaReaderHtmlParser by lazy { MangaReaderHtmlParser(customSource) }
      private val mangaFoxParser: MangaFoxHtmlParser by lazy { MangaFoxHtmlParser(customSource) }
      private val tcbScansParser: TcbScansHtmlParser by lazy { TcbScansHtmlParser(customSource) }
      private val mangaNatoParser: MangaNatoHtmlParser by lazy { MangaNatoHtmlParser(customSource) }
      private val readerFrontParser: ReaderFrontApiParser by lazy { ReaderFrontApiParser(customSource) }
      private val kissMangaParser: KissMangaHtmlParser by lazy { KissMangaHtmlParser(customSource) }
      private val cubariParser: CubariHtmlParser by lazy { CubariHtmlParser(customSource) }

      // ── New parsers (batch 2) ─────────────────────────────────────────────────
      private val mangaPillParser: MangaPillHtmlParser by lazy { MangaPillHtmlParser(customSource) }

      private val mangaHubParser: MangaHubHtmlParser by lazy { MangaHubHtmlParser(customSource) }
      private val mangaHereParser: MangaHereHtmlParser by lazy { MangaHereHtmlParser(customSource) }
      private val mangaLibParser: MangaLibApiParser by lazy { MangaLibApiParser(customSource) }
      private val mangagoParser: MangagoHtmlParser by lazy { MangagoHtmlParser(customSource) }
      private val mangaFreakParser: MangaFreakHtmlParser by lazy { MangaFreakHtmlParser(customSource) }
      private val mangaOwlParser: MangaOwlHtmlParser by lazy { MangaOwlHtmlParser(customSource) }
      private val nettruyenParser: NettruyenHtmlParser by lazy { NettruyenHtmlParser(customSource) }
      private val truyenQQParser: TruyenQQHtmlParser by lazy { TruyenQQHtmlParser(customSource) }
      private val mangaKatanaParser: MangaKatanaHtmlParser by lazy { MangaKatanaHtmlParser(customSource) }

      // ── New parsers (batch 3 — kotatsu-parsers-redo families) ────────────────
      private val zeistMangaParser: ZeistMangaHtmlParser by lazy { ZeistMangaHtmlParser(customSource) }
      private val keyoappParser: KeyoappHtmlParser by lazy { KeyoappHtmlParser(customSource) }
      private val heanCmsParser: HeanCmsApiParser by lazy { HeanCmsApiParser(customSource) }
      private val wpComicsParser: WpComicsHtmlParser by lazy { WpComicsHtmlParser(customSource) }
      private val mmrcmsParser: MmrcmsHtmlParser by lazy { MmrcmsHtmlParser(customSource) }
      private val madthemeParser: MadthemeHtmlParser by lazy { MadthemeHtmlParser(customSource) }
      private val mangaboxParser: MangaboxHtmlParser by lazy { MangaboxHtmlParser(customSource) }
      private val lilianaParser: LilianaHtmlParser by lazy { LilianaHtmlParser(customSource) }
      private val ikenParser: IkenApiParser by lazy { IkenApiParser(customSource) }
      private val scanParser: ScanHtmlParser by lazy { ScanHtmlParser(customSource) }
      private val pizzaReaderParser: PizzaReaderApiParser by lazy { PizzaReaderApiParser(customSource) }
      private val fmReaderParser: FmReaderHtmlParser by lazy { FmReaderHtmlParser(customSource) }
      private val gattsuParser: GattsuHtmlParser by lazy { GattsuHtmlParser(customSource) }
      private val animeBootstrapParser: AnimeBootstrapHtmlParser by lazy { AnimeBootstrapHtmlParser(customSource) }

      // ── Template-driven parser ────────────────────────────────────────────────
      private val templateParser: TemplateHtmlParser by lazy { TemplateHtmlParser(customSource) }

      // ── MangaRepository implementation ────────────────────────────────────────

      override suspend fun getList(
          offset: Int,
          order: SortOrder?,
          filter: MangaListFilter?,
      ): List<Manga> {
          val _src = customSource.source
          android.util.Log.d("TsukiDebug", "CMR.getList: name='${_src.name}' type=${_src.type.name} parserSourceName=${_src.parserSourceName}")
          if (_src.type == io.github.space4414.tsuki.customsource.domain.CustomSourceType.CUSTOM_TEMPLATE) {
              val _tName = _src.parserSourceName
              val _tFound = io.github.space4414.tsuki.customsource.data.ParserTemplateRepository.peekByName(_tName ?: "")
              android.util.Log.d("TsukiDebug", "CMR.getList: CUSTOM_TEMPLATE lookup name='$_tName' found=${_tFound != null} instanceReady=${io.github.space4414.tsuki.customsource.data.ParserTemplateRepository.instanceIsReady()} knownNames=${io.github.space4414.tsuki.customsource.data.ParserTemplateRepository.peekAll().map { it.name }}")
          } else {
              android.util.Log.d("TsukiDebug", "CMR.getList: routing ${_src.type.name} to proven parser")
          }
          return when (customSource.source.type) {
              CustomSourceType.WEBVIEW               -> emptyList()
              CustomSourceType.MANGADEX_COMPATIBLE   -> runCatchingCancellable { fetchMangaDexList(customSource.source, offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MADARA                -> runCatchingCancellable { madaraParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGATHEMESIA         -> runCatchingCancellable { mangaThemesiaParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGASTREAM           -> runCatchingCancellable { mangaStreamParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.GENKAN                -> runCatchingCancellable { genkanParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.FOOLSLIDE2            -> runCatchingCancellable { foolSlide2Parser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGANELO             -> runCatchingCancellable { manganeloParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.ZEROSCANS_API         -> runCatchingCancellable { zeroscansParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.LHTRANSLATION         -> runCatchingCancellable { lhTranslationParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGASEE              -> runCatchingCancellable { mangaSeeParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.GUYA                  -> runCatchingCancellable { guyaParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAFIRE             -> runCatchingCancellable { mangaFireParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAPARK             -> runCatchingCancellable { mangaParkParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.COMIXTO               -> runCatchingCancellable { comixToParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.COMICK_API            -> runCatchingCancellable { comicKParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.BATO                  -> runCatchingCancellable { batoParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.NINEMANGA             -> runCatchingCancellable { nineMangaParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAHOST             -> runCatchingCancellable { mangaHostParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAREADER           -> runCatchingCancellable { mangaReaderParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAFOX              -> runCatchingCancellable { mangaFoxParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.TCBSCANS              -> runCatchingCancellable { tcbScansParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGANATO             -> runCatchingCancellable { mangaNatoParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.READERFRONT           -> runCatchingCancellable { readerFrontParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.KISSMANGA             -> runCatchingCancellable { kissMangaParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.CUBARI                -> runCatchingCancellable { cubariParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAPILL             -> runCatchingCancellable { mangaPillParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAHUB              -> runCatchingCancellable { mangaHubParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAHERE             -> runCatchingCancellable { mangaHereParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGALIB              -> runCatchingCancellable { mangaLibParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAGO               -> runCatchingCancellable { mangagoParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAFREAK            -> runCatchingCancellable { mangaFreakParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAOWL              -> runCatchingCancellable { mangaOwlParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.NETTRUYEN             -> runCatchingCancellable { nettruyenParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.TRUYENQQ              -> runCatchingCancellable { truyenQQParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAKATANA           -> runCatchingCancellable { mangaKatanaParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.ZEISTMANGA            -> runCatchingCancellable { zeistMangaParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.KEYOAPP               -> runCatchingCancellable { keyoappParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.HEANCMS               -> runCatchingCancellable { heanCmsParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.WPCOMICS              -> runCatchingCancellable { wpComicsParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MMRCMS                -> runCatchingCancellable { mmrcmsParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MADTHEME              -> runCatchingCancellable { madthemeParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.MANGABOX              -> runCatchingCancellable { mangaboxParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.LILIANA               -> runCatchingCancellable { lilianaParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.IKEN                  -> runCatchingCancellable { ikenParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.SCAN                  -> runCatchingCancellable { scanParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.PIZZAREADER           -> runCatchingCancellable { pizzaReaderParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.FMREADER              -> runCatchingCancellable { fmReaderParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.GATTSU                -> runCatchingCancellable { gattsuParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.ANIMEBOOTSTRAP        -> runCatchingCancellable { animeBootstrapParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.CUSTOM_TEMPLATE       -> runCatchingCancellable { templateParser.getList(offset, order, filter) }.getOrElse { emptyList() }
              CustomSourceType.BROWSER_SOURCE        -> emptyList()
              CustomSourceType.KOTATSU_PARSER        -> emptyList()
          }
      }

      override suspend fun getDetails(manga: Manga): Manga {
          return when (customSource.source.type) {
              CustomSourceType.BROWSER_SOURCE        -> BrowserSourcePageStore.getChapter(manga.id)?.let { chapter ->
                  manga.copy(chapters = listOf(chapter))
              } ?: manga
              CustomSourceType.MANGADEX_COMPATIBLE   -> manga
              CustomSourceType.MADARA                -> runCatchingCancellable { madaraParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGATHEMESIA         -> runCatchingCancellable { mangaThemesiaParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGASTREAM           -> runCatchingCancellable { mangaStreamParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.GENKAN                -> runCatchingCancellable { genkanParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.FOOLSLIDE2            -> runCatchingCancellable { foolSlide2Parser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGANELO             -> runCatchingCancellable { manganeloParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.ZEROSCANS_API         -> runCatchingCancellable { zeroscansParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.LHTRANSLATION         -> runCatchingCancellable { lhTranslationParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGASEE              -> runCatchingCancellable { mangaSeeParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.GUYA                  -> runCatchingCancellable { guyaParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAFIRE             -> runCatchingCancellable { mangaFireParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAPARK             -> runCatchingCancellable { mangaParkParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.COMIXTO               -> runCatchingCancellable { comixToParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.COMICK_API            -> runCatchingCancellable { comicKParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.BATO                  -> runCatchingCancellable { batoParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.NINEMANGA             -> runCatchingCancellable { nineMangaParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAHOST             -> runCatchingCancellable { mangaHostParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAREADER           -> runCatchingCancellable { mangaReaderParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAFOX              -> runCatchingCancellable { mangaFoxParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.TCBSCANS              -> runCatchingCancellable { tcbScansParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGANATO             -> runCatchingCancellable { mangaNatoParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.READERFRONT           -> runCatchingCancellable { readerFrontParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.KISSMANGA             -> runCatchingCancellable { kissMangaParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.CUBARI                -> runCatchingCancellable { cubariParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAPILL             -> runCatchingCancellable { mangaPillParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAHUB              -> runCatchingCancellable { mangaHubParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAHERE             -> runCatchingCancellable { mangaHereParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGALIB              -> runCatchingCancellable { mangaLibParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAGO               -> runCatchingCancellable { mangagoParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAFREAK            -> runCatchingCancellable { mangaFreakParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAOWL              -> runCatchingCancellable { mangaOwlParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.NETTRUYEN             -> runCatchingCancellable { nettruyenParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.TRUYENQQ              -> runCatchingCancellable { truyenQQParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGAKATANA           -> runCatchingCancellable { mangaKatanaParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.ZEISTMANGA            -> runCatchingCancellable { zeistMangaParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.KEYOAPP               -> runCatchingCancellable { keyoappParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.HEANCMS               -> runCatchingCancellable { heanCmsParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.WPCOMICS              -> runCatchingCancellable { wpComicsParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MMRCMS                -> runCatchingCancellable { mmrcmsParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MADTHEME              -> runCatchingCancellable { madthemeParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.MANGABOX              -> runCatchingCancellable { mangaboxParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.LILIANA               -> runCatchingCancellable { lilianaParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.IKEN                  -> runCatchingCancellable { ikenParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.SCAN                  -> runCatchingCancellable { scanParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.PIZZAREADER           -> runCatchingCancellable { pizzaReaderParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.FMREADER              -> runCatchingCancellable { fmReaderParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.GATTSU                -> runCatchingCancellable { gattsuParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.ANIMEBOOTSTRAP        -> runCatchingCancellable { animeBootstrapParser.getDetails(manga) }.getOrElse { manga }
              CustomSourceType.CUSTOM_TEMPLATE       -> runCatchingCancellable { templateParser.getDetails(manga) }.getOrElse { manga }
              else                                   -> manga
          }
      }

      override suspend fun getPages(chapter: MangaChapter): List<MangaPage> {
          return when (customSource.source.type) {
              CustomSourceType.MADARA                -> runCatchingCancellable { madaraParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGATHEMESIA         -> runCatchingCancellable { mangaThemesiaParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGASTREAM           -> runCatchingCancellable { mangaStreamParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.GENKAN                -> runCatchingCancellable { genkanParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.FOOLSLIDE2            -> runCatchingCancellable { foolSlide2Parser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGANELO             -> runCatchingCancellable { manganeloParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.ZEROSCANS_API         -> runCatchingCancellable { zeroscansParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.LHTRANSLATION         -> runCatchingCancellable { lhTranslationParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGASEE              -> runCatchingCancellable { mangaSeeParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.GUYA                  -> runCatchingCancellable { guyaParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAFIRE             -> runCatchingCancellable { mangaFireParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAPARK             -> runCatchingCancellable { mangaParkParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.COMIXTO               -> runCatchingCancellable { comixToParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.COMICK_API            -> runCatchingCancellable { comicKParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.BATO                  -> runCatchingCancellable { batoParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.NINEMANGA             -> runCatchingCancellable { nineMangaParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAHOST             -> runCatchingCancellable { mangaHostParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAREADER           -> runCatchingCancellable { mangaReaderParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAFOX              -> runCatchingCancellable { mangaFoxParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.TCBSCANS              -> runCatchingCancellable { tcbScansParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGANATO             -> runCatchingCancellable { mangaNatoParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.READERFRONT           -> runCatchingCancellable { readerFrontParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.KISSMANGA             -> runCatchingCancellable { kissMangaParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.CUBARI                -> runCatchingCancellable { cubariParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAPILL             -> runCatchingCancellable { mangaPillParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAHUB              -> runCatchingCancellable { mangaHubParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAHERE             -> runCatchingCancellable { mangaHereParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGALIB              -> runCatchingCancellable { mangaLibParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAGO               -> runCatchingCancellable { mangagoParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAFREAK            -> runCatchingCancellable { mangaFreakParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAOWL              -> runCatchingCancellable { mangaOwlParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.NETTRUYEN             -> runCatchingCancellable { nettruyenParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.TRUYENQQ              -> runCatchingCancellable { truyenQQParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGAKATANA           -> runCatchingCancellable { mangaKatanaParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.ZEISTMANGA            -> runCatchingCancellable { zeistMangaParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.KEYOAPP               -> runCatchingCancellable { keyoappParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.HEANCMS               -> runCatchingCancellable { heanCmsParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.WPCOMICS              -> runCatchingCancellable { wpComicsParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MMRCMS                -> runCatchingCancellable { mmrcmsParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MADTHEME              -> runCatchingCancellable { madthemeParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.MANGABOX              -> runCatchingCancellable { mangaboxParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.LILIANA               -> runCatchingCancellable { lilianaParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.IKEN                  -> runCatchingCancellable { ikenParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.SCAN                  -> runCatchingCancellable { scanParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.PIZZAREADER           -> runCatchingCancellable { pizzaReaderParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.FMREADER              -> runCatchingCancellable { fmReaderParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.GATTSU                -> runCatchingCancellable { gattsuParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.ANIMEBOOTSTRAP        -> runCatchingCancellable { animeBootstrapParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.CUSTOM_TEMPLATE       -> runCatchingCancellable { templateParser.getPages(chapter) }.getOrElse { emptyList() }
              CustomSourceType.BROWSER_SOURCE         -> BrowserSourcePageStore.getAndClear(chapter.id)
              else                                   -> emptyList()
          }
      }

      override suspend fun getPageUrl(page: MangaPage): String = page.url

      override suspend fun getFilterOptions(): MangaListFilterOptions = when (customSource.source.type) {
          CustomSourceType.MADARA -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { madaraParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGATHEMESIA -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaThemesiaParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGASTREAM -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaStreamParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.COMIXTO -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { comixToParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.BATO -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { batoParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.NINEMANGA -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { nineMangaParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGAHOST -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaHostParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGAREADER -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaReaderParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGAFOX -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaFoxParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGANATO -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaNatoParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.KISSMANGA -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { kissMangaParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGAPILL -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaPillParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGAHUB -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaHubParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGAHERE -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaHereParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGAGO -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangagoParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGAFREAK -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaFreakParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGAOWL -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaOwlParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.NETTRUYEN -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { nettruyenParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.TRUYENQQ -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { truyenQQParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGAKATANA -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaKatanaParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.ZEISTMANGA -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { zeistMangaParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.KEYOAPP -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { keyoappParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.HEANCMS -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { heanCmsParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.WPCOMICS -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { wpComicsParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MMRCMS -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mmrcmsParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MADTHEME -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { madthemeParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.MANGABOX -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { mangaboxParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.LILIANA -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { lilianaParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.IKEN -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { ikenParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.SCAN -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { scanParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.PIZZAREADER -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { pizzaReaderParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.FMREADER -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { fmReaderParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.GATTSU -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { gattsuParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.ANIMEBOOTSTRAP -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { animeBootstrapParser.getGenres() }.getOrElse { emptySet() },
          )
          CustomSourceType.CUSTOM_TEMPLATE -> MangaListFilterOptions(
              availableTags = runCatchingCancellable { templateParser.getGenres() }.getOrElse { emptySet() },
          )
          else -> MangaListFilterOptions()
      }

      override suspend fun getRelated(seed: Manga): List<Manga> = emptyList()

      // ── MangaDex-compatible REST backend ──────────────────────────────────────

      private suspend fun fetchMangaDexList(
          cs: CustomSource,
          offset: Int,
          order: SortOrder?,
          filter: MangaListFilter?,
      ): List<Manga> {
          val baseUrl = cs.cleanBaseUrl
          val limit = PAGE_SIZE
          val orderParam = when (order) {
              SortOrder.POPULARITY -> "order[followedCount]=desc"
              SortOrder.NEWEST     -> "order[createdAt]=desc"
              SortOrder.RATING     -> "order[rating]=desc"
              SortOrder.RELEVANCE  -> "order[relevance]=desc"
              else                 -> "order[updatedAt]=desc"
          }
          val query = filter?.query?.takeIf { it.isNotBlank() }?.let {
              "&title=${java.net.URLEncoder.encode(it, "UTF-8")}"
          } ?: ""
          val url = "$baseUrl/manga?limit=$limit&offset=$offset&includes[]=cover_art" +
              "&contentRating[]=safe&contentRating[]=suggestive&$orderParam$query"

          val request = Request.Builder()
              .url(url)
              .header("User-Agent", USER_AGENT)
              .get()
              .build()

          return suspendCancellableCoroutine { continuation ->
              val call = httpClient.newCall(request)
              continuation.invokeOnCancellation { call.cancel() }
              call.enqueue(object : Callback {
                  override fun onFailure(call: Call, e: IOException) {
                      if (continuation.isActive) {
                          continuation.resumeWithException(e)
                      }
                  }

                  override fun onResponse(call: Call, response: Response) {
                      try {
                          val result = response.use { resp ->
                              if (!resp.isSuccessful) {
                                  emptyList()
                              } else {
                                  val body = resp.body?.string()
                                  if (body == null) {
                                      emptyList()
                                  } else {
                                      val root = JSONObject(body)
                                      if (root.optString("result") != "ok") {
                                          emptyList()
                                      } else {
                                          val data = root.optJSONArray("data")
                                          if (data == null) emptyList() else parseMangaList(data, baseUrl)
                                      }
                                  }
                              }
                          }
                          if (continuation.isActive) continuation.resume(result)
                      } catch (e: Exception) {
                          if (continuation.isActive) continuation.resumeWithException(e)
                      }
                  }
              })
          }
      }

      private fun parseMangaList(data: JSONArray, baseUrl: String): List<Manga> {
          val out = ArrayList<Manga>(data.length())
          for (i in 0 until data.length()) {
              val node = data.optJSONObject(i) ?: continue
              val id = node.optString("id").takeIf { it.isNotEmpty() } ?: continue
              val attrs = node.optJSONObject("attributes") ?: continue
              val titleObj = attrs.optJSONObject("title")
              val title = pickLocalisedString(titleObj) ?: id
              val descObj = attrs.optJSONObject("description")
              val description = pickLocalisedString(descObj)
              val state = when (attrs.optString("status")) {
                  "completed"  -> MangaState.FINISHED
                  "hiatus"     -> MangaState.PAUSED
                  "cancelled"  -> MangaState.ABANDONED
                  else         -> MangaState.ONGOING
              }
              val rating = when (attrs.optString("contentRating")) {
                  "safe"       -> ContentRating.SAFE
                  "suggestive" -> ContentRating.SUGGESTIVE
                  else         -> ContentRating.ADULT
              }
              val rels = node.optJSONArray("relationships")
              var coverFile: String? = null
              if (rels != null) {
                  for (j in 0 until rels.length()) {
                      val rel = rels.optJSONObject(j) ?: continue
                      if (rel.optString("type") == "cover_art") {
                          coverFile = rel.optJSONObject("attributes")?.optString("fileName")
                          if (!coverFile.isNullOrEmpty()) break
                      }
                  }
              }
              val coverUrl = coverFile?.let { "https://uploads.mangadex.org/covers/$id/$it.256.jpg" } ?: ""
              out += Manga(
                  id = id.hashCode().toLong(),
                  title = title,
                  altTitles = emptySet(),
                  url = "/manga/$id",
                  publicUrl = "$baseUrl/title/$id",
                  rating = 0f,
                  contentRating = rating,
                  coverUrl = coverUrl,
                  tags = emptySet(),
                  state = state,
                  authors = emptySet(),
                  largeCoverUrl = coverUrl,
                  description = description,
                  chapters = null,
                  source = customSource,
              )
          }
          return out
      }

      private fun pickLocalisedString(obj: JSONObject?): String? {
          if (obj == null) return null
          val keys = obj.keys()
          var fallback: String? = null
          while (keys.hasNext()) {
              val k = keys.next()
              val v = obj.optString(k)
              if (v.isNullOrEmpty()) continue
              if (k == "en") return v
              if (fallback == null) fallback = v
          }
          return fallback
      }

      companion object {
          private const val PAGE_SIZE = 30
          private const val USER_AGENT = "Tsuki/1.0 (Android)"

          private val httpClient: OkHttpClient by lazy {
              OkHttpClient.Builder()
                  .connectTimeout(15, TimeUnit.SECONDS)
                  .readTimeout(20, TimeUnit.SECONDS)
                  .followRedirects(true)
                  .build()
          }
      }
  }
