package day05

import day

// answer #1: 336905
// answer #2: 21985262

fun main() = day(n = 5) {
    part1 { input ->
        val instructions = input.lines.map(String::toInt).toIntArray()
        execute(instructions, newOffset = { it + 1 })
    }
    verify {
        expect result 336905
    }

    part2 { input ->
        val instructions = input.lines.map(String::toInt).toIntArray()
        execute(instructions, newOffset = { it + (if (it >= 3) -1 else 1) })
    }
    verify {
        expect result 21985262
    }
}

private fun execute(
    instructions: IntArray,
    newOffset: (Int) -> Int,
): Int {
    var index = 0
    var jumps = 0
    while (index in instructions.indices) {
        val offset = instructions[index]
        instructions[index] = newOffset(offset)
        index += offset
        jumps++
    }
    return jumps
}
