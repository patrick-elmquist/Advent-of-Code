package v1.day24

import day

// Answer #1: 17321586
// Answer #2:

private const val COLS = 5

fun main() = day(n = 24) {
    part1 { input ->
        var state = input.lines.joinToString(separator = "")
        val states = mutableSetOf<String>()
        while (state !in states) {
            states.add(state)
            state = state.evolve()
        }
        calculateBiodiversity(state)
    }
    verify {
        expect result 17321586
    }

    part2 {
        // TODO Part 2 to be implemented
    }
    verify {
        expect result null
    }
}

private fun calculateBiodiversity(state: String) =
        state.foldIndexed(0) { index, value, c -> value + if (c == '#') 1 shl index else 0 }

private fun String.evolve() = mapIndexed { index, c ->
    val bugCount = countAdjacentBugs(this, index)
    if (bugCount == 1 || bugCount == 2 && c == '.') '#' else '.'
}.joinToString("")

private fun countAdjacentBugs(state: String, index: Int): Int {
    val row = index / COLS
    val column = index % COLS

    val indices = mutableListOf<Int>().apply {
        if (row - 1 >= 0) add((row - 1) * COLS + column)
        if (row + 1 < state.length / COLS) add((row + 1) * COLS + column)
        if (column - 1 >= 0) add(row * COLS + column - 1)
        if (column + 1 < COLS) add(row * COLS + column + 1)
    }

    return indices.map { if (state[it] == '#') 1 else 0 }.sum()
}
