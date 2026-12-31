package io.github.space4414.tsuki.core.exceptions

class SyncApiException(
	message: String,
	val code: Int,
) : RuntimeException(message)
