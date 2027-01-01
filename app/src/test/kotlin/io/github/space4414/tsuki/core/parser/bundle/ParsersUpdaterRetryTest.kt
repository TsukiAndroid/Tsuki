package io.github.space4414.tsuki.core.parser.bundle

import org.jsoup.HttpStatusException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ParsersUpdaterRetryTest {

	@Test
	fun transportFailuresAreRetriedSooner() {
		assertTrue(IOException("connection reset").isTransientParserUpdateFailure())
	}

	@Test
	fun temporaryHttpResponsesAreRetriedSooner() {
		listOf(408, 425, 429, 500, 502, 503, 504).forEach { status ->
			assertTrue(
				"HTTP $status should be considered temporary",
				HttpStatusException("temporary", status, "https://example.invalid/manifest")
					.isTransientParserUpdateFailure(),
			)
		}
	}

	@Test
	fun stableHttpResponsesKeepNormalUpdateInterval() {
		listOf(400, 401, 403, 404, 410).forEach { status ->
			assertFalse(
				"HTTP $status should not trigger accelerated retries",
				HttpStatusException("stable response", status, "https://example.invalid/manifest")
					.isTransientParserUpdateFailure(),
			)
		}
	}
}
