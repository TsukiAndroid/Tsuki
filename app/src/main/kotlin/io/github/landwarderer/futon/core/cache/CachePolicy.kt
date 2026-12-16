package io.github.landwarderer.futon.core.cache

import android.content.Context
import androidx.core.content.edit
import androidx.preference.PreferenceManager

/**
 * User-chosen cache rules. Read straight from the default preferences so the
 * caches can be built at app start without touching AppSettings.
 *
 * The total limit is split between the three disk caches. Changing it takes
 * effect the next time the app starts (that is when the caches are created).
 */
object CachePolicy {

    const val KEY_LIMIT_MB = "cache_limit_mb"
    const val KEY_AUTO_CLEANUP_DAYS = "cache_auto_cleanup_days"
    const val KEY_KEEP_COVERS = "cache_cleanup_keep_covers"
    const val KEY_CLEAN_NOW = "cache_clean_now"
    private const val KEY_LAST_CLEANUP = "cache_last_cleanup"

    private const val MB = 1024L * 1024L
    private const val PAGES_SHARE = 0.60
    private const val THUMBS_SHARE = 0.25
    private const val HTTP_SHARE = 0.15

    /** 0 means "automatic" (the built-in sizes). */
    fun limitBytes(context: Context): Long {
        val mb = PreferenceManager.getDefaultSharedPreferences(context)
            .getString(KEY_LIMIT_MB, "0")?.toLongOrNull() ?: 0L
        return mb.coerceAtLeast(0L) * MB
    }

    fun pagesBytes(context: Context, default: Long): Long = share(context, PAGES_SHARE, default, 20 * MB)

    fun httpBytes(context: Context, default: Long): Long = share(context, HTTP_SHARE, default, 10 * MB)

    /** Null keeps the image loader's own default size. */
    fun thumbsBytesOrNull(context: Context): Long? {
        val limit = limitBytes(context)
        return if (limit == 0L) null else (limit * THUMBS_SHARE).toLong().coerceAtLeast(10 * MB)
    }

    fun autoCleanupDays(context: Context): Int = PreferenceManager.getDefaultSharedPreferences(context)
        .getString(KEY_AUTO_CLEANUP_DAYS, "0")?.toIntOrNull()?.coerceAtLeast(0) ?: 0

    fun keepCovers(context: Context): Boolean = PreferenceManager.getDefaultSharedPreferences(context)
        .getBoolean(KEY_KEEP_COVERS, true)

    fun lastCleanup(context: Context): Long = PreferenceManager.getDefaultSharedPreferences(context)
        .getLong(KEY_LAST_CLEANUP, 0L)

    fun markCleaned(context: Context, time: Long = System.currentTimeMillis()) {
        PreferenceManager.getDefaultSharedPreferences(context).edit { putLong(KEY_LAST_CLEANUP, time) }
    }

    private fun share(context: Context, fraction: Double, default: Long, minimum: Long): Long {
        val limit = limitBytes(context)
        return if (limit == 0L) default else (limit * fraction).toLong().coerceAtLeast(minimum)
    }
}
