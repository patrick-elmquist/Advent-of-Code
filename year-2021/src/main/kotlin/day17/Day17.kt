package day17

import day
import day.Input
import ext.match
import geometry.Vec2i
import kotlin.math.max

// answer #1: 10011
// answer #2: 2994

fun main() = day(n = 17) {

    part1 { input ->
        val [_, targetY] = input.parseTarget()
        val maxY = -targetY.first - 1
        (maxY + 1) * maxY / 2
    }
    verify {
        expect result 10011
    }

    part2 { input ->
        val [targetX, targetY] = input.parseTarget()
        val minX = calculateMinX(from = targetX.first)
        val maxX = targetX.last
        val minMaxX = minX..maxX

        val minY = targetY.first
        val maxY = -targetY.first - 1
        val minMaxY = minY..maxY

        val start = Vec2i(0, 0)
        minMaxX.sumOf { x ->
            minMaxY.count { y ->
                evaluate(start, Vec2i(x, y), targetX, targetY)
            }
        }
    }
    verify {
        expect result 2994
    }
}

private fun Input.parseTarget(): Pair<IntRange, IntRange> =
    """target area: x=(-?\d+)..(-?\d+), y=(-?\d+)..(-?\d+)""".toRegex()
        .match(lines.first()).let { [x1, x2, y1, y2] ->
            x1.toInt()..x2.toInt() to y1.toInt()..y2.toInt()
        }

private fun evaluate(
    point: Vec2i,
    velocity: Vec2i,
    targetX: IntRange,
    targetY: IntRange
): Boolean =
    when {
        point.x in targetX && point.y in targetY -> true
        point.x > targetX.last -> false
        point.y < targetY.first -> false
        else -> evaluate(
            point = point + velocity,
            velocity = Vec2i(max(0, velocity.x - 1), velocity.y - 1),
            targetX,
            targetY
        )
    }

private fun calculateMinX(from: Int): Int {
    var step = 1
    var x = from
    while (x > 0) x -= step++
    return step - 1
}
