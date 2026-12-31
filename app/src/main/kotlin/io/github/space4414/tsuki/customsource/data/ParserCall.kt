package io.github.space4414.tsuki.customsource.data

import kotlinx.coroutines.CancellationException

/**
 * Runs a parser operation while preserving coroutine cancellation.
 *
 * Parser failures remain available through [Result] so callers can retain
 * their existing fail-soft fallback, but cancellation must reach the caller.
 */
internal suspend inline fun <T> runCatchingCancellable(
    crossinline block: suspend () -> T,
): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
