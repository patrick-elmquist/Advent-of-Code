package day11

import day
import day.Input
import geometry.Vec2i

// answer #1: 1773
// answer #2: 494

private typealias Matrix = MutableMap<Vec2i, Int>

fun main() = day(n = 11) {
    part1 { input ->
        val matrix = input.parseMatrix()
        generateSequence { matrix.nextStep() }.take(100).sum()
    }
    verify {
        expect result 1773
    }

    part2 { input ->
        val matrix = input.parseMatrix()
        1 + generateSequence { matrix.nextStep().takeUnless { matrix.isAllZeros() } }.count()
    }
    verify {
        expect result 494
    }
}

private fun Input.parseMatrix() =
    lines.flatMapIndexed { y, row -> row.mapIndexed { x, c -> Vec2i(x, y) to c.digitToInt() } }
        .toMap()
        .toMutableMap()

private fun Matrix.nextStep() = incrementLevels().executeFlashes().resetFlashed()

private fun Matrix.incrementLevels() = onEach { merge(it.key, 1, Integer::sum) }

private fun Matrix.executeFlashes(): Matrix {
    val visited = mutableSetOf<Vec2i>()
    val queue = filter { it.value > 9 }.map { it.key }.toMutableList()
    while (queue.isNotEmpty()) {
        val octopus = queue.removeFirst()

        if (octopus in visited) continue

        visited += octopus

        queue += octopus.neighbors(diagonal = true)
            .filter { neighbor -> neighbor in this }
            .onEach { neighbor -> merge(neighbor, 1, Integer::sum) }
            .filter { getValue(it) > 9 && it !in visited }
    }
    return this
}

private fun Matrix.resetFlashed() = filter { it.value > 9 }.onEach { set(it.key, 0) }.count()

private fun Matrix.isAllZeros() = all { it.value == 0 }
