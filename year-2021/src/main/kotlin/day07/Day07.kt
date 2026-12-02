package day07

import day
import day.Input
import kotlin.math.abs

// answer #1: 342730
// answer #2: 92335207

fun main() = day(n = 7) {
    part1 { input ->
        val [crabs, positions] = input.parse()
        positions.minOfOrNull { crabs.constantCostToPoint(it) }
    }
    verify {
        expect result 342730
    }

    part2 { input ->
        val [crabs, positions] = input.parse()
        positions.minOfOrNull { crabs.increasingCostToPoint(it) }
    }
    verify {
        expect result 92335207
    }
}

private fun Input.parse(): Pair<List<Int>, IntRange> =
    lines.first().split(",").map(String::toInt).sorted().let { crabs ->
        crabs to (crabs.first()..crabs.last())
    }

private fun List<Int>.constantCostToPoint(target: Int): Int =
    sumOf { abs(target - it) }

private fun List<Int>.increasingCostToPoint(target: Int): Int =
    map { abs(target - it) }.sumOf { it * (it + 1) / 2 }
