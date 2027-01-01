package io.github.space4414.tsuki.novel.data.download

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class NovelDownloadRetryPolicyTest {

    @Test
    fun retriesTransientIoFailuresWithinAttemptLimit() {
        assertTrue(shouldRetryNovelDownload(IOException("network unavailable"), 0))
        assertTrue(shouldRetryNovelDownload(IOException("network unavailable"), 2))
        assertFalse(shouldRetryNovelDownload(IOException("network unavailable"), 3))
    }

    @Test
    fun doesNotRetryNonIoFailures() {
        assertFalse(shouldRetryNovelDownload(IllegalStateException("invalid novel data"), 0))
    }
}
