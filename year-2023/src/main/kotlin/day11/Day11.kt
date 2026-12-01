package day11

import day.Input
import day
import geometry.Vec2i

// answer #1: 10292708
// answer #2: 790194712336

fun main() {
    day(n = 11) {
        part1 { input ->
            calculateSumOfDistances(input, expandMultiplier = 1)
        }
        verify {
            expect result 10292708L
            run test 1 expect 374L
        }

        part2 { input ->
            calculateSumOfDistances(input, expandMultiplier = 1_000_000 - 1)
        }
        verify {
            expect result 790194712336L
        }
    }
}

private fun calculateSumOfDistances(input: Input, expandMultiplier: Int): Long {
    val galaxies = input.lines.flatMapIndexed { y, row ->
        row.mapIndexedNotNull { x, c ->
            if (c == '#') Vec2i(x, y) else null
        }
    }

    val minMaxX = galaxies.minOf(Vec2i::x)..galaxies.maxOf(Vec2i::x)
    val minMaxY = galaxies.minOf(Vec2i::y)..galaxies.maxOf(Vec2i::y)

    val emptyX = minMaxX - galaxies.map(Vec2i::x).toSet()
    val emptyY = minMaxY - galaxies.map(Vec2i::y).toSet()

    val expanded = galaxies.map { (x, y) ->
        val offsetX = emptyX.count { it < x } * expandMultiplier
        val offsetY = emptyY.count { it < y } * expandMultiplier
        Vec2i(x + offsetX, y + offsetY)
    }

    return expanded
        .flatMap { a -> expanded.map { b -> a.distanceTo(b).toLong() } }
        .sum() / 2
}
