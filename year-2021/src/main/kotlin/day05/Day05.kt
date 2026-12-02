package day05

import day
import ext.match
import geometry.Vec2i

// answer #1: 7142
// answer #2: 20012

private val PARSE_REGEX = """(\d+),(\d+) -> (\d+),(\d+)""".toRegex()

fun main() = day(n = 5) {
    part1 { input ->
        input.lines
            .parseStartAndEndPoints()
            .filter { [start, end] -> start.x == end.x || start.y == end.y }
            .mapLinesToPoints()
            .groupOverlappingPoints()
            .count { it.value > 1 }
    }
    verify {
        expect result 7142
    }

    part2 { input ->
        input.lines.parseStartAndEndPoints()
            .mapLinesToPoints()
            .groupOverlappingPoints()
            .count { it.value > 1 }
    }
    verify {
        expect result 20012
    }
}

private fun List<String>.parseStartAndEndPoints(): List<Pair<Vec2i, Vec2i>> =
    map { PARSE_REGEX.match(it).let { [x1, y1, x2, y2] -> Vec2i(x1, y1) to Vec2i(x2, y2) } }

private fun List<Pair<Vec2i, Vec2i>>.mapLinesToPoints() =
    flatMap { [start, end] ->
        when {
            start.x == end.x -> (start.y range end.y).map { start.x to it }
            start.y == end.y -> (start.x range end.x).map { it to start.y }
            else -> (start.x range end.x).zip(start.y range end.y)
        }
    }

private fun List<Pair<Int, Int>>.groupOverlappingPoints() =
    groupingBy { it }.eachCount()

private infix fun Int.range(other: Int) =
    if (this < other) this..other else this downTo other
