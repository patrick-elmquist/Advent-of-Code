package day19

import day
import day.Input
import day.grid
import geometry.Direction
import geometry.Vec2i
import geometry.opposite

// answer #1: EOCZQMURF
// answer #2: 16312

fun main() = day(n = 19) {
    part1 { input ->
        val [letters, _] = followRoute(input)
        letters
    }
    verify {
        expect result "EOCZQMURF"
        run test 1 expect "ABCDEF"
    }

    part2 { input ->
        val [_, count] = followRoute(input)
        count
    }
    verify {
        expect result 16312
        run test 1 expect 38
    }
}

private fun followRoute(input: Input): Pair<String, Int> {
    val grid = input.grid.filterValues { it != ' ' }
    var letters = ""
    var steps = 0
    var direction = Direction.Down
    var current: Vec2i? = grid.keys.single { it.y == 0 }
    while (current != null) {
        steps += 1
        val [next, dir, value] = grid.next(current, direction) ?: break
        current = next
        direction = dir

        if (value.isLetter()) letters += value
    }
    return letters to steps
}

private fun Map<Vec2i, Char>.next(
    node: Vec2i,
    dir: Direction,
): Triple<Vec2i, Direction, Char>? {
    val nextNode = node.nextInDirection(dir)
    return when (val nextValue = this[nextNode] ?: return null) {
        '+' -> Triple(nextNode, resolveCrossing(dir, nextNode), nextValue)
        else -> Triple(nextNode, dir, nextValue)
    }
}

private fun Map<Vec2i, Char>.resolveCrossing(dir: Direction, node: Vec2i) =
    (Direction.entries - dir.opposite)
        .sortedBy { if (it == dir) 0 else 1 }
        .first {
            val value = this[node.nextInDirection(it)]
            when {
                value == null -> false
                value.isLetter() -> true
                else -> {
                    value in when (it) {
                        Direction.Left,
                        Direction.Right,
                            -> setOf('-', '+')

                        Direction.Up,
                        Direction.Down,
                            -> setOf('|', '+')
                    }
                }
            }
        }
