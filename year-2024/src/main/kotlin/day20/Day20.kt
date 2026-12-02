package day20

import day
import ext.grid
import geometry.Vec2i
import java.util.PriorityQueue

// answer #1: 1452
// answer #2: 999556

fun main() = day(n = 20) {
    part1 { input ->
        countCheats(grid = input.lines.grid, maxCheatsAllowed = 2)
            .filterKeys { it >= 100 }
            .values
            .sum()
    }
    verify {
        expect result 1452
        run test 1 expect 0
    }

    part2 { input ->
        val threshold = if (input.lines.first().length > 20) 100 else 50
        countCheats(grid = input.lines.grid, maxCheatsAllowed = 20)
            .filterKeys { it >= threshold }
            .values
            .sum()
    }
    verify {
        expect result 999556
        run test 1 expect 285
    }
}

private val validTiles = setOf('.', 'S', 'E')
private fun countCheats(
    grid: Map<Vec2i, Char>,
    maxCheatsAllowed: Int,
): Map<Int, Int> {
    val distances = grid.calculateDistances()
    val shortest = distances.values.max()
    val searchArea = createSearchArea(radius = maxCheatsAllowed)
    return buildMap {
        distances.entries
            .sortedByDescending { [_, steps] -> steps }
            .forEachIndexed { steps, [point, _] ->
                searchArea.map { it + point }
                    .filter { grid[it] in validTiles }
                    .forEach { destination ->
                        val distanceToEnd = distances.getValue(destination)
                        val total = steps + distanceToEnd + destination.distanceTo(point)
                        merge(shortest - total, 1, Int::plus)
                    }
            }
    }
}

private fun Map<Vec2i, Char>.calculateDistances(): Map<Vec2i, Int> {
    val start = entries.first { it.value == 'S' }.key
    val end = entries.first { it.value == 'E' }.key

    val distances = mutableMapOf(end to 0)
    val queue = PriorityQueue<Vec2i>(compareBy { distances[it] })
    queue.add(end)

    var previous: Vec2i? = null
    while (queue.isNotEmpty()) {
        val point = queue.poll()

        if (point == start) break

        point.neighbors()
            .first { this[it] in validTiles && it != previous }
            .let { next ->
                distances[next] = distances.getValue(point) + 1
                queue += next
            }

        previous = point
    }

    return distances.toMap()
}

private fun createSearchArea(radius: Int): List<Vec2i> = buildList {
    for (y in -radius..radius) {
        for (x in -radius..radius) {
            val p = Vec2i(x, y)
            if (p != Vec2i.Zero && p.distanceTo(Vec2i.Zero) <= radius) {
                add(p)
            }
        }
    }
}
