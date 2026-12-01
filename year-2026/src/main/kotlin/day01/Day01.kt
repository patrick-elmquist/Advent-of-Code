package day01

import day.Input
import day.day

// answer #1:
// answer #2:

fun main() {
    day(n = 1) {
        part1 { input ->
            countAndSortIds(input)
                .take(3)
                .reduce(Long::times)
        }
        verify {
            expect result 369234600L
            run test 1 expect 186276L
        }

        part2 { input ->
            countAndSortIds(input)
                .takeLast(3)
                .reduce(Long::times)
        }
        verify {
            expect result 449414595L
            run test 1 expect 193050L
        }
    }
}

private fun countAndSortIds(input: Input): List<Long> =
    input.lines
        .groupingBy(String::toLong)
        .eachCount()
        .toList()
        .sortedByDescending { it.second }
        .map { it.first }