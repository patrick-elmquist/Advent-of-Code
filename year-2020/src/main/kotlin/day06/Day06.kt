package day06

import day
import ext.sliceByBlankLine

// Answer #1: 6249
// Answer #2: 3103

fun main() = day(n = 6) {
    part1 { input ->
        input.lines.sliceByBlankLine()
            .map { answers -> answers.joinToString("") }
            .sumOf { answers -> answers.toSet().count() }
    }
    verify {
        expect result 6249
    }

    part2 { input ->
        input.lines.sliceByBlankLine()
            .map { answers -> answers.size to answers.joinToString("") }
            .sumOf { [size, answers] ->
                answers.groupingBy { it }.eachCount().count { [_, n1] -> n1 == size }
            }
    }
    verify {
        expect result 3103
    }
}
