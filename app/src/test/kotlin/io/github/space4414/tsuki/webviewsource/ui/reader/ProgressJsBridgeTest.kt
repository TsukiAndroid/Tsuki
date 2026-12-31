package io.github.space4414.tsuki.webviewsource.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressJsBridgeTest {

    @Test
    fun reportScrollAcceptsOnlyValidPercentages() {
        val reported = mutableListOf<Float>()
        val bridge = ProgressJsBridge { reported.add(it) }

        bridge.reportScroll(0)
        bridge.reportScroll(50)
        bridge.reportScroll(100)
        bridge.reportScroll(-1)
        bridge.reportScroll(101)

        assertEquals(listOf(0f, 0.5f, 1f), reported)
    }
}
