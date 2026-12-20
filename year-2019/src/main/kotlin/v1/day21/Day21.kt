package v1.day21

import common.IntCode
import day

// Answer #1: 19357180
// Answer #2: 1139793906

fun main() = day(n = 21) {
    part1 { input ->
        val program = input.lines.first().split(",").map(String::toLong)
        val instructions =
            """
                OR A T
                AND B T
                AND C T
                NOT T J
                AND D J
                WALK
            """.trimIndent().map { it.code.toLong() }.toLongArray() + 10
        IntCode(program).apply { run(*instructions) }.output
    }
    verify {
        expect result 19357180L
    }

    part2 { input ->
        val program = input.lines.first().split(",").map(String::toLong)
        val instructions =
            """
                OR A T
                AND B T
                AND C T
                NOT T J
                AND D J
                NOT J T
                OR E T
                OR H T
                AND T J
                RUN
            """.trimIndent().map { it.code.toLong() }.toLongArray() + 10
        IntCode(program).apply { run(*instructions) }.output
    }
    verify {
        expect result 1139793906L
    }
}

