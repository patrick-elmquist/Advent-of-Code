package day25

import day
import day.Input
import ext.arrayDequeOf
import kotlin.math.abs

// answer #1: 420
// answer #2: N/A

fun main() = day(n = 25) {
    part1 { input ->
        val pointsWithNeighbors = parseInput(input, distance = 3)
        val groups = mutableListOf<Set<Vec4i>>()
        val visited = mutableSetOf<Vec4i>()
        for (p in pointsWithNeighbors.keys) {
            if (!visited.add(p)) continue
            groups += buildSet<Vec4i> {
                val queue = arrayDequeOf(p)
                while (queue.isNotEmpty()) {
                    val current = queue.removeFirst()
                    add(current)
                    queue += pointsWithNeighbors.getValue(current)
                        .filter { visited.add(it) }
                }
            }
        }
        groups.size
    }
    verify {
        expect result 420
        run test 1 expect 2
    }

    part2 {
        // No part 2
    }
    verify {
        expect result Unit
    }
}

private fun parseInput(input: Input, distance: Int): Map<Vec4i, List<Vec4i>> {
    val points = input.lines.map {
        it.split(",").map(String::toInt).let { [x, y, z, w] -> Vec4i(x, y, z, w) }
    }

    val pointsWithNeighbors = points.associateWith { p1 ->
        points.mapNotNull { p2 ->
            p2.takeIf { p1.manhattanDistanceTo(p2) <= distance }
        }
    }
    return pointsWithNeighbors
}

private data class Vec4i(val x: Int, val y: Int, val z: Int, val w: Int) {
    fun manhattanDistanceTo(other: Vec4i): Int =
        abs(other.x - x) + abs(other.y - y) + abs(other.z - z) + abs(other.w - w)
}
