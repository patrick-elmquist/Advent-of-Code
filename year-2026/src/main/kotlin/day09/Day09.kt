package day09

import day
import day.grid
import ext.arrayDequeOf
import geometry.Vec2i
import util.out
import util.print

// answer #1: 7900614718
// answer #2:

fun main() = day(n = 9) {
    part1 { input ->
        val grid = input.grid
            .filter { it.value != '#' }
            .toMutableMap()
        quickRepair(grid)
        calculateScore(grid)
    }
    verify {
        expect result 7900614718L
        run test 1 expect 290521L
        run test 2 expect 50104L
        run test 3 expect 1853455L
    }

    part2 { input ->
        var grid = input.grid
            .filter { it.value != '#' }
            .toMutableMap()
        quickRepair(grid)
        grid.print { i, ch -> ch ?: '#' }
        grid = slowRepair(grid).toMutableMap()
        calculateScore(grid)
    }
    verify {
        expect result null
        run test 1 expect 662985L
        run test 3 expect 2663193L
    }
}

private fun slowRepair(grid: Map<Vec2i, Char>): Map<Vec2i, Char> {
    return rec(
        current = grid.keys.minOf { it },
        previous = null,
        grid = grid.toMutableMap(),
        visited = mutableSetOf(),
        target = grid.size,
    )!!
}

private fun quickBfs(from: Vec2i, grid: Map<Vec2i, Char>, visited: Set<Vec2i>): Boolean {
    val seen = visited.toMutableSet()
    val queue = arrayDequeOf(from)
    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()

        if (current in seen) continue

        val neighbors = current.neighbors()
            .filter { it !in seen && it in grid }
            .toList()

        seen += current

        queue += neighbors
    }

    return seen.size == grid.size
}

val leftCandidates = setOf('-', '7', 'J')
val rightCandidates = setOf('-', 'L', 'F')
val upCandidates = setOf('|', 'L', 'J')
val downCandidates = setOf('|', '7', 'F')
private fun rec(
    current: Vec2i,
    grid: MutableMap<Vec2i, Char>,
    visited: MutableSet<Vec2i>,
    target: Int,
    previous: Vec2i? = null,
    guesses: Int = 0,
): Map<Vec2i, Char>? {
//    out(visited.size, guesses)
    if (current in visited) return null

    if (visited.size + 1 == target) {
        out(current, grid[current], previous, visited.size, grid.size)
        grid.print { _, ch -> ch ?: '#' }
        println()
        return grid
    }

    val value = grid.getValue(current)
    return if (value == '.') {
        val previousValue = grid.getValue(previous!!)
        val options = when (previous) {
            current.left -> leftCandidates
            current.right -> rightCandidates
            current.up -> upCandidates
            current.down -> downCandidates
            else -> error("Unreachable $previousValue $previous")
        }

        options.firstNotNullOfOrNull { option ->
            grid[current] = option
            val next = next(grid, current, option, visited)
            if (next != null) {
                val g2 = grid.toMutableMap()
                quickRepair(g2)
                if (quickBfs(next, grid, visited)) {
                    visited += current
                    val result = rec(
                        current = next,
                        grid = g2,
                        visited = visited,
                        target = target,
                        previous = current,
                        guesses = guesses + 1,
                    )
                    if (result == null) {
                        visited -= current
                        grid[current] = '.'
                        null
                    } else {
                        result
                    }
                } else {
                    grid[current] = '.'
                    null
                }
            } else {
                grid[current] = '.'
                null
            }
        }
    } else {
        val next = next(grid, current, value, visited)
        ifOrNull(next != null) {
            visited += current
            val result = rec(
                current = next,
                grid = grid,
                visited = visited,
                target = target,
                previous = current,
                guesses = guesses + 1,
            )
            if (result == null) {
                visited -= current
                null
            } else {
                result
            }
        }
    }
}

val rightValid = setOf('.', '-', '7', 'J')
val leftValid = setOf('.', '-', 'F', 'L')
val upValid = setOf('.', '|', '7', 'F')
val downValid = setOf('.', '|', 'L', 'J')
private fun next(
    grid: Map<Vec2i, Char>,
    current: Vec2i,
    value: Char,
    visited: Set<Vec2i>,
): Vec2i? {
    val left = current.left
    val right = current.right
    val up = current.up
    val down = current.down
    val valid = mapOf(
        right to rightValid,
        left to leftValid,
        up to upValid,
        down to downValid,
    )
    val next = when (value) {
        '-' -> if (left in visited) right else left
        '|' -> if (up in visited) down else up
        'L' -> if (up in visited) right else up
        '7' -> if (left in visited) down else left
        'F' -> if (right in visited) down else right
        'J' -> if (up in visited) left else up
        else -> error("Unrecognized char: $value")
    }

    val validSet = valid.getValue(next)
    return next.takeIf { grid[it] in validSet }
}

private fun quickRepair(grid: MutableMap<Vec2i, Char>) {
    while (true) {
        val unknown = grid.entries.sortedBy { it.key }
            .filter { it.value == '.' }
            .map { it.key }

        val queue = ArrayDeque<Vec2i>().apply { addAll(unknown) }
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()

            val left = grid[current.left].takeIf { it != '#' }
            val up = grid[current.up].takeIf { it != '#' }
            val right = grid[current.right].takeIf { it != '#' }
            val down = grid[current.down].takeIf { it != '#' }

            val all = listOf(left, right, down, up)
            if (all.count { it == '.' } > 2) continue

            if (left == null && up == null && right == null && down == null)
                continue

            val upBlocked = setOf(null, 'J', 'L', '-')
            val downBlocked = setOf(null, '7', 'F', '-')
            val leftBlocked = setOf(null, '7', 'J', '|')
            val rightBlocked = setOf(null, 'F', 'L', '|')
            val char = when {
                left in leftBlocked && up in upBlocked -> 'F'
                right in rightBlocked && up in upBlocked -> '7'
                left in leftBlocked && down in downBlocked -> 'L'
                right in rightBlocked && down in downBlocked -> 'J'
                up in upBlocked && down in downBlocked -> '-'
                left in leftBlocked && right in rightBlocked -> '|'

                left in setOf('F', 'L', '-') && right in setOf('7', 'J', '-') -> '-'
                up in setOf('F', '7', '|') && down in setOf('L', 'J', '|') -> '|'

                left in setOf('-', 'F', 'L') -> {
                    when {
                        down in setOf('|', 'L', 'J') -> '7'
                        up in setOf('|', '7', 'F') -> 'J'
                        else -> null
                    }
                }

                right in setOf('-', 'J', '7') -> {
                    when {
                        down in setOf('|', 'L', 'J') -> 'F'
                        up in setOf('|', '7', 'F') -> 'L'
                        else -> null
                    }
                }


                else -> null
            }
            char?.let { grid[current] = it }
        }
        val after = grid.entries.sortedBy { it.key }
            .filter { it.value == '.' }
            .map { it.key }
        if (unknown.size == after.size) break
    }
}

private fun calculateScore(grid: Map<Vec2i, Char>): Long {
    val values = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13,
        '#' to 0,
        '.' to 0,
    )

    return grid.entries.sumOf { [p, value] ->
        val factor = 1L + p.x * 1000L + p.y
        values.getValue(value) * factor
    }
}
