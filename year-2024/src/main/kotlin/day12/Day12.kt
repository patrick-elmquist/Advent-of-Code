package day12

import day
import day.grid
import ext.arrayDequeOf
import geometry.Vec2i

// answer #1: 1387004
// answer #2: 844198

fun main() = day(n = 12) {
    part1 { input ->
        val map = input.grid
        getRegionsAndPerimeters(map)
            .sumOf { [perimeter, region] -> region.size * perimeter }
    }
    verify {
        expect result 1387004
        run test 1 expect 140
        run test 2 expect 1930
    }

    part2 { input ->
        val map = input.grid
        getRegionsAndPerimeters(map)
            .sumOf { [_, region] -> region.size * countSides(region) }
    }
    verify {
        expect result 844198
        run test 1 expect 80
        run test 9 expect 946
    }
}

private fun getRegionsAndPerimeters(map: Map<Vec2i, Char>): List<Pair<Int, Set<Vec2i>>> {
    val queue = ArrayDeque(map.keys)
    val visited = mutableSetOf<Vec2i>()
    val regions = mutableListOf<Pair<Int, Set<Vec2i>>>()

    while (queue.isNotEmpty()) {
        val tile = queue.removeFirst()
        if (tile in visited) continue
        val [perimeter, includes] = floodFill(tile, map)
        regions += perimeter to includes
        visited += includes
    }

    return regions
}

private fun floodFill(point: Vec2i, map: Map<Vec2i, Char>): Pair<Int, Set<Vec2i>> {
    val queue = arrayDequeOf(point)
    val visited = mutableSetOf<Vec2i>()
    var perimeter = 0
    while (queue.isNotEmpty()) {
        val tile = queue.removeFirst()

        if (tile in visited) continue
        visited += tile

        val value = map.getValue(tile)
        val neighbors = tile.neighbors()
        perimeter += neighbors.count { map[it] != value }
        queue.addAll(neighbors.filter { map[it] == value }.filter { it !in visited })
    }
    return perimeter to visited
}

private fun countSides(region: Set<Vec2i>): Int {
    val top = mutableListOf<Vec2i>()
    val bottom = mutableListOf<Vec2i>()
    val start = mutableListOf<Vec2i>()
    val end = mutableListOf<Vec2i>()

    region.forEach { point ->
        val above = point.up
        if (above !in region) top += above
        val below = point.down
        if (below !in region) bottom += below
        val left = point.left
        if (left !in region) start += left
        val right = point.right
        if (right !in region) end += right
    }

    var sides = 0
    sides += countSides(top, groupBy = Vec2i::y, checkValue = Vec2i::x)
    sides += countSides(bottom, groupBy = Vec2i::y, checkValue = Vec2i::x)
    sides += countSides(start, groupBy = Vec2i::x, checkValue = Vec2i::y)
    sides += countSides(end, groupBy = Vec2i::x, checkValue = Vec2i::y)
    return sides
}

private fun countSides(
    points: List<Vec2i>,
    groupBy: (Vec2i) -> Int,
    checkValue: (Vec2i) -> Int,
) = points.groupBy(groupBy)
    .entries
    .map { it.value.map(checkValue).sorted() }
    .sumOf { 1 + it.zipWithNext().count { [a, b] -> a + 1 != b } }

