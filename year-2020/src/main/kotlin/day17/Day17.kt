package day17

import day
import geometry.Vec2i
import legacy.mapGridNotNull
import legacy.toMatrix

// Answer #1: 362
// Answer #2: 1980

private val NEIGHBOUR_RANGE = -1..1
private val DEACTIVATE_RANGE = 2..3

fun main() = day(n = 17) {
    part1 { input ->
        (0 until 6).fold(initial = input.lines.parseActive()) { acc, _ ->
            acc.cycle()
        }.size
    }
    verify {
        expect result 362
    }

    part2 { input ->
        (0 until 6).fold(initial = input.lines.parseActive()) { acc, _ ->
            acc.cycle(include4D = true)
        }.size
    }
    verify {
        expect result 1980
    }
}

private fun List<String>.parseActive() =
    toMatrix()
        .mapGridNotNull { point, value -> if (value == '#') Point4D(point) else null }
        .flatten()
        .toSet()

private fun Set<Point4D>.cycle(include4D: Boolean = false): Set<Point4D> {
    val nextGen = toMutableSet()
    contentRange { w }.forEach { w ->
        contentRange { z }.forEach { z ->
            contentRange { y }.forEach { y ->
                contentRange { x }.forEach { x ->
                    val cube = Point4D(x, y, z, w)
                    val count = countNeighbours(cube, include4D)
                    when {
                        cube !in this && count == 3 -> nextGen.add(cube)
                        count !in DEACTIVATE_RANGE -> nextGen.remove(cube)
                    }
                }
            }
        }
    }
    return nextGen
}

private fun Collection<Point4D>.contentRange(selector: Point4D.() -> Int) =
    (selector((min(selector))) - 1)..(selector(max(selector)) + 1)

private fun Set<Point4D>.countNeighbours(cube: Point4D, include4D: Boolean = false) =
    NEIGHBOUR_RANGE.sumOf { w ->
        NEIGHBOUR_RANGE.sumOf { z ->
            NEIGHBOUR_RANGE.sumOf { y ->
                NEIGHBOUR_RANGE.sumOf { x ->
                    val p = cube + Point4D(x, y, z, w)
                    if (p != cube && p in this && (include4D || w == 0)) 1 else 0
                }
            }
        }
    }

private data class Point4D(val x: Int = 0, val y: Int = 0, val z: Int = 0, val w: Int = 0) {
    constructor(point: Vec2i) : this(point.x, point.y)

    operator fun plus(p2: Point4D) = Point4D(x + p2.x, y + p2.y, z + p2.z, w + p2.w)
    operator fun minus(p2: Point4D) = Point4D(x - p2.x, y - p2.y, z - p2.z, w - p2.w)
}

private fun <T> Collection<T>.max(selector: T.() -> Int) =
    maxByOrNull { selector(it) } ?: error("null when finding max")

private fun <T> Collection<T>.min(selector: T.() -> Int) =
    minByOrNull { selector(it) } ?: error("null when finding min")
