package day01

import day

// answer #1: 1390
// answer #2: 1232

fun main() = day(n = 1) {
    part1 { input ->
        val line = input.lines.first()
        calculateCaptcha(line, offset = 1)
    }
    verify {
        expect result 1390
        run test 1 expect 9
    }

    part2 { input ->
        val line = input.lines.first()
        calculateCaptcha(line, offset = line.length / 2)
    }
    verify {
        expect result 1232
        run test 2 expect 4
    }
}

private fun calculateCaptcha(line: String, offset: Int): Int =
    line.indices
        .map { i -> line[i] to line[(i + offset) % line.length] }
        .sumOf { [a, b] -> if (a == b) a.digitToInt() else 0 }
