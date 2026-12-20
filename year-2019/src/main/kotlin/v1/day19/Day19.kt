package v1.day19

import common.IntCode
import day

// Answer #1: 211
// Answer #2: 8071006

fun main() = day(n = 19) {
    part1 { input ->
        val program = input.lines.first().split(",").map(String::toLong)
        val range = 0L until 50L
        range.sumOf { x -> range.sumOf { y -> IntCode(program).run(x, y) } }
    }
    verify {
        expect result 211L
    }

    part2 { input ->
        val program = input.lines.first().split(",").map(String::toLong)
        var x = 500L
        var y = 0L
        while (true) {
            if (detectBeam(program, x, y)) {
                if (detectBeam(program, x - 99, y + 99)) {
                    break
                } else {
                    x++
                }
            } else {
                y++
            }
        }
        10000 * (x - 99) + y
    }
    verify {
        expect result 8071006L
    }
}

private fun detectBeam(instructions: List<Long>, x: Long, y: Long) = IntCode(instructions).run(x, y) == 1L
