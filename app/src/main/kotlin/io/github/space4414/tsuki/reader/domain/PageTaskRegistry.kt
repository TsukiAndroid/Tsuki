package io.github.space4414.tsuki.reader.domain

/**
 * Thread-safe registry for page loading tasks.
 *
 * The factory is executed while holding the registry lock so concurrent callers
 * cannot create duplicate tasks for the same page.
 */
internal class PageTaskRegistry<T> {

    private val lock = Any()
    private val entries = HashMap<Long, T>()

    fun contains(key: Long): Boolean = synchronized(lock) {
        entries.containsKey(key)
    }

    fun getOrCreate(
        key: Long,
        reuse: (T) -> Boolean,
        force: Boolean = false,
        factory: (T?) -> T,
    ): T = synchronized(lock) {
        val existing = entries[key]
        if (!force && existing != null && reuse(existing)) {
            return@synchronized existing
        }
        factory(existing).also { entries[key] = it }
    }

    fun putIfAbsent(
        key: Long,
        isExistingValid: (T) -> Boolean,
        factory: () -> T,
    ): T? = synchronized(lock) {
        val existing = entries[key]
        if (existing != null && isExistingValid(existing)) {
            return@synchronized null
        }
        factory().also { entries[key] = it }
    }

    fun clear() = synchronized(lock) {
        entries.clear()
    }
}
