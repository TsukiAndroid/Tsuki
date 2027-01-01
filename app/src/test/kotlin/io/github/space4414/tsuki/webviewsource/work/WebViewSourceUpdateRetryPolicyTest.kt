package io.github.space4414.tsuki.webviewsource.work

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class WebViewSourceUpdateRetryPolicyTest {

    @Test
    fun retriesNetworkFailuresWithinAttemptLimit() {
        assertTrue(shouldRetryWebViewSourceUpdate(IOException("network unavailable"), 0))
        assertTrue(shouldRetryWebViewSourceUpdate(IOException("network unavailable"), 2))
        assertFalse(shouldRetryWebViewSourceUpdate(IOException("network unavailable"), 3))
    }

    @Test
    fun doesNotRetryNonNetworkFailures() {
        assertFalse(shouldRetryWebViewSourceUpdate(IllegalArgumentException("invalid URL pattern"), 0))
    }
}
