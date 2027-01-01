package io.github.space4414.tsuki.download.ui.worker

import okio.IOException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadWorkerRetryPolicyTest {

    @Test
    fun retriesIoFailuresOnlyWithinAttemptLimit() {
        assertTrue(shouldRetryDownloadWorker(IOException("network unavailable"), 0))
        assertTrue(shouldRetryDownloadWorker(IOException("network unavailable"), 2))
        assertFalse(shouldRetryDownloadWorker(IOException("network unavailable"), 3))
    }

    @Test
    fun doesNotRetryNonIoFailures() {
        assertFalse(shouldRetryDownloadWorker(IllegalStateException("invalid download state"), 0))
    }
}
