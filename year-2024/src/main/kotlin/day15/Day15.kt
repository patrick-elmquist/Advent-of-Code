package day15

import day
import ext.grid
import ext.sliceByBlankLine
import geometry.Direction
import geometry.Vec2i
import geometry.isHorizontal
import geometry.of

// answer #1: 1294459
// answer #2: 1319212

fun main() = day(n = 15) {
    part1 { input ->
        val [map, instructions] = input.lines.sliceByBlankLine().let { [a, b] ->
            a.grid.filterValues { it != '.' }.toMutableMap() to
                b.joinToString("").map(Direction::of)
        }
        var robot = map.findRobot()

        val boxChars = setOf('O')
        instructions.forEach { direction ->
            val next = robot.nextInDirection(direction)
            val moveRobot = when (map[next]) {
                null -> true
                '#' -> false
                'O' -> map.canMoveInDirection(robot, direction, boxChars)
                else -> error("")
            }
            if (moveRobot) robot = map.moveRobot(robot, next)
        }

        map.filterValues { it == 'O' }.keys.sumOf { (x, y) -> x + y * 100 }
    }
    verify {
        expect result 1294459
        run test 1 expect 2028
        run test 2 expect 10092
    }

    part2 { input ->
        val [map, instructions] = input.lines.sliceByBlankLine().let { [a, b] ->
            a.map(::expandMapRow).grid.filterValues { it != '.' }.toMutableMap() to
                b.joinToString("").map(Direction::of)
        }
        var robot = map.findRobot()

        val boxChars = setOf('[', ']')
        instructions.forEach { direction ->
            val next = robot.nextInDirection(direction)
            val moveRobot = when (map[next]) {
                null -> true
                '#' -> false
                '[', ']' ->
                    if (direction.isHorizontal) {
                        map.canMoveInDirection(robot, direction, boxChars)
                    } else {
                        map.canMoveVertically(robot, direction)
                    }

                else -> error("")
            }
            if (moveRobot) robot = map.moveRobot(robot, next)
        }
        map.filterValues { it == '[' }.keys.sumOf { (x, y) -> x + y * 100 }
    }
    verify {
        expect result 1319212
        run test 2 expect 9021
    }
}

private fun MutableMap<Vec2i, Char>.findRobot(): Vec2i =
    entries.first { it.value == '@' }.key

private fun MutableMap<Vec2i, Char>.canMoveInDirection(
    point: Vec2i,
    direction: Direction,
    lookFor: Set<Char>,
): Boolean {
    var newNext = point.nextInDirection(direction)
    val movableBoxes = buildList {
        while (get(newNext) in lookFor) {
            add(newNext)
            newNext = newNext.nextInDirection(direction)
        }
    }

    when (get(newNext)) {
        '#' -> return false
        null -> moveBoxes(movableBoxes, direction)
        else -> error("")
    }

    return true
}

private fun MutableMap<Vec2i, Char>.canMoveVertically(
    robot: Vec2i,
    direction: Direction,
): Boolean = findMovableBoxes(robot, direction)
    .also { boxes -> moveBoxes(boxes, direction) }
    .isNotEmpty()

private fun MutableMap<Vec2i, Char>.findMovableBoxes(
    point: Vec2i,
    direction: Direction,
): List<Vec2i> {
    val next = point.nextInDirection(direction)
    when (this[next]) {
        null -> return listOf(point)
        '#' -> return emptyList()
        else -> {
            val [left, right] = getBoxPair(next)

            val leftResult = findMovableBoxes(left, direction).takeIf { it.isNotEmpty() }
                ?: return emptyList()

            val rightResult = findMovableBoxes(right, direction).takeIf { it.isNotEmpty() }
                ?: return emptyList()

            return buildList {
                addAll(leftResult)
                add(left)
                addAll(rightResult)
                add(right)
            }
        }
    }
}

private fun MutableMap<Vec2i, Char>.moveRobot(from: Vec2i, to: Vec2i): Vec2i {
    remove(from)
    put(to, '@')
    return to
}

private fun MutableMap<Vec2i, Char>.moveBoxes(
    boxesToMove: List<Vec2i>,
    direction: Direction,
) {
    val movedBoxes = boxesToMove.map { it.nextInDirection(direction) to getValue(it) }
    boxesToMove.forEach { remove(it) }
    putAll(movedBoxes)
}

private fun expandMapRow(row: String): String =
    row.map { value ->
        when (value) {
            '#' -> "##"
            'O' -> "[]"
            '.' -> ".."
            '@' -> "@."
            else -> error("")
        }
    }.joinToString("")

private fun MutableMap<Vec2i, Char>.getBoxPair(side: Vec2i): Pair<Vec2i, Vec2i> =
    when (this[side]) {
        '[' -> side to side.right
        ']' -> side.left to side
        else -> error("")
    }
