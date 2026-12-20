package day03

import day
import day.Input
import ext.NonNullMap
import ext.nonNull
import geometry.Direction
import geometry.Vec2i
import geometry.of

// answer #1: 709
// answer #2: 13836

fun main() = day(n = 3) {
    part1 { input ->
        val [a, b] = parseWires(input)
        (a.keys intersect b.keys).minOf { it.distanceTo(Vec2i.Zero) }
    }
    verify {
        expect result 709
        run test 1 expect 6
    }

    part2 { input ->
        val [a, b] = parseWires(input)
        (a.keys intersect b.keys).minOf { a[it] + b[it] }
    }
    verify {
        expect result 13836
        run test 1 expect 30
    }
}

private fun parseWires(input: Input): List<NonNullMap<Vec2i, Int>> =
    input.lines.map { line ->
        buildMap {
            var pos = Vec2i.Zero
            var n = 0
            line.split(",").forEach {
                val dir = Direction.of(it.first())
                repeat(it.drop(1).toInt()) {
                    pos = pos.nextInDirection(dir)
                    putIfAbsent(pos, ++n)
                }
            }
        }.nonNull()
    }
