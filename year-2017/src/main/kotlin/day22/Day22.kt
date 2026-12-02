package day22

import day
import day.Input
import day.grid
import geometry.Direction
import geometry.Vec2i
import geometry.nextCCW
import geometry.nextCW
import geometry.opposite

// answer #1: 5552
// answer #2: 2511527

fun main() = day(n = 22) {
    part1 { input ->
        val [grid, start] = parseGrid(input)
        solve1(
            grid = grid.keys.toMutableSet(),
            start = start,
            n = 10_000,
        )
    }
    verify {
        expect result 5552
        run test 1 expect 5587
    }

    part2 { input ->
        val [grid, start] = parseGrid(input)
        solve2(
            grid = grid.toMutableMap(),
            start = start,
            n = 10_000_000,
        )
    }
    verify {
        expect result 2511527
        run test 1 expect 2511944
    }
}

private fun parseGrid(input: Input): Pair<Map<Vec2i, Char>, Vec2i> {
    val grid = input.grid
    val centerX = grid.maxOf { it.key.x } / 2
    val centerY = grid.maxOf { it.key.y } / 2
    val start = Vec2i(centerX, centerY)
    return Pair(grid.filterValues { it == '#' }, start)
}

private fun solve1(
    grid: MutableSet<Vec2i>,
    start: Vec2i,
    n: Int,
): Int {
    var direction = Direction.Up
    var current = start
    var causedInfection = 0
    repeat(n) {
        when (current in grid) {
            true -> {
                grid -= current
                direction = direction.nextCW
            }

            false -> {
                grid += current
                direction = direction.nextCCW
                causedInfection++
            }
        }

        current = current.nextInDirection(direction)
    }

    return causedInfection
}

private fun solve2(
    grid: MutableMap<Vec2i, Char>,
    start: Vec2i,
    n: Int,
): Int {
    var direction = Direction.Up
    var current = start
    var causedInfection = 0
    repeat(n) {
        val state = grid[current]

        when (state) {
            null -> {
                grid[current] = 'W'
                direction = direction.nextCCW
            }
            'W' -> {
                grid[current] = '#'
                causedInfection++
            }
            '#' -> {
                grid[current] = 'F'
                direction = direction.nextCW
            }
            'F' -> {
                grid -= current
                direction = direction.opposite
            }
        }

        current = current.nextInDirection(direction)
    }

    return causedInfection
}

