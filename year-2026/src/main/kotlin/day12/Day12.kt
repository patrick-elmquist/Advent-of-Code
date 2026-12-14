package day12

import day
import ext.DefaultMap
import ext.arrayDequeOf
import ext.grid
import ext.minMax
import ext.sliceByBlankLine
import geometry.Direction
import geometry.Vec2i
import geometry.Vec2l
import geometry.toVec2l
import util.out
import java.util.PriorityQueue

// answer #1: 822133334854362
// answer #2: N/A

fun main() = day(n = 12) {
    part1 { input ->
        val rooms = input.lines.sliceByBlankLine()
            .filter { it.isNotEmpty() }
            .chunked(3)
            .associate { [a, b, c] ->
                val name = a.first().drop(6).take(1).first()
                name to Room(
                    name = name,
                    recursive = b.grid,
                    mundane = c.grid,
                )
            }

        var summaries = rooms.entries.associate { [n, r] ->
            n to Summary(
                side = r.mundane.keys.maxOf { it.x } + 1L,
                dist = r.distances.entries.associate { [k, v] ->
                    (k.first.toVec2l() to k.second.toVec2l()) to v
                },
            )
        }

        repeat(8) {
            summaries = rooms.entries.associate { [n, r] ->
                n to combine(r.recursive, summaries)
            }
        }

        val t = rooms.getValue('T')
        val graph = buildGraph(t.recursive, summaries)
        val maxX = (t.recursive.keys.maxOf { it.x } + 1) * summaries.values.first().side - 1
        dijkstra(graph.keys.filter { it.x == 0L }, graph)
            .filterKeys { it.x == maxX }
            .values
            .min()
    }
    verify {
        expect result 822133334854362L
        run test 1 expect 19472200L
    }

    part2 {
        // No part 2
    }
    verify {
        expect result Unit
    }
}

private data class Room(
    val name: Char,
    val recursive: Map<Vec2i, Char>,
    val mundane: Map<Vec2i, Char>,
) {
    val distances: Map<Pair<Vec2i, Vec2i>, Long>

    init {
        val minMaxX = mundane.keys.minMax { it.x }
        val minMaxY = mundane.keys.minMax { it.y }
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
                val p1 = entries.getValue(d1)
                Direction.entries.filter { it != d1 }
                    .forEach { d2 ->
                        val p2 = entries.getValue(d2)
                        val value = computeIfAbsent(p1 to p2) { a ->
                            bfs(a.first, a.second)
                        }
                        putIfAbsent(p2 to p1, value)
                    }
            }
        }.mapNotNull { (key, value) -> if (value == null) null else key to value }.toMap()
    }

    private fun bfs(from: Vec2i, to: Vec2i): Long? {
        val distances = DefaultMap<Vec2i, Long> { Long.MAX_VALUE }
        val visited = mutableSetOf<Vec2i>()
        val queue = arrayDequeOf(from to 0L)
        while (queue.isNotEmpty()) {
            val [c, steps] = queue.removeFirst()

            if (c in visited) continue
            visited += c

            if (steps >= distances[c]) continue
            distances[c] = steps

            c.neighbors()
                .filter { mundane[it] == '.' }
                .forEach { n ->
                    if (steps + 1 < distances[n]) {
                        queue += n to steps + 1
                    }
                }
        }
        return distances[to].takeIf { it != Long.MAX_VALUE }
    }
}

private fun dijkstra(sources: List<Vec2l>, graph: Graph): Map<Vec2l, Long> {
    val dist = mutableMapOf<Vec2l, Long>()
    val queue = PriorityQueue<Pair<Long, Vec2l>>(compareBy { it.first })
    sources.forEach { source ->
        dist[source] = 0L
        queue += 0L to source
    }
    while (queue.isNotEmpty()) {
        val [cost, node] = queue.poll()
        if (cost > dist.getValue(node)) continue
        for ([next, w] in graph[node].orEmpty()) {
            val newCost = cost + w
            if (newCost < (dist[next] ?: Long.MAX_VALUE)) {
                dist[next] = newCost
                queue += newCost to next
            }
        }
    }
    return dist
}

private fun combine(grid: Map<Vec2i, Char>, prev: Map<Char, Summary>): Summary {
    val graph = buildGraph(grid, prev)
    val side = prev.values.first().side * (grid.keys.maxOf { it.x } + 1)
    val border = graph.keys.filter { (x, y) ->
        x == 0L || y == 0L || x == side - 1 || y == side - 1
    }
    val borderSet = border.toSet()
    val dist = buildMap {
        for (b in border) {
            dijkstra(listOf(b), graph).forEach { [o, d] ->
                if (o != b && o in borderSet) put(b to o, d)
            }
        }
    }
    return Summary(side, dist)
}

private fun buildGraph(grid: Map<Vec2i, Char>, prev: Map<Char, Summary>): Graph {
    val sub = prev.values.first().side
    val graph = mutableMapOf<Vec2l, MutableList<Pair<Vec2l, Long>>>()
    grid.forEach { [cell, name] ->
        val offset = Vec2l(cell) * sub
        prev.getValue(name).dist.forEach { [pair, d] ->
            graph.getOrPut(offset + pair.first) { mutableListOf() } += (offset + pair.second) to d
        }
    }

    graph.forEach { [node, edges] ->
        node.neighbors().filter { it in graph }.forEach { edges += it to 1L }
    }

    return graph
}

private typealias Graph = Map<Vec2l, List<Pair<Vec2l, Long>>>
private class Summary(val side: Long, val dist: Map<Pair<Vec2l, Vec2l>, Long>)
