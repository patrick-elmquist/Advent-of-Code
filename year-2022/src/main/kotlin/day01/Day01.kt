package day01

import day
import ext.sliceByBlankLine

// answer #1: 71780
// answer #2: 212489

fun main() = day(n = 1) {
    part1 { input ->
        input.lines.sliceByBlankLine()
            .maxOfOrNull { group -> group.sumOf(String::toInt) }
    }
    verify {
        expect result 71780
    }

    part2 { input ->
        input.lines.sliceByBlankLine()
            .map { group -> group.sumOf(String::toInt) }
            .sortedDescending()
            .take(3)
            .sum()
    }
    verify {
        expect result 212489
    }
}
