package day12

import day
import ext.DefaultMap
import ext.arrayDequeOf
import ext.grid
import ext.minMax
import ext.sliceByBlankLine
import geometry.Direction
import geometry.Vec2i
import util.out

// answer #1:
// answer #2:

fun main() = day(n = 12) {
    part1 { input ->
        val rooms = input.lines.sliceByBlankLine()
            .filter { it.isNotEmpty() }
            .chunked(3)
            .map { [a, b, c] ->
                val name = a.first().drop(6).take(1)
                Room(name = name, rec = b.grid, mun = c.grid)
            }
            .forEach {
                out(it.name, it.distances)
            }

    }
    verify {
        expect result null
        run test 1 expect 19472200L
    }

    part2 { input ->

    }
    verify {
        expect result null
        run test 1 expect Unit
    }
}

private data class Room(
    val name: String,
    val rec: Map<Vec2i, Char>,
    val mun: Map<Vec2i, Char>,
) {
    val distances: Map<Pair<Direction, Direction>, Int?>
    init {
        val minMaxX = mun.keys.minMax { it.x }
        val minMaxY = mun.keys.minMax { it.y }
        val centerX = minMaxX.let { (it.last - it.first + 1) / 2 }
        val centerY = minMaxY.let { (it.last - it.first + 1) / 2 }

        val entries = mapOf(
            Direction.Up to Vec2i(centerX, 0),
            Direction.Right to Vec2i(minMaxX.last, centerY),
            Direction.Down to Vec2i(centerX, minMaxY.last),
            Direction.Left to Vec2i(0, centerY),
        )

        distances = buildMap {
            Direction.entries.forEach { d1 ->
                Direction.entries.filter { it != d1 }
                    .forEach { d2 ->
                        val sorted = listOf(d1, d2).sorted()
                        val value = computeIfAbsent(sorted.first() to sorted.last()) { a ->
                            val from = a.first
                            val to = a.second
                            bfs(entries.getValue(from), entries.getValue(to))
                        }
                        putIfAbsent(sorted.last() to sorted.first(), value)
                    }
            }
        }
    }

    private fun bfs(from: Vec2i, to: Vec2i): Int? {
        val distances = DefaultMap<Vec2i, Int> { Int.MAX_VALUE }
        val visited = mutableSetOf<Vec2i>()
        val queue = arrayDequeOf(from to 0)
        while (queue.isNotEmpty()) {
            val [c, steps] = queue.removeFirst()

            if (c in visited) continue
            visited += c

            if (steps >= distances[c]) continue
            distances[c] = steps

            c.neighbors()
                .filter { mun[it] == '.' }
                .forEach { n ->
                    if (steps + 1 < distances[n]) {
                        queue += n to steps + 1
                    }
                }
        }
        return distances[to].takeIf { it != Int.MAX_VALUE }
    }
}
