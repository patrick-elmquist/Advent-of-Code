package day24

import day
import day.Input
import day.grid
import geometry.Vec2i
import java.util.PriorityQueue

// answer #1: 518
// answer #2: 716

fun main() = day(n = 24) {
    part1 { input ->
        calculateMinDistance(input)
    }
    verify {
        expect result 518
        run test 1 expect 14
    }

    part2 { input ->
        calculateMinDistance(input, includeWalkBack = true)
    }
    verify {
        expect result 716
    }
}

private fun calculateMinDistance(
    input: Input,
    includeWalkBack: Boolean = false,
): Int {
    val map = input.grid.filter { it.value != '#' }
    val pois = map.filterValues { it != '.' }
    val allDistances = pois.mapValues { poi ->
        val distances = distancesFromPoint(poi, map)
        pois.filter { it != poi }.mapValues { distances.getValue(it.key) }.toMap()
    }

    val edges = allDistances.flatMap { [p, others] ->
        others.map { other -> Triple(p, other.key, other.value) }
    }

    val start = pois.entries.single { it.value == '0' }.key

    val queue = PriorityQueue<Triple<Vec2i, Int, Map<Vec2i, Int>>>(compareBy { it.second })
    queue += Triple(start, 0, mutableMapOf())

    var min = Int.MAX_VALUE
    while (queue.isNotEmpty()) {
        val [pos, distance, dist] = queue.poll()

        if (distance >= (dist[pos] ?: Int.MAX_VALUE)) continue
        val distances = dist + (pos to distance)

        val visitedAll = pois.all { it.key in distances }
        if (visitedAll) {
            var d = pois.map { it.value to distances.getValue(it.key) }.maxOf { it.second }
            if (includeWalkBack) {
                d += edges.single { [a, b] -> a == pos && b == start }.third
            }
            min = minOf(d, min)
        }

        edges
            .filter { it.first == pos }
            .forEach { [_, b, cost] ->
                val nextCost = distance + cost
                if (nextCost < (distances[b] ?: Int.MAX_VALUE)) {
                    queue += Triple(b, nextCost, distances)
                }
            }
    }

    return min
}

private fun distancesFromPoint(
    from: Map.Entry<Vec2i, Char>,
    map: Map<Vec2i, Char>,
): Map<Vec2i, Int> {
    val queue = PriorityQueue<Pair<Vec2i, Int>>(compareBy { it.second })
    queue += from.key to 0

    val seen = mutableMapOf<Vec2i, Int>()
    while (queue.isNotEmpty()) {
        val [pos, steps] = queue.poll()

        if (steps > (seen[pos] ?: Int.MAX_VALUE)) {
            continue
        }

        pos.neighbors()
            .filter { it in map }
            .forEach {
                val distance = steps + 1
                if (distance < (seen[it] ?: Int.MAX_VALUE)) {
                    seen[it] = distance
                    queue.add(it to distance)
                }
            }
    }
    return seen
}
