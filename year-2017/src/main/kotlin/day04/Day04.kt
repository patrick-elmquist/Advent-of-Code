package day04

import day

// answer #1: 386
// answer #2: 208

fun main() = day(n = 4) {
    part1 { input ->
        input.lines
            .count { line ->
                val words = line.split("\\s".toRegex())
                words.size == words.distinct().size
            }
    }
    verify {
        expect result 386
    }

    part2 { input ->
        input.lines
            .count { line ->
                val words = line.split("\\s".toRegex())
                    .map { it.toCharArray().sortedArray().concatToString() }
                words.size == words.distinct().size
            }
    }
    verify {
        expect result 208
    }
}
