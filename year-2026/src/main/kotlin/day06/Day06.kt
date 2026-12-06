package day06

import day
import geometry.Vec2i
import util.dbg
import util.out
import util.print
import util.stop
import java.lang.Thread.sleep
import kotlin.math.sqrt

// answer #1:
// answer #2:

fun main() = day(n = 6) {
    part1 { input ->
        val connections = input.lines.map { it.split("-") }.flatMap { [a, b] ->
            b.split(",").map { a to it }
        }

        val map = mutableMapOf<String, MutableList<String>>()
        connections.forEach { [a, b] ->
            map.getOrPut(a) { mutableListOf() }.add(b)
            map.getOrPut(b) { mutableListOf() }.add(a)
        }

        while (map.size > 1) {
            val corners = map.entries.filter { it.value.size <= 2 }
            corners.forEach { [a, b] -> map.remove(a) }
            corners.forEach { [a, b] -> b.forEach { map[it]?.remove(a) } }
        }
        map.entries.single().key.toInt()
    }
    verify {
        expect result null
        run test 1 expect 6
    }

    part2 { input ->
        val connections = input.lines.map { it.split("-") }.flatMap { [a, b] ->
            b.split(",").map { a to it }
        }

        val [mappings, target] = if (input.isTest) {
            mutableMapOf(
                Vec2i(11, 20) to "1",
                Vec2i(10, 22) to "2",
                Vec2i(12, 20) to "3",
            ) to "7"
        } else {
            mutableMapOf(
                Vec2i(47,30) to "1",
                Vec2i(29,59) to "2",
                Vec2i(56,35) to "3",
            ) to "2026"
        }

        mappings.print { i, string ->
            if (string == null) {
                "---, "
            } else {
                string.padStart(3, '0') + ", "
            }
        }

        val map = mutableMapOf<String, MutableSet<String>>()
        val map2 = mutableMapOf<String, MutableSet<String>>()
        connections.forEach { [a, b] ->
            map.getOrPut(a) { mutableSetOf() }.add(b)
            map.getOrPut(b) { mutableSetOf() }.add(a)
            map2.getOrPut(b) { mutableSetOf() }.add(a)
            map2.getOrPut(a) { mutableSetOf() }.add(b)
        }
        map.entries.groupingBy { it.value.size }.eachCount().out()
        out("size", sqrt(map.size.toFloat()).toInt())
        out(map.size)
        out(map2)

        val middle = findMiddle(map2)
        out("middle $middle")

        out("map before: ${map.size}")
        val state = findCornerSet(map)
        out("state")
        out(state)
        out("map after: ${map.size}")

        val s = state[Vec2i(29, 59)]
        out("s2", state.entries.find { it.value == "2" })
        val s1 = map.getValue("2").map { con ->
            out("s1", con, state.entries.find { it.value == con })
        }

        val stateCheck = state.entries.sumOf { (i, string) ->
            val allConnections = map.getValue(string)
            allConnections.count { connection ->
                val distanceTo = state.entries.single { it.value == connection }.key.distanceTo(i)
                (distanceTo != 1).onTrue { out("FALSE: $distanceTo $i $string connection: $connection, all: $allConnections") }
            }
//            check(connections) { "connections $connections not found, $i:$string" }
        }
        out("check: $stateCheck")
//        stop()

        val grid = state.symmetries()
            .map { grid ->
                val [pos, name] = mappings.entries.first()
                val localPos = grid.entries.single { it.value == name }

                mappings.forEach { i, string ->
                    val localPos = grid.entries.single { it.value == string }
                    val diff = i - localPos.key
                    out("$i $string $diff local: $localPos")
                }
                val diff = pos - localPos.key
                printMap(grid, coords = true)

                grid.translate(diff)
            }
            .onEach { grid ->
                out("matches", mappings.count { grid[it.key] == it.value }, mappings.filter { grid[it.key] != it.value })
            }
            .first { grid -> mappings.all { grid[it.key] == it.value } }
        out("found: $grid")
        grid.entries.first { it.value == target }.let { "${it.key.x},${it.key.y}" }.out()
    }
    verify {
        // not 26,59
        // not 27,60
        // not 28,61
        // not 29,62

        expect result null
//        run test 1 expect "12,22"
//        run test 2 expect "12,22"
    }
}

private fun findMiddle(map: MutableMap<String, MutableSet<String>>): String {
    while (map.size > 1) {
        val corners = map.entries.filter { it.value.size <= 2 }
        corners.forEach { [a, b] -> map.remove(a) }
        corners.forEach { [a, b] -> b.forEach { map[it]?.remove(a) } }
    }
    val middle = map.entries.single().key
    return middle
}

private fun findCornerSet(outsideMap: Map<String, Set<String>>): Map<Vec2i, String> {
    val map = outsideMap.mapValues { it.value.toMutableSet() }.toMutableMap()
    var topLeft = map.filter { it.value.size == 2 }.toList().first().first
    val visited = mutableSetOf(topLeft)
    var current = Vec2i(0, 0) to topLeft
    val state = mutableMapOf<Vec2i, String>()
    var corners = 0
    while (true) {
        val [pos, name] = current
        out("processing $name:$pos")

        state += current
        visited += name

        val connections = map.getValue(name)
        connections.dbg()

        if (connections.count { it !in visited } == 1) {
            out("increasing corners: $corners -> ${(corners + 1) % 4}")
            corners = (corners + 1) % 4
        }

        if (connections.isEmpty()) break
        val validConnections = connections
            .filter { it !in visited }
            .map { it to map.getValue(it) }

        val next = validConnections
            .minWith { l, r ->
                l.second.size.compareTo(r.second.size)
            }

        val nextPos = when (corners) {
            0 -> pos.right
            1 -> pos.down
            2 -> pos.left
            3 -> pos.up
            else -> error("")
        }

        if (connections.count { it !in visited } == 1 && topLeft in connections) {
            topLeft = next.first
            visited.forEach { name ->
                map.get(name)?.forEach { map.getValue(it).remove(name) }
                map.remove(name)
            }
        }

        current = nextPos to next.first
        printMap(state, coords = true)
//        sleep(100)
    }

    printMap(state, coords = true)
    return state
}

private fun printMap(state: Map<Vec2i, String>, coords: Boolean = false) {
    val padding = 4
    state.print { i, string ->
        if (coords && false) {
            if (string != null) {
                "${string.padStart(padding, '0')}:${i.x.toString().padStart(padding, '0')},${
                    i.y.toString().padStart(padding, '0')
                }"
            } else {
                "--------"
            } + ", "
        } else {
            (string?.padStart(padding, '0') ?: "-".repeat(padding)) + ", "
        }
    }
    println()
}

private fun Map<Vec2i, String>.translate(offset: Vec2i): Map<Vec2i, String> {
    return mapKeys { it.key + offset }
}

fun Map<Vec2i, String>.symmetries(): List<Map<Vec2i, String>> {
    if (isEmpty()) return listOf(this)
    val max = sqrt(size.toDouble()).toInt() - 1

    fun rotations(grid: Map<Vec2i, String>): List<Map<Vec2i, String>> = listOf(
        grid,
        grid.mapKeys { (p, _) -> Vec2i(max - p.y, p.x) },       // 90°
        grid.mapKeys { (p, _) -> Vec2i(max - p.x, max - p.y) }, // 180°
        grid.mapKeys { (p, _) -> Vec2i(p.y, max - p.x) },        // 270°
    )

    val flipped = mapKeys { (p, _) -> Vec2i(max - p.x, p.y) }
    return rotations(this) + rotations(flipped)
}
