package io.github.landwarderer.futon.main.ui

import android.Manifest
import android.app.PendingIntent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.Animatable
import android.graphics.drawable.GradientDrawable
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.MarginLayoutParams
import androidx.activity.viewModels
import androidx.appcompat.view.ActionMode
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.PendingIntentCompat
import androidx.core.content.ContextCompat
import androidx.core.view.MenuProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.children
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.withResumed
import androidx.recyclerview.widget.ItemTouchHelper
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.color.MaterialColors
import com.google.android.material.appbar.AppBarLayout.LayoutParams.SCROLL_FLAG_ENTER_ALWAYS
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.appbar.AppBarLayout.LayoutParams.SCROLL_FLAG_NO_SCROLL
import com.google.android.material.appbar.AppBarLayout.LayoutParams.SCROLL_FLAG_SCROLL
import com.google.android.material.appbar.AppBarLayout.LayoutParams.SCROLL_FLAG_SNAP
import com.google.android.material.search.SearchView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.backups.ui.periodical.PeriodicalBackupService
import io.github.landwarderer.futon.browser.AdListUpdateService
import io.github.landwarderer.futon.core.exceptions.resolve.SnackbarErrorObserver
import io.github.landwarderer.futon.core.nav.router
import io.github.landwarderer.futon.core.os.VoiceInputContract
import io.github.landwarderer.futon.core.prefs.AppSettings
import io.github.landwarderer.futon.core.prefs.NavItem
import io.github.landwarderer.futon.core.prefs.UiInterface
import io.github.landwarderer.futon.settings.SettingsActivity
import io.github.landwarderer.futon.settings.about.WhatsNewSheet
import io.github.landwarderer.futon.settings.privacy.CrashReportingConsentDialog
import io.github.landwarderer.futon.announcements.data.AnnouncementRepository
import io.github.landwarderer.futon.core.ui.BaseActivity
import io.github.landwarderer.futon.core.ui.util.FadingAppbarMediator
import io.github.landwarderer.futon.core.ui.util.MenuInvalidator
import io.github.landwarderer.futon.core.ui.widgets.BlurBehindView
import io.github.landwarderer.futon.core.ui.widgets.SlidingBottomNavigationView
import io.github.landwarderer.futon.core.util.ext.consume
import io.github.landwarderer.futon.core.util.ext.end
import io.github.landwarderer.futon.core.util.ext.observe
import io.github.landwarderer.futon.core.util.ext.observeEvent
import io.github.landwarderer.futon.core.util.ext.printStackTraceDebug
import io.github.landwarderer.futon.core.util.ext.start
import io.github.landwarderer.futon.core.util.ext.checkNotificationPermission
import io.github.landwarderer.futon.moonlog.ui.MoonlogActivity
import io.github.landwarderer.futon.databinding.ActivityMainBinding
import io.github.landwarderer.futon.details.service.MangaPrefetchService
import io.github.landwarderer.futon.explore.ui.ExploreFragment
import io.github.landwarderer.futon.favourites.ui.container.FavouritesContainerFragment
import io.github.landwarderer.futon.history.ui.HistoryListFragment
import io.github.landwarderer.futon.tracker.ui.feed.FeedFragment
import io.github.landwarderer.futon.local.ui.LocalIndexUpdateService
import io.github.landwarderer.futon.local.ui.LocalStorageCleanupWorker
import io.github.landwarderer.futon.main.ui.owners.AppBarOwner
import io.github.landwarderer.futon.main.ui.owners.BottomNavOwner
import org.koitharu.kotatsu.parsers.model.Manga
import io.github.landwarderer.futon.remotelist.ui.MangaSearchMenuProvider
import io.github.landwarderer.futon.search.ui.suggestion.SearchSuggestionItemCallback
import io.github.landwarderer.futon.search.ui.suggestion.SearchSuggestionListenerImpl
import io.github.landwarderer.futon.search.ui.suggestion.SearchSuggestionMenuProvider
import io.github.landwarderer.futon.search.ui.suggestion.SearchSuggestionViewModel
import io.github.landwarderer.futon.search.ui.suggestion.adapter.SearchSuggestionAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import javax.inject.Inject
import android.animation.ObjectAnimator
import android.widget.FrameLayout
import android.widget.ImageView
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.crossfade
import coil3.request.target
import io.github.landwarderer.futon.core.ui.util.GlassEffectHelper
import io.github.landwarderer.futon.core.util.ext.enqueueWith
import com.google.android.material.R as materialR
@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>(), AppBarOwner, BottomNavOwner,
        BackgroundOwner,
        View.OnClickListener,
        SearchSuggestionItemCallback.SuggestionItemListener,
        MainNavigationDelegate.OnFragmentChangedListener,
        View.OnLayoutChangeListener,
        SearchView.TransitionListener {

        @Inject
        lateinit var settings: AppSettings

        @Inject
        lateinit var announcementRepository: AnnouncementRepository

        @Inject
        lateinit var coil: ImageLoader

        private val viewModel by viewModels<MainViewModel>()
        private val searchSuggestionViewModel by viewModels<SearchSuggestionViewModel>()
        private val voiceInputLauncher = registerForActivityResult(VoiceInputContract()) { result ->
                if (result != null) {
                        viewBinding.searchView.setText(result)
                }
        }
        private lateinit var navigationDelegate: MainNavigationDelegate
        private lateinit var fadingAppbarMediator: FadingAppbarMediator
        // Base marginBottom of the pill nav as declared in XML (12dp).
        // Saved on first insets pass so we can add the system-bar height without accumulating.
        private var pillNavBaseMarginPx = -1
        // Last URL used for the activity-level background (extends behind AppBar).
        private var lastBgUrl: String? = null
        private var moonlogWelcomePendingForNotification = false

        override val appBar: AppBarLayout
                get() = viewBinding.appbar

        override val bottomNav: SlidingBottomNavigationView?
                get() = viewBinding.bottomNav

        fun selectMoonlightDestination(itemId: Int) {
                val nav = bottomNav ?: viewBinding.navRail ?: return
                if (nav.menu.findItem(itemId) != null) {
                        nav.selectedItemId = itemId
                }
        }

        /**
         * Kujaku-style compatibility overlay. The AndroidX splash theme can be replaced by
         * BaseActivity.setTheme() on API 24 devices, so keep the launch artwork in the
         * activity content itself. This also gives Android 12+ the same branded hand-off.
         */
        private fun showLaunchSplash() {
                val root = viewBinding.root as? ViewGroup ?: return
                val overlay = FrameLayout(this).apply {
                        setBackgroundColor(MaterialColors.getColor(root, materialR.attr.colorSurface))
                        isClickable = true
                        isFocusable = true
                }
                val logo = ImageView(this).apply {
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        setImageResource(R.drawable.avd_splash)
                        contentDescription = getString(R.string.app_name)
                }
                val size = (180 * resources.displayMetrics.density).toInt()
                overlay.addView(
                        logo,
                        FrameLayout.LayoutParams(size, size, Gravity.CENTER),
                )
                root.addView(
                        overlay,
                        ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                        ),
                )
                (logo.drawable as? Animatable)?.start()

                // Kujaku keeps its animated logo visible while the first screen settles,
                // then fades the overlay away rather than exposing a blank launch window.
                overlay.postDelayed({
                        overlay.animate()
                                .alpha(0f)
                                .setDuration(250L)
                                .withEndAction { root.removeView(overlay) }
                                .start()
                }, 1_250L)
        }

        override fun onCreate(savedInstanceState: Bundle?) {
                val splashScreen = installSplashScreen()
                super.onCreate(savedInstanceState)
                setContentView(ActivityMainBinding.inflate(layoutInflater))
                showLaunchSplash()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        splashScreen.setOnExitAnimationListener { splashView -> splashView.remove() }
                }
                setSupportActionBar(viewBinding.searchBar)
                lifecycleScope.launch {
                        repeatOnLifecycle(Lifecycle.State.RESUMED) {
                                while (isActive) {
                                        val fresh = announcementRepository.refresh()
                                        if (fresh.isNotEmpty()) {
                                                val important = fresh.any { it.category == "important" }
                                                val message = if (important) R.string.announcements_important_message else R.string.announcements_new_message
                                                Snackbar.make(viewBinding.container, message, Snackbar.LENGTH_LONG)
                                                        .setAction(R.string.announcements_view) {
                                                                startActivity(Intent(this@MainActivity, SettingsActivity::class.java).setAction(SettingsActivity.ACTION_ANNOUNCEMENTS))
                                                        }
                                                        .show()
                                        }
                                        delay(announcementRepository.refreshIntervalMinutes * 60_000L)
                                }
                        }
                }

                viewBinding.fab?.setOnClickListener(this)
                viewBinding.navRail?.headerView?.findViewById<View>(R.id.railFab)?.setOnClickListener(this)
                fadingAppbarMediator =
                        FadingAppbarMediator(viewBinding.appbar, viewBinding.layoutSearch ?: viewBinding.searchBar)

                navigationDelegate = MainNavigationDelegate(
                        navBar = checkNotNull(bottomNav ?: viewBinding.navRail),
                        fragmentManager = supportFragmentManager,
                        settings = settings,
                )
                navigationDelegate.addOnFragmentChangedListener(this)
                navigationDelegate.onCreate(this, savedInstanceState)
                viewBinding.textViewTitle?.let { tv ->
                        navigationDelegate.observeTitle().observe(this) { tv.text = it }
                }

                addMenuProvider(MainMenuProvider(router, viewModel))

                viewBinding.btnDownloads?.setOnClickListener { router.openDownloads() }
                viewBinding.btnSettings?.setOnClickListener { router.openSettings() }
                viewBinding.btnIncognito?.setOnClickListener {
                        viewModel.setIncognitoMode(!searchSuggestionViewModel.isIncognitoModeEnabled.value)
                }

                val exitCallback = ExitCallback(this, viewBinding.container)
                onBackPressedDispatcher.addCallback(exitCallback)
                onBackPressedDispatcher.addCallback(navigationDelegate)

                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !resources.getBoolean(R.bool.is_predictive_back_enabled)) {
                        val legacySearchCallback = SearchViewLegacyBackCallback(viewBinding.searchView)
                        viewBinding.searchView.addTransitionListener(legacySearchCallback)
                        onBackPressedDispatcher.addCallback(legacySearchCallback)
                }

                if (savedInstanceState == null) {
                        onFirstStart()
                }

                viewBinding.bottomNav?.let { nav ->
                        nav.outlineProvider = object : android.view.ViewOutlineProvider() {
                                override fun getOutline(view: android.view.View, outline: android.graphics.Outline) {
                                        outline.setRoundRect(0, 0, view.width, view.height, view.height / 2f)
                                }
                        }
                        nav.clipToOutline = true
                }
                // Keep navBlurView translation in sync with the sliding nav bar at every frame
                viewBinding.bottomNav?.viewTreeObserver?.addOnPreDrawListener {
                        val nav = viewBinding.bottomNav
                        val blur = viewBinding.navBlurView
                        if (nav != null && blur != null && blur.translationY != nav.translationY) {
                                blur.translationY = nav.translationY
                        }
                        true
                }
                                viewBinding.bottomNav?.addOnLayoutChangeListener(this)
                viewBinding.searchView.addTransitionListener(this)
                viewBinding.searchView.addTransitionListener(exitCallback)

                // Defer heavy initialization to after window is shown to prevent ANR on slow devices
                lifecycleScope.launch {
                        lifecycle.withResumed {
                                viewModel.onOpenReader.observeEvent(this@MainActivity, this@MainActivity::onOpenReader)
                                viewModel.onError.observeEvent(this@MainActivity, SnackbarErrorObserver(viewBinding.container, null))
                                viewModel.isLoading.observe(this@MainActivity, this@MainActivity::onLoadingStateChanged)
                                viewModel.isResumeEnabled.observe(this@MainActivity, this@MainActivity::onResumeEnabledChanged)
                                viewModel.feedCounter.observe(this@MainActivity, ::onFeedCounterChanged)
                                viewModel.appUpdate.observe(this@MainActivity, MenuInvalidator(this@MainActivity))
                                viewModel.appMode.observe(this@MainActivity) {
                                        invalidateOptionsMenu()
                                        navigationDelegate.reloadCurrentFragment()
                                }
                                viewModel.onFirstStart.observeEvent(this@MainActivity) { router.showWelcomeSheet() }
                                viewModel.onShowCrashConsent.observeEvent(this@MainActivity) {
                                        CrashReportingConsentDialog.show(supportFragmentManager)
                                }
                                viewModel.onShowWhatsNew.observeEvent(this@MainActivity) {
                                        WhatsNewSheet.show(supportFragmentManager)
                                }
                                viewModel.onShowMoonlogWelcome.observeEvent(this@MainActivity) {
                                        moonlogWelcomePendingForNotification = true
                                        postMoonlogNotificationIfAllowed()
                                        MaterialAlertDialogBuilder(this@MainActivity)
                                                .setTitle("Your Tsuki Moonlog is served! 🌙")
                                                .setMessage("Your yearly reading recap is ready. Open Reading Stats and choose Moonlog to explore your chapters, pages, reading time, favourite series and moon calendar. Where your saved History allowed it, we also recovered a clearly labelled estimate of your pre-Moonlog progress. Estimates stay separate from yearly chapter totals.")
                                                .setPositiveButton("Got it", null)
                                                .setNeutralButton("What's New") { _, _ ->
                                                        WhatsNewSheet.show(supportFragmentManager)
                                                }
                                                .setOnDismissListener {
                                                        viewModel.markMoonlogWelcomeSeen()
                                                }
                                                .show()
                                }
                                // Check only after the event observer is attached. The previous
                                // ViewModel-init emission could be lost before this Activity resumed.
                                viewModel.checkMoonlogWelcome()
                                viewModel.onShowSyncMigrationBanner.observeEvent(this@MainActivity) {
                                        Snackbar.make(
                                                viewBinding.container,
                                                getString(R.string.sync_migration_message),
                                                Snackbar.LENGTH_INDEFINITE,
                                        ).setAction(R.string.sync_migration_action) {
                                                router.openSettings()
                                        }.show()
                                }
                                viewModel.onShowUpdateBanner.observeEvent(this@MainActivity) {
                                        Snackbar.make(
                                                viewBinding.container,
                                                getString(R.string.app_update_available),
                                                Snackbar.LENGTH_INDEFINITE,
                                        ).setAction(R.string.update) {
                                                router.openAppUpdate()
                                        }.show()
                                }
                                viewModel.isBottomNavPinned.observe(this@MainActivity, ::setNavbarPinned)
                                searchSuggestionViewModel.isIncognitoModeEnabled.observe(this@MainActivity, this@MainActivity::onIncognitoModeChanged)
                                initSearch()
                                applyUiTransparency()
                                if (savedInstanceState == null) showApplicationIdMigrationNoticeIfNeeded()
                        }
                }
        }

        override fun onRestoreInstanceState(savedInstanceState: Bundle) {
                super.onRestoreInstanceState(savedInstanceState)
                adjustSearchUI(viewBinding.searchView.isShowing)
                navigationDelegate.syncSelectedItem()
        }

        override fun onResume() {
                super.onResume()
                applyUiTransparency()
        }

        override fun onFragmentChanged(fragment: Fragment, fromUser: Boolean) {
                viewBinding.textViewAppTitle?.text = if (
                        settings.uiInterface == UiInterface.MOONLIGHT && fragment is ExploreFragment
                ) getString(R.string.explore) else getString(R.string.app_name)
                adjustFabVisibility(topFragment = fragment)
                adjustAppbar(topFragment = fragment)
                updateBarsForBackground(topFragment = fragment)
                if (fromUser) {
                        actionModeDelegate.finishActionMode()
                        viewBinding.appbar.setExpanded(true)
                }
        }

        override fun addMenuProvider(provider: MenuProvider, owner: LifecycleOwner, state: Lifecycle.State) {
                if (provider !is MangaSearchMenuProvider) { // do not duplicate search menu item
                        super.addMenuProvider(provider, owner, state)
                }
        }

        override fun onClick(v: View) {
                when (v.id) {
                        R.id.fab, R.id.railFab -> viewModel.openLastReader()
                }
        }

        override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
                val typeMask = WindowInsetsCompat.Type.systemBars()
                val barsInsets = insets.getInsets(typeMask)
                val searchBarDefaultMargin = resources.getDimensionPixelOffset(materialR.dimen.m3_searchbar_margin_horizontal)
                viewBinding.searchBar.updateLayoutParams<MarginLayoutParams> {
                        marginEnd = searchBarDefaultMargin + barsInsets.end(v)
                        marginStart = if (viewBinding.navRail != null) {
                                searchBarDefaultMargin
                        } else {
                                searchBarDefaultMargin + barsInsets.start(v)
                        }
                }
                // Pill nav floats above the system bar via marginBottom — never add
                // barsInsets.bottom as padding, which would make the pill balloon to 120dp+.
                viewBinding.bottomNav?.let { nav ->
                        if (pillNavBaseMarginPx < 0) {
                                pillNavBaseMarginPx =
                                        (nav.layoutParams as? MarginLayoutParams)?.bottomMargin ?: 0
                        }
                        nav.updateLayoutParams<MarginLayoutParams> {
                                bottomMargin = pillNavBaseMarginPx + barsInsets.bottom
                        }
                        nav.updatePadding(left = barsInsets.left, right = barsInsets.right)
                        viewBinding.navBlurView?.updateLayoutParams<MarginLayoutParams> {
                                bottomMargin = pillNavBaseMarginPx + barsInsets.bottom
                        }
                }
                viewBinding.navRail?.updateLayoutParams<MarginLayoutParams> {
                        marginStart = barsInsets.start(v)
                        topMargin = barsInsets.top
                        bottomMargin = barsInsets.bottom
                }
                updateContainerBottomMargin()
                return insets.consume(v, typeMask, start = viewBinding.navRail != null).also {
                        handleSearchSuggestionsInsets(it)
                }
        }

        override fun onLayoutChange(
                v: View?,
                left: Int,
                top: Int,
                right: Int,
                bottom: Int,
                oldLeft: Int,
                oldTop: Int,
                oldRight: Int,
                oldBottom: Int
        ) {
                viewBinding.navBlurView?.updateLayoutParams<MarginLayoutParams> { height = bottom - top }
                if (top != oldTop || bottom != oldBottom) {
                        updateContainerBottomMargin()
                }
        }

        override fun onStateChanged(
                searchView: SearchView,
                previousState: SearchView.TransitionState,
                newState: SearchView.TransitionState,
        ) {
                val wasOpened = previousState >= SearchView.TransitionState.SHOWING
                val isOpened = newState >= SearchView.TransitionState.SHOWING
                if (isOpened != wasOpened) {
                        adjustSearchUI(isOpened)
                }
        }

        override fun onRemoveQuery(query: String) {
                searchSuggestionViewModel.deleteQuery(query)
        }

        override fun onSupportActionModeStarted(mode: ActionMode) {
                super.onSupportActionModeStarted(mode)
                adjustFabVisibility()
                bottomNav?.hide()
                (viewBinding.layoutSearch ?: viewBinding.searchBar).isInvisible = true
                updateContainerBottomMargin()
        }

        override fun onSupportActionModeFinished(mode: ActionMode) {
                super.onSupportActionModeFinished(mode)
                adjustFabVisibility()
                bottomNav?.show()
                (viewBinding.layoutSearch ?: viewBinding.searchBar).isInvisible = false
                updateContainerBottomMargin()
        }

        private fun onOpenReader(manga: Manga) {
                val fab = viewBinding.fab ?: viewBinding.navRail?.headerView
                router.openReader(manga, fab)
        }

        private fun onFeedCounterChanged(counter: Int) {
                navigationDelegate.setCounter(NavItem.FEED, counter)
        }

        private fun onIncognitoModeChanged(isIncognito: Boolean) {
                var options = viewBinding.searchView.getEditText().imeOptions
                options = if (isIncognito) {
                        options or EditorInfoCompat.IME_FLAG_NO_PERSONALIZED_LEARNING
                } else {
                        options and EditorInfoCompat.IME_FLAG_NO_PERSONALIZED_LEARNING.inv()
                }
                viewBinding.searchView.getEditText().imeOptions = options
                invalidateOptionsMenu()
                viewBinding.btnIncognito?.alpha = if (isIncognito) 1f else 0.55f
        }

        private fun onLoadingStateChanged(isLoading: Boolean) {
                val fab = viewBinding.fab ?: viewBinding.navRail?.headerView ?: return
                fab.isEnabled = !isLoading
        }

        private fun onResumeEnabledChanged(isEnabled: Boolean) {
                adjustFabVisibility(isResumeEnabled = isEnabled)
        }

        private fun onFirstStart() = try {
                lifecycleScope.launch(Dispatchers.Main) { // not a default `Main.immediate` dispatcher
                        withContext(Dispatchers.IO) {
                                LocalStorageCleanupWorker.enqueue(applicationContext)
                        }
                        withResumed {
                                MangaPrefetchService.prefetchLast(this@MainActivity)
                                requestNotificationsPermission()
                                startService(Intent(this@MainActivity, LocalIndexUpdateService::class.java))
                                startService(Intent(this@MainActivity, PeriodicalBackupService::class.java))
                                if (settings.isAdBlockEnabled) {
                                        startService(Intent(this@MainActivity, AdListUpdateService::class.java))
                                }
                        }
                }
        } catch (e: IllegalStateException) {
                e.printStackTraceDebug("MainActivity::onFirstStart")
        }

        /**
         * Announces the upcoming application ID migration while this legacy package is
         * still installed and can receive a normal in-place update.
         */
        private fun showApplicationIdMigrationNoticeIfNeeded() {
                val migrationPrefs = getSharedPreferences("application_id_migration", MODE_PRIVATE)
                if (migrationPrefs.getBoolean("notice_dismissed", false)) return

                val now = System.currentTimeMillis()
                val lastShown = migrationPrefs.getLong("notice_last_shown_at", 0L)
                val reminderInterval = 7L * 24L * 60L * 60L * 1000L
                if (now - lastShown < reminderInterval) return

                // Save before displaying so rotation/recreation cannot immediately repeat it.
                migrationPrefs.edit().putLong("notice_last_shown_at", now).apply()

                MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.app_id_migration_title)
                        .setMessage(R.string.app_id_migration_message)
                        .setPositiveButton(R.string.app_id_migration_open_settings) { _, _ ->
                                router.openSettings()
                        }
                        .setNegativeButton(R.string.app_id_migration_remind_later, null)
                        .setNeutralButton(R.string.app_id_migration_dont_show_again) { _, _ ->
                                migrationPrefs.edit().putBoolean("notice_dismissed", true).apply()
                        }
                        .show()
        }

        private fun adjustAppbar(topFragment: Fragment) {
                if (topFragment is FavouritesContainerFragment) {
                        viewBinding.appbar.fitsSystemWindows = true
                        fadingAppbarMediator.bind()
                } else {
                        viewBinding.appbar.fitsSystemWindows = false
                        fadingAppbarMediator.unbind()
                }
        }

        private fun adjustFabVisibility(
                isResumeEnabled: Boolean = viewModel.isResumeEnabled.value,
                topFragment: Fragment? = navigationDelegate.primaryFragment,
                isSearchOpened: Boolean = viewBinding.searchView.isShowing,
        ) {
                navigationDelegate.navRailHeader?.railFab?.isVisible = isResumeEnabled
                val fab = viewBinding.fab ?: return
                if (isResumeEnabled && !actionModeDelegate.isActionModeStarted && !isSearchOpened && topFragment is HistoryListFragment) {
                        if (!fab.isVisible) {
                                fab.show()
                        }
                } else {
                        if (fab.isVisible) {
                                fab.hide()
                        }
                }
        }

        private fun adjustSearchUI(isOpened: Boolean) {
                val appBarScrollFlags = if (isOpened) {
                        SCROLL_FLAG_NO_SCROLL
                } else {
                        SCROLL_FLAG_SCROLL or SCROLL_FLAG_ENTER_ALWAYS or SCROLL_FLAG_SNAP
                }
                viewBinding.insetsHolder.updateLayoutParams<AppBarLayout.LayoutParams> {
                        scrollFlags = appBarScrollFlags
                }
                adjustFabVisibility(isSearchOpened = isOpened)
                bottomNav?.showOrHide(!isOpened)
                updateContainerBottomMargin()
        }

        private fun postMoonlogNotificationIfAllowed() {
                val channelId = "moonlog_ready"
                val manager = NotificationManagerCompat.from(this)
                manager.createNotificationChannel(
                        NotificationChannelCompat.Builder(channelId, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                                .setName("Moonlog")
                                .setDescription("Your yearly reading recap is ready")
                                .setShowBadge(true)
                                .build(),
                )
                if (!moonlogWelcomePendingForNotification || !checkNotificationPermission(channelId)) return
                val openMoonlog = Intent(this, MoonlogActivity::class.java)
                val contentIntent = PendingIntentCompat.getActivity(
                        this, 2026, openMoonlog, PendingIntent.FLAG_UPDATE_CURRENT, false,
                )
                val notification = NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(R.drawable.ic_stat_book_plus)
                        .setContentTitle("Your Tsuki Moonlog is ready 🌙")
                        .setContentText("Your year in reading is waiting. Tap to explore your recap.")
                        .setCategory(NotificationCompat.CATEGORY_STATUS)
                        .setAutoCancel(true)
                        .setContentIntent(contentIntent)
                        .build()
                manager.notify("moonlog", 2026, notification)
                moonlogWelcomePendingForNotification = false
        }

        override fun onRequestPermissionsResult(
                requestCode: Int,
                permissions: Array<out String>,
                grantResults: IntArray,
        ) {
                super.onRequestPermissionsResult(requestCode, permissions, grantResults)
                if (requestCode == 1 && grantResults.firstOrNull() == PERMISSION_GRANTED) {
                        postMoonlogNotificationIfAllowed()
                }
        }

        private fun requestNotificationsPermission() {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && ContextCompat.checkSelfPermission(
                                this,
                                Manifest.permission.POST_NOTIFICATIONS,
                        ) != PERMISSION_GRANTED
                ) {
                        ActivityCompat.requestPermissions(
                                this,
                                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                                1,
                        )
                }
        }

        private fun handleSearchSuggestionsInsets(insets: WindowInsetsCompat) {
                val typeMask = WindowInsetsCompat.Type.ime() or WindowInsetsCompat.Type.systemBars()
                val barsInsets = insets.getInsets(typeMask)
                viewBinding.recyclerViewSearch.setPadding(barsInsets.left, 0, barsInsets.right, barsInsets.bottom)
        }

        private fun initSearch() {
                val listener = SearchSuggestionListenerImpl(router, viewBinding.searchView, searchSuggestionViewModel)
                val adapter = SearchSuggestionAdapter(listener)
                viewBinding.searchView.toolbar.addMenuProvider(
                        SearchSuggestionMenuProvider(this, voiceInputLauncher, searchSuggestionViewModel),
                )
                viewBinding.searchView.editText.addTextChangedListener(listener)
                viewBinding.recyclerViewSearch.adapter = adapter
                viewBinding.searchView.editText.setOnEditorActionListener(listener)

                viewBinding.searchView.observeState()
                        .map { it >= SearchView.TransitionState.SHOWING }
                        .distinctUntilChanged()
                        .flatMapLatest { isShowing ->
                                if (isShowing) {
                                        searchSuggestionViewModel.suggestion
                                } else {
                                        emptyFlow()
                                }
                        }.observe(this, adapter)
                searchSuggestionViewModel.onError.observeEvent(
                        this,
                        SnackbarErrorObserver(viewBinding.recyclerViewSearch, null),
                )
                ItemTouchHelper(SearchSuggestionItemCallback(this))
                        .attachToRecyclerView(viewBinding.recyclerViewSearch)
        }

        private fun setNavbarPinned(isPinned: Boolean) {
                val bottomNavBar = viewBinding.bottomNav
                bottomNavBar?.isPinned = isPinned
                for (view in viewBinding.appbar.children) {
                        val lp = view.layoutParams as? AppBarLayout.LayoutParams ?: continue
                        val scrollFlags = if (isPinned) {
                                lp.scrollFlags and SCROLL_FLAG_SCROLL.inv()
                        } else {
                                lp.scrollFlags or SCROLL_FLAG_SCROLL
                        }
                        if (scrollFlags != lp.scrollFlags) {
                                lp.scrollFlags = scrollFlags
                                view.layoutParams = lp
                        }
                }
                updateContainerBottomMargin()
        }

        private fun updateContainerBottomMargin() {
                val bottomNavBar = viewBinding.bottomNav ?: return
                // Include the pill's own bottomMargin (12dp base + system-bar inset) so
                // content is never hidden behind the pill OR the system navigation bar.
                val navBottomMargin =
                        (bottomNavBar.layoutParams as? MarginLayoutParams)?.bottomMargin ?: 0
                val newMargin = if (bottomNavBar.isPinned && bottomNavBar.isShownOrShowing) {
                        bottomNavBar.height + navBottomMargin
                } else 0
                with(viewBinding.container) {
                        val params = layoutParams as MarginLayoutParams
                        if (params.bottomMargin != newMargin) {
                                params.bottomMargin = newMargin
                                layoutParams = params
                        }
                }
        }

        private fun SearchView.observeState() = callbackFlow {
                val listener = SearchView.TransitionListener { _, _, state ->
                        trySendBlocking(state)
                }
                addTransitionListener(listener)
                awaitClose { removeTransitionListener(listener) }
        }

        private fun applyUiTransparency() {
                  val navAlpha = settings.navBarAlpha / 100f
                  val searchAlpha = settings.searchBarAlpha / 100f
                  viewBinding.bottomNav?.alpha = navAlpha
                  viewBinding.searchBar.alpha = searchAlpha
                  applyContinueButtonStyle()
                  applyTopActionIconStyles()
                  applyNavBarTransparencyStyle()
                  applySearchBarTransparencyStyle()
                  applyBarBlur()
                  // Apply system navigation bar blur/tint with API-level compatibility
                  if (settings.isNavBarBlurEnabled) {
                          val blurRadius = (settings.navBarBlurIntensity * 0.4f).toInt().coerceAtLeast(1)
                          val tintOpacity = settings.navBarBlurTintAlpha / 100f
                          GlassEffectHelper.applyNavigationBarBlur(window, blurRadius, tintOpacity)
                  }
          }

          /**
           * Keep the Continue FAB in sync with the active Material theme and its own
           * appearance controls. This uses ordinary view tint/alpha APIs so it works
           * on the app's full supported range (Android 6+), without RenderEffect.
           */
          private fun applyTopActionIconStyles() {
                  applyTopActionIconStyle(viewBinding.btnDownloads, settings.isThemeAdaptiveTopDownloads, settings.isThemeAdaptiveTopDownloadsContent)
                  applyTopActionIconStyle(viewBinding.btnIncognito, settings.isThemeAdaptiveTopIncognito, settings.isThemeAdaptiveTopIncognitoContent)
                  applyTopActionIconStyle(viewBinding.btnSettings, settings.isThemeAdaptiveTopSettings, settings.isThemeAdaptiveTopSettingsContent)
          }

          private fun applyTopActionIconStyle(
                  button: android.widget.ImageButton?,
                  outlineAdaptive: Boolean,
                  contentAdaptive: Boolean,
          ) {
                  button ?: return
                  val primary = MaterialColors.getColor(button, androidx.appcompat.R.attr.colorPrimary)
                  val content = if (contentAdaptive) primary else MaterialColors.getColor(button, materialR.attr.colorOnSurface)
                  button.background = if (outlineAdaptive) {
                          GradientDrawable().apply {
                                  shape = GradientDrawable.OVAL
                                  setColor(Color.TRANSPARENT)
                                  setStroke((resources.displayMetrics.density).toInt().coerceAtLeast(1), withAlpha(primary, 0xA0))
                          }
                  } else {
                          ContextCompat.getDrawable(this, R.drawable.bg_icon_circle_glass)
                  }
                  button.imageTintList = ColorStateList.valueOf(content)
          }

          private fun applyContinueButtonStyle() {
                  val fab = viewBinding.fab ?: return
                  val primaryColor = MaterialColors.getColor(fab, androidx.appcompat.R.attr.colorPrimary)
                  val onPrimaryColor = MaterialColors.getColor(fab, android.R.attr.textColorPrimary)
                  val isTransparent = settings.isTransparentContinueButton

                  val buttonShape = GradientDrawable().apply {
                          shape = GradientDrawable.RECTANGLE
                          cornerRadius = 18f * resources.displayMetrics.density
                          setColor(if (isTransparent) Color.TRANSPARENT else primaryColor)
                          if (isTransparent) {
                                  setStroke((resources.displayMetrics.density).toInt().coerceAtLeast(1), primaryColor)
                          }
                  }
                  val rippleColor = ColorStateList.valueOf(withAlpha(primaryColor, 0x22))
                  fab.background = android.graphics.drawable.RippleDrawable(
                          rippleColor,
                          buttonShape,
                          GradientDrawable().apply {
                                  shape = GradientDrawable.RECTANGLE
                                  cornerRadius = 18f * resources.displayMetrics.density
                                  setColor(Color.WHITE)
                          },
                  )
                  fab.backgroundTintList = null
                  fab.strokeWidth = 0
                  fab.setTextColor(if (isTransparent) primaryColor else onPrimaryColor)
                  fab.iconTint = ColorStateList.valueOf(if (isTransparent) primaryColor else onPrimaryColor)
                  fab.alpha = settings.continueButtonAlpha.coerceIn(10, 100) / 100f
          }

          /**
         * Draw the same theme-aware glass language as the Continue button:
         * a lightly tinted surface and a clearly visible theme-coloured rim.
         * Uses GradientDrawable and View foreground APIs supported on Android 6+.
         */
        private fun applySearchBarTransparencyStyle() {
                val searchBar = viewBinding.searchBar
                if (settings.isThemeAdaptiveGlassBars) {
                        val primary = MaterialColors.getColor(searchBar, androidx.appcompat.R.attr.colorPrimary)
                        val fill = withAlpha(primary, 0x24)
                        val outline = withAlpha(primary, 0xA0)
                        val radius = (if (searchBar.height > 0) searchBar.height / 2f else 28f * resources.displayMetrics.density)
                        searchBar.backgroundTintList = ColorStateList.valueOf(fill)
                        searchBar.foreground = GradientDrawable().apply {
                                shape = GradientDrawable.RECTANGLE
                                cornerRadius = radius
                                setColor(Color.TRANSPARENT)
                                setStroke((resources.displayMetrics.density).toInt().coerceAtLeast(1), outline)
                        }
                } else {
                        searchBar.foreground = null
                        val tintColor = if (settings.isTransparentSearchBar) {
                                ContextCompat.getColor(this, R.color.glass_panel_fill)
                        } else {
                                ContextCompat.getColor(this, R.color.glass_search_fill)
                        }
                        searchBar.backgroundTintList = ColorStateList.valueOf(tintColor)
                }
        }

        private fun applyNavBarTransparencyStyle() {
                val nav = viewBinding.bottomNav ?: return
                if (settings.isThemeAdaptiveGlassBars) {
                        val primary = MaterialColors.getColor(nav, androidx.appcompat.R.attr.colorPrimary)
                        // Keep the navigation pill genuinely clear so the activity background
                        // shows through exactly as it does inside the transparent Search bar.
                        // Clear any Material background tint as it can reintroduce a pale fill.
                        val fillOpacity = settings.adaptiveNavBarFillOpacity.coerceIn(0, 100)
                        val fillAlpha = (fillOpacity * 255f / 100f).toInt()
                        val outline = withAlpha(primary, 0xA0)
                        nav.backgroundTintList = null
                        nav.background = GradientDrawable().apply {
                                shape = GradientDrawable.RECTANGLE
                                cornerRadius = (nav.height.coerceAtLeast((60 * resources.displayMetrics.density).toInt()) / 2f)
                                setColor(withAlpha(primary, fillAlpha))
                                setStroke((resources.displayMetrics.density).toInt().coerceAtLeast(1), outline)
                        }
                        nav.itemActiveIndicatorColor = ColorStateList.valueOf(withAlpha(primary, 0x38))
                } else if (settings.isTransparentNavBar) {
                        nav.background = ContextCompat.getDrawable(this, R.drawable.bg_bottom_nav_pill_transparent)
                        nav.itemActiveIndicatorColor = ContextCompat.getColorStateList(this, R.color.bottom_menu_active_indicator_transparent)
                } else {
                        nav.background = ContextCompat.getDrawable(this, R.drawable.bg_bottom_nav_pill)
                        nav.itemActiveIndicatorColor = ContextCompat.getColorStateList(this, R.color.bottom_menu_active_indicator)
                }
        }

        private fun withAlpha(color: Int, alpha: Int): Int =
                Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

        private fun applyBarBlur() {
                val navBlur = viewBinding.navBlurView ?: return
                // Use the root view so the blur captures the full-screen background image
                val src = viewBinding.root
                navBlur.setContentSource(src)

                val navIntensity = if (settings.isNavBarBlurEnabled) settings.navBarBlurIntensity else 0
                navBlur.setBlurIntensity(navIntensity)
                navBlur.setBlurTint(if (navIntensity > 0) settings.navBarBlurTintAlpha else 0)

                // Only apply the performance sub-settings when Performance mode is enabled.
                // When off, use full quality defaults so all devices get the best experience
                // by default and users opt in to quality reductions themselves.
                val perfMode = settings.isPerformanceModeEnabled
                val blurFps = if (perfMode) settings.blurFps else 30
                val captureQuality = if (perfMode) settings.blurCaptureQuality else 25
                val idleSkip = perfMode && settings.isBlurIdleSkipEnabled
                navBlur.setFrameRate(blurFps)
                navBlur.setCaptureQuality(captureQuality)
                navBlur.setIdleSkip(idleSkip)

                navBlur.visibility = if (navIntensity > 0) View.VISIBLE else View.INVISIBLE

                if (navIntensity > 0) {
                        navBlur.clipToOutline = true
                        navBlur.outlineProvider = object : android.view.ViewOutlineProvider() {
                                override fun getOutline(view: android.view.View, outline: android.graphics.Outline) {
                                        if (view.width > 0 && view.height > 0)
                                                outline.setRoundRect(0, 0, view.width, view.height, view.height / 2f)
                                }
                        }
                        viewBinding.bottomNav?.let { nav ->
                                if (nav.height > 0) {
                                        navBlur.updateLayoutParams<MarginLayoutParams> { height = nav.height }
                                }
                        }
                }
        }

        // --- BackgroundOwner implementation ---

        override fun setActivityBackground(url: String?) {
                if (url == null) {
                        clearActivityBackground()
                        return
                }
                if (url == lastBgUrl) return
                lastBgUrl = url
                val iv = viewBinding.activityBgImage ?: return
                val dim = viewBinding.activityBgDim ?: return
                iv.visibility = View.VISIBLE
                dim.visibility = View.VISIBLE
                val blurIntensity = settings.backgroundBlurIntensity
                // Apply RenderEffect blur once (API 31+) — it persists across image changes.
                GlassEffectHelper.applyBlurBackground(iv, blurIntensity)
                ImageRequest.Builder(this)
                        .data(url)
                        .crossfade(false)
                        .target(iv)
                        .listener(object : ImageRequest.Listener {
                                override fun onSuccess(request: ImageRequest, result: SuccessResult) {
                                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && blurIntensity > 0) {
                                                // API 26-30: use BlurCompat on a background thread for
                                                // correct blur (RenderEffect is API 31+ only).
                                                // API ≤ 25: keep existing path — already working.
                                                val srcDrawable = iv.drawable
                                                lifecycleScope.launch {
                                                        val src = withContext(Dispatchers.Default) {
                                                                when (srcDrawable) {
                                                                        is android.graphics.drawable.BitmapDrawable -> srcDrawable.bitmap
                                                                        else -> null
                                                                }
                                                        } ?: run {
                                                                // Fallback: synchronous path for non-Bitmap drawables
                                                                GlassEffectHelper.blurImageView(iv, blurIntensity)
                                                                ObjectAnimator.ofFloat(iv, "alpha", 0f, 0.85f).setDuration(700).start()
                                                                ObjectAnimator.ofFloat(dim, "alpha", 0f, 1f).setDuration(700).start()
                                                                return@launch
                                                        }
                                                        val blurred = withContext(Dispatchers.Default) {
                                                                GlassEffectHelper.blurBitmapForBackground(
                                                                        this@MainActivity, src, blurIntensity,
                                                                )
                                                        }
                                                        if (blurred != null) iv.setImageBitmap(blurred)
                                                        ObjectAnimator.ofFloat(iv, "alpha", 0f, 0.85f).setDuration(700).start()
                                                        ObjectAnimator.ofFloat(dim, "alpha", 0f, 1f).setDuration(700).start()
                                                }
                                        } else {
                                                // API 31+: RenderEffect handles blur — just animate.
                                                ObjectAnimator.ofFloat(iv, "alpha", 0f, 0.85f).setDuration(700).start()
                                                ObjectAnimator.ofFloat(dim, "alpha", 0f, 1f).setDuration(700).start()
                                        }
                                }
                        })
                        .build()
                        .also { coil.enqueue(it) }
        }

        override fun clearActivityBackground() {
                lastBgUrl = null
                val iv = viewBinding.activityBgImage ?: return
                val dim = viewBinding.activityBgDim ?: return
                if (iv.alpha == 0f) return
                ObjectAnimator.ofFloat(iv, "alpha", iv.alpha, 0f).apply {
                        duration = 400
                        addListener(object : android.animation.AnimatorListenerAdapter() {
                                override fun onAnimationEnd(animation: android.animation.Animator) {
                                        iv.visibility = View.GONE
                                }
                        })
                        start()
                }
                ObjectAnimator.ofFloat(dim, "alpha", dim.alpha, 0f).apply {
                        duration = 400
                        addListener(object : android.animation.AnimatorListenerAdapter() {
                                override fun onAnimationEnd(animation: android.animation.Animator) {
                                        dim.visibility = View.GONE
                                }
                        })
                        start()
                }
        }

        private fun updateBarsForBackground(topFragment: Fragment) {
                applyUiTransparency()
                val hasBackground = when (topFragment) {
                        is HistoryListFragment -> settings.isHistoryBackgroundEnabled
                        is FavouritesContainerFragment -> settings.isFavouritesBackgroundEnabled
                        is FeedFragment -> settings.isFeedBackgroundEnabled
                        is ExploreFragment -> settings.isExploreBackgroundEnabled
                        else -> false
                }
                if (!hasBackground) clearActivityBackground()
        }
}
