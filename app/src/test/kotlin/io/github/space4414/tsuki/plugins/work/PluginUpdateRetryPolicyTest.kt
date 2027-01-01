package io.github.space4414.tsuki.plugins.work

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PluginUpdateRetryPolicyTest {

    @Test
    fun retriesTransientNetworkFailuresWithinAttemptLimit() {
        assertTrue(shouldRetryPluginUpdate(IOException("network unavailable"), 0))
        assertTrue(shouldRetryPluginUpdate(IOException("network unavailable"), 2))
        assertFalse(shouldRetryPluginUpdate(IOException("network unavailable"), 3))
    }

    @Test
    fun doesNotRetryNonNetworkFailures() {
        assertFalse(shouldRetryPluginUpdate(IllegalStateException("invalid plugin metadata"), 0))
    }
}
