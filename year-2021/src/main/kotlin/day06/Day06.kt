package day06

import day
import day.Input

// answer #1: 360761
// answer #2: 1632779838045

private const val RESET_INDEX = 6

fun main() = day(n = 6) {
    part1 { input ->
        algorithm(input, days = 80)
    }
    verify {
        expect result 360761L
    }

    part2 { input ->
        algorithm(input, days = 256)
    }
    verify {
        expect result 1632779838045L
    }
}

private fun algorithm(input: Input, days: Int): Long {
    val cycles = MutableList(9) { 0L }

    input.lines.first().split(",")
        .map(String::toInt)
        .groupingBy { it }
        .eachCount()
        .forEach { [index, count] -> cycles[index] = count.toLong() }

    repeat(days) { cycles.nextDay() }

    return cycles.sumOf { it }
}

private fun MutableList<Long>.nextDay() {
    val newFishCount = removeFirst()
    set(RESET_INDEX, get(RESET_INDEX) + newFishCount)
    add(newFishCount)
}
