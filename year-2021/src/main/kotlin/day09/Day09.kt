package day09

import day
import day.Input
import geometry.Vec2i

// answer #1: 508
// answer #2: 1564640

fun main() = day(n = 9) {
    part1 { input ->
        val points = input.parsePointHeightMap()
        points.filter { [point, height] ->
            point.neighbors()
                .mapNotNull { points[it] }
                .all { height < it }
        }.values.sumOf { height -> 1 + height }
    }
    verify {
        expect result 508
    }

    part2 { input ->
        val points = input.parsePointHeightMap()
        val visited = mutableSetOf<Vec2i>()
        points.keys
            .map { point -> points.calculateBasinForPoint(point, visited) }
            .sorted()
            .takeLast(3)
            .reduce { a, b -> a * b }
    }
    verify {
        expect result 1564640
    }
}

private fun Input.parsePointHeightMap(): Map<Vec2i, Int> =
    lines.flatMapIndexed { y, row ->
        row.mapIndexed { x, height -> Vec2i(x, y) to height.digitToInt() }
    }.toMap()

private fun Map<Vec2i, Int>.calculateBasinForPoint(point: Vec2i, visited: MutableSet<Vec2i>): Int =
    when {
        point in visited -> 0
        point !in this -> 0
        get(point) == 9 -> 0
        else -> {
            visited += point
            1 + point.neighbors().sumOf { calculateBasinForPoint(it, visited) }
        }
    }
