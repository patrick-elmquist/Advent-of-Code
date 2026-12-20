package v1.day11

import common.IntCode
import day
import ext.minMax
import geometry.Direction
import geometry.Vec2i
import geometry.nextCCW
import geometry.nextCW

// Answer #1: 1909
// Answer #2:

private const val BLACK = 0
private const val WHITE = 1

fun main() = day(n = 11) {
    part1 { input ->
        val program = IntCode(input.lines.first().split(",").map(String::toLong))
        val canvas = mutableMapOf<Vec2i, Int>()
        draw(canvas, program, Vec2i.Zero)
        canvas.keys.count()
    }
    verify {
        expect result 1909
    }

    part2 { input ->
        val program = IntCode(input.lines.first().split(",").map(String::toLong))
        val start = Vec2i.Zero
        val canvas = mutableMapOf<Vec2i, Int>().apply { set(start, WHITE) }
        draw(canvas, program, start)
        render(canvas)

        //   ## #  # #### #### #  # #  # ###  #  #
        //    # #  # #    #    # #  #  # #  # #  #
        //    # #  # ###  ###  ##   #### #  # ####
        //    # #  # #    #    # #  #  # ###  #  #
        // #  # #  # #    #    # #  #  # #    #  #
        //  ##   ##  #    #### #  # #  # #    #  #
        "JUFEKHPH"
    }
    verify {
        expect result "JUFEKHPH"
    }
}

private fun draw(canvas: MutableMap<Vec2i, Int>, program: IntCode, start: Vec2i) {
    var position = start
    var direction = Direction.Up
    while (!program.hasTerminated) {
        program.run(canvas.getOrPut(position) { BLACK }.toLong())
        canvas[position] = program.outputs[0].toInt()
        direction = if (program.outputs[1].toInt() == 0) direction.nextCCW else direction.nextCW
        position = position.nextInDirection(direction)
    }
}

private fun render(canvas: MutableMap<Vec2i, Int>): String = StringBuilder("\n").apply {
    val minMaxX = canvas.keys.minMax { it.x }
    val minMaxY = canvas.keys.minMax { it.y }
    for (y in minMaxY) {
        for (x in minMaxX) append(if (canvas[Vec2i(x, y)] == 1) '#' else ' ')
        append("\n")
    }
}.toString()
