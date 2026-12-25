package io.github.hussainhacko_svg.tonal.widgets.clock

private val DAY_PERIOD = setOf('a', 'b', 'B')
private val HOUR = setOf('h', 'H', 'k', 'K')

/** Removes the AM/PM field from a time pattern, leaving quoted text alone. */
internal fun withoutDayPeriod(pattern: String): String {
    val periods = dayPeriodIndices(pattern).toSet()
    return pattern.filterIndexed { index, _ -> index !in periods }
        .trim { it.isWhitespace() || it == '\u202F' || it == '\u00A0' }
}

/** Positions of the AM/PM field in a time pattern. */
internal fun dayPeriodIndices(pattern: String): List<Int> {
    var quoted = false
    return pattern.indices.filter { index ->
        if (pattern[index] == '\'') quoted = !quoted
        !quoted && pattern[index] in DAY_PERIOD
    }
}

/** Puts the hour above the minutes, keeping the locale's hour style, such as "h" or "HH". */
internal fun stacked(pattern: String): String {
    return "${hourOnly(pattern)}\nmm"
}

/** The hour in the locale's own style, such as "h" or "HH". */
internal fun hourOnly(pattern: String): String = pattern.dropWhile { it !in HOUR }.takeWhile { it in HOUR }
