package v1.day05

import common.IntCode
import day

// Answer #1: 14155342
// Answer #2: 8684145

fun main() = day(n = 5) {
    part1 { input ->
        val instructions = input.lines.first().split(",").map(String::toLong)
        IntCode(instructions).run(1)
    }
    verify {
        expect result 14155342L
    }

    part2 { input ->
        val instructions = input.lines.first().split(",").map(String::toLong)
        IntCode(instructions).run(5)
    }
    verify {
        expect result 8684145L
    }
}

