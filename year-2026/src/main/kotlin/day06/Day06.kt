package day06

import day
import ext.allOrientations
import geometry.Vec2i
import kotlin.math.sqrt

// answer #1: 1657
// answer #2: 30,40

fun main() = day(n = 6) {
    part1 { input ->
        val map = allConnections(input.lines)

        while (map.size > 1) {
            val corners = map.entries.filter { it.value.size <= 2 }
            corners.forEach { [a, _] -> map.remove(a) }
            corners.forEach { [a, b] -> b.forEach { map[it]?.remove(a) } }
        }
        map.entries.single().key.toInt()
    }
    verify {
        expect result 1657
        run test 1 expect 6
    }

    part2 { (lines, isTest) ->
        val [mappings, target] = if (isTest) {
            mutableMapOf(
                Vec2i(11, 20) to "1",
                Vec2i(10, 22) to "2",
                Vec2i(12, 20) to "3",
            ) to "7"
        } else {
            mutableMapOf(
                Vec2i(47, 30) to "1",
                Vec2i(29, 59) to "2",
                Vec2i(56, 35) to "3",
            ) to "2026"
        }

        val map = allConnections(lines)

        val state = createMap(map)

        state.allOrientations()
            .map { grid ->
                val [pos, name] = mappings.entries.first()
                val posInLocalGrid = grid.entries.single { it.value == name }
                val offset = pos - posInLocalGrid.key
                grid.mapKeys { it.key + offset }
            }
            .first { grid -> mappings.all { grid[it.key] == it.value } }
            .entries
            .first { it.value == target }
            .let { "${it.key.x},${it.key.y}" }
    }
    verify {
        expect result "30,40"
        run test 1 expect "12,22"
    }
}

private fun allConnections(lines: List<String>): MutableMap<String, MutableSet<String>> {
    val map = mutableMapOf<String, MutableSet<String>>()
    lines.map { it.split("-") }
        .flatMap { [a, b] -> b.split(",").map { a to it } }
        .forEach { [a, b] ->
            map.getOrPut(a) { mutableSetOf() }.add(b)
            map.getOrPut(b) { mutableSetOf() }.add(a)
        }
    return map
}

private fun createMap(outsideMap: Map<String, Set<String>>): Map<Vec2i, String> {
    val map = outsideMap.mapValues { it.value.toMutableSet() }.toMutableMap()
    val topLeft = map.filter { it.value.size == 2 }.toList().first().first
    val visited = mutableSetOf(topLeft)
    var current = Vec2i(0, 0) to topLeft
    val state = mutableMapOf<Vec2i, String>()
    var row = 0
    val n = sqrt(map.size.toDouble()).toInt()
    while (state.size < outsideMap.size) {
        val [pos, name] = current

        state += current
        visited += name

        val connections = map.getValue(name)
        current = if (row == 0) {
            if (pos.x == n - 1) {
                row++
                pos.down to connections
                    .single { it !in visited }
            } else {
                pos.right to map.getValue(name)
                    .filter { it !in visited }
                    .first { outsideMap.getValue(it).size <= 3 }
            }
        } else {
            var next = if (row % 2 == 0) pos.right else pos.left
            next = if (next.x == -1 || next.x == n) {
                row++
                pos.down
            } else {
                next
            }

            val s = state.getValue(next.up)
            val sCons = map.getValue(s).filter { it !in visited }

            if (connections.none { it in sCons }) break
            next to connections.first { it in sCons }
        }
    }
    return state
}

