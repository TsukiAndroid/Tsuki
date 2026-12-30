@file:Suppress("UnusedReceiverParameter")

package io.github.landwarderer.futon.core.util.ext

import io.github.space4414.tsuki.core.util.ext.assertNotInMainThread as tsukiAssertNotInMainThread
import io.github.space4414.tsuki.core.util.ext.printStackTraceDebug as tsukiPrintStackTraceDebug

/** Temporary compatibility bridge while callers migrate to the Tsuki namespace. */
@Suppress("NOTHING_TO_INLINE")
inline fun Throwable.printStackTraceDebug() = Unit
fun Throwable.printStackTraceDebug(tag: String) = Unit
fun Throwable.printStackTraceDebug(tag: String, source: String) = Unit
fun assertNotInMainThread() = Unit
