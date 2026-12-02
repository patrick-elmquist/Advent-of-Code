package day11

import day
import day.Input
import geometry.Vec2i
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max

// answer #1: 707
// answer #2: 1490

fun main() = day(n = 11) {
    part1 { input ->
        val [distance, _] = navigateGrid(input)
        distance
    }
    verify {
        expect result 707
        run test 1 expect 2
        run test 2 expect 3
    }

    part2 { input ->
        val [_, maxDistance] = navigateGrid(input)
        maxDistance
    }
    verify {
        expect result 1490
    }
}

private fun navigateGrid(
    input: Input,
): Pair<Int, Int> {
    val start = Vec2i(0, 0)
    var position = start
    var max = Int.MIN_VALUE

    input.lines.first().split(",").forEach { dir ->
        position += when (dir) {
            "nw" -> Vec2i(-1, -1)
            "n" -> Vec2i(0, -2)
            "ne" -> Vec2i(1, -1)


            "se" -> Vec2i(1, 1)
            "s" -> Vec2i(0, 2)
            "sw" -> Vec2i(-1, 1)

            else -> error("Unrecognised dir: $dir")
        }
        max = max(max, start.hexDistance(position))
    }

    return start.hexDistance(position) to max
}

private fun Vec2i.hexDistance(position: Vec2i): Int =
    ceil((abs(position.x - x) + abs(position.y - y)) / 2f).toInt()

