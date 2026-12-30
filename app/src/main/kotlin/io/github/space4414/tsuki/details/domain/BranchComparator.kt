package io.github.space4414.tsuki.details.domain

import io.github.space4414.tsuki.core.util.LocaleStringComparator
import io.github.space4414.tsuki.details.ui.model.MangaBranch

class BranchComparator : Comparator<MangaBranch> {

	private val delegate = LocaleStringComparator()

	override fun compare(o1: MangaBranch, o2: MangaBranch): Int = delegate.compare(o1.name, o2.name)
}
