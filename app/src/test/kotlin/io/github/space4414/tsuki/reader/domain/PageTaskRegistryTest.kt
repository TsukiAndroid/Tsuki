package io.github.space4414.tsuki.reader.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class PageTaskRegistryTest {

    @Test
    fun concurrentGetOrCreateCreatesOnlyOneTask() {
        val registry = PageTaskRegistry<Any>()
        val workers = 16
        val ready = CountDownLatch(workers)
        val start = CountDownLatch(1)
        val creations = AtomicInteger()
        val results = java.util.Collections.synchronizedList(mutableListOf<Any>())
        val executor = Executors.newFixedThreadPool(workers)

        try {
            repeat(workers) {
                executor.execute {
                    ready.countDown()
                    assertTrue(start.await(5, TimeUnit.SECONDS))
                    results += registry.getOrCreate(
                        key = 42L,
                        reuse = { true },
                    ) {
                        creations.incrementAndGet()
                        Any()
                    }
                }
            }

            assertTrue(ready.await(5, TimeUnit.SECONDS))
            start.countDown()
            executor.shutdown()
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS))

            assertEquals(1, creations.get())
            assertEquals(workers, results.size)
            results.forEach { assertSame(results.first(), it) }
        } finally {
            executor.shutdownNow()
        }
    }

    @Test
    fun putIfAbsentDoesNotReplaceAValidForegroundTask() {
        val registry = PageTaskRegistry<String>()
        val foreground = "foreground"
        registry.getOrCreate(7L, reuse = { true }) { foreground }

        val inserted = registry.putIfAbsent(
            key = 7L,
            isExistingValid = { true },
        ) { "prefetch" }

        assertEquals(null, inserted)
        assertEquals(foreground, registry.getOrCreate(7L, reuse = { true }) { "replacement" })
    }

    @Test
    fun invalidEntryCanBeReplaced() {
        val registry = PageTaskRegistry<String>()
        registry.getOrCreate(9L, reuse = { true }) { "old" }

        val inserted = registry.putIfAbsent(
            key = 9L,
            isExistingValid = { false },
        ) { "new" }

        assertEquals("new", inserted)
        assertEquals("new", registry.getOrCreate(9L, reuse = { true }) { "unexpected" })
    }

    @Test
    fun forceCreatesAndRegistersANewTask() {
        val registry = PageTaskRegistry<Any>()
        val first = registry.getOrCreate(11L, reuse = { true }) { Any() }
        val second = registry.getOrCreate(11L, reuse = { true }, force = true) { Any() }

        assertNotSame(first, second)
        assertSame(second, registry.getOrCreate(11L, reuse = { true }) { Any() })
    }

    @Test
    fun clearRemovesRegisteredTasks() {
        val registry = PageTaskRegistry<String>()
        registry.getOrCreate(1L, reuse = { true }) { "task" }

        registry.clear()

        assertTrue(!registry.contains(1L))
    }
}
