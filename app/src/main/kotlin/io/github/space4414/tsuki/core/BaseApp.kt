package io.github.space4414.tsuki.core

import android.app.Application
import android.content.Context
import android.os.Build
import androidx.annotation.WorkerThread
import androidx.appcompat.app.AppCompatDelegate
import androidx.hilt.work.HiltWorkerFactory
import androidx.room.InvalidationTracker
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import io.github.space4414.tsuki.BuildConfig
import io.github.space4414.tsuki.core.db.MangaDatabase
import io.github.space4414.tsuki.core.network.webview.WebViewPrewarmer
import io.github.space4414.tsuki.core.network.webview.adblock.AdBlock
import io.github.space4414.tsuki.core.parser.bundle.ParsersUpdater
import io.github.space4414.tsuki.core.os.AppValidator
import io.github.space4414.tsuki.core.prefs.AppSettings
import io.github.space4414.tsuki.core.util.ext.processLifecycleScope
import io.github.space4414.tsuki.local.data.LocalStorageChanges
import io.github.space4414.tsuki.local.data.index.LocalMangaIndex
import io.github.space4414.tsuki.local.domain.model.LocalManga
import io.github.space4414.tsuki.customsource.data.CustomSourcesRepository
import io.github.space4414.tsuki.customsource.data.ParserTemplateRepository
import io.github.space4414.tsuki.extensions.data.BuiltinExtensionSeeder
import io.github.space4414.tsuki.mihon.MihonExtensionManager
import io.github.space4414.tsuki.settings.work.WorkScheduleManager
import io.github.space4414.tsuki.tracker.work.TrackerNotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import okhttp3.internal.platform.PlatformRegistry
import org.conscrypt.Conscrypt
import java.security.Security
import javax.inject.Inject
import javax.inject.Provider

// Crash handler import inserted at build time
import io.github.space4414.tsuki.core.CrashHandler

@HiltAndroidApp
open class BaseApp : Application(), Configuration.Provider {

	@Inject
	lateinit var builtinExtensionSeeder: BuiltinExtensionSeeder

	@Inject
	lateinit var mihonExtensionManager: MihonExtensionManager

	@Inject
	lateinit var databaseObserversProvider: Provider<Set<@JvmSuppressWildcards InvalidationTracker.Observer>>

	@Inject
	lateinit var activityLifecycleCallbacks: Set<@JvmSuppressWildcards ActivityLifecycleCallbacks>

	@Inject
	lateinit var database: Provider<MangaDatabase>

	@Inject
	lateinit var settings: AppSettings

	@Inject
	lateinit var workerFactory: HiltWorkerFactory

	@Inject
	lateinit var appValidator: AppValidator

	@Inject
	lateinit var workScheduleManager: WorkScheduleManager

	@Inject
	lateinit var notificationHelper: TrackerNotificationHelper

	@Inject
	lateinit var adBlock: AdBlock

	@Inject
	lateinit var parsersUpdater: ParsersUpdater

	/**
	 * Eagerly injected so [ParserTemplateRepository.INSTANCE] and
	 * [CustomSourcesRepository.INSTANCE] are set at app startup, before any
	 * [CustomMangaRepository.getList] call can race against Hilt lazy-init.
	 */
	@Inject
	lateinit var parserTemplateRepository: ParserTemplateRepository

	@Inject
	lateinit var customSourcesRepository: CustomSourcesRepository

	@Inject
	lateinit var localMangaIndexProvider: Provider<LocalMangaIndex>

	@Inject
	@LocalStorageChanges
	lateinit var localStorageChanges: MutableSharedFlow<LocalManga?>

	override val workManagerConfiguration: Configuration
		get() = Configuration.Builder()
			.setWorkerFactory(workerFactory)
			.build()

	override fun onCreate() {
		super.onCreate()
		CrashHandler.install(this)
		PlatformRegistry.applicationContext = this // TODO replace with OkHttp.initialize
		AppCompatDelegate.setDefaultNightMode(settings.theme)
		// Initialize Sentry only if user has opted in
		if (settings.isCrashAnalyticsEnabled) {
			initializeSentry()
		}
		// TLS 1.3 support for Android < 10
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
			Security.insertProviderAt(Conscrypt.newProvider(), 1)
		}
		setupActivityLifecycleCallbacks()
		parsersUpdater.start(this)
		android.util.Log.d("TsukiDebug", "BaseApp.onCreate: parserTemplateRepository ready, templates=${parserTemplateRepository.getAll().size}, sources=${customSourcesRepository.getAll().size}")
		mihonExtensionManager.initialize()
		processLifecycleScope.launch(Dispatchers.IO) {
			setupDatabaseObservers()
			localStorageChanges.collect(localMangaIndexProvider.get())
		}
		workScheduleManager.init()
		notificationHelper.updateChannels()
		processLifecycleScope.launch(Dispatchers.IO) { builtinExtensionSeeder.seedIfNeeded() }
		// Parse the ad-block list and spin up a throwaway WebView now, off the UI
		// thread and off the user's critical path, so the first browser-source /
		// Cloudflare WebView opened later does not pay for either.
		processLifecycleScope.launch(Dispatchers.IO) { adBlock.warmUp() }
		WebViewPrewarmer.prewarm(this)
	}

	override fun attachBaseContext(base: Context) {
		super.attachBaseContext(base)
		// ACRA removed
	} 

	@WorkerThread
	private fun setupDatabaseObservers() {
		val tracker = database.get().invalidationTracker
		databaseObserversProvider.get().forEach {
			tracker.addObserver(it)
		}
	}

	private fun setupActivityLifecycleCallbacks() {
		activityLifecycleCallbacks.forEach {
			registerActivityLifecycleCallbacks(it)
		}
	}

	private fun initializeSentry() {
		try {
			io.sentry.android.core.SentryAndroid.init(this) { options ->
				// DSN is read from BuildConfig which gets it from SENTRY_DSN environment variable
				// Only set if DSN is provided (non-empty)
				if (BuildConfig.SENTRY_DSN.isNotEmpty()) {
					options.dsn = BuildConfig.SENTRY_DSN
					options.isEnableAutoSessionTracking = true
					options.environment = if (BuildConfig.DEBUG) "debug" else "production"
				}
				options.beforeSend = io.sentry.SentryOptions.BeforeSendCallback { event, _ ->
					val exceptions = event.exceptions
					if (exceptions != null && exceptions.any { it.isHttpError() }) null else event
				}
			}
		} catch (e: Exception) {
			// Log error but don't crash if Sentry initialization fails
			e.printStackTrace()
		}
	}

	private fun io.sentry.protocol.SentryException.isHttpError(): Boolean {
		val name = type ?: return false
		return name == "HttpException" ||
			name.endsWith(".HttpException") ||
			name == "SentryHttpClientException" ||
			name == "SocketTimeoutException" ||
			name == "UnknownHostException" ||
			name == "ConnectException" ||
			name == "SSLException"
	}
}
