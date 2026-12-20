package day02

import day

// answer #1: 11590668
// answer #2: 2254

fun main() = day(n = 2) {
    part1 { input ->
        val instructions = input.lines.first().split(",").map(String::toInt)
        runProgram(instructions, 12, 2)
    }
    verify {
        expect result 11590668
    }

    part2 { input ->
        val instructions = input.lines.first().split(",").map(String::toInt)
        val target = 19690720
        for (noun in 0..99) for (verb in 0..99) {
            if (runProgram(instructions, noun, verb) == target) {
                return@part2 100 * noun + verb
            }
        }
    }
    verify {
        expect result 2254
    }
}

private fun runProgram(instructions: List<Int>, noun: Int, verb: Int): Int {
    val instructions = instructions.toMutableList()
    instructions[1] = noun
    instructions[2] = verb

    var pointer = 0
    while (instructions[pointer] != 99) {
        val opCode = instructions[pointer]
        val a = instructions[instructions[pointer + 1]]
        val b = instructions[instructions[pointer + 2]]
        val address = instructions[pointer + 3]
        instructions[address] = when (opCode) {
            1 -> a + b
            2 -> a * b
            else -> error("Invalid instruction '$instructions'")
        }
        pointer += 4
    }
    return instructions[0]
}
