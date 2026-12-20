package v1.day03

import day
import geometry.Vec2i
import kotlin.math.abs

// Answer #1: 709
// Answer #2: 13836

private val origin = Vec2i.Origin

fun main() = day(n = 3) {
    part1 { input ->
        val firstWire = createWirePath(origin, input.lines[0].split(","))
        val secondWire = createWirePath(origin, input.lines[1].split(","))
        firstWire.toSet().intersect(secondWire.toSet())
            .filter { it != origin }
            .minOf { abs(it.x) + abs(it.y) }
    }
    verify {
        expect result 709
    }

    part2 { input ->
        val firstWire = createWirePath(origin, input.lines[0].split(","))
        val secondWire = createWirePath(origin, input.lines[1].split(","))
        firstWire.toSet().intersect(secondWire.toSet())
            .filter { it != origin }
            .minOf { firstWire.indexOf(it) + secondWire.indexOf(it) }
    }
    verify {
        expect result 13836
    }
}

private fun createWirePath(origin: Vec2i, input: List<String>) =
    input.fold(mutableListOf(origin)) { points, instruction ->
        val start = points.last()
        val (x, y) = when(instruction.first()) {
            'L' -> start.copy(x = start.x - instruction.drop(1).toInt())
            'U' -> start.copy(y = start.y + instruction.drop(1).toInt())
            'R' -> start.copy(x = start.x + instruction.drop(1).toInt())
            'D' -> start.copy(y = start.y - instruction.drop(1).toInt())
            else -> TODO("Sink ship")
        }
        points.apply {
            for (x in if (start.x < x) start.x..x else start.x downTo x) {
                for (y in if (start.y < y) start.y..y else start.y downTo y) {
                    Vec2i(x, y).takeIf { it != start }?.let { add(it) }
                }
            }
        }
    }
