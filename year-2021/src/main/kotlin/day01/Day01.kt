package day01

import day

// answer #1: 1228
// answer #2: 1257

fun main() = day(n = 1) {
    part1 { input ->
        input.lines.map(String::toInt)
            .zipWithNext()
            .count { [a, b] -> b > a }
    }
    verify {
        expect result 1228
    }

    part2 { input ->
        input.lines.map(String::toInt)
            .windowed(size = 4)
            .zipWithNext()
            .count { [a, b] -> b.sum() > a.sum() }
    }
    verify {
        expect result 1257
    }
}
