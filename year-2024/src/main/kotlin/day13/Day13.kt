package day13

import day
import day.Input
import ext.match
import ext.sliceByBlankLine
import geometry.Vec2l

// answer #1: 33481
// answer #2: 92572057880885

fun main() = day(n = 13) {
    part1 { input ->
        parseMachineData(input).sumOf(::calculateTokens)
    }
    verify {
        expect result 33481L
        run test 1 expect 480L
    }

    part2 { input ->
        val extra = Vec2l(10000000000000L, 10000000000000L)
        parseMachineData(input, extra).sumOf(::calculateTokens)
    }
    verify {
        expect result 92572057880885L
    }
}

private fun calculateTokens(data: MachineData): Long {
    val [ax, ay] = data.a
    val [bx, by] = data.b
    val (x, y) = data.target
    val b = (ax * y - ay * x) / (by * ax - bx * ay)
    val a = (x - b * bx) / ax
    val calculatedTarget = Vec2l(a * ax + b * bx, a * ay + b * by)
    return if (calculatedTarget == data.target) a * 3 + b else 0
}

private data class MachineData(val a: Vec2l, val b: Vec2l, val target: Vec2l)

private val buttonRegex = """Button [AB]: X\+(\d+), Y\+(\d+)""".toRegex()
private val prizeRegex = """Prize: X=(\d+), Y=(\d+)""".toRegex()

private fun parseMachineData(input: Input, extra: Vec2l = Vec2l(0L, 0L)) =
    input.lines.sliceByBlankLine().map { [a, b, t] ->
        MachineData(
            a = buttonRegex.match(a).let(::Vec2l),
            b = buttonRegex.match(b).let(::Vec2l),
            target = prizeRegex.match(t).let(::Vec2l) + extra,
        )
    }
