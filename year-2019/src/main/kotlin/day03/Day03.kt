package day03

import day
import geometry.Vec2i
import kotlin.math.abs

// Answer #1: 709
// Answer #2: 13836

private val origin = Vec2i.Origin

fun main() = day(n = 3) {
    part1 { input ->
        val firstWire = createWirePath(origin, input.lines[0].split(",")).toSet()
        val secondWire = createWirePath(origin, input.lines[1].split(",")).toSet()
        firstWire.intersect(secondWire)
            .filter { it != origin }
            .map { it to (abs(it.x) + abs(it.y)) }
            .minBy { it.second }
    }
    verify {
        expect result 709
    }

    part2 { input ->
        val firstWire = createWirePath(origin, input.lines[0].split(",")).toSet()
        val secondWire = createWirePath(origin, input.lines[1].split(",")).toSet()
        firstWire.intersect(secondWire)
            .filter { it != origin }
            .map { it to (firstWire.indexOf(it) + secondWire.indexOf(it)) }
            .minBy { it.second }
    }
    verify {
        expect result (Vec2i(x = -161, y = -1208) to 13836)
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
