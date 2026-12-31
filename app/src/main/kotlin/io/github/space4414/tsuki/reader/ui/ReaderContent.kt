package io.github.space4414.tsuki.reader.ui

import io.github.space4414.tsuki.reader.ui.pager.ReaderPage

data class ReaderContent(
	val pages: List<ReaderPage>,
	val state: ReaderState?
)