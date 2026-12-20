package v1.day09

import common.IntCode
import day

// Answer #1: 2316632620
// Answer #2: 78869

fun main() = day(n = 9) {
    part1 { input ->
        val instructions = input.lines.first().split(",").map(String::toLong)
        IntCode(instructions).run(1).also { check(it == 2316632620L) }
    }
    verify {
        expect result 2316632620L
    }

    part2 { input ->
        val instructions = input.lines.first().split(",").map(String::toLong)
        IntCode(instructions).run(2).also { check(it == 78869L) }
    }
    verify {
        expect result 78869L
    }
}
