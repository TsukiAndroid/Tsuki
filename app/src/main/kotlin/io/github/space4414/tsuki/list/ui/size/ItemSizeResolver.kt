package io.github.space4414.tsuki.list.ui.size

import android.view.View
import android.widget.TextView
import io.github.space4414.tsuki.history.ui.util.ReadingProgressView

interface ItemSizeResolver {

	val cellWidth: Int

	fun attachToView(
		view: View,
		textView: TextView?,
		progressView: ReadingProgressView?,
	)
}
