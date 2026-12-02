package day14

import day
import geometry.Vec2i
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.set
import kotlin.collections.toMutableMap

// answer #1: 1406
// answer #2: 20870

fun main() = day(n = 14) {
    part1 { input ->
        val map = input.lines.parse()
        solve(map.toMutableMap())
    }
    verify {
        expect result 1406
        run test 1 expect 24
    }

    part2 { input ->
        val map = input.lines.parse()
        bfs(Vec2i(500, 0), map.keys)
    }
    verify {
        expect result 20870
        run test 1 expect 93
    }
}

private fun bfs(
    point: Vec2i,
    rocks: Set<Vec2i>,
    check: (Int) -> Boolean = { true }
): Int {
    val settled: MutableSet<Vec2i> = mutableSetOf()
    val queue = ArrayDeque<Vec2i>()
    val added = mutableSetOf<Vec2i>()
    queue.add(point)
    val maxY = rocks.maxOf { it.y } + 2
    var loops = 0
    while (queue.isNotEmpty()) {
        val p = queue.removeFirst()
        val next = buildList {
            with(p) {
                add(copy(y = y + 1))
                add(copy(x = x - 1, y = y + 1))
                add(copy(x = x + 1, y = y + 1))
            }
        }

        settled += p
        val elements = next.filter {
            it !in settled && it !in rocks && it.y < maxY && it !in added && check(it.x)
        }
        queue.addAll(elements)
        added += elements
        loops++
    }
    return settled.size
}

private fun List<String>.parse(): Map<Vec2i, Tile> {
    val parsed = map { it.split(" -> ") }
        .map { directions ->
            directions.map {
                it.split(",").map(String::toInt).let { [x, y] -> Vec2i(x, y) }
            }
        }
    val map = mutableMapOf<Vec2i, Tile>()
    parsed.forEach { stones ->
        stones.zipWithNext().forEach { [start, end] ->
            (start..end).associateWith { Tile.Rock }
                .let { map.putAll(it) }
        }
    }
    return map
}

private fun solve(map: MutableMap<Vec2i, Tile>): Int {
    val start = Vec2i(500, 0)
    var sand = start
    val maxY = map.keys.maxOf { it.y }
    while (true) {
        if (sand.y >= maxY) return map.count { [_, tile] -> tile == Tile.Settled }

        val bottom = sand.copy(x = sand.x, y = sand.y + 1)
        if (bottom !in map) {
            sand = bottom
            continue
        }

        val left = sand.copy(x = sand.x - 1, y = sand.y + 1)
        if (left !in map) {
            sand = left
            continue
        }

        val right = sand.copy(x = sand.x + 1, y = sand.y + 1)
        if (right !in map) {
            sand = right
            continue
        }

        map[sand] = Tile.Settled
        sand = start
    }
}

private enum class Tile { Rock, Settled }

private operator fun Vec2i.rangeTo(other: Vec2i): List<Vec2i> = when (x) {
    other.x -> (if (y < other.y) y..other.y else other.y..y).map { Vec2i(x, it) }
    else -> (if (x < other.x) x..other.x else other.x..x).map { Vec2i(it, y) }
}
