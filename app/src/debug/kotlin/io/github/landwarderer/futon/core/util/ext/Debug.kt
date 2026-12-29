package io.github.landwarderer.futon.core.util.ext

import io.github.space4414.tsuki.core.util.ext.assertNotInMainThread as tsukiAssertNotInMainThread
import io.github.space4414.tsuki.core.util.ext.printStackTraceDebug as tsukiPrintStackTraceDebug

/** Temporary compatibility bridge while callers migrate to the Tsuki namespace. */
fun Throwable.printStackTraceDebug() = this.tsukiPrintStackTraceDebug()
fun Throwable.printStackTraceDebug(tag: String) = this.tsukiPrintStackTraceDebug(tag)
fun Throwable.printStackTraceDebug(tag: String, source: String) = this.tsukiPrintStackTraceDebug(tag, source)
fun assertNotInMainThread() = tsukiAssertNotInMainThread()
