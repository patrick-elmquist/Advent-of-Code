package day01

import day

// answer #1: 505
// answer #2: 72330

fun main() {
    day(n = 1) {
        part1 { input ->
            input.lines.sumOf(String::toInt)
        }
        verify {
            expect result 505
        }

        part2 { input ->
            val changes = input.lines.map(String::toInt)
            var frequency = 0
            val seen = mutableSetOf<Int>()
            while (frequency !in seen) {
                seen += frequency
                frequency += changes[(seen.size - 1) % changes.size]
            }
            frequency
        }
        verify {
            expect result 72330
            run test 1 expect 2
        }
    }
}