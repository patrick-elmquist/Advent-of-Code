package day01

import day

// answer #1: 3334282
// answer #2: 4998585

fun main() = day(n = 1) {
    part1 { input ->
        input.lines.map(String::toInt).sumOf { calculateFuelCost(it) }
    }
    verify {
        expect result 3334282
        run test 1 expect 33583
    }

    part2 { input ->
        input.lines.map(String::toInt).sumOf { calculateSequence(it) }
    }
    verify {
        expect result 4998585
        run test 1 expect 50346
    }
}

private fun calculateFuelCost(i: Int): Int = i / 3 - 2

private fun calculateSequence(i: Int): Int =
    generateSequence(calculateFuelCost(i)) { calculateFuelCost(it) }
        .takeWhile { it > 0 }
        .sum()
