package v1.day02

import common.IntCode
import day

// Answer #1: 11590668
// Answer #2: 2254

fun main() = day(n = 2) {
    part1 { input ->
        val program = input.lines.first().split(",").map(String::toLong)
        run(program, 12, 2)
    }
    verify {
        expect result 11590668L
    }

    part2 { input ->
        val program = input.lines.first().split(",").map(String::toLong)
        (0L..99L).flatMap { noun -> (0L..99L).map { verb -> noun to verb } }
            .first { [noun, verb] -> run(program, noun, verb) == 19690720L }
            .let { [noun, verb] -> 100L * noun + verb }
    }
    verify {
        expect result 2254L
    }
}

private fun run(input: List<Long>, noun: Long, verb: Long): Long {
    val instructions = input.toMutableList().also {
        it[1] = noun
        it[2] = verb
    }
    return IntCode(instructions).apply { run() }.memory[0]
}
