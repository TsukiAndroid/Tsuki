package io.github.landwarderer.futon.achievements.data

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remembers WHEN each achievement was unlocked. Stored in a tiny private
 * preferences file, so no database migration is needed and it works offline.
 */
@Singleton
class AchievementStore @Inject constructor(
    @ApplicationContext context: Context,
) {

    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** False until the very first check; used so existing readers are not spammed with popups. */
    var isInitialized: Boolean
        get() = prefs.getBoolean(KEY_INITIALIZED, false)
        set(value) = prefs.edit { putBoolean(KEY_INITIALIZED, value) }

    fun unlocked(): Map<String, Long> {
        val raw = prefs.getString(KEY_UNLOCKED, null).orEmpty()
        if (raw.isEmpty()) return emptyMap()
        val result = LinkedHashMap<String, Long>()
        for (part in raw.split(';')) {
            val idx = part.indexOf('=')
            if (idx <= 0) continue
            val time = part.substring(idx + 1).toLongOrNull() ?: continue
            result[part.substring(0, idx)] = time
        }
        return result
    }

    fun saveUnlocked(map: Map<String, Long>) {
        prefs.edit {
            putString(KEY_UNLOCKED, map.entries.joinToString(";") { "${it.key}=${it.value}" })
        }
    }

    private companion object {
        const val FILE = "tsuki_achievements"
        const val KEY_UNLOCKED = "unlocked"
        const val KEY_INITIALIZED = "initialized"
 
    }
}
