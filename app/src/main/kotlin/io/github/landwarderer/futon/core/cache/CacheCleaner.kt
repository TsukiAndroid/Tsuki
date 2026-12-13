package io.github.landwarderer.futon.core.cache

import android.content.Context
import coil3.ImageLoader
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.landwarderer.futon.local.data.CacheDir
import io.github.landwarderer.futon.local.data.LocalStorageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.Cache
import javax.inject.Inject
import javax.inject.Singleton

/** Clears the disk caches on demand or on the schedule the user picked. */
@Singleton
class CacheCleaner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val storageManager: LocalStorageManager,
    private val httpCache: Cache,
    private val coil: ImageLoader,
) {

    private val mutex = Mutex()

    /**
     * Clears downloaded reader pages and the network cache. Covers are only
     * removed when [includeCovers] is true. Returns how many bytes were freed.
     */
    suspend fun cleanNow(includeCovers: Boolean = !CachePolicy.keepCovers(context)): Long = mutex.withLock {
        withContext(Dispatchers.IO) {
            val before = storageManager.computeCacheSize()
            storageManager.clearCache(CacheDir.PAGES)
            runInterruptible { httpCache.evictAll() }
            if (includeCovers) {
                coil.diskCache?.clear()
                coil.memoryCache?.clear()
            }
            CachePolicy.markCleaned(context)
            (before - storageManager.computeCacheSize()).coerceAtLeast(0L)
        }
    }

    /** Runs a cleanup only when auto clean-up is on and the chosen interval has passed. */
    suspend fun runIfDue() {
        val days = CachePolicy.autoCleanupDays(context)
        if (days <= 0) return
        val last = CachePolicy.lastCleanup(context)
        if (last == 0L) {
            // Just switched on: start the timer instead of wiping the cache right away.
            CachePolicy.markCleaned(context)
            return
        }
        if (System.currentTimeMillis() - last >= days * DAY_MS) cleanNow()
    }

    private companion object {
        const val DAY_MS = 24L * 60L * 60L * 1000L
    }
}
