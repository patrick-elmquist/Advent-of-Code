package day10

import day
import ext.DefaultMap
import ext.arrayDequeOf
import ext.default
import ext.grid
import ext.sliceByBlankLine
import geometry.Direction
import geometry.Vec2i
import java.util.PriorityQueue

// answer #1: 36480204800
// answer #2: 725529600

fun main() = day(n = 10) {
    part1 { input ->
        input.lines.sliceByBlankLine()
            .map { findPathsForRegion(it.grid) }
            .map { regions -> regions.sumOf { path -> path.size.toLong() - 1 } }
            .reduce(Long::times)
    }
    verify {
        expect result 36480204800L
        run test 1 expect 48384L
    }

    part2 { input ->
        val regions = input.lines.sliceByBlankLine()
            .map { it.grid.filter { it.value != '#' } }
        regions.map { map ->
            val states = findPathsForRegion(map)
            solve2(map, states)
        }.reduce(Long::times)
    }
    verify {
        expect result 725529600L
        run test 1 expect 11424L
    }
}

private fun findPathsForRegion(region: Map<Vec2i, Char>): List<List<Vec2i>> {
    val region = region.filter { it.value != '#' }
    val robots = region.filter { it.value == '@' }.keys.sorted()
    val shelters = region.filter { it.value == 'S' }.keys.sorted()

    return robots.zip(shelters)
        .map { [robot, shelter] ->
            val distances = bfs(robot, region)

            val path = mutableListOf<Vec2i>()
            var current = shelter
            do {
                path += current
                current = current.neighbors().minBy { distances[it] }
            } while (current != robot)
            path += current

            path.reversed()
        }
}

private fun bfs(
    from: Vec2i,
    region: Map<Vec2i, Char>,
): DefaultMap<Vec2i, Long> {
    val queue = arrayDequeOf(from to 0L)
    val distances = DefaultMap<Vec2i, Long> { Long.MAX_VALUE }
    val visited = mutableSetOf<Vec2i>()

    while (queue.isNotEmpty()) {
        val [c, steps] = queue.removeFirst()

        if (c in visited) continue
        visited += c

        if (steps >= distances[c]) continue
        distances[c] = steps

        c.neighbors()
            .filter { it in region && it !in visited }
            .forEach { n ->
                val nextSteps = steps + 1
                if (distances[n] > nextSteps) {
                    queue += n to nextSteps
                }
            }
    }
    return distances
}

private fun solve2(region: Map<Vec2i, Char>, states: List<List<Vec2i>>): Long {
    val start = states.map { it.first() }
    val distances = buildMap {
        states.forEach {
            putAll(
                bfs(
                    from = it.last(),
                    region = region,
                ).filterValues { it < Long.MAX_VALUE },
            )
        }
    }.default { Long.MAX_VALUE }


    // f = g + h
    // what is done + what remains
    val f = { [robots, path]: Pair<List<Vec2i>, Int> -> path + robots.maxOf { distances.getValue(it) } }
    val queue = PriorityQueue<Pair<List<Vec2i>, Int>>(compareBy({ f(it) }, { -it.second }))
    queue += Pair(start, 0)

    val visited = mutableSetOf<List<Vec2i>>()
    while (queue.isNotEmpty()) {
        val [robots, path] = queue.poll()

        if (robots in visited) continue
        visited += robots

        if (robots.zip(states).all { [r, s] -> r == s.last() }) {
            return path.toLong()
        }

        Direction.entries.forEach { direction ->
            val r = robots.map { current ->
                val next = current.nextInDirection(direction)
                if (next in region) {
                    next
                } else {
                    current
                }
            }
            if (r !in visited) queue += Pair(r, path + 1)
        }
    }
    error("")
}
