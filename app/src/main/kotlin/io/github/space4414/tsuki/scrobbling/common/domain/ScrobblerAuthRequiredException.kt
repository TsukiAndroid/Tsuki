package io.github.space4414.tsuki.scrobbling.common.domain

import okio.IOException
import io.github.space4414.tsuki.scrobbling.common.domain.model.ScrobblerService

class ScrobblerAuthRequiredException(
	val scrobbler: ScrobblerService,
) : IOException()
