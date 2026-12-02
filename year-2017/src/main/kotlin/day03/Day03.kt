package day03

import day
import geometry.Direction
import geometry.Vec2i

// answer #1: 371
// answer #2: 369601

fun main() = day(n = 3) {
    part1 { input ->
        val squareOne = Vec2i(0, 0)
        val [_, last] = populateGrid(
            targetValue = input.lines.first().toInt(),
            calculateValue = { map, prev, _ ->
                1 + map.getOrDefault(prev, 0)
            },
        )
        last.distanceTo(squareOne)
    }
    verify {
        expect result 371
    }

    part2 { input ->
        val [map, last] = populateGrid(
            targetValue = input.lines.first().toInt(),
            calculateValue = { map, _, next ->
                next.neighbors(diagonal = true)
                    .sumOf { map.getOrDefault(it, 0) }
            },
        )
        map[last]
    }
    verify {
        expect result 369601
    }
}

private fun populateGrid(
    targetValue: Int,
    calculateValue: (map: Map<Vec2i, Int>, prev: Vec2i, next: Vec2i) -> Int,
): Pair<Map<Vec2i, Int>, Vec2i> {
    var previous = Vec2i(0, 0)
    val map = mutableMapOf(previous to 1)
    var nextDirection = Direction.Right

    while ((map[previous] ?: 0) < targetValue) {
        val current = previous.nextInDirection(nextDirection)
        map[current] = calculateValue(map, previous, current)

        previous = current
        nextDirection = when (nextDirection) {
            Direction.Right ->
                if (current.up in map) Direction.Right else Direction.Up

            Direction.Up ->
                if (current.left in map) Direction.Up else Direction.Left

            Direction.Left ->
                if (current.down in map) Direction.Left else Direction.Down

            Direction.Down ->
                if (current.right in map) Direction.Down else Direction.Right
        }
    }
    return map to previous
}
