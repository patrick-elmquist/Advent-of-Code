package day25

import day
import ext.sliceByBlankLine

// answer #1: 2870
// answer #2: N/A

fun main() = day(n = 25) {
    part1 { input ->
        val lines = input.lines
        val start = lines[0].dropLast(1).last()
        val steps = lines[1].split(" ").dropLast(1).last().toInt()

        val states = lines.drop(3).sliceByBlankLine().associate { state ->
            val name = state[0].dropLast(1).last()
            val operations = state.drop(1).chunked(4).map { operation ->
                Operation(
                    value = if ('1' in operation[1]) 1 else 0,
                    offset = if ("right" in operation[2]) 1 else -1,
                    next = operation[3].dropLast(1).last(),
                )
            }
            name to operations
        }

        executeSteps(states = states, initialState = start, steps = steps)
    }
    verify {
        expect result 2870
        run test 1 expect 3
    }

    part2 {
        // noop
    }
    verify {
        expect result Unit
    }
}

private data class Operation(val value: Int, val offset: Int, val next: Char)

private fun executeSteps(
    states: Map<Char, List<Operation>>,
    initialState: Char,
    steps: Int,
): Int {
    val line = mutableSetOf<Int>()
    var current = 0 to initialState
    repeat(steps) {
        val [index, state] = current
        val currentValue = if (index in line) 1 else 0
        val operations = states.getValue(state)
        val (value, offset, next) = operations[currentValue]
        if (value == 1) line += index else line -= index
        current = index + offset to next
    }
    return line.size
}
