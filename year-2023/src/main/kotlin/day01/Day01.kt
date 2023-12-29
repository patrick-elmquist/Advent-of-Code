package day01

import day.Input
import day.day

// answer #1: 55834
// answer #2: 53221

fun main() = day(n = 1) {
    solvePart1 { input ->
        input.lines.sumOf { line ->
            line.mapNotNull(Char::digitToIntOrNull).let { it.first() * 10 + it.last() }
        }
    }
    verify {
        breakAfterTest = true
        expect result 55_834
        run test 1 expect 141
    }

    solvePart2 { input ->
        val numberMap = listOf("one", "two", "three", "four", "five", "six", "seven", "eight", "nine")
            .flatMapIndexed { i, number -> listOf((i + 1).toString() to i + 1, number to i + 1) }
            .toMap()

        input.lines.sumOf { line ->
            val first = numberMap.minBy { (it, _) -> line.indexOfOrNull(it) ?: Int.MAX_VALUE }
            val last = numberMap.maxBy { (it, _) -> line.lastIndexOfOrNull(it) ?: Int.MIN_VALUE }
            first.value * 10 + last.value
        }
    }
    verify {
        expect result 53_220
        run test 2 expect 281
    }
}

class Day01(private val input: Input) {

    fun solvePart1(): Int {
        return input.lines.sumOf { line ->
            line.mapNotNull(Char::digitToIntOrNull).let { it.first() * 10 + it.last() }
        }
    }

    fun solvePart2(): Int {
        val numberMap = listOf("one", "two", "three", "four", "five", "six", "seven", "eight", "nine")
            .flatMapIndexed { i, number -> listOf((i + 1).toString() to i + 1, number to i + 1) }
            .toMap()

        return input.lines.sumOf { line ->
            val first = numberMap.minBy { (it, _) -> line.indexOfOrNull(it) ?: Int.MAX_VALUE }
            val last = numberMap.maxBy { (it, _) -> line.lastIndexOfOrNull(it) ?: Int.MIN_VALUE }
            first.value * 10 + last.value
        }
    }
}

private fun String.indexOfOrNull(item: String) = indexOf(item).takeIf { it >= 0 }
private fun String.lastIndexOfOrNull(item: String) = lastIndexOf(item).takeIf { it >= 0 }
