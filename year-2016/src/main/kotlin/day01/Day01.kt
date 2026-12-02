package day01

import day
import geometry.Direction
import geometry.Vec2i
import geometry.nextCCW
import geometry.nextCW

// answer #1: 209
// answer #2: 136

fun main() = day(n = 1) {
    part1 { input ->
        var pos = Vec2i.Origin
        var dir = Direction.Up

        input.lines.first()
            .split(", ")
            .forEach { instruction ->
                dir = if (instruction.first() == 'L') dir.nextCCW else dir.nextCW
                pos = pos.nextInDirection(
                    direction = dir,
                    steps = instruction.drop(1).toInt(),
                )
            }

        pos.distanceTo(Vec2i.Origin)
    }
    verify {
        expect result 209
    }

    part2 { input ->
        var pos = Vec2i.Origin
        var dir = Direction.Up

        val visited = mutableSetOf<Vec2i>()
        input.lines.first()
            .split(", ")
            .forEach { instruction ->
                dir = if (instruction.first() == 'L') dir.nextCCW else dir.nextCW
                val nextPos = pos.nextInDirection(
                    direction = dir,
                    steps = instruction.drop(1).toInt(),
                )
                pos.pointsBetween(nextPos).forEach {
                    if (it in visited) {
                        return@part2 it.distanceTo(Vec2i.Origin)
                    } else {
                        visited += it
                    }
                }
                visited += pos
                pos = nextPos
            }
    }
    verify {
        expect result 136
    }
}

private fun Vec2i.pointsBetween(other: Vec2i): List<Vec2i> {
    require(x == other.x || y == other.y)
    return when {
        x == other.x -> {
            val range = if (y < other.y) y..other.y else y downTo other.y
            range.map { nextY -> Vec2i(x, nextY) }
        }

        else -> {
            val range = if (x < other.x) x..other.x else x downTo other.x
            range.map { nextX -> Vec2i(nextX, y) }
        }
    }.filter { it != this && it != other }
}
