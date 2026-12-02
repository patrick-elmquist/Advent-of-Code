package day15

import day

// Answer #1: 929
// Answer #2: 16671510

fun main() = day(n = 15) {
    part1 { input ->
        val numbers = input.lines.first().split(",").map(String::toInt)
        findNthNumber(numbers, 2020)
    }
    verify {
        expect result 929
    }

    part2 { input ->
        val numbers = input.lines.first().split(",").map(String::toInt)
        findNthNumber(numbers, 30000000)
    }
    verify {
        expect result 16671510
    }
}

private fun findNthNumber(numbers: List<Int>, n: Int): Int {
    val lastSeen = numbers.dropLast(1)
        .mapIndexed { index, number -> number to index }
        .toMap().toMutableMap()
    var count = numbers.size - 1
    var previous = numbers.last()
    while (count < n - 1) {
        val next = lastSeen[previous]?.let { count - it } ?: 0
        lastSeen[previous] = count
        previous = next
        count++
    }
    return previous
}
