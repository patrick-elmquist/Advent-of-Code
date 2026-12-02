package day22

import day22.Side.*
import geometry.Direction.Left
import geometry.Direction.Right
import geometry.Direction.Up
import geometry.Direction.Down
import day
import geometry.Vec2i
import ext.sliceByBlankLine
import geometry.Direction
import geometry.nextCCW
import geometry.nextCW

// answer #1: 109094
// answer #2: 53324

private const val WALL = '#'
private const val VOID = ' '
private const val OPEN = '.'
private fun Char.isVoid() = this == VOID

fun main() = day(n = 22) {
    part1 { input ->
        val sliced = input.lines.sliceByBlankLine()
        val matrix = sliced.first()
        val maxX = matrix.maxOf { it.length }
        val instructions = sliced.last().first()

        val map = matrix.map { row ->
            Array(maxX) { i -> if (i in row.indices) row[i] else ' ' }
        }.toTypedArray()
        solve2D(map, instructions)
    }
    verify {
        expect result 109094
        run test 1 expect 6032
    }

    part2 { input ->
        val sliced = input.lines.sliceByBlankLine()
        val matrix = sliced.first()
        val map = matrix.flatMapIndexed { y, row ->
            row.mapIndexed { x, char -> Vec2i(x, y) to char }
        }.toMap().filterValues { it != ' ' }

        val instructions = sliced.last().first()
        solve3D(instructions, map)
    }
    verify {
        expect result 53324
    }
}

private fun solve3D(allInstructions: String, map: Map<Vec2i, Char>): Int {
    var instructions = allInstructions
    val startPos = map.entries.filter { it.key.y == 0 }.minBy { it.key.x }.key
    var position = startPos
    var direction = Right
    while (instructions.isNotEmpty()) {
        val firstTurnIdx = instructions.indexOfFirst { it == 'R' || it == 'L' }
        // MOVING
        if (firstTurnIdx > 0 || firstTurnIdx == -1) {
            val move = if (firstTurnIdx == -1) {
                instructions.toInt()
            } else {
                instructions.substring(0, firstTurnIdx).toInt()
            }
            instructions = if (firstTurnIdx == -1) {
                ""
            } else {
                instructions.substring(firstTurnIdx)
            }
            for (i in 0 until move) {
                val [nextPos, nextDir] = if (map.containsKey(position + direction.point)) {
                    Pair(position + direction.point, direction)
                } else {
                    val currentSide = sideOf(position)
                    wrapCube(position, direction, currentSide)
                }
                if (map[nextPos] == '#') {
                    break
                } else {
                    position = nextPos
                    direction = nextDir
                }
            }
        } else {
            direction = if (instructions.first() == 'R') {
                direction.nextCW
            } else {
                direction.nextCCW
            }
            instructions = instructions.drop(1)
        }
    }
    return 1000 * (position.y + 1) + 4 * (position.x + 1) + direction.value
}

private fun wrapCube(position: Vec2i, direction: Direction, side: Side) =
    when (side) {
        A if direction == Up ->
            Vec2i(0, 3 * 50 + position.x - 50) to Right

        A if direction == Left ->
            Vec2i(0, 2 * 50 + (50 - position.y - 1)) to Right

        B if direction == Up ->
            Vec2i(position.x - 100, 199) to Up

        B if direction == Right ->
            Vec2i(99, (50 - position.y) + 2 * 50 - 1) to Left

        B if direction == Down ->
            Vec2i(99, 50 + (position.x - 2 * 50)) to Left

        C if direction == Right ->
            Vec2i((position.y - 50) + 2 * 50, 49) to Up

        C if direction == Left ->
            Vec2i(position.y - 50, 100) to Down

        E if direction == Left ->
            Vec2i(50, 50 - (position.y - 2 * 50) - 1) to Right

        E if direction == Up ->
            Vec2i(50, 50 + position.x) to Right

        D if direction == Down ->
            Vec2i(49, 3 * 50 + (position.x - 50)) to Left

        D if direction == Right ->
            Vec2i(149, 50 - (position.y - 50 * 2) - 1) to Left

        F if direction == Right ->
            Vec2i((position.y - 3 * 50) + 50, 149) to Up

        F if direction == Left ->
            Vec2i(50 + (position.y - 3 * 50), 0) to Down

        F if direction == Down ->
            Vec2i(position.x + 100, 0) to Down

        else -> position to direction
    }

private enum class Side { A, B, C, D, E, F }

private fun sideOf(p: Vec2i) = when (p.x) {
    in 50..99 if p.y in 0..49 -> A
    in 100..149 if p.y in 0..49 -> B
    in 50..99 if p.y in 50..99 -> C
    in 50..99 if p.y in 100..149 -> D
    in 0..49 if p.y in 100..149 -> E
    in 0..49 if p.y in 150..199 -> F
    else -> error("wtf $p")
}

val Direction.value: Int
    get() = when (this) {
        Right -> 0
        Down -> 1
        Left -> 2
        Up -> 3
    }

private fun solve2D(
    matrix: Array<Array<Char>>,
    instructions: String,
): Int {
    var position = Vec2i(matrix.first().indexOfFirst { it == '.' }, 0)
    var direction = Right
    val positions = mutableMapOf(position to direction)
    var instruction = instructions
    var count = 0
    while (instruction.isNotEmpty()) {
        instruction = if (instruction.first().isDigit()) {
            val n = instruction.takeWhile { it.isDigit() }
            val path = walk(position, direction, n.toInt(), matrix)
            positions += path.map { it to direction }
            position = path.last()
            instruction.removePrefix(n)
        } else {
            direction = when (instruction.first()) {
                'R' -> direction.nextCW
                'L' -> direction.nextCCW
                else -> error("")
            }
            instruction.drop(1)
        }
        count++
    }

    return 1000 * (position.y + 1) + 4 * (position.x + 1) + direction.value
}

private fun wrapRightOrDown(array: Array<Char>): Int =
    array.withIndex().first { [_, c] -> c != VOID }.index

private fun wrapLeftOrUp(array: Array<Char>): Int =
    array.withIndex().last { [_, c] -> c != VOID }.index

private fun walk(
    point: Vec2i,
    dir: Direction,
    steps: Int,
    matrix: Array<Array<Char>>,
): List<Vec2i> {
    val list = mutableListOf(point)
    var x = point.x
    var y = point.y
    val row = matrix[y]
    val col = matrix.map { it[x] }.toTypedArray()
    repeat(steps) {
        when (dir) {
            Left -> {
                x--
                if (x < 0 || matrix[y][x].isVoid()) {
                    x = wrapLeftOrUp(row)
                }
            }

            Right -> {
                x++
                if (x > row.lastIndex || matrix[y][x].isVoid()) {
                    x = wrapRightOrDown(row)
                }
            }

            Up -> {
                y--
                if (y < 0 || matrix[y][x].isVoid()) {
                    y = wrapLeftOrUp(col)
                }
            }

            Down -> {
                y++
                if (y > col.lastIndex || matrix[y][x].isVoid()) {
                    y = wrapRightOrDown(col)
                }
            }
        }

        when (matrix[y][x]) {
            WALL -> return list
            OPEN -> list += Vec2i(x, y)
        }
    }
    return list
}
