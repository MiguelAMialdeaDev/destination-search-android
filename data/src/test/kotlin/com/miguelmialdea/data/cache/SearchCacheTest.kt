package com.miguelmialdea.data.cache

import com.miguelmialdea.domain.model.Destination
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TestTimeSource
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class SearchCacheTest {
    private val timeSource = TestTimeSource()
    private val cache = SearchCache(timeSource)

    private val madrid = listOf(destination(1, "Madrid"))
    private val valencia = listOf(destination(2, "Valencia"))

    @Test
    fun `empty cache returns null`() = runTest {
        assertNull(cache.get("madrid"))
    }

    @Test
    fun `stored entry is returned before ttl`() = runTest {
        cache.put("madrid", madrid)
        timeSource += 4.minutes

        assertEquals(madrid, cache.get("madrid"))
    }

    @Test
    fun `entry is still valid 1 ms before ttl`() = runTest {
        cache.put("madrid", madrid)
        timeSource += 5.minutes - 1.milliseconds

        assertEquals(madrid, cache.get("madrid"))
    }

    @Test
    fun `entry expires when ttl elapses`() = runTest {
        cache.put("madrid", madrid)
        timeSource += 5.minutes

        assertNull(cache.get("madrid"))
    }

    @Test
    fun `put after expiration stores a fresh entry`() = runTest {
        cache.put("madrid", madrid)
        timeSource += 6.minutes
        cache.put("madrid", valencia)

        assertEquals(valencia, cache.get("madrid"))
    }

    @Test
    fun `different queries do not mix`() = runTest {
        cache.put("madrid", madrid)
        cache.put("valencia", valencia)

        assertEquals(madrid, cache.get("madrid"))
        assertEquals(valencia, cache.get("valencia"))
    }

    @Test
    fun `least recently used entry is evicted when full`() = runTest {
        val smallCache = SearchCache(timeSource, maxEntries = 2)
        smallCache.put("a", madrid)
        smallCache.put("b", madrid)
        smallCache.get("a")
        smallCache.put("c", madrid)

        assertNull(smallCache.get("b"))
        assertEquals(madrid, smallCache.get("a"))
    }

    @Test
    fun `normalize trims and lowercases`() {
        assertEquals("madrid", SearchCache.normalize("  MaDrid "))
    }

    private fun destination(id: Long, name: String) = Destination(
        id = id,
        name = name,
        country = null,
        countryCode = null,
        region = null,
        latitude = 0.0,
        longitude = 0.0,
        timezone = null,
        population = null,
        elevation = null
    )
}
