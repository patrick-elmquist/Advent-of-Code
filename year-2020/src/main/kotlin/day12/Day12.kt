package day12

import day
import geometry.Direction
import geometry.Vec2i
import geometry.nextCCW
import geometry.nextCW
import geometry.of

// Answer #1: 562
// Answer #2: 101860

private const val LEFT = 'L'
private const val RIGHT = 'R'
private const val FORWARD = 'F'

fun main() = day(n = 12) {
    part1 { input ->
        input.lines.parseInstructions()
            .fold(Vec2i.Zero to Direction.Right) { [ship, dir], [cmd, n] ->
                when (cmd) {
                    LEFT, RIGHT -> ship to dir.rotate(cmd == RIGHT, n = n / 90)
                    FORWARD -> ship.nextInDirection(dir, n) to dir
                    else -> ship.moveInDirection(cmd, n) to dir
                }
            }.let { [ship, _] -> ship.distanceTo(Vec2i.Zero) }
    }
    verify {
        expect result 562
    }

    part2 { input ->
        input.lines.parseInstructions()
            .fold(Vec2i.Zero to Vec2i(10, -1)) { [ship, waypoint], [cmd, n] ->
                when (cmd) {
                    LEFT, RIGHT -> ship to waypoint.rotate(cmd, n)
                    FORWARD -> ship.moveForward(waypoint, n) to waypoint
                    else -> ship to waypoint.moveInDirection(cmd, n)
                }
            }.let { [ship, _] -> ship.distanceTo(Vec2i.Zero) }
    }
    verify {
        expect result 101860
    }
}

private fun List<String>.parseInstructions() = map { it.first() to it.drop(1).toInt() }

private fun Vec2i.moveForward(waypoint: Vec2i, n: Int) =
    Vec2i(x + waypoint.x * n, y + waypoint.y * n)

private fun Vec2i.rotate(c: Char, n: Int) =
    when (if (c == LEFT) 360 - n else n) {
        0 -> this
        90 -> Vec2i(y * -1, x)
        180 -> Vec2i(x * -1, y * -1)
        270 -> Vec2i(y, x * -1)
        else -> error("what are you doing? >.>")
    }

private fun Vec2i.moveInDirection(c: Char, n: Int) =
    nextInDirection(Direction.of(c), n)

private fun Direction.rotate(cw: Boolean, n: Int) =
    (0 until n).fold(this) { current, _ -> if (cw) current.nextCW else current.nextCCW }

