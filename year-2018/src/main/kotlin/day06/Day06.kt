package day06

import geometry.Vec2i
import ext.arrayDequeOf
import day
import ext.minMax

// answer #1: 5941
// answer #2: 40244

fun main() {
    day(n = 6) {
        part1 { input ->
            val coords = parseCoordinates(input.lines)

            val minMaxX = coords.values.minMax { it.x }
            val minMaxY = coords.values.minMax { it.y }

            val map = mutableMapOf<Vec2i, Pair<String, Int>>()

            for ([name, value] in coords) {
                val queue = arrayDequeOf(value to 0)
                val visited = mutableSetOf<Vec2i>()
                while (queue.isNotEmpty()) {
                    val [point, steps] = queue.removeFirst()
                    if (point in visited) continue
                    visited += point

                    map.merge(point, name to steps) { v1, v2 ->
                        when {
                            v1.second < v2.second -> v1
                            v1.second > v2.second -> v2
                            else -> "." to v1.second
                        }
                    }

                    point.neighbors()
                        .filter { (x, y) -> x in minMaxX && y in minMaxY }
                        .filter { it !in visited }
                        .forEach { p -> queue += (p to steps + 1) }
                }
            }

            coords.maxOf { f -> map.values.count { it.first == f.key } }
        }
        verify {
            expect result 5941
            run test 1 expect 17
        }

        part2 { [lines, isTest] ->
            val coords = parseCoordinates(lines).values
            val threshold = if (isTest) 32 else 10_000

            coords.minMax { it.y }.sumOf { y ->
                coords.minMax { it.x }.count { x ->
                    val point = Vec2i(x, y)
                    val distance = coords.sumOf { point.distanceTo(it) }
                    distance < threshold
                }
            }
        }
        verify {
            expect result 40244
            run test 1 expect 16
        }
    }
}

private fun parseCoordinates(lines: List<String>): Map<String, Vec2i> =
    lines.mapIndexed { index, line ->
        index.toString() to line
            .split(", ")
            .map(String::toInt)
            .let(::Vec2i)
    }.toMap()