package io.github.space4414.tsuki.browsersource.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Environment
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import androidx.webkit.WebViewClientCompat
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import io.github.space4414.tsuki.browser.cloudflare.CloudflareBypassManager
import io.github.space4414.tsuki.browser.cloudflare.CloudflareDetector
import io.github.space4414.tsuki.browser.cloudflare.CloudflareWebView
import androidx.activity.OnBackPressedCallback
import io.github.space4414.tsuki.core.ui.BaseActivity
import io.github.space4414.tsuki.core.util.ext.consumeAll
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.color.MaterialColors
import dagger.hilt.android.AndroidEntryPoint
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.browser.detection.DetectionPromptLevel
import io.github.space4414.tsuki.browser.detection.MangaSiteDetector
import io.github.space4414.tsuki.browser.detection.MangaSitePrompt
import io.github.space4414.tsuki.browser.detection.promptLevel
import io.github.space4414.tsuki.browser.webview.WebViewSettingsManager
import io.github.space4414.tsuki.browsersource.data.BrowserSourceChapterDetector
import io.github.space4414.tsuki.browsersource.data.BrowserSourceHistoryTracker
import io.github.space4414.tsuki.browsersource.data.BrowserSourcePageStore
import io.github.space4414.tsuki.browsersource.data.BrowserSourceRepository
import io.github.space4414.tsuki.core.db.entity.WebViewSourceEntity
import io.github.space4414.tsuki.webviewsource.data.WebViewSourceRepository
import io.github.space4414.tsuki.webviewsource.data.ChapterPatternDetector
import io.github.space4414.tsuki.webviewsource.data.anilist.WebViewAniListRepository
import io.github.space4414.tsuki.webviewsource.ui.anilist.LinkAniListSheet
import io.github.space4414.tsuki.webviewsource.ui.anilist.AniListSearchAdapter
import io.github.space4414.tsuki.scrobbling.mal.data.MALRepository
import io.github.space4414.tsuki.scrobbling.common.domain.ScrobblerRepositoryMap
import io.github.space4414.tsuki.scrobbling.common.domain.model.ScrobblerService
import io.github.space4414.tsuki.scrobbling.common.ui.ScrobblerAuthHelper
import io.github.space4414.tsuki.core.db.MangaDatabase
import io.github.space4414.tsuki.scrobbling.common.domain.model.ScrobblerManga
import io.github.space4414.tsuki.core.model.parcelable.ParcelableManga
import io.github.space4414.tsuki.core.nav.ReaderIntent
import io.github.space4414.tsuki.reader.ui.ReaderState
import io.github.space4414.tsuki.core.nav.router
import io.github.space4414.tsuki.core.network.webview.WebViewPerformanceConfigurator
import io.github.space4414.tsuki.core.network.webview.adblock.AdBlock
import io.github.space4414.tsuki.customsource.data.CustomSourcesRepository
import io.github.space4414.tsuki.customsource.domain.CustomMangaSource
import io.github.space4414.tsuki.databinding.ActivityBrowserSourceBinding
import kotlinx.coroutines.Dispatchers
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import org.koitharu.kotatsu.parsers.model.ContentRating
import org.koitharu.kotatsu.parsers.model.Manga
import org.koitharu.kotatsu.parsers.model.MangaChapter
import org.koitharu.kotatsu.parsers.model.MangaPage
import org.koitharu.kotatsu.parsers.model.MangaState
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.math.abs

/**
 * Website-first browser and reading surface for BROWSER_SOURCE custom sources.
 *
 * Features:
 *  - Compact site-identity/search field with back, forward, and refresh navigation
 *  - Direct reading in the website's own WebView page
 *  - EasyList/EasyPrivacy network filtering and supported cosmetic filters
 *  - Optional AniList, MyAnimeList, Kitsu, and Shikimori linking with chapter-progress synchronization
 *  - Reading history and last-visited URL persistence
 *  - Persistent website cookies through Android's CookieManager
 */
@AndroidEntryPoint
class BrowserSourceActivity : BaseActivity<ActivityBrowserSourceBinding>() {

    @Inject lateinit var adBlock: AdBlock
    @Inject lateinit var webViewSettings: WebViewSettingsManager
    @Inject lateinit var browserSourceRepository: BrowserSourceRepository
    @Inject lateinit var historyTracker: BrowserSourceHistoryTracker
    @Inject lateinit var customSourcesRepository: CustomSourcesRepository
    @Inject lateinit var mangaSiteDetector: MangaSiteDetector
    @Inject lateinit var webViewSourceRepository: WebViewSourceRepository
    @Inject lateinit var webViewAniListRepository: WebViewAniListRepository
    @Inject lateinit var malRepository: MALRepository
    @Inject lateinit var scrobblerRepositories: ScrobblerRepositoryMap
    @Inject lateinit var scrobblerAuthHelper: ScrobblerAuthHelper
    @Inject lateinit var mangaDatabase: MangaDatabase

    private lateinit var binding: ActivityBrowserSourceBinding
    private lateinit var mangaSitePrompt: MangaSitePrompt

    private var sourceId: Long = -1L
    private var sourceName: String = ""
    private var baseUrl: String = ""

    // Domain whose Level 3 "Add Source?" bottom sheet is currently showing, if any --
    // guards against re-showing it every time onPageFinished fires for the same site.
    private var addSourcePromptedDomain: String? = null

    // Safe snapshot of the WebView URL, updated on the main thread in onPageStarted.
    // Used inside shouldInterceptRequest() which runs on a background thread — calling
    // webView.getUrl() from there causes a RuntimeException.
    @Volatile private var currentUrl: String = ""

    // True while a Cloudflare challenge page is active; disables request
    // interception so CF's internal sub-requests are never accidentally blocked.
    @Volatile private var isCloudflareChallenge = false

    private val cloudflareDetector = CloudflareDetector()
    private lateinit var cloudflareBypassManager: CloudflareBypassManager

    // Metadata extracted from the current page (og: tags)
    private var currentPageTitle: String = ""
    private var currentPageCover: String? = null
    private var lastSyncedAniListChapter: Int = -1
    private var lastSyncedMalChapter: Int = -1
    private var browserToolbarCollapsed = false

    private val webViewBackCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            if (binding.webView.canGoBack()) {
                binding.webView.goBack()
            } else {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBrowserSourceBinding.inflate(layoutInflater)
        setContentView(binding)

        sourceId = intent.getLongExtra(KEY_SOURCE_ID, -1L)
        sourceName = intent.getStringExtra(KEY_SOURCE_NAME) ?: ""
        baseUrl = intent.getStringExtra(KEY_BASE_URL) ?: ""
        ensureTrackingEntry()

        // Direct-URL mode: opened via TsukiBrowser.open() / AppRouter.openBrowser()
        // instead of via a BROWSER_SOURCE custom source.  No source ID is involved.
        val directUrl = intent.getStringExtra(KEY_DIRECT_URL)
        val directTitle = intent.getStringExtra(KEY_DIRECT_TITLE)

        onBackPressedDispatcher.addCallback(this, webViewBackCallback)

        mangaSitePrompt = MangaSitePrompt(this)

        setupToolbar()
        setupWebView()
        setupFabs()
        cloudflareBypassManager = CloudflareBypassManager(
            activity  = this,
            anchorView = binding.webView,
            onComplete = { url ->
                isCloudflareChallenge = false
                loadUrl(url)
            },
            onTimeout = {
                isCloudflareChallenge = false
            },
            onCancelled = {
                isCloudflareChallenge = false
            },
        )

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(binding.webView, true)

        if (savedInstanceState == null) {
            when {
                directUrl != null -> {
                    // Show the provided title immediately while the page loads
                    if (!directTitle.isNullOrEmpty()) {
                        supportActionBar?.title = directTitle
                    }
                    loadUrl(directUrl)
                }
                else -> {
                    val startUrl = browserSourceRepository.getLastUrl(sourceId)
                        ?.takeIf { it.isNotEmpty() }
                        ?: baseUrl
                    loadUrl(startUrl)
                }
            }
        }
    }

