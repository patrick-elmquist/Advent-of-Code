package day22

import day
import ext.DefaultMap
import geometry.Vec2i
import java.util.PriorityQueue

// answer #1: 7743
// answer #2: 1029

fun main() = day(n = 22) {
    part1 { input ->
        val depth = input.lines[0].split(" ").last().toLong()
        val target = input.lines[1].drop(8).split(",").map(String::toInt).let(::Vec2i)
        buildMap(target, depth).values.sum()
    }
    verify {
        expect result 7743
        run test 1 expect 114
    }

    part2 { input ->
        val depth = input.lines[0].split(" ").last().toLong()
        val start = Vec2i.Zero
        val target = input.lines[1].drop(8).split(",").map(String::toInt).let(::Vec2i)
        walk(start, target, depth)
    }
    verify {
        expect result 1029
        run test 1 expect 45
    }
}

private enum class Tool { ClimbingGear, Torch, None }

private fun walk(start: Vec2i, target: Vec2i, depth: Long): Int {
    data class State(
        val position: Vec2i,
        val equipment: Tool,
    )

    val cache = mutableMapOf<Vec2i, Long>()
    val goal = State(target, Tool.Torch)
    val dist = DefaultMap<State, Int> { Int.MAX_VALUE }
    val queue = PriorityQueue<Pair<State, Int>>(compareBy { it.second })

    fun typeAt(p: Vec2i) = type(p, target, depth, cache)
    fun push(state: State, cost: Int) {
        if (cost < dist[state]) {
            dist[state] = cost
            queue += state to cost
        }
    }

    push(State(start, Tool.Torch), 0)
    while (queue.isNotEmpty()) {
        val [state, minutes] = queue.poll()

        if (state == goal) return minutes
        if (minutes > dist[state]) continue

        val [pos, tool] = state
        pos.neighbors()
            .filter { (x, y) -> x >= 0 && y >= 0 }
            .filter { typeAt(it).allows(tool) }
            .forEach { push(State(it, tool), minutes + 1) }

        Tool.entries
            .filter { it != tool && typeAt(pos).allows(it) }
            .forEach { push(State(pos, it), minutes + 7) }
    }
    error("Never found target $target")
}

private fun Int.allows(e: Tool) = when (this) {
    0 -> e != Tool.None
    1 -> e != Tool.Torch
    else -> e != Tool.ClimbingGear
}

private fun buildMap(
    target: Vec2i,
    depth: Long,
): MutableMap<Vec2i, Int> {
    val cache = mutableMapOf<Vec2i, Long>()
    val map = mutableMapOf<Vec2i, Int>()
    for (y in 0..target.y) {
        for (x in 0..target.x) {
            val p = Vec2i(x, y)
            val type = type(p, target, depth, cache)
            map[p] = type
        }
    }
    return map
}

private fun geologicalIndex(
    position: Vec2i,
    target: Vec2i,
    depth: Long,
    cache: MutableMap<Vec2i, Long>,
): Long {
    return cache.getOrPut(position) {
        when {
            position == Vec2i.Zero -> 0L
            position == target -> 0L
            position.x == 0 -> position.y * 48271L
            position.y == 0 -> position.x * 16807L
            else -> erosionLevel(position.left, target, depth, cache) * erosionLevel(
                position.up,
                target,
                depth,
                cache,
            )
        }
    }
}

private fun erosionLevel(
    position: Vec2i,
    target: Vec2i,
    depth: Long,
    cache: MutableMap<Vec2i, Long>,
): Long = (geologicalIndex(position, target, depth, cache) + depth) % 20183L

private fun type(
    position: Vec2i,
    target: Vec2i,
    depth: Long,
    cache: MutableMap<Vec2i, Long>,
): Int = (erosionLevel(position, target, depth, cache) % 3L).toInt()
