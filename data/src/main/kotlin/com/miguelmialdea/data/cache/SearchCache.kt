package com.miguelmialdea.data.cache

import com.miguelmialdea.domain.model.Destination
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SearchCache(
    private val timeSource: TimeSource,
    private val ttl: Duration = DEFAULT_TTL,
    private val maxEntries: Int = DEFAULT_MAX_ENTRIES
) {
    private data class Entry(val destinations: List<Destination>, val storedAt: TimeMark)

    private val mutex = Mutex()

    private val entries = object : LinkedHashMap<String, Entry>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry>): Boolean =
            size > maxEntries
    }

    suspend fun get(key: String): List<Destination>? = mutex.withLock {
        val entry = entries[key] ?: return null
        if (entry.storedAt.elapsedNow() < ttl) {
            entry.destinations
        } else {
            entries.remove(key)
            null
        }
    }

    suspend fun put(key: String, destinations: List<Destination>) {
        mutex.withLock {
            entries[key] = Entry(destinations, timeSource.markNow())
        }
    }

    companion object {
        val DEFAULT_TTL = 5.minutes
        const val DEFAULT_MAX_ENTRIES = 50

        fun normalize(query: String): String = query.trim().lowercase()
    }
}
