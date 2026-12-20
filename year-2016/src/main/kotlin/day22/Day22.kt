package day22

import day
import day.Input
import ext.arrayDequeOf
import ext.match
import geometry.Vec2i

// answer #1: 967
// answer #2: 205

fun main() = day(n = 22) {
    part1 { input ->
        val nodes = parseNodes(input)
        nodes
            .filter { node -> node.used > 0 }
            .flatMap { a ->
                nodes.filter { it != a }
                    .filter { it.avail >= a.used }
                    .map { listOf(it, a).sortedBy(Node::name) }
            }
            .distinct()
            .size
    }
    verify {
        expect result 967
    }

    part2 { input ->
        val nodeMap = parseNodes(input).associateBy { node -> node.pos }.toMutableMap()

        val target = nodeMap.keys.filter { it.y == 0 }.maxBy { it.x }
        val empty = nodeMap.entries.first { it.value.used == 0 }
        val walls = nodeMap.filterValues { it.used > empty.value.size }.keys
        nodeMap -= walls

        val movingEmptyToTarget = nodeMap.findPathFrom(empty.key, target.left)

        // it takes 5 steps to move the target one tile to the left
        movingEmptyToTarget + 1 + 5 * (target.x - 1)
    }
    verify {
        expect result 205
        run test 1 expect 7
    }
}

private fun parseNodes(input: Input): List<Node> {
    val nodes = input.lines.drop(2).map {
        val split = it.split("\\s+".toRegex())
        val name = split[0].removePrefix("/dev/grid/")
        Node(
            name = name,
            size = split[1].dropLast(1).toInt(),
            used = split[2].dropLast(1).toInt(),
            avail = split[3].dropLast(1).toInt(),
        )
    }
    return nodes
}

private val regex = """.*node-x(\d+)-y(\d+)""".toRegex()

private data class Node(
    val name: String,
    val size: Int,
    val used: Int,
    val avail: Int,
) {
    val pos: Vec2i = regex.match(name).let { [x, y] -> Vec2i(x, y) }
}

private fun Map<Vec2i, Node>.findPathFrom(from: Vec2i, to: Vec2i): Int {
    val queue = arrayDequeOf(from to 0)
    val visited = mutableSetOf<Vec2i>()
    val dist = mutableMapOf<Vec2i, Int>()

    while (queue.isNotEmpty()) {
        val [pos, cost] = queue.removeFirst()
        val node = getValue(pos)

        if (pos == to) return cost

        if (!visited.add(pos)) continue

        if ((dist[pos] ?: Int.MAX_VALUE) <= cost) continue
        dist[pos] = cost

        pos.neighbors()
            .filter {
                val value = this[it]
                it !in visited && value != null && value.size >= (node.used)
            }
            .forEach { n ->
                val newCost = cost + 1
                if (newCost < (dist[n] ?: Int.MAX_VALUE)) {
                    queue.add(n to newCost)
                }
            }
    }
    error("")
}