    override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
        val type = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        val barsInsets = insets.getInsets(type)
        binding.webView.updatePadding(
            left = barsInsets.left,
            right = barsInsets.right,
            bottom = barsInsets.bottom,
        )
        binding.appbar.updatePadding(
            left = barsInsets.left,
            right = barsInsets.right,
            top = barsInsets.top,
        )
        return insets.consumeAll(type)
    }

    // ── Options menu (overflow ⋮) ─────────────────────────────────────────────

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(io.github.space4414.tsuki.R.menu.opt_browser_source, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {

        // Step 6 of the README: let users open the current page in Chrome if they
        // specifically want to, while the default always uses Tsuki's WebView.
        io.github.space4414.tsuki.R.id.action_browser_source_refresh -> {
            binding.webView.reload()
            true
        }

        io.github.space4414.tsuki.R.id.action_browser_source_forward -> {
            if (binding.webView.canGoForward()) binding.webView.goForward()
            true
        }

        io.github.space4414.tsuki.R.id.action_browser_source_link_mal -> {
            showMalLinkDialog()
            true
        }

        io.github.space4414.tsuki.R.id.action_browser_source_tracker_manager -> {
            showTrackerManager()
            true
        }

        io.github.space4414.tsuki.R.id.action_browser_source_link_kitsu -> {
            showScrobblerLinkDialog(ScrobblerService.KITSU)
            true
        }

        io.github.space4414.tsuki.R.id.action_browser_source_link_shikimori -> {
            showScrobblerLinkDialog(ScrobblerService.SHIKIMORI)
            true
        }

        io.github.space4414.tsuki.R.id.action_browser_source_link_anilist -> {
            if (sourceId != -1L) {
                LinkAniListSheet.newInstance(sourceId, sourceName)
                    .show(supportFragmentManager, LinkAniListSheet.TAG)
            } else {
                Snackbar.make(binding.webView, "Save this website as a Browser Source before linking tracking.", Snackbar.LENGTH_LONG).show()
            }
            true
        }

        io.github.space4414.tsuki.R.id.action_browser_source_open_external -> {
            val url = binding.webView.url
            if (url != null) router.openExternalBrowser(url)
            true
        }

        io.github.space4414.tsuki.R.id.action_browser_source_adblock -> {
            val newState = !webViewSettings.isAdBlockEnabled
            webViewSettings.isAdBlockEnabled = newState
            updateAdblockIcon()
            injectCosmeticFilters(binding.webView, binding.webView.url.orEmpty())
            val msgRes = if (newState) io.github.space4414.tsuki.R.string.webview_adblock_toggled_on
                         else io.github.space4414.tsuki.R.string.webview_adblock_toggled_off
            Snackbar.make(binding.webView, msgRes, Snackbar.LENGTH_SHORT).show()
            true
        }

        io.github.space4414.tsuki.R.id.action_browser_source_js -> {
            val newJs = !webViewSettings.isJavaScriptEnabled
            webViewSettings.isJavaScriptEnabled = newJs
            binding.webView.settings.javaScriptEnabled = newJs
            binding.webView.reload()
            val msgRes = if (newJs) io.github.space4414.tsuki.R.string.webview_js_toggled_on
                         else io.github.space4414.tsuki.R.string.webview_js_toggled_off
            Snackbar.make(binding.webView, msgRes, Snackbar.LENGTH_SHORT).show()
            true
        }

        io.github.space4414.tsuki.R.id.action_browser_source_desktop -> {
            val newDesktop = !webViewSettings.isDesktopMode
            webViewSettings.isDesktopMode = newDesktop
            webViewSettings.resolvedUserAgent()?.let { binding.webView.settings.userAgentString = it }
            binding.webView.reload()
            val msgRes = if (newDesktop) io.github.space4414.tsuki.R.string.webview_desktop_on
                         else io.github.space4414.tsuki.R.string.webview_desktop_off
            Snackbar.make(binding.webView, msgRes, Snackbar.LENGTH_SHORT).show()
            true
        }

        io.github.space4414.tsuki.R.id.action_browser_source_clear_cookies -> {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            Snackbar.make(binding.webView, io.github.space4414.tsuki.R.string.cookies_cleared, Snackbar.LENGTH_SHORT).show()
            true
        }

        else -> super.onOptionsItemSelected(item)
    }

    // ── Toolbar ───────────────────────────────────────────────────────────────

    private fun setupToolbar() {
        // BaseActivity installs this toolbar after applying the selected interface theme.
        supportActionBar?.setDisplayShowTitleEnabled(false)

        binding.btnBack.setOnClickListener { if (binding.webView.canGoBack()) binding.webView.goBack() }
        binding.btnForward.setOnClickListener { if (binding.webView.canGoForward()) binding.webView.goForward() }
        binding.btnRefresh.setOnClickListener { binding.webView.reload() }
        binding.btnClose.setOnClickListener { finish() }

        updateAdblockIcon()
        binding.btnAdblock.setOnClickListener {
            val newState = !webViewSettings.isAdBlockEnabled
            webViewSettings.isAdBlockEnabled = newState
            updateAdblockIcon()
            injectCosmeticFilters(binding.webView, binding.webView.url.orEmpty())
            val msgRes = if (newState) R.string.webview_adblock_toggled_on
                         else R.string.webview_adblock_toggled_off
            Snackbar.make(binding.webView, msgRes, Snackbar.LENGTH_SHORT).show()
        }

        binding.urlBar.hint = "Search or enter website"
        binding.urlBar.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_GO ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                val typed = binding.urlBar.text?.toString().orEmpty().trim()
                if (typed.isBlank()) return@setOnEditorActionListener true
                val url = when {
                    typed.startsWith("http://", ignoreCase = true) ||
                        typed.startsWith("https://", ignoreCase = true) -> typed
                    typed.substringBefore('/').contains('.') ||
                        typed.substringBefore('/').equals("localhost", ignoreCase = true) -> "https://$typed"
                    else -> "https://www.google.com/search?q=" + Uri.encode(typed)
                }
                loadUrl(url)
                hideKeyboard()
                true
            } else false
        }

        binding.urlBar.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.urlBar.setText(binding.webView.url.orEmpty())
                binding.urlBar.selectAll()
            } else {
                binding.urlBar.setText(formatAddress(binding.webView.url.orEmpty()))
            }
        }
    }

    private fun updateAdblockIcon() {
        val enabled = webViewSettings.isAdBlockEnabled
        binding.btnAdblock.imageAlpha = if (enabled) 255 else 150
        val tint = MaterialColors.getColor(
            binding.btnAdblock,
            if (enabled) com.google.android.material.R.attr.colorOnSurface
            else com.google.android.material.R.attr.colorOnSurfaceVariant,
        )
        binding.btnAdblock.imageTintList = android.content.res.ColorStateList.valueOf(tint)
        binding.btnAdblock.contentDescription = getString(
            if (enabled) R.string.browser_source_adblock_enabled
            else R.string.browser_source_adblock_disabled,
        )
    }

    private fun setBrowserToolbarCollapsed(collapsed: Boolean) {
        if (browserToolbarCollapsed == collapsed) return
        browserToolbarCollapsed = collapsed
        binding.appbar.setExpanded(!collapsed, true)
    }

    private fun updateNavButtons() {
        binding.btnBack.isEnabled = binding.webView.canGoBack()
        binding.btnBack.alpha = if (binding.webView.canGoBack()) 1f else 0.4f
        binding.btnForward.isEnabled = binding.webView.canGoForward()
        binding.btnForward.alpha = if (binding.webView.canGoForward()) 1f else 0.4f
    }

    // ── WebView ───────────────────────────────────────────────────────────────

    private fun setupWebView() {
        with(binding.webView.settings) {
            javaScriptEnabled = webViewSettings.isJavaScriptEnabled
            // Keep window.open()/target=_blank navigations in this WebView so the
            // same main-frame navigation policy can inspect advertising redirects.
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            domStorageEnabled = true
            databaseEnabled = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            loadWithOverviewMode = true
            useWideViewPort = true
            webViewSettings.resolvedUserAgent()?.let { userAgentString = it }
        }
        WebViewPerformanceConfigurator.applyPerformanceSettings(binding.webView)

        binding.webView.webChromeClient = ProgressChromeClient(binding.progressBar)

        // Keep the reading viewport clean while scrolling, but bring the controls
        // back as soon as the reader scrolls upward. The top of the page always
        // restores the full toolbar.
        binding.webView.setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
            when {
                scrollY <= 0 -> setBrowserToolbarCollapsed(false)
                scrollY > oldScrollY + 8 -> setBrowserToolbarCollapsed(true)
                scrollY < oldScrollY - 8 -> setBrowserToolbarCollapsed(false)
            }
        }

        binding.webView.webViewClient = object : WebViewClientCompat() {

            /**
             * Network interception only sees the first URL in an HTTP redirect chain.
             * WebViewClientCompat exposes main-frame navigations (including redirects
             * when the installed WebView provider supports SHOULD_OVERRIDE_WITH_REDIRECTS).
             * Reuse the already-parsed AdBlock snapshot here: this callback runs on the
             * UI thread, so it must never trigger list downloads or disk parsing.
             */
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest,
            ): Boolean {
                if (!request.isForMainFrame || isCloudflareChallenge ||
                    !webViewSettings.isAdBlockEnabled
                ) return false

                val scheme = request.url.scheme?.lowercase()
                if (scheme != "http" && scheme != "https") return false

                return !adBlock.shouldLoadUrlFromCache(
                    request.url.toString(),
                    currentUrl,
                    "document",
                )
            }

            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest,
            ): WebResourceResponse? {
                // NOTE: this callback runs on a background thread. Do NOT call any
                // WebView methods here (webView.url, webView.title, etc.) — that
                // causes "WebView method called on wrong thread" RuntimeException.
                // Use the @Volatile currentUrl field instead, which is always updated
                // on the main thread inside onPageStarted().
                //
                // Fix A1: Cloudflare challenge pages make dozens of internal sub-requests.
                // Intercepting ANY of them (e.g. ad-block filtering) breaks the challenge
                // silently. Let everything through while the challenge is active.
                if (isCloudflareChallenge) return null
                if (webViewSettings.isAdBlockEnabled) {
                    if (!adBlock.shouldLoadUrl(request.url.toString(), currentUrl, requestResourceType(request))) {
                        return WebResourceResponse("text/plain", "utf-8", null)
                    }
                }
                val pageUrl = currentUrl
                if (BrowserSourceChapterDetector.onResourceRequest(pageUrl, request)) {
                    runOnUiThread { maybeShowOpenReaderFab() }
                }
                // Feed reader-page image requests into the universal manga-site
                // detector; cheap/synchronous, safe to call from this background thread.
                val requestUrl = request.url.toString()
                if (looksLikeImageRequest(requestUrl)) {
                    mangaSiteDetector.recordImageUrl(pageUrl, requestUrl)
                }
                return null
            }

            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                // Update the thread-safe URL snapshot FIRST so shouldInterceptRequest()
                // sees the correct URL for all subsequent resource requests on this page.
                url?.let { currentUrl = it }
                // Reset accumulated HTTP-error state so a stale 403/503 from the
                // previous page cannot bleed into the next page's CF analysis.
                cloudflareDetector.reset()
                // Fix A2: Inject anti-detection JS on every page load so Cloudflare
                // (and similar bot-management scripts) cannot fingerprint the WebView.
                CloudflareWebView.injectAntiDetectionJs(view)
                url?.let {
                    binding.urlBar.setText(formatAddress(it))
                    BrowserSourceChapterDetector.resetForPage(it)
                }
                binding.progressBar.isVisible = true
                updateNavButtons()
                binding.fabOpenReader.hide()
                binding.fabAddToLibrary.hide()
            }

            override fun onReceivedHttpError(
                view: WebView,
                request: WebResourceRequest,
                errorResponse: WebResourceResponse,
            ) {
                super.onReceivedHttpError(view, request, errorResponse)
                // Feed HTTP status + headers into the strict detector. The bypass
                // is only triggered later in onPageFinished once we also have the
                // full HTML and page title to confirm this is really Cloudflare.
                if (request.isForMainFrame) {
                    cloudflareDetector.recordHttpError(
                        errorResponse.statusCode,
                        errorResponse.responseHeaders,
                    )
                }
            }

            override fun onPageFinished(view: WebView, url: String?) {
                super.onPageFinished(view, url)
                binding.progressBar.isVisible = false
                url?.let { pageUrl ->
                    binding.urlBar.setText(formatAddress(pageUrl))
                    updateNavButtons()

                    if (sourceId != -1L) {
                        browserSourceRepository.saveLastUrl(sourceId, pageUrl)
                        syncTrackingProgress(pageUrl)
                    }

                    val savedScroll = browserSourceRepository.getScrollPosition(sourceId, pageUrl)
                    if (savedScroll > 0) {
                        view.evaluateJavascript("window.scrollTo(0, $savedScroll);", null)
                    }

                    // Browser Source now reads directly in the website's own page.
                    // Do not surface the old native-reader handoff or placeholder library FAB.
                    binding.fabOpenReader.hide()
                    binding.fabAddToLibrary.hide()

                    injectCosmeticFilters(view, pageUrl)

                    view.evaluateJavascript(BrowserSourceChapterDetector.GET_PAGE_META_JS) { json ->
                        val (title, coverUrl, _) = BrowserSourceChapterDetector.parseMetaJson(json)
                        currentPageTitle = title.ifBlank { view.title ?: "" }
                        currentPageCover = coverUrl.takeIf { it.isNotEmpty() }
                    }

                    if (BrowserSourceChapterDetector.isDetailUrl(pageUrl) && sourceId != -1L) {
                        val readUrls = historyTracker.getReadUrls(sourceId)
                        if (readUrls.isNotEmpty()) {
                            view.evaluateJavascript(
                                BrowserSourceChapterDetector.buildMarkReadJs(readUrls), null
                            )
                        }
                    }

                    CookieManager.getInstance().flush()

                    view.evaluateJavascript("document.documentElement.outerHTML") { rawJson ->
                        val html = unescapeJsString(rawJson)
                        if (html.isNotBlank()) {
                            // Strict two-stage Cloudflare detection:
                            // requires 403/503 HTTP status + ≥2 markers + CF page title.
                            if (!isCloudflareChallenge) {
                                val cookies = CookieManager.getInstance().getCookie(pageUrl) ?: ""
                                if (cloudflareDetector.analyzeHtml(html, view.title ?: "", cookies)) {
                                    isCloudflareChallenge = true
                                    cloudflareBypassManager.startBypass(pageUrl)
                                }
                            }
                            runUniversalDetection(pageUrl, html)
                        }
                    }
                }
            }
        }
    }

    /** Apply supported EasyList/EasyPrivacy cosmetic rules without blocking page scripts. */
    private fun injectCosmeticFilters(view: WebView, pageUrl: String) {
        if (!webViewSettings.isAdBlockEnabled) {
            view.evaluateJavascript(
                "(function(){var style=document.getElementById('tsuki-adblock-cosmetic');if(style)style.remove();})();",
                null,
            )
            return
        }
        lifecycleScope.launch(Dispatchers.IO) {
            val css = adBlock.cosmeticCss(pageUrl)
            if (css.isBlank()) return@launch
            val script = """
                (function() {
                    var styleId = 'tsuki-adblock-cosmetic';
                    var previous = document.getElementById(styleId);
                    if (previous) previous.remove();
                    var style = document.createElement('style');
                    style.id = styleId;
                    style.textContent = CSS_PLACEHOLDER;
                    (document.head || document.documentElement).appendChild(style);
                })();
            """.trimIndent().replace("CSS_PLACEHOLDER", JSONObject.quote(css))
            withContext(Dispatchers.Main) {
                if (!isFinishing && view.url?.substringBefore('#') == pageUrl.substringBefore('#')) {
                    view.evaluateJavascript(script, null)
                }
            }
        }
    }

    private fun unescapeJsString(raw: String?): String {
        if (raw.isNullOrEmpty() || raw == "null") return ""
        return runCatching { org.json.JSONTokener(raw).nextValue() as? String }.getOrNull().orEmpty()
    }

    /** Maps WebView Fetch Metadata to the resource types used by EasyList modifiers. */
    private fun requestResourceType(request: WebResourceRequest): String? {
        if (request.isForMainFrame) return "document"
        // Android Uri.encodedPath is nullable for opaque or pathless URLs.
        val requestPath = request.url.encodedPath.orEmpty().lowercase()
        val destination = request.requestHeaders.entries
            .firstOrNull { it.key.equals("Sec-Fetch-Dest", ignoreCase = true) }
            ?.value
            ?.lowercase()
        return when (destination) {
            "document" -> "document"
            "iframe" -> "subdocument"
            "script" -> "script"
            "image" -> "image"
            "style" -> "stylesheet"
            "font" -> "font"
            "audio", "video", "track" -> "media"
            "empty" -> "xmlhttprequest"
            else -> {
                val accept = request.requestHeaders.entries
                    .firstOrNull { it.key.equals("Accept", ignoreCase = true) }
                    ?.value
                    ?.lowercase()
                    .orEmpty()
                when {
                    "image/" in accept -> "image"
                    "text/css" in accept -> "stylesheet"
                    "javascript" in accept -> "script"
                    requestPath.endsWith(".js") ||
                        requestPath.endsWith(".mjs") -> "script"
                    requestPath.endsWith(".css") -> "stylesheet"
                    listOf(".jpg", ".jpeg", ".png", ".gif", ".webp", ".avif").any {
                        requestPath.endsWith(it)
                    } -> "image"
                    listOf(".woff", ".woff2", ".ttf", ".otf").any {
                        requestPath.endsWith(it)
                    } -> "font"
                    listOf(".mp4", ".webm", ".mp3", ".m4a").any {
                        requestPath.endsWith(it)
                    } -> "media"
                    else -> null
                }
            }
        }
    }

    private fun looksLikeImageRequest(url: String): Boolean {
        val lower = url.substringBefore('?').lowercase()
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
            lower.endsWith(".png") || lower.endsWith(".webp") || lower.endsWith(".avif")
    }

    // ── Universal manga-site detection ───────────────────────────────────────

    private fun runUniversalDetection(pageUrl: String, html: String) {
        lifecycleScope.launch {
            val session = mangaSiteDetector.analyzePage(pageUrl, html) ?: return@launch
            if (session.dismissedThisSession) return@launch
            when (session.promptLevel()) {
                DetectionPromptLevel.NONE -> {
                    mangaSitePrompt.hideLearningIcon(binding.mangaSiteDetectIcon)
                    mangaSitePrompt.hideHintBanner(binding.mangaSiteHintBanner)
                }
                DetectionPromptLevel.LEARNING -> {
                    mangaSitePrompt.hideHintBanner(binding.mangaSiteHintBanner)
                    mangaSitePrompt.showLearningIcon(binding.mangaSiteDetectIcon)
                }
                DetectionPromptLevel.HINT -> {
                    mangaSitePrompt.hideLearningIcon(binding.mangaSiteDetectIcon)
                    mangaSitePrompt.showHintBanner(
                        bannerRoot = binding.mangaSiteHintBanner,
                        messageView = binding.mangaSiteHintMessage,
                        dismissButton = binding.mangaSiteHintDismiss,
                        message = getString(R.string.manga_site_hint_message),
                        onDismiss = { mangaSiteDetector.dismissForSession(session.domain) },
                    )
                }
                DetectionPromptLevel.ADD_SOURCE -> {
                    mangaSitePrompt.hideLearningIcon(binding.mangaSiteDetectIcon)
                    mangaSitePrompt.hideHintBanner(binding.mangaSiteHintBanner)
                    if (addSourcePromptedDomain != session.domain) {
                        addSourcePromptedDomain = session.domain
                        showAddSourceSheet(session.domain)
                    }
                }
            }
        }
    }

    private fun showAddSourceSheet(domain: String) {
        val session = mangaSiteDetector.sessionFor(domain) ?: return
        mangaSitePrompt.showAddSourcePrompt(
            session = session,
            onAddSource = {
                android.util.Log.d("TsukiSourceDebug", "showAddSourceSheet.onAddSource: user tapped Add for domain=$domain")
                lifecycleScope.launch {
                    Snackbar.make(binding.webView, getString(R.string.manga_site_prompt_creating, session.siteTitle), Snackbar.LENGTH_SHORT).show()
                    android.util.Log.d("TsukiSourceDebug", "showAddSourceSheet: calling mangaSiteDetector.createSource(domain=$domain)")
                    when (val result = mangaSiteDetector.createSource(domain)) {
                        is MangaSiteDetector.CreateResult.Success -> {
                            android.util.Log.d("TsukiSourceDebug", "showAddSourceSheet: createSource SUCCESS name=${result.name}")
                            Snackbar.make(binding.webView, getString(R.string.manga_site_prompt_created, result.name), Snackbar.LENGTH_LONG).show()
                        }
                        is MangaSiteDetector.CreateResult.ValidationFailed -> {
                            android.util.Log.d("TsukiSourceDebug", "showAddSourceSheet: createSource ValidationFailed reason=${result.reason}")
                            Snackbar.make(binding.webView, getString(R.string.manga_site_prompt_create_failed, result.reason), Snackbar.LENGTH_LONG).show()
                        }
                        is MangaSiteDetector.CreateResult.Error -> {
                            android.util.Log.d("TsukiSourceDebug", "showAddSourceSheet: createSource Error message=${result.message}")
                            Snackbar.make(binding.webView, getString(R.string.manga_site_prompt_create_failed, result.message), Snackbar.LENGTH_LONG).show()
                        }
                    }
                }
            },
            onTestFirst = {
                lifecycleScope.launch {
                    val sample = mangaSiteDetector.previewSample(domain)
                    val msg = if (sample.isEmpty()) getString(R.string.manga_site_prompt_test_empty)
                              else getString(R.string.manga_site_prompt_test_result, sample.size)
                    Snackbar.make(binding.webView, msg, Snackbar.LENGTH_LONG).show()
                }
            },
            onNotNow = { mangaSiteDetector.dismissForSession(domain) },
            onNeverForSite = { mangaSiteDetector.markNeverForSite(domain) },
        )
    }

    /**
     * Reuses the existing WebView-source tracking record so Browser Source can
     * share Tsuki's established AniList linking and OAuth implementation.
     */
    private fun ensureTrackingEntry() {
        if (sourceId == -1L) return
        lifecycleScope.launch {
            if (webViewSourceRepository.getById(sourceId) == null) {
                val now = System.currentTimeMillis()
                webViewSourceRepository.save(
                    WebViewSourceEntity(
                        id = sourceId,
                        title = sourceName.ifBlank { "Browser Source" },
                        baseUrl = baseUrl,
                        chapterUrlPattern = null,
                        coverUrl = null,
                        lastReadUrl = null,
                        lastReadScrollPercent = 0f,
                        lastReadChapter = null,
                        latestKnownChapter = null,
                        anilistId = null,
                        malId = null,
                        readingStatus = null,
                        addedAt = now,
                        lastReadAt = null,
                    )
                )
            }
        }
    }

    /** Save chapter progress and sync AniList only when a chapter number is identifiable. */
    private fun syncTrackingProgress(url: String) {
        lifecycleScope.launch {
            val entry = webViewSourceRepository.getById(sourceId) ?: createTrackingEntry()
            val pattern = entry.chapterUrlPattern ?: ChapterPatternDetector.detect(url)
            val chapter = ChapterPatternDetector.extractChapter(url, pattern)
            if (pattern != null && entry.chapterUrlPattern == null) {
                webViewSourceRepository.save(entry.copy(chapterUrlPattern = pattern))
            }
            if (chapter == null || chapter <= 0f) return@launch

            val now = System.currentTimeMillis()
            webViewSourceRepository.save(
                entry.copy(
                    chapterUrlPattern = pattern,
                    lastReadUrl = url,
                    lastReadChapter = chapter,
                    lastReadAt = now,
                )
            )
            if (!binding.trackerChapterNumber.hasFocus()) {
                binding.trackerChapterNumber.setText(formatTrackerChapter(chapter))
            }

            val chapterNumber = chapter.toInt()
            if (chapterNumber <= 0) return@launch

            entry.anilistId?.let { anilistId ->
                if (isTrackerAutoSyncEnabled(ScrobblerService.ANILIST) && chapterNumber > lastSyncedAniListChapter) {
                    val current = webViewAniListRepository.getListEntry(anilistId)?.progress ?: 0
                    if (chapterNumber > current && webViewAniListRepository.syncProgress(anilistId, chapterNumber)) {
                        lastSyncedAniListChapter = chapterNumber
                    } else {
                        lastSyncedAniListChapter = maxOf(lastSyncedAniListChapter, current)
                    }
                }
            }

            entry.malId?.let { malId ->
                if (isTrackerAutoSyncEnabled(ScrobblerService.MAL) && chapterNumber > lastSyncedMalChapter && malRepository.isAuthorized) {
                    runCatching {
                        val current = malRepository.getReadChapterCount(malId) ?: 0
                        if (chapterNumber > current) {
                            malRepository.updateRate(malId, sourceId, chapterNumber)
                            chapterNumber
                        } else {
                            current
                        }
                    }.onSuccess { lastSyncedMalChapter = maxOf(lastSyncedMalChapter, it) }
                }
            }

            // Kitsu and Shikimori use Tsuki's shared scrobbling records. Their
            // repositories persist the remote list-entry ID against this source ID.
            listOf(ScrobblerService.KITSU, ScrobblerService.SHIKIMORI).forEach { service ->
                val repository = scrobblerRepositories[service]
                if (isTrackerAutoSyncEnabled(service) && repository.isAuthorized) {
                    val linked = mangaDatabase.getScrobblingDao().find(service.id, sourceId)
                    if (linked != null && chapterNumber > linked.chapter && chapterNumber > lastSyncedTrackerChapters.getOrDefault(service, -1)) {
                        runCatching {
                            repository.updateRate(linked.id, sourceId, chapterNumber)
                        }.onSuccess {
                            lastSyncedTrackerChapters[service] = chapterNumber
                        }.onFailure {
                            android.util.Log.w("BrowserSourceTracking", service.name + " progress sync failed", it)
                        }
                    }
                }
            }
        }
    }

    private suspend fun createTrackingEntry(): WebViewSourceEntity {
        val now = System.currentTimeMillis()
        return WebViewSourceEntity(
            id = sourceId,
            title = sourceName.ifBlank { "Browser Source" },
            baseUrl = baseUrl,
            chapterUrlPattern = null,
            coverUrl = null,
            lastReadUrl = null,
            lastReadScrollPercent = 0f,
            lastReadChapter = null,
            latestKnownChapter = null,
            anilistId = null,
            malId = null,
            readingStatus = null,
            addedAt = now,
            lastReadAt = null,
        ).also { webViewSourceRepository.save(it) }
    }

    private val lastSyncedTrackerChapters = mutableMapOf<ScrobblerService, Int>()


    private fun trackerPreferences() = getSharedPreferences("browser_source_tracker_manager", Context.MODE_PRIVATE)

    private fun isTrackerAutoSyncEnabled(service: ScrobblerService): Boolean =
        trackerPreferences().getBoolean("auto_sync_${sourceId}_${service.id}", true)

    private fun setTrackerAutoSyncEnabled(service: ScrobblerService, enabled: Boolean) {
        trackerPreferences().edit()
            .putBoolean("auto_sync_${sourceId}_${service.id}", enabled)
            .apply()
    }

    /** Shows the four tracker connections and opens independent controls for each one. */
    private fun showTrackerManager() {
        if (sourceId == -1L) {
            Snackbar.make(binding.webView, "Save this website as a Browser Source before managing trackers.", Snackbar.LENGTH_LONG).show()
            return
        }
        lifecycleScope.launch {
            val source = webViewSourceRepository.getById(sourceId) ?: createTrackingEntry()
            val labels = listOf(
                "AniList" to ScrobblerService.ANILIST,
                "MyAnimeList" to ScrobblerService.MAL,
                "Kitsu" to ScrobblerService.KITSU,
                "Shikimori" to ScrobblerService.SHIKIMORI,
            )
            val rows = labels.map { (name, service) ->
                val connected = when (service) {
                    ScrobblerService.ANILIST -> webViewAniListRepository.isLoggedIn
                    ScrobblerService.MAL -> malRepository.isAuthorized
                    else -> scrobblerRepositories[service].isAuthorized
                }
                val linked = when (service) {
                    ScrobblerService.ANILIST -> source.anilistId != null
                    ScrobblerService.MAL -> source.malId != null
                    else -> mangaDatabase.getScrobblingDao().find(service.id, sourceId) != null
                }
                val state = when {
                    !connected -> "Account not connected"
                    linked -> "Linked"
                    else -> "Not linked"
                }
                "$name  •  $state  •  Auto-sync ${if (isTrackerAutoSyncEnabled(service)) "on" else "off"}"
            }
            MaterialAlertDialogBuilder(this@BrowserSourceActivity)
                .setTitle("Tracker Manager")
                .setItems(rows.toTypedArray()) { _, index ->
                    manageBrowserSourceTracker(labels[index].second)
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
    }

    private fun manageBrowserSourceTracker(service: ScrobblerService) {
        lifecycleScope.launch {
            val source = webViewSourceRepository.getById(sourceId) ?: createTrackingEntry()
            val linkedEntity = if (service == ScrobblerService.KITSU || service == ScrobblerService.SHIKIMORI) {
                mangaDatabase.getScrobblingDao().find(service.id, sourceId)
            } else null
            val linkedId = when (service) {
                ScrobblerService.ANILIST -> source.anilistId?.toLong()
                ScrobblerService.MAL -> source.malId?.toLong()
                else -> linkedEntity?.targetId
            }
            val connected = when (service) {
                ScrobblerService.ANILIST -> webViewAniListRepository.isLoggedIn
                ScrobblerService.MAL -> malRepository.isAuthorized
                else -> scrobblerRepositories[service].isAuthorized
            }
            val displayName = when (service) {
                ScrobblerService.ANILIST -> "AniList"
                ScrobblerService.MAL -> "MyAnimeList"
                ScrobblerService.KITSU -> "Kitsu"
                ScrobblerService.SHIKIMORI -> "Shikimori"
            }
            val actions = buildList {
                add(if (connected) "Account: connected" else "Account: not connected")
                add(if (linkedId != null) "Linked entry ID: $linkedId" else "Not linked")
                add("Set current chapter manually")
                add("Auto-sync: ${if (isTrackerAutoSyncEnabled(service)) "ON" else "OFF"}")
                if (linkedId != null) add("Unlink $displayName")
            }
            MaterialAlertDialogBuilder(this@BrowserSourceActivity)
                .setTitle(displayName)
                .setItems(actions.toTypedArray()) { _, index ->
                    when (actions[index]) {
                        "Set current chapter manually" -> showManualTrackerProgress(service, linkedId)
                        "Auto-sync: ${if (isTrackerAutoSyncEnabled(service)) "ON" else "OFF"}" -> {
                            val enabled = !isTrackerAutoSyncEnabled(service)
                            setTrackerAutoSyncEnabled(service, enabled)
                            Snackbar.make(binding.webView, "$displayName auto-sync ${if (enabled) "enabled" else "disabled"}.", Snackbar.LENGTH_SHORT).show()
                        }
                        "Unlink $displayName" -> confirmUnlinkTracker(service)
                    }
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
    }

    private fun showManualTrackerProgress(service: ScrobblerService, linkedId: Long?) {
        if (linkedId == null) {
            Snackbar.make(binding.webView, "Link this Browser Source to the tracker first.", Snackbar.LENGTH_LONG).show()
            return
        }
        val input = android.widget.EditText(this).apply {
            hint = "Current chapter"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Set tracker progress")
            .setView(input)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton("Update", null)
            .show()
            .also { dialog ->
                dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                    val chapter = input.text?.toString()?.toIntOrNull()
                    if (chapter == null || chapter < 0) {
                        input.error = "Enter a valid chapter number"
                        return@setOnClickListener
                    }
                    dialog.dismiss()
                    lifecycleScope.launch {
                        runCatching {
                            when (service) {
                                ScrobblerService.ANILIST -> {
                                    check(webViewAniListRepository.syncProgress(linkedId.toInt(), chapter)) { "AniList update failed" }
                                }
                                ScrobblerService.MAL -> {
                                    malRepository.updateRate(linkedId.toInt(), sourceId, chapter)
                                }
                                else -> {
                                    val linked = mangaDatabase.getScrobblingDao().find(service.id, sourceId)
                                        ?: error("Tracker link no longer exists")
                                    scrobblerRepositories[service].updateRate(linked.id, sourceId, chapter)
                                }
                            }
                        }.onSuccess {
                            if (service == ScrobblerService.ANILIST) lastSyncedAniListChapter = chapter
                            if (service == ScrobblerService.MAL) lastSyncedMalChapter = chapter
                            if (service == ScrobblerService.KITSU || service == ScrobblerService.SHIKIMORI) {
                                lastSyncedTrackerChapters[service] = chapter
                            }
                            Snackbar.make(binding.webView, "Progress updated.", Snackbar.LENGTH_LONG).show()
                        }.onFailure {
                            Snackbar.make(binding.webView, "Could not update progress: ${it.message ?: "unknown error"}", Snackbar.LENGTH_LONG).show()
                        }
                    }
                }
            }
    }

    private fun confirmUnlinkTracker(service: ScrobblerService) {
        val name = when (service) {
            ScrobblerService.ANILIST -> "AniList"
            ScrobblerService.MAL -> "MyAnimeList"
            ScrobblerService.KITSU -> "Kitsu"
            ScrobblerService.SHIKIMORI -> "Shikimori"
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Unlink $name?")
            .setMessage("This removes only the link from this Browser Source. It does not delete your tracker account or reading history.")
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton("Unlink") { _, _ ->
                lifecycleScope.launch {
                    runCatching {
                        when (service) {
                            ScrobblerService.ANILIST -> {
                                val source = webViewSourceRepository.getById(sourceId) ?: return@runCatching
                                webViewSourceRepository.save(source.copy(anilistId = null, readingStatus = null))
                            }
                            ScrobblerService.MAL -> {
                                val source = webViewSourceRepository.getById(sourceId) ?: return@runCatching
                                webViewSourceRepository.save(source.copy(malId = null))
                                scrobblerRepositories[service].unregister(sourceId)
                            }
                            else -> scrobblerRepositories[service].unregister(sourceId)
                        }
                    }.onSuccess {
                        Snackbar.make(binding.webView, "$name unlinked.", Snackbar.LENGTH_LONG).show()
                    }.onFailure {
                        Snackbar.make(binding.webView, "Could not unlink $name: ${it.message ?: "unknown error"}", Snackbar.LENGTH_LONG).show()
                    }
                }
            }
            .show()
    }

    /** Search and link a Kitsu or Shikimori entry to this Browser Source. */
    private fun showScrobblerLinkDialog(service: ScrobblerService) {
        if (sourceId == -1L) {
            Snackbar.make(binding.webView, "Save this website as a Browser Source before linking tracking.", Snackbar.LENGTH_LONG).show()
            return
        }
        val repository = scrobblerRepositories[service]
        if (!repository.isAuthorized) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Connect " + service.name)
                .setMessage("Connect your " + service.name + " account in Tsuki's Scrobbling settings, then return here to link this manga.")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Connect") { _, _ ->
                    scrobblerAuthHelper.startAuth(this, service).onFailure {
                        Snackbar.make(binding.webView, "Could not start " + service.name + " login: " + it.message, Snackbar.LENGTH_LONG).show()
                    }
                }
                .show()
            return
        }
        lifecycleScope.launch {
            val existing = mangaDatabase.getScrobblingDao().find(service.id, sourceId)
            if (existing != null) {
                Snackbar.make(binding.webView, "This Browser Source is already linked to " + service.name + ".", Snackbar.LENGTH_LONG).show()
                return@launch
            }
            val queryInput = android.widget.EditText(this@BrowserSourceActivity).apply {
                hint = "Manga title"
                inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                setText(currentPageTitle.ifBlank { sourceName })
            }
            MaterialAlertDialogBuilder(this@BrowserSourceActivity)
                .setTitle("Link " + service.name)
                .setView(queryInput)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Search", null)
                .show()
                .also { dialog ->
                    dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val query = queryInput.text?.toString().orEmpty().trim()
                        if (query.isBlank()) return@setOnClickListener
                        dialog.dismiss()
                        lifecycleScope.launch {
                            runCatching { repository.findManga(query, 0) }
                                .onSuccess { results ->
                                    if (results.isEmpty()) {
                                        Snackbar.make(binding.webView, "No " + service.name + " matches found.", Snackbar.LENGTH_LONG).show()
                                    } else {
                                        showMangaSearchResults(results) { selected ->
                                            lifecycleScope.launch {
                                                runCatching { repository.createRate(sourceId, selected.id) }
                                                    .onSuccess {
                                                        Snackbar.make(binding.webView, "Linked to " + service.name + ": " + selected.name, Snackbar.LENGTH_LONG).show()
                                                    }
                                                    .onFailure {
                                                        Snackbar.make(binding.webView, "Could not link " + service.name + ": " + (it.message ?: "unknown error"), Snackbar.LENGTH_LONG).show()
                                                    }
                                            }
                                        }
                                    }
                                }
                                .onFailure {
                                    Snackbar.make(binding.webView, service.name + " search failed: " + (it.message ?: "unknown error"), Snackbar.LENGTH_LONG).show()
                                }
                        }
                    }
                }
        }
    }

    /** Search and link a MyAnimeList entry to this Browser Source. */
    private fun showMalLinkDialog() {
        if (sourceId == -1L) {
            Snackbar.make(binding.webView, "Save this website as a Browser Source before linking tracking.", Snackbar.LENGTH_LONG).show()
            return
        }
        if (!malRepository.isAuthorized) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Connect MyAnimeList")
                .setMessage("Connect your MyAnimeList account in Tsuki's Scrobbling settings, then return here to link this manga.")
                .setPositiveButton(android.R.string.ok, null)
                .show()
            return
        }
        val queryInput = android.widget.EditText(this).apply {
            hint = "Manga title"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Link MyAnimeList")
            .setView(queryInput)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton("Search", null)
            .show()
            .also { dialog ->
                dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                    val query = queryInput.text?.toString().orEmpty().trim()
                    if (query.isBlank()) return@setOnClickListener
                    dialog.dismiss()
                    lifecycleScope.launch {
                        val results = runCatching { malRepository.findManga(query, 0) }.getOrDefault(emptyList())
                        if (results.isEmpty()) {
                            Snackbar.make(binding.webView, "No MyAnimeList matches found.", Snackbar.LENGTH_LONG).show()
                        } else {
                            showMalSearchResults(results)
                        }
                    }
                }
            }
    }

    private fun showMalSearchResults(results: List<ScrobblerManga>) {
        showMangaSearchResults(results) { selected ->
            lifecycleScope.launch {
                val entry = webViewSourceRepository.getById(sourceId) ?: createTrackingEntry()
                runCatching {
                    malRepository.createRate(sourceId, selected.id)
                    webViewSourceRepository.save(entry.copy(malId = selected.id.toInt()))
                }.onSuccess {
                    Snackbar.make(binding.webView, "Linked to MyAnimeList: " + selected.name, Snackbar.LENGTH_LONG).show()
                }.onFailure {
                    Snackbar.make(binding.webView, "Could not link MyAnimeList: " + (it.message ?: "unknown error"), Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    /** Cover-first picker shared by MAL, Kitsu and Shikimori search results. */
    private fun showMangaSearchResults(
        results: List<ScrobblerManga>,
        onSelected: (ScrobblerManga) -> Unit,
    ) {
        lateinit var dialog: androidx.appcompat.app.AlertDialog
        val adapter = AniListSearchAdapter { selected ->
            dialog.dismiss()
            onSelected(selected)
        }
        val list = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@BrowserSourceActivity)
            this.adapter = adapter
            setHasFixedSize(true)
            clipToPadding = false
            setPadding(0, 8, 0, 8)
        }
        adapter.submitList(results)
        dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Choose the matching manga")
            .setView(list)
            .setNegativeButton(android.R.string.cancel, null)
            .create()
        dialog.show()
    }

    /** Shows only the site identity until the user focuses the address/search field. */
    private fun formatAddress(url: String): String {
        if (url.isBlank()) return ""
        val uri = Uri.parse(url)
        return uri.host ?: url
    }

    private fun loadUrl(url: String) {
        binding.urlBar.setText(url)
        binding.webView.loadUrl(url)
    }

    // ── FABs ──────────────────────────────────────────────────────────────────

    private fun setupFabs() {
        // The website is the reader in Browser Source. Keep the legacy handoff
        // controls hidden rather than prompting users to leave the web reading flow.
        binding.fabOpenReader.hide()
        binding.fabAddToLibrary.hide()
        setupTrackerBubble()
    }

    /**
     * Browser Source-only quick tracker. This view lives in activity_browser_source.xml
     * and is never attached to Kotatsu parser screens or the native manga reader.
     */
    private fun setupTrackerBubble() {
        val available = sourceId != -1L
        binding.fabTrackerBubble.isVisible = available
        binding.trackerBubblePanel.isVisible = false
        if (!available) return

        binding.trackerBubbleSourceTitle.text = sourceName.ifBlank { getString(R.string.app_name) }
        val prefs = getSharedPreferences("browser_source_tracker_bubble", Context.MODE_PRIVATE)
        val opacityKey = "opacity_$sourceId"
        val savedTransparency = prefs.getInt(opacityKey, 0).coerceIn(0, 80)
        binding.trackerBubbleOpacity.progress = savedTransparency
        applyTrackerBubbleTransparency(savedTransparency)

        lifecycleScope.launch {
            val entry = webViewSourceRepository.getById(sourceId)
            val detected = binding.webView.url?.let { url ->
                ChapterPatternDetector.extractChapter(url, entry?.chapterUrlPattern ?: ChapterPatternDetector.detect(url))
            }
            val initialChapter = entry?.lastReadChapter ?: detected
            if (initialChapter != null && !binding.trackerChapterNumber.hasFocus()) {
                binding.trackerChapterNumber.setText(formatTrackerChapter(initialChapter))
            }
        }

        binding.fabTrackerBubble.setOnClickListener {
            binding.trackerBubblePanel.isVisible = !binding.trackerBubblePanel.isVisible
        }
        binding.btnTrackerBubbleHide.setOnClickListener {
            persistManualBrowserChapter()
            binding.trackerBubblePanel.isVisible = false
            binding.trackerBubbleOpacityContainer.isVisible = false
        }
        binding.btnTrackerBubbleSettings.setOnClickListener {
            binding.trackerBubbleOpacityContainer.isVisible = !binding.trackerBubbleOpacityContainer.isVisible
        }
        binding.trackerBubbleOpacity.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                applyTrackerBubbleTransparency(progress)
                if (fromUser) prefs.edit().putInt(opacityKey, progress).apply()
            }
            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) = Unit
        })

        binding.btnTrackerChapterDecrease.setOnClickListener { adjustTrackerChapter(-1f) }
        binding.btnTrackerChapterIncrease.setOnClickListener { adjustTrackerChapter(1f) }
        binding.btnTrackerBubbleSync.setOnClickListener {
            persistManualBrowserChapter()
            syncManualChapterToLinkedTrackers()
        }
        binding.btnTrackerAnilist.setOnClickListener { openTrackerShortcut(ScrobblerService.ANILIST) }
        binding.btnTrackerMal.setOnClickListener { openTrackerShortcut(ScrobblerService.MAL) }
        binding.btnTrackerKitsu.setOnClickListener { openTrackerShortcut(ScrobblerService.KITSU) }
        binding.btnTrackerShikimori.setOnClickListener { openTrackerShortcut(ScrobblerService.SHIKIMORI) }
        binding.btnTrackerBubbleScreenshot.setOnClickListener { captureBrowserPageScreenshot() }

        // Assistive-touch style dragging, constrained to this Browser Source window.
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        var downX = 0f
        var downY = 0f
        var dragging = false
        binding.fabTrackerBubble.setOnTouchListener { view, event ->
            val parent = view.parent as? View ?: return@setOnTouchListener false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    dragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downX
                    val dy = event.rawY - downY
                    if (dragging || abs(dx) > touchSlop || abs(dy) > touchSlop) {
                        dragging = true
                        val targetX = (view.x + dx).coerceIn(0f, (parent.width - view.width).toFloat())
                        val targetY = (view.y + dy).coerceIn(0f, (parent.height - view.height).toFloat())
                        view.translationX = targetX - view.left
                        view.translationY = targetY - view.top
                        downX = event.rawX
                        downY = event.rawY
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!dragging) view.performClick()
                    true
                }
                MotionEvent.ACTION_CANCEL -> true
                else -> false
            }
        }
    }

    private fun applyTrackerBubbleTransparency(progress: Int) {
        // FAB backgrounds may be null on older Android versions/themes. Apply alpha
        // to the whole view instead of dereferencing its background drawable.
        val normalized = progress.coerceIn(0, 80)
        binding.fabTrackerBubble.alpha = (100 - normalized) / 100f
        binding.trackerBubbleOpacityValue.text = "${100 - normalized}%"
    }

    private fun formatTrackerChapter(chapter: Float): String =
        if (chapter % 1f == 0f) chapter.toInt().toString() else chapter.toString()

    private fun currentTrackerChapter(): Float? =
        binding.trackerChapterNumber.text?.toString()?.trim()?.replace(',', '.')?.toFloatOrNull()
            ?.takeIf { it >= 0f }

    /**
     * Persist the manually selected chapter in the Browser Source record itself.
     * Tracker services are remote destinations; they are not the source of truth
     * for the chapter shown when this Browser Source is opened again.
     */
    private fun persistManualBrowserChapter() {
        val chapter = currentTrackerChapter() ?: return
        if (sourceId == -1L) return
        val currentPageUrl = binding.webView.url
        lifecycleScope.launch {
            val existing = webViewSourceRepository.getById(sourceId) ?: createTrackingEntry()
            val pattern = existing.chapterUrlPattern
                ?: currentPageUrl?.let { ChapterPatternDetector.detect(it) }
            webViewSourceRepository.save(
                existing.copy(
                    chapterUrlPattern = pattern,
                    lastReadUrl = currentPageUrl ?: existing.lastReadUrl,
                    lastReadChapter = chapter,
                    lastReadAt = System.currentTimeMillis(),
                )
            )
        }
    }

    private fun adjustTrackerChapter(delta: Float) {
        val current = currentTrackerChapter() ?: 0f
        val updated = (current + delta).coerceAtLeast(0f)
        binding.trackerChapterNumber.setText(formatTrackerChapter(updated))
        binding.trackerChapterNumber.setSelection(binding.trackerChapterNumber.text?.length ?: 0)
        persistManualBrowserChapter()
    }

    private fun openTrackerShortcut(service: ScrobblerService) {
        if (sourceId == -1L) return
        lifecycleScope.launch {
            val source = webViewSourceRepository.getById(sourceId) ?: createTrackingEntry()
            val linked = when (service) {
                ScrobblerService.ANILIST -> source.anilistId != null
                ScrobblerService.MAL -> source.malId != null
                ScrobblerService.KITSU, ScrobblerService.SHIKIMORI ->
                    mangaDatabase.getScrobblingDao().find(service.id, sourceId) != null
            }
            if (linked) {
                manageBrowserSourceTracker(service)
            } else {
                when (service) {
                    ScrobblerService.ANILIST ->
                        LinkAniListSheet.newInstance(sourceId, sourceName).show(supportFragmentManager, LinkAniListSheet.TAG)
                    ScrobblerService.MAL -> showMalLinkDialog()
                    ScrobblerService.KITSU, ScrobblerService.SHIKIMORI -> showScrobblerLinkDialog(service)
                }
            }
        }
    }

    /** Explicit manual sync uses the chapter field and updates only linked Browser Source entries. */
    private fun syncManualChapterToLinkedTrackers() {
        val chapter = currentTrackerChapter()
        if (chapter == null) {
            binding.trackerChapterNumber.error = "Enter a valid chapter number"
            return
        }
        val chapterNumber = chapter.toInt()
        if (chapterNumber < 0) return
        lifecycleScope.launch {
            val source = webViewSourceRepository.getById(sourceId) ?: createTrackingEntry()
            val results = mutableListOf<String>()
            suspend fun update(name: String, action: suspend () -> Unit) {
                runCatching { action() }
                    .onSuccess { results += "$name ✓" }
                    .onFailure { results += "$name failed" }
            }
            source.anilistId?.let { id ->
                update("AniList") {
                    check(webViewAniListRepository.syncProgress(id, chapterNumber)) { "AniList update failed" }
                    lastSyncedAniListChapter = chapterNumber
                }
            }
            source.malId?.let { id ->
                if (malRepository.isAuthorized) update("MAL") {
                    malRepository.updateRate(id, sourceId, chapterNumber)
                    lastSyncedMalChapter = chapterNumber
                }
            }
            listOf(ScrobblerService.KITSU, ScrobblerService.SHIKIMORI).forEach { service ->
                val linked = mangaDatabase.getScrobblingDao().find(service.id, sourceId)
                if (linked != null && scrobblerRepositories[service].isAuthorized) {
                    update(service.name) {
                        scrobblerRepositories[service].updateRate(linked.id, sourceId, chapterNumber)
                        lastSyncedTrackerChapters[service] = chapterNumber
                    }
                }
            }
            if (results.isEmpty()) {
                Snackbar.make(binding.webView, "No trackers are linked to this Browser Source yet.", Snackbar.LENGTH_LONG).show()
            } else {
                Snackbar.make(binding.webView, results.joinToString("  ·  "), Snackbar.LENGTH_LONG).show()
            }
        }
    }

    /** Captures only the webpage viewport, temporarily removing Browser Source overlays. */
    private fun captureBrowserPageScreenshot() {
        val webView = binding.webView
        if (webView.width <= 0 || webView.height <= 0) return
        val wasPanelVisible = binding.trackerBubblePanel.isVisible
        val wasBubbleVisible = binding.fabTrackerBubble.isVisible
        val wasReaderFabVisible = binding.fabOpenReader.isVisible
        val wasLibraryFabVisible = binding.fabAddToLibrary.isVisible
        val bitmap = Bitmap.createBitmap(webView.width, webView.height, Bitmap.Config.ARGB_8888)
        try {
            // The screenshot action is intentionally webpage-only. Hide every floating
            // Browser Source control while drawing, then restore the exact previous state.
            binding.trackerBubblePanel.isVisible = false
            binding.fabTrackerBubble.isVisible = false
            binding.fabOpenReader.isVisible = false
            binding.fabAddToLibrary.isVisible = false
            webView.draw(Canvas(bitmap))
            val picturesDirectory = getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: filesDir
            val directory = File(picturesDirectory, "BrowserSourceScreenshots")
            if (!directory.exists() && !directory.mkdirs()) error("Could not create screenshot folder")
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val file = File(directory, "Tsuki_Browser_$stamp.png")
            FileOutputStream(file).use { output ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) { "Screenshot encoding failed" }
                output.flush()
            }
            Toast.makeText(this, "Webpage screenshot saved in Tsuki/BrowserSourceScreenshots", Toast.LENGTH_LONG).show()
        } catch (error: Exception) {
            Toast.makeText(this, "Could not capture screenshot: ${error.message}", Toast.LENGTH_LONG).show()
        } finally {
            bitmap.recycle()
            binding.trackerBubblePanel.isVisible = wasPanelVisible
            binding.fabTrackerBubble.isVisible = wasBubbleVisible
            binding.fabOpenReader.isVisible = wasReaderFabVisible
            binding.fabAddToLibrary.isVisible = wasLibraryFabVisible
        }
    }

    private fun markCurrentBrowserChapterRead() {
        val url = binding.webView.url
        if (url.isNullOrBlank()) return
        lifecycleScope.launch {
            val entry = webViewSourceRepository.getById(sourceId) ?: createTrackingEntry()
            val pattern = entry.chapterUrlPattern ?: ChapterPatternDetector.detect(url)
            val chapter = ChapterPatternDetector.extractChapter(url, pattern)
            if (chapter == null || chapter <= 0f) {
                Snackbar.make(
                    binding.webView,
                    "Tsuki couldn't identify this chapter. Use Edit progress to enter it manually.",
                    Snackbar.LENGTH_LONG,
                ).show()
                showTrackerManager()
                return@launch
            }
            syncTrackingProgress(url)
            val label = if (chapter % 1f == 0f) chapter.toInt().toString() else chapter.toString()
            Snackbar.make(
                binding.webView,
                "Chapter $label detected. Updating your linked trackers.",
                Snackbar.LENGTH_SHORT,
            ).show()
        }
    }

    private fun maybeShowOpenReaderFab() {
        // Kept as a no-op for the legacy request detector; Browser Source no
        // longer asks users to hand the chapter off to the native reader.
        binding.fabOpenReader.hide()
    }

    // ── Reader integration ────────────────────────────────────────────────────

    private fun openInNativeReader() {
        lifecycleScope.launch {
            binding.fabOpenReader.isEnabled = false
            val imageUrls = try {
                collectChapterImagesWithoutScrolling()
            } finally {
                binding.fabOpenReader.isEnabled = true
            }
            if (imageUrls.isEmpty()) {
                Toast.makeText(this@BrowserSourceActivity, R.string.webview_no_images_found, Toast.LENGTH_SHORT).show()
                return@launch
            }

            val chapterUrl = binding.webView.url ?: return@launch
            val pageTitle  = currentPageTitle.ifBlank { binding.webView.title ?: "Chapter" }

            // Stable ID derived from the chapter URL
            val chapterId = chapterUrl.hashCode().toLong()
            val mangaId   = (baseUrl + "_browser").hashCode().toLong()

            // Look up the CustomSource so we can pass the correct MangaSource
            val customSource = customSourcesRepository.findById(sourceId)
                ?.let { CustomMangaSource(it) }
            if (customSource == null) {
                Toast.makeText(
                    this@BrowserSourceActivity,
                    "Save this website as a Browser Source to open chapters in Tsuki Reader.",
                    Toast.LENGTH_LONG,
                ).show()
                return@launch
            }

            // Capture request context per image URL. Some CDNs require cookies
            // scoped to their own host, not just the manga website's host.
            val cookieManager = CookieManager.getInstance()
            val userAgent = binding.webView.settings.userAgentString
            val headersByPageId = LinkedHashMap<Long, Map<String, String>>()

            // Convert image URLs → MangaPage objects
            val pages: List<MangaPage> = imageUrls.mapIndexed { i, url ->
                val pageId = chapterId * 1000L + i
                val headers = linkedMapOf(
                    "Referer" to chapterUrl,
                    "User-Agent" to userAgent,
                )
                cookieManager.getCookie(url)?.takeIf { it.isNotBlank() }?.let {
                    headers["Cookie"] = it
                }
                headersByPageId[pageId] = headers
                MangaPage(
                    id      = pageId,
                    url     = url,
                    preview = null,
                    source  = customSource,
                )
            }

            // Stash pages and their browser-session headers for PageLoader.
            BrowserSourcePageStore.put(chapterId, pages, headersByPageId)

            // Build synthetic MangaChapter
            val chapter = MangaChapter(
                id          = chapterId,
                title       = pageTitle,
                number      = 1f,
                volume      = 0,
                url         = chapterUrl,
                scanlator   = null,
                uploadDate  = 0L,
                branch      = null,
                source      = customSource,
            )

            // Keep the chapter outside ParcelableManga too: its parceler intentionally
            // omits chapters, and ReaderActivity reloads details through the source repo.
            BrowserSourcePageStore.putChapter(mangaId, chapter)

            // Build synthetic Manga carrying the chapter list
            val manga = Manga(
                id            = mangaId,
                title         = sourceName.ifBlank { pageTitle },
                altTitles     = emptySet(),
                url           = chapterUrl,
                publicUrl     = chapterUrl,
                rating        = 0f,
                contentRating = ContentRating.SAFE,
                coverUrl      = currentPageCover ?: "",
                tags          = emptySet(),
                state         = MangaState.ONGOING,
                authors       = emptySet(),
                largeCoverUrl = currentPageCover,
                description   = null,
                chapters      = listOf(chapter),
                source        = customSource,
            )

            // Record in reading history
            if (sourceId != -1L) {
                historyTracker.recordChapterOpened(
                    sourceId      = sourceId,
                    sourceName    = sourceName,
                    chapterUrl    = chapterUrl,
                    mangaTitle    = pageTitle,
                    mangaCoverUrl = currentPageCover,
                    chapterTitle  = pageTitle,
                )
                historyTracker.markRead(sourceId, chapterUrl)
            }

            // Open the native reader
            val readerIntent = ReaderIntent.Builder(this@BrowserSourceActivity)
                .manga(manga)
                .state(ReaderState(chapterId, 0, 0))
                .incognito(false)
                .build()
            router.openReader(readerIntent)
        }
    }

    /**
     * Collects rendered and lazy-load image URLs without moving the user's page.
     * Lazy-load attributes are included by the DOM collector; setting existing
     * lazy images to eager also helps sites using native loading="lazy".
     */
    private suspend fun collectChapterImagesWithoutScrolling(): List<String> {
        // MangaFire already requests the full ordered page list through its API.
        // Reuse the tokenized request URL observed by this WebView instead of
        // scraping only the currently-rendered/lazy-loaded image elements.
        evaluateJavascriptAwait(BrowserSourceChapterDetector.COLLECT_MANGAFIRE_API_PAGES_JS)
        for (attempt in 0 until MANGAFIRE_API_POLL_ATTEMPTS) {
            delay(MANGAFIRE_API_POLL_DELAY_MS)
            val rawResult = evaluateJavascriptAwait(
                "(function(){return window.__tsukiMangaFireApiPages || '__pending__';})()"
            )
            val result = unescapeJsString(rawResult)
            if (result != "__pending__") {
                val mangaFirePages = BrowserSourceChapterDetector.parseImageUrls(
                    org.json.JSONArray(result).toString()
                )
                if (mangaFirePages.isNotEmpty()) return mangaFirePages
                break
            }
        }

        val collected = LinkedHashSet<String>()

        evaluateJavascriptAwait(
            "document.querySelectorAll('img[loading=lazy]').forEach(function(img){img.loading='eager';});"
        )
        delay(EXTRACTION_SETTLE_DELAY_MS)

        val firstPass = evaluateJavascriptAwait(BrowserSourceChapterDetector.COLLECT_IMAGES_JS)
        collected.addAll(BrowserSourceChapterDetector.parseImageUrls(firstPass))

        // Catch URLs populated asynchronously, without triggering page scrolling.
        delay(EXTRACTION_SETTLE_DELAY_MS)
        val secondPass = evaluateJavascriptAwait(BrowserSourceChapterDetector.COLLECT_IMAGES_JS)
        collected.addAll(BrowserSourceChapterDetector.parseImageUrls(secondPass))

        return collected.toList()
    }

    private suspend fun evaluateJavascriptAwait(script: String): String? =
        suspendCancellableCoroutine { continuation ->
            binding.webView.evaluateJavascript(script) { result ->
                if (continuation.isActive) continuation.resume(result)
            }
        }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onPause() {
        persistManualBrowserChapter()
        binding.webView.onPause()
        val currentUrl = binding.webView.url
        if (!currentUrl.isNullOrEmpty() && sourceId != -1L) {
            binding.webView.evaluateJavascript("window.scrollY") { scrollY ->
                scrollY?.toIntOrNull()?.let { y ->
                    browserSourceRepository.saveScrollPosition(sourceId, currentUrl, y)
                }
            }
            browserSourceRepository.saveLastUrl(sourceId, currentUrl)
        }
        CookieManager.getInstance().flush()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        binding.webView.onResume()
    }

    override fun onDestroy() {
        cloudflareBypassManager.cancel()
        binding.webView.stopLoading()
        binding.webView.destroy()
        mangaSiteDetector.clearAllSessions()
        super.onDestroy()
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.urlBar.windowToken, 0)
        binding.urlBar.clearFocus()
    }

    // ── Companion ─────────────────────────────────────────────────────────────

    companion object {
        private const val EXTRACTION_SETTLE_DELAY_MS = 500L
        private const val MANGAFIRE_API_POLL_ATTEMPTS = 20
        private const val MANGAFIRE_API_POLL_DELAY_MS = 150L

        const val KEY_SOURCE_ID   = "browser_source_id"
        const val KEY_SOURCE_NAME = "browser_source_name"
        const val KEY_BASE_URL    = "browser_source_url"

        /** Extras used when opening a URL directly (not tied to a saved custom source). */
        const val KEY_DIRECT_URL   = "browser_direct_url"
        const val KEY_DIRECT_TITLE = "browser_direct_title"

        fun createIntent(
            context: Context,
            sourceId: Long,
            sourceName: String,
            baseUrl: String,
        ): Intent = Intent(context, BrowserSourceActivity::class.java).apply {
            putExtra(KEY_SOURCE_ID, sourceId)
            putExtra(KEY_SOURCE_NAME, sourceName)
            putExtra(KEY_BASE_URL, baseUrl)
        }

        /**
         * Create an Intent that opens [url] directly in Tsuki's WebView browser
         * without requiring a saved custom source entry.
         *
         * Used by [TsukiBrowser.open] and [AppRouter.browserIntent].
         */
        fun createDirectIntent(
            context: Context,
            url: String,
            title: String?,
        ): Intent = Intent(context, BrowserSourceActivity::class.java).apply {
            putExtra(KEY_DIRECT_URL, url)
            putExtra(KEY_DIRECT_TITLE, title ?: url)
        }
    }
}
