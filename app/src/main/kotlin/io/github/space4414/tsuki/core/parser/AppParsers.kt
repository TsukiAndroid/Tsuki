package io.github.space4414.tsuki.core.parser

import io.github.space4414.tsuki.core.parser.bundle.ActiveParsers
import org.koitharu.kotatsu.parsers.ParsersBundle

/**
 * Single place where the app reads the parsers it is currently using.
 * The bundle may be replaced at runtime by a verified, newer parser bundle.
 */
object AppParsers {
    val bundle: ParsersBundle
        get() = ActiveParsers.bundle
}
