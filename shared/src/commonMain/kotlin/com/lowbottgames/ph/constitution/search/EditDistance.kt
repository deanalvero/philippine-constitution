package com.lowbottgames.ph.constitution.search

import kotlin.math.min

internal fun editDistance(first: String, second: String): Int {
    var beforePrevious = IntArray(second.length + 1)
    var previous = IntArray(second.length + 1) { it }
    for (row in 1..first.length) {
        val current = IntArray(second.length + 1)
        current[0] = row
        for (column in 1..second.length) {
            val substitution = if (first[row - 1] == second[column - 1]) 0 else 1
            var distance = min(
                min(previous[column] + 1, current[column - 1] + 1),
                previous[column - 1] + substitution,
            )
            val isSwapped = row > 1 && column > 1 &&
                first[row - 1] == second[column - 2] && first[row - 2] == second[column - 1]
            if (isSwapped) distance = min(distance, beforePrevious[column - 2] + 1)
            current[column] = distance
        }
        beforePrevious = previous
        previous = current
    }
    return previous[second.length]
}
