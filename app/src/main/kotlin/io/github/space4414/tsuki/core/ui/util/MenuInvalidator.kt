package io.github.space4414.tsuki.core.ui.util

import androidx.core.view.MenuHost
import kotlinx.coroutines.flow.FlowCollector

class MenuInvalidator(
	private val host: MenuHost,
) : FlowCollector<Any?> {

	override suspend fun emit(value: Any?) = host.invalidateMenu()
}
