package day17

import day
import day.Input
import ext.minMax
import geometry.Direction
import geometry.Vec2i

// answer #1: 34541
// answer #2: 28000

fun main() = day(n = 17) {
    part1 { input ->
        val map = parseMap(input)
        map.simulateFlow()
        map.count { it.value in setOf('~', '|') }
    }
    verify {
        expect result 34541
        run test 1 expect 57
    }

    part2 { input ->
        val map = parseMap(input)
        map.simulateFlow()
        map.count { it.value == '~' }
    }
    verify {
        expect result 28000
        run test 1 expect 29
    }
}

private fun MutableMap<Vec2i, Char>.simulateFlow() {
    val water = mutableSetOf<Vec2i>()
    val minMaxY = minMax { it.key.y }
    val minY = minMaxY.first
    val maxY = minMaxY.last
    var sources = setOf(Vec2i(500, 0))
    do {
        val activeSources = mutableSetOf<Vec2i>()
        for (source in sources) {
            val next = if (this[source] == '~') {
                findTop(source, minY)
            } else {
                findBottom(source, maxY)
            }

            if (next == null) {
                water += (source.y..maxY).map { Vec2i(source.x, it) }
                continue
            }

            water += (source.y..<next.y).map { Vec2i(source.x, it) }

            val [left, right] = findBounds(next)
            val [leftPos, leftBounded] = left
            val [rightPos, rightBounded] = right

            when {
                leftBounded && rightBounded -> {
                    val y = next.y
                    for (x in ((leftPos.x + 1)..<rightPos.x)) {
                        val p = Vec2i(x, y)
                        putIfAbsent(p, '~')
                        water += p
                    }
                    activeSources += source
                }

                leftBounded -> {
                    ((leftPos.x + 1)..rightPos.x).forEach { x ->
                        water += Vec2i(x, next.y)
                    }
                    activeSources += rightPos
                }

                rightBounded -> {
                    (leftPos.x..<rightPos.x).forEach { x ->
                        water += Vec2i(x, next.y)
                    }
                    activeSources += leftPos
                }

                else -> {
                    (leftPos.x..rightPos.x).forEach { x ->
                        water += Vec2i(x, next.y)
                    }
                    activeSources += setOf(leftPos, rightPos)
                }
            }
        }
        sources = activeSources
    } while (sources.isNotEmpty())

    water.filter { it.y in minMaxY }.forEach { w -> putIfAbsent(w, '|') }
}

private fun Map<Vec2i, Char>.findTop(start: Vec2i, minY: Int): Vec2i? {
    val y = (start.y downTo minY).firstOrNull { Vec2i(start.x, it) !in this }
    return ifOrNull(y != null) { Vec2i(start.x, y) }
}

private fun Map<Vec2i, Char>.findBottom(start: Vec2i, maxY: Int): Vec2i? {
    val y = (start.y..maxY).firstOrNull { this[Vec2i(start.x, it)] in setOf('#', '~') }
    return ifOrNull(y != null) { Vec2i(start.x, y-1) }
}

private fun Map<Vec2i, Char>.findBounds(start: Vec2i): Pair<Pair<Vec2i, Boolean>, Pair<Vec2i, Boolean>> {
    var width = 1
    var left: Pair<Vec2i, Boolean>? = null
    var right: Pair<Vec2i, Boolean>? = null
    do {
        if (left == null) {
            val l = start.nextInDirection(Direction.Left, width)
            if (l.down !in this) {
                left = l to false
            } else if (this[l] == '#') {
                left = l to true
            }
        }

        if (right == null) {
            val r = start.nextInDirection(Direction.Right, width)
            if (r.down !in this) {
                right = r to false
            } else if (this[r] == '#') {
                right = r to true
            }
        }

        width++
    } while (left == null || right == null)

    return left to right
}

private fun parseMap(input: Input): MutableMap<Vec2i, Char> {
    val map = mutableMapOf<Vec2i, Char>()
    fun parseValue(s: String): IntRange {
        val value = s.drop(2)
        return if (".." in value) {
            val [start, end] = value.split("..").map(String::toInt)
            start..end
        } else {
            val y = value.toInt()
            y..y
        }
    }
    input.lines.forEach { line ->
        val split = line.split(", ")
        val xRange = parseValue(split.first { it.startsWith("x") })
        val yRange = parseValue(split.first { it.startsWith("y") })
        for (y in yRange) {
            for (x in xRange) {
                map[Vec2i(x, y)] = '#'
            }
        }
    }
    return map
}
