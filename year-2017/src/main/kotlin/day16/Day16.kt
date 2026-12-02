package day16

import day

// answer #1: bijankplfgmeodhc
// answer #2: bpjahknliomefdgc

fun main() = day(n = 16) {
    part1 { input ->
        val moves = input.lines.first().split(",")
        val programs = ('a'..'p').toList().toCharArray()

        val root = performDance(programs, moves, 0)
        buildString(programs, root)
    }
    verify {
        expect result "bijankplfgmeodhc"
    }

    part2 { input ->
        val moves = input.lines.first().split(",")
        val programs = ('a'..'p').toList().toCharArray()
        val initialState = buildString(programs, 0)

        val seenStates = mutableListOf(initialState)
        var root = 0
        while (true) {
            root = performDance(programs, moves, root)
            val state = buildString(programs, root)
            if (state == seenStates.first()) break
            seenStates += state
        }

        seenStates[1_000_000_000 % seenStates.size]
    }
    verify {
        expect result "bpjahknliomefdgc"
    }
}

private fun buildString(programs: CharArray, root: Int): String {
    return buildString {
        repeat(programs.size) {
            append(programs[(root + it) % programs.size])
        }
    }
}

private fun performDance(
    array: CharArray,
    moves: List<String>,
    root: Int = 0,
): Int {
    var root = root
    for (move in moves) {
        when (move.first()) {
            's' -> {
                root = (root - move.drop(1).toInt()).mod(array.size)
            }

            'x' -> {
                val [aIdx, bIdx] = move.drop(1).split('/').map(String::toInt)
                val a = (root + aIdx).mod(array.size)
                val b = (root + bIdx).mod(array.size)
                array[a] = array[b].also { array[b] = array[a] }
            }

            'p' -> {
                val [aCh, bCh] = move.drop(1).split('/').map { it.first() }
                val a = array.indexOfFirst { it == aCh }
                val b = array.indexOfFirst { it == bCh }
                array[a] = array[b].also { array[b] = array[a] }
            }
        }
    }
    return root
}
