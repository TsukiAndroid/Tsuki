package io.github.space4414.tsuki.customsource

import io.github.space4414.tsuki.customsource.data.runCatchingCancellable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParserCallTest {

    @Test
    fun `ordinary parser failure remains a failed result`() = runBlocking {
        val result = runCatchingCancellable<String> {
            throw IllegalStateException("parser failed")
        }

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalStateException)
    }

    @Test
    fun `cancellation is rethrown instead of converted to failure`() = runBlocking {
        val cancellation = CancellationException("request cancelled")

        try {
            runCatchingCancellable<String> {
                throw cancellation
            }
            throw AssertionError("CancellationException should propagate")
        } catch (actual: CancellationException) {
            assertEquals(cancellation, actual)
        }
    }

    @Test
    fun `successful parser result is preserved`() = runBlocking {
        val result = runCatchingCancellable { "parsed" }

        assertEquals("parsed", result.getOrNull())
    }
}
