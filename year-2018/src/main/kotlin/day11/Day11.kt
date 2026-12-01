package day11

import day
import geometry.Vec2i

// answer #1: 33,45
// answer #2: 233,116,15

fun main() {
    day(n = 11) {
        part1 { input ->
            val serialNumber = input.lines.first().toLong()
            val range = 1..300

            val cells = calculateCells(range, serialNumber)

            val (x, y) = cells.keys
                .maxBy { cell ->
                    square(cell, size = 3)
                        .takeIf { square -> square.all { it in cells } }
                        ?.sumOf { cells.getValue(it) }
                        ?: Long.MIN_VALUE
                }

            "$x,$y"
        }
        verify {
            expect result "33,45"
            run test 1 expect "33,45"
        }

        part2 { input ->
            val serialNumber = input.lines.first().toLong()
            val range = 1..300
            val cells = calculateCells(range, serialNumber)

            var overallMax: Triple<Long, Vec2i, Int>? = null
            val cellSums = cells.toMutableMap()
            var size = 1
            while (size <= 300) {
                cellSums.forEach { (key, value) ->
                    val newBorderSum = squareBorder(key, size)
                        .takeIf { square -> square.all { it in cells } }
                        ?.sumOf { cells.getValue(it) }
                        ?: 0L
                    cellSums[key] = value + newBorderSum
                }

                val [maxKey, maxValue] = cellSums.maxBy { it.value }
                overallMax = when {
                    overallMax == null -> Triple(maxValue, maxKey, size)
                    maxValue > overallMax.first -> Triple(maxValue, maxKey, size)
                    maxValue < overallMax.first -> break
                    else -> overallMax
                }

                size++
            }

            val [_, pos, gridSize] = overallMax!!
            "${pos.x},${pos.y},$gridSize"
        }
        verify {
            expect result "233,116,15"
            run test 1 expect "90,269,16"
        }
    }
}

private fun calculateCells(range: IntRange, serialNumber: Long): Map<Vec2i, Long> =
    range.flatMap { y ->
        range.map { x ->
            val point = Vec2i(x, y)
            point to calculatePowerLevel(point, serialNumber)
        }
    }.toMap()

private fun calculatePowerLevel(point: Vec2i, serialNumber: Long): Long {
    val rackId = point.x + 10L
    var level = rackId * point.y
    level += serialNumber
    level *= rackId
    level /= 100
    level %= 10
    level -= 5
    return level
}

private fun square(topLeft: Vec2i, size: Int): Set<Vec2i> {
    return (0..<size).flatMap { y ->
        (0..<size).map { x ->
            Vec2i(x + topLeft.x, y + topLeft.y)
        }
    }.toSet()
}

private fun squareBorder(topLeft: Vec2i, size: Int): Set<Vec2i> {
    return buildSet {
        (0..<size).forEach { y -> add(Vec2i(topLeft.x + size - 1, topLeft.y + y)) }
        (0..<size).forEach { x -> add(Vec2i(topLeft.x + x, topLeft.y + size - 1)) }
    }
}
