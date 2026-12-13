package day12

import day
import ext.DefaultMap
import ext.arrayDequeOf
import ext.grid
import ext.minMax
import ext.nonNull
import ext.sliceByBlankLine
import geometry.Direction
import geometry.Vec2i
import util.not
import util.out
import java.util.PriorityQueue

// answer #1:
// answer #2:

fun main() = day(n = 12) {
    part1 { input ->
        val start = "T"
        val rooms = input.lines.sliceByBlankLine()
            .filter { it.isNotEmpty() }
            .chunked(3)
            .map { [a, b, c] ->
                val name = a.first().drop(6).take(1)
                name to Room(
                    name = name,
                    recursive = b.grid,
                    mundane = c.grid,
                )
            }
            .onEach {
                out(it.first, it.second.distances)
            }
            .toMap()
            .nonNull()

        val roomT = rooms["T"]
        val grid = roomT.recursive
        val edges = grid.map { (key, value) ->
            val room = rooms[value.toString()]
            val size = room.mundane.keys.maxOf { it.x } + 1
            room.distances.entries.map { [k2, v2] ->
                Edge(
                    key * size + k2.first,
                    key * size + k2.second,
                    v2.toLong(),
                )
            }
        }.filter { it.isNotEmpty() }.flatten().sortedBy { it.a }

        !"edges"
        edges.forEach { it.out() }

        val additionalEdges = buildSet {
            edges.forEach { e1 ->
                edges.forEach { e2 ->
                    if (e1 == e2) return@forEach
                    val match = e1.b.neighbors().singleOrNull { it == e2.a }
                    if (match != null) {
                        add(Edge(a = e1.b, b = match, cost = 1))
                        add(Edge(a = match, b = e1.b, cost = 1))
                    }
                }
            }
        }
        !"additional edges"
        additionalEdges.forEach { it.out() }

        val allEdges = edges + additionalEdges
        val starts = allEdges.map { it.a }.filter { it.x == 0 }
        val endX = allEdges.maxOf { it.a.x }.out("max")
        val outs = mutableSetOf<Pair<Vec2i, Long>>()
        for (start in starts) {
            val output = dijkstra(start, allEdges)
            out(output)
            val min = output.filter { it.key.x == endX }.minOfOrNull { it.value }
            if (min != null) {
                outs += start to min
            }
        }
        out("out", outs)
        outs.forEach { out ->
            out(out)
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
    val recursive: Map<Vec2i, Char>,
    val mundane: Map<Vec2i, Char>,
) {
    val distances: Map<Pair<Vec2i, Vec2i>, Int>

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
                .filter { mundane[it] == '.' }
                .forEach { n ->
                    if (steps + 1 < distances[n]) {
                        queue += n to steps + 1
                    }
                }
        }
        return distances[to].takeIf { it != Int.MAX_VALUE }
    }
}

private data class Edge(val a: Vec2i, val b: Vec2i, val cost: Long)

private fun dijkstra(start: Vec2i, edges: List<Edge>): Map<Vec2i, Long> {
    val dist = DefaultMap(
        map = mutableMapOf(start to 0L),
        default = { Long.MAX_VALUE}
    )
    val queue = PriorityQueue<Pair<Long, Vec2i>>(compareBy { it.first })
    queue += 0L to start
    val adj = edges.groupBy { it.a }
    while (queue.isNotEmpty()) {
        val [cost, node] = queue.poll()
        if (cost > dist[node]) continue
        for ([_, next, w] in adj[node].orEmpty()) {
            val newCost = cost + w
            if (newCost < dist[next]) {
                dist[next] = newCost
                queue += newCost to next
            }
        }
    }
    return dist
}
