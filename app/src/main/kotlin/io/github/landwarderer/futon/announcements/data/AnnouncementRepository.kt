package io.github.landwarderer.futon.announcements.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.landwarderer.futon.core.network.BaseHttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnnouncementRepository @Inject constructor(
    @BaseHttpClient private val client: OkHttpClient,
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences("tsuki_announcements", Context.MODE_PRIVATE)
    private val refreshMutex = Mutex()
    private val feedUrl = "https://raw.githubusercontent.com/TsukiAndroid/Tsuki/announcements-feed/announcements.json"
    private val mutableAnnouncements = MutableStateFlow(loadCached())
    val announcements = mutableAnnouncements.asStateFlow()

    private fun loadCached(): List<Announcement> = runCatching {
        val raw = prefs.getString("cached_feed", null) ?: return emptyList()
        parse(raw).filterNot(::isExpired)
    }.getOrDefault(emptyList())

    val unreadCount: Int
        get() {
            val read = prefs.getStringSet("read_ids", emptySet()).orEmpty()
            return mutableAnnouncements.value.count { it.id !in read }
        }

    suspend fun refresh(force: Boolean = false): List<Announcement> = refreshMutex.withLock {
        withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (!force && now - prefs.getLong("last_check", 0L) < CHECK_INTERVAL_MS) {
            return@withContext emptyList()
        }
        runCatching {
            val request = Request.Builder().url(feedUrl).header("Cache-Control", "no-cache").build()
            client.newCall(request).execute().use { response ->
                check(response.isSuccessful) { "Announcement feed returned HTTP ${response.code}" }
                response.body?.string() ?: error("Announcement feed was empty")
            }
        }.mapCatching { raw ->
            val items = parse(raw).filterNot(::isExpired).sortedByDescending { it.publishedAt }
            val known = prefs.getStringSet("known_ids", null)
            val fresh = if (known == null) emptyList() else items.filter { it.id !in known }
            prefs.edit()
                .putString("cached_feed", raw)
                .putLong("last_check", now)
                .putStringSet("known_ids", items.map { it.id }.toSet())
                .apply()
            mutableAnnouncements.value = items
            fresh
        }.getOrElse { emptyList() }
        }
    }

    private fun isExpired(item: Announcement): Boolean {
        val expiry = item.expiresAt?.let { runCatching { Instant.parse(it) }.getOrNull() }
        return expiry?.isBefore(Instant.now()) == true
    }

    fun markRead(id: String) {
        val updated = prefs.getStringSet("read_ids", emptySet()).orEmpty().toMutableSet()
        updated.add(id)
        prefs.edit().putStringSet("read_ids", updated).apply()
    }

    fun markAllRead() {
        prefs.edit().putStringSet("read_ids", mutableAnnouncements.value.map { it.id }.toSet()).apply()
    }

    private fun parse(raw: String): List<Announcement> {
        val array = JSONObject(raw).getJSONArray("announcements")
        return (0 until array.length()).map { Announcement.fromJson(array.getJSONObject(it)) }
            .filter { it.id.isNotBlank() && it.title.isNotBlank() && it.body.isNotBlank() }
    }

    companion object {
        private const val CHECK_INTERVAL_MS = 6 * 60 * 60 * 1000L
    }
}
