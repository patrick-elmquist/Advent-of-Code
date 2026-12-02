package day08

import day
import day.Input
import kotlin.math.max

// answer #1: 4888
// answer #2: 7774

fun main() = day(n = 8) {
    part1 { input ->
        val [endMax, _] = runInstructions(input)
        endMax
    }
    verify {
        expect result 4888L
        run test 1 expect 1L
    }

    part2 { input ->
        val [_, allTimeMax] = runInstructions(input)
        allTimeMax
    }
    verify {
        expect result 7774L
        run test 1 expect 10L
    }
}

private fun runInstructions(input: Input): Pair<Long, Long> {
    var allTimeMax = Long.MIN_VALUE
    val registers = mutableMapOf<String, Long>()
    input.lines.forEach { line ->
        val instr = line.split(" ")

        val a = registers[instr[4]] ?: 0
        val b = instr[6].toLong()
        val shouldRun = when (instr[5]) {
            ">" -> a > b
            ">=" -> a >= b
            "<" -> a < b
            "<=" -> a <= b
            "==" -> a == b
            "!=" -> a != b
            else -> error("Invalid instruction: $instr")
        }

        if (shouldRun) {
            val value = instr[2].toLong() * if (instr[1] == "inc") 1 else -1
            registers.merge(instr[0], value, Long::plus)
                ?.let { allTimeMax = max(allTimeMax, it) }
        }
    }

    return registers.values.max() to allTimeMax
}
