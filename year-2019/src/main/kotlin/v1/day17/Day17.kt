package v1.day17

import common.IntCode
import day
import geometry.Vec2i

// Answer #1: 6212
// Answer #2: 1016741

private val scaffold = listOf('#', '^', 'V', '<', '>')

fun main() = day(n = 17) {
    part1 { input ->
        val program = IntCode(
            input.lines.first().split(",")
                .map(String::toLong),
        )
            .apply { run() }
        val tiles = program.outputs.map { it.toInt().toChar() }.joinToString("")
        sumAlignmentParameters(tiles)
    }
    verify {
        expect result 6212
    }

    part2 { input ->
        val enableInput = input.lines.first().split(",")
            .map(String::toLong)
            .toMutableList()
            .apply { set(0, 2) }
        IntCode(enableInput).apply {
            run()
            run(*"A,A,B,C,B,C,B,C,C,A\n".toLongInput())
            run(*"L,10,R,8,R,8\n".toLongInput())
            run(*"L,10,L,12,R,8,R,10\n".toLongInput())
            run(*"R,10,L,12,R,10\n".toLongInput())
            run(*"n\n".toLongInput())
        }.output
    }
    verify {
        expect result 1016741L
    }
}

private fun sumAlignmentParameters(tiles: String): Int {
    val scaffoldTiles =
        tiles.split("\n")
            .flatMapIndexed { y, row ->
                row.mapIndexed { x, c -> Vec2i(x, y) to c }
            }
            .toMap()
            .filterValues { it in scaffold }

    return scaffoldTiles
        .map { [point, _] ->
            if (point.scaffoldNeighbourCount(scaffoldTiles) > 2) {
                point.x * point.y
            } else {
                0
            }
        }
        .sum()
}

private fun Vec2i.scaffoldNeighbourCount(pointToCharMap: Map<Vec2i, Char>) =
    neighbors()
        .filter { it in pointToCharMap }
        .map { pointToCharMap[it] }
        .sumOf { if (it in scaffold) 1 else 0 }

private fun String.toLongInput() = map { it.code.toLong() }.toLongArray()
