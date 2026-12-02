package day04

import day
import ext.grid
import geometry.Vec2i

// answer #1: 2654
// answer #2: 1990

fun main() = day(n = 4) {
    part1 { input ->
        val grid = input.lines.grid
        val pattern = "XMAS"
        grid.keys.sumOf { point ->
            listOf(
                verticalPoints,
                horizontalPoints,
                diagonalLeftPoints,
                diagonalRightPoints,
            ).count { direction -> grid.check(point, direction, pattern) }
        }
    }
    verify {
        expect result 2654
        run test 1 expect 18
    }

    part2 { input ->
        val grid = input.lines.grid
        val pattern = "MAS"
        val centerOffset = Vec2i(1, 1)
        grid.keys.count { point ->
            if (grid[point + centerOffset] == 'A') {
                val topRightPoint = point.copy(x = point.x + 2)
                val left = grid.check(topRightPoint, diagonalLeftPoints.take(2), pattern)
                val right = grid.check(point, diagonalRightPoints.take(2), pattern)
                left && right
            } else {
                false
            }
        }
    }
    verify {
        expect result 1990
        run test 1 expect 9
    }
}

private val horizontalPoints = sequenceOf(
    Vec2i(1, 0),
    Vec2i(2, 0),
    Vec2i(3, 0),
)

private val verticalPoints = sequenceOf(
    Vec2i(0, 1),
    Vec2i(0, 2),
    Vec2i(0, 3),
)

private val diagonalLeftPoints = sequenceOf(
    Vec2i(-1, 1),
    Vec2i(-2, 2),
    Vec2i(-3, 3),
)

private val diagonalRightPoints = sequenceOf(
    Vec2i(1, 1),
    Vec2i(2, 2),
    Vec2i(3, 3),
)

private fun Map<Vec2i, Char>.check(
    point: Vec2i,
    directions: Sequence<Vec2i>,
    pattern: String,
): Boolean {
    val c = get(point)
    if (c == pattern.first() || c == pattern.last()) {
        val string = buildString {
            append(c)
            directions
                .map { it + point }
                .forEach { p ->
                    if (p in this@check) {
                        append(getValue(p))
                    } else {
                        return false
                    }
                }
        }
        return string in setOf(pattern, pattern.reversed())
    } else {
        return false
    }
}

