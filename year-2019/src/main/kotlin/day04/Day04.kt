package day04

import day
import day.Input

// answer #1: 475
// answer #2: 297

fun main() = day(n = 4) {
    part1 { input ->
        parseRange(input)
            .count { password -> isValid(password) { it >= 2 } }
    }
    verify {
        expect result 475
    }

    part2 { input ->
        parseRange(input)
            .count { password -> isValid(password) { it == 2 } }
    }
    verify {
        expect result 297
    }
}

private fun parseRange(input: Input): IntRange =
    input.lines.first().split("-").map { it.toInt() }.let { [a, b] -> a..b }

private fun isValid(password: Int, rule: (Int) -> Boolean): Boolean {
    val digits = password.toString()
    if (digits.zipWithNext().any { [a, b] -> a > b }) return false
    return digits.groupBy { it }.values.any { rule(it.size) }
}
