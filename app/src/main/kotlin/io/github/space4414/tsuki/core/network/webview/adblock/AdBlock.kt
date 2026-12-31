package io.github.space4414.tsuki.core.network.webview.adblock

import android.content.Context
import android.util.Log
import androidx.annotation.WorkerThread
import dagger.Reusable
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.space4414.tsuki.core.network.BaseHttpClient
import io.github.space4414.tsuki.core.network.CommonHeaders
import io.github.space4414.tsuki.core.prefs.AppSettings
import io.github.space4414.tsuki.core.util.ext.isNotEmpty
import io.github.space4414.tsuki.core.util.ext.printStackTraceDebug
import org.koitharu.kotatsu.parsers.util.await
import org.koitharu.kotatsu.parsers.util.requireBody
import org.koitharu.kotatsu.parsers.util.runCatchingCancellable
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.sink
import java.io.File
import java.net.HttpURLConnection
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@Reusable
class AdBlock @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: AppSettings,
) {
    @Volatile private var rules: RulesList? = null
    @Volatile private var loadedListsVersion: Long = Long.MIN_VALUE

    @WorkerThread
    fun warmUp() {
        if (!settings.isAdBlockEnabled) return
        activeRules()
    }

    /** Reloads parsed rules automatically after the updater replaces either list file. */
    @WorkerThread
    private fun activeRules(): RulesList? = synchronized(this) {
        val version = listFilesVersion()
        if (rules == null || version != loadedListsVersion) {
            val parsed = parseRules()
            if (parsed != null) {
                rules = parsed
                loadedListsVersion = version
            }
        }
        rules
    }

    private fun listFilesVersion(): Long =
        listOf(EASYLIST_FILENAME, EASYPRIVACY_FILENAME).sumOf { filename ->
            val file = listFile(context, filename)
            if (file.exists()) file.lastModified() * 31L + file.length() else 0L
        }

    @WorkerThread
    fun shouldLoadUrl(url: String, baseUrl: String?, resourceType: String? = null): Boolean {
        val parsedUrl = url.lowercase().toHttpUrlOrNull() ?: return true
        return shouldLoadUrl(parsedUrl, baseUrl?.lowercase()?.toHttpUrlOrNull(), resourceType)
    }

    @WorkerThread
    fun shouldLoadUrl(url: HttpUrl, baseUrl: HttpUrl?, resourceType: String? = null): Boolean {
        if (!settings.isAdBlockEnabled) return true
        val activeRules = activeRules() ?: return true
        val rule = activeRules[url, baseUrl, resourceType]
        if (rule != null) Log.d(TAG, "Blocked " + url.host + url.encodedPath + " by " + rule)
        return rule == null
    }

    /**
     * Checks a URL against the currently published rule snapshot without refreshing
     * files or parsing filter lists. Safe for WebView's UI-thread navigation callback.
     * If the snapshot has not been warmed yet, allow the navigation and let the normal
     * background shouldInterceptRequest() path initialize and apply the full rules.
     */
    fun shouldLoadUrlFromCache(url: String, baseUrl: String?, resourceType: String? = null): Boolean {
        if (!settings.isAdBlockEnabled) return true
        val parsedUrl = url.lowercase().toHttpUrlOrNull() ?: return true
        val parsedBaseUrl = baseUrl?.lowercase()?.toHttpUrlOrNull()
        val cachedRules = rules ?: return true
        val rule = cachedRules[parsedUrl, parsedBaseUrl, resourceType]
        if (rule != null) Log.d(TAG, "Blocked navigation " + parsedUrl.host + parsedUrl.encodedPath + " by " + rule)
        return rule == null
    }

    /** CSS cosmetic rules for a page, respecting the user's global ad-block toggle. */
    @WorkerThread
    fun cosmeticCss(pageUrl: String): String {
        if (!settings.isAdBlockEnabled) return ""
        val host = pageUrl.toHttpUrlOrNull()?.host ?: return ""
        val activeRules = activeRules() ?: return ""
        return activeRules.cosmeticCss(host)
    }

    @WorkerThread
    private fun parseRules(): RulesList? = runCatchingCancellable {
        val parsed = RulesList()
        listOf(EASYLIST_FILENAME, EASYPRIVACY_FILENAME).forEach { filename ->
            val file = listFile(context, filename)
            if (file.exists()) file.useLines { lines -> lines.forEach(parsed::add) }
        }
        parsed.trimToSize()
        parsed
    }.onFailure { it.printStackTraceDebug("AdBlock::parseRules") }.getOrNull()

    class Updater @Inject constructor(
        @ApplicationContext private val context: Context,
        @BaseHttpClient private val okHttpClient: OkHttpClient,
    ) {
        suspend fun updateList() {
            updateFilterList(EASYLIST_URL, EASYLIST_FILENAME)
            updateFilterList(EASYPRIVACY_URL, EASYPRIVACY_FILENAME)
        }

        private suspend fun updateFilterList(url: String, filename: String) {
            val file = listFile(context, filename)
            val dateFormat = SimpleDateFormat(CommonHeaders.DATE_FORMAT, Locale.ENGLISH)
            val requestBuilder = Request.Builder().url(url).get()
            if (file.exists() && file.isNotEmpty()) {
                requestBuilder.header(CommonHeaders.IF_MODIFIED_SINCE, dateFormat.format(Date(file.lastModified())))
            }
            okHttpClient.newCall(requestBuilder.build()).await().use { response ->
                if (response.code == HttpURLConnection.HTTP_NOT_MODIFIED) return
                val lastModified = response.header(CommonHeaders.LAST_MODIFIED)?.let {
                    runCatching { dateFormat.parse(it) }.getOrNull()
                }?.time ?: System.currentTimeMillis()
                response.requireBody().source().use { source -> file.sink().use { sink -> source.readAll(sink) } }
                file.setLastModified(lastModified)
            }
        }
    }

    private companion object {
        private const val LIST_DIR = "adblock"
        private const val EASYLIST_FILENAME = "easylist.txt"
        private const val EASYPRIVACY_FILENAME = "easyprivacy.txt"
        private const val EASYLIST_URL = "https://easylist.to/easylist/easylist.txt"
        private const val EASYPRIVACY_URL = "https://easylist.to/easylist/easyprivacy.txt"
        private const val TAG = "AdBlock"

        fun listFile(context: Context, filename: String): File {
            val root = File(context.externalCacheDir ?: context.cacheDir, LIST_DIR)
            root.mkdirs()
            return File(root, filename)
        }
    }
}
