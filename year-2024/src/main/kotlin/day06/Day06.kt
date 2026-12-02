package day06

import day
import day.grid
import geometry.Direction
import geometry.Vec2i
import geometry.nextCW

// answer #1: 4903
// answer #2: 1911

fun main() = day(n = 6) {
    part1 { input ->
        val grid = input.grid
        val guardStart = grid.entries.first { it.value == '^' }.key
        calculatePointsOnPath(guardStart, grid).size
    }
    verify {
        expect result 4903
        run test 1 expect 41
    }

    part2 { input ->
        val grid = input.grid.toMutableMap()
        val guardStart = grid.entries.first { it.value == '^' }.key
        // no point in placing an obstacle where the guard do not walk...
        (calculatePointsOnPath(guardStart, grid) - guardStart)
            .count { point ->
                grid[point] = '#'
                val hasLoop = lookForLoop(guardStart, grid)
                grid[point] = '.'
                hasLoop
            }
    }
    verify {
        expect result 1911
        run test 1 expect 6
    }
}

private fun calculatePointsOnPath(
    guard: Vec2i,
    grid: Map<Vec2i, Char>,
): Set<Vec2i> {
    var guard1 = guard
    var direction = Direction.Up
    val visited = mutableSetOf(guard1)
    while (true) {
        val next = guard1.nextInDirection(direction)
        when (grid[next]) {
            null -> break
            '#' -> direction = direction.nextCW
            else -> {
                guard1 = next
                visited.add(next)
            }
        }
    }
    return visited
}

private fun lookForLoop(
    initialGuard: Vec2i,
    grid: Map<Vec2i, Char>,
): Boolean {
    var guard = initialGuard
    var direction = Direction.Up
    val seenStates = mutableSetOf(guard to direction)
    while (true) {
        val next = guard.nextInDirection(direction)
        val state = next to direction
        if (state in seenStates) return true
        when (grid[next]) {
            null -> return false
            '#' -> direction = direction.nextCW
            else -> {
                guard = next
                seenStates += state
            }
        }
    }
}
