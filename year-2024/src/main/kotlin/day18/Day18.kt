package day18

import day
import day.Input
import ext.sliceByBlankLine
import geometry.Vec2i
import java.util.PriorityQueue

// answer #1: 314
// answer #2: 15,20

fun main() = day(n = 18) {
    part1 { input ->
        val [size, count, bytes] = parseInput(input)
        val fallenBytes = bytes.take(count)
        val grid = createGrid(size) { if (it in fallenBytes) '#' else '.' }
        grid.findShortestPath(start = Vec2i(0, 0), end = Vec2i(size, size))
    }
    verify {
        expect result 314
        run test 1 expect 22
    }

    part2 { input ->
        val [size, _, bytes] = parseInput(input)
        val [start, end] = Vec2i(0, 0) to Vec2i(size, size)
        var [min, max] = 0 to bytes.size

        while (true) {
            if (max - min <= 1) break

            val pivot = min + (max - min) / 2

            val fallenBytes = bytes.take(pivot).toSet()
            val grid = createGrid(size) { if (it in fallenBytes) '#' else '.' }

            if (grid.findShortestPath(start, end) == null) {
                max = pivot
            } else {
                min = pivot
            }
        }

        bytes[min].let { (x, y) -> "$x,$y" }
    }
    verify {
        expect result "15,20"
        run test 1 expect "6,1"
    }
}

private fun Map<Vec2i, Char>.findShortestPath(start: Vec2i, end: Vec2i): Int? {
    val distances = mutableMapOf<Vec2i, Int>().withDefault { Int.MAX_VALUE }
    distances[start] = 0

    val queue = PriorityQueue<Vec2i>(compareBy { distances[it] })
    queue.add(start)

    val visited = mutableSetOf<Vec2i>()
    while (queue.isNotEmpty()) {
        val point = queue.poll()
        val distance = distances.getValue(point)

        if (point == end) return distance

        if (point in visited) continue
        visited += point

        point.neighbors()
            .filter { this[it] == '.' }
            .forEach { n ->
                val distanceToN = distance + 1
                if (distanceToN < distances.getValue(n)) {
                    distances[n] = distanceToN
                    queue += n
                }
            }
    }

    return null
}

private fun createGrid(size: Int, transform: (Vec2i) -> Char): Map<Vec2i, Char> =
    buildMap {
        for (y in 0..size) {
            for (x in 0..size) {
                Vec2i(x, y).let { put(it, transform(it)) }
            }
        }
    }

private fun parseInput(input: Input): Triple<Int, Int, List<Vec2i>> {
    val [top, bottom] = input.lines.sliceByBlankLine()
    val [size, count] = top.first().split(',').map(String::toInt)
    val bytes = bottom.map { it.split(',').map(String::toInt).let(::Vec2i) }
    return Triple(size, count, bytes)
}
