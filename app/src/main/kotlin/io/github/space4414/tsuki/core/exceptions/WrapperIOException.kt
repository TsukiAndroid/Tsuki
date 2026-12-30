package io.github.space4414.tsuki.core.exceptions

import okio.IOException

class WrapperIOException(override val cause: Exception) : IOException(cause)
