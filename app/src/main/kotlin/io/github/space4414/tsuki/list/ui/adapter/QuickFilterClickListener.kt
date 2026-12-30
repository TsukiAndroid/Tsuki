package io.github.space4414.tsuki.list.ui.adapter

import io.github.space4414.tsuki.list.domain.ListFilterOption

interface QuickFilterClickListener {

	fun onFilterOptionClick(option: ListFilterOption)
}
