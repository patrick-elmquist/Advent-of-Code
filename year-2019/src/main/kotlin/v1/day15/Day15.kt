package v1.day15

import common.IntCode
import day
import geometry.Vec2i

// Answer #1: 240
// Answer #2: 322

fun main() = day(n = 15) {
    part1 { input ->
        val map = createMap(
            IntCode(input.lines.first().split(",").map(String::toLong)),
        )
        val start = map.entries.first { it.value == 'S' }.key
        val oxygenSystem = map.entries.first { it.value == 'O' }.key
        findShortestPath(map = map, from = start, to = oxygenSystem)
    }
    verify {
        expect result 240
    }

    part2 { input ->
        val map = createMap(
            IntCode(input.lines.first().split(",").map(String::toLong)),
        )
        val oxygenSystem = map.entries.first { it.value == 'O' }.key
        observeOxygen(map = map, source = oxygenSystem)
    }
    verify {
        expect result 322
    }
}

private fun observeOxygen(map: Map<Vec2i, Char>, source: Vec2i): Int {
    val tiles = map.filter { it.value != '#' }.mapValues { -1 }.toMutableMap()
    val queue = mutableListOf<Vec2i>()
    queue.add(source)
    tiles[source] = 0

    while (tiles.values.filter { it != -1 }.size != tiles.size || queue.isNotEmpty()) {
        visitAndQueueNeighbours(queue.removeAt(0), tiles, queue)
    }
    return tiles.values.max()
}

private fun findShortestPath(map: Map<Vec2i, Char>, from: Vec2i, to: Vec2i): Int {
    val tiles = map.filter { it.value != '#' }.mapValues { -1 }.toMutableMap()
    val queue = mutableListOf<Vec2i>()
    queue.add(from)
    tiles[from] = 0

    var point: Vec2i? = null
    while (point != to) {
        point = queue.removeAt(0)
        visitAndQueueNeighbours(point, tiles, queue)
    }
    return tiles[point] ?: error("")
}

private fun visitAndQueueNeighbours(
    point: Vec2i,
    tiles: MutableMap<Vec2i, Int>,
    queue: MutableList<Vec2i>,
) {
    point.neighbors()
        .filter { it in tiles && tiles[it] == -1 }
        .forEach {
            tiles[it] = (tiles[point] ?: error("You cocked up!")) + 1
            queue.add(it)
        }
}

private fun createMap(program: IntCode): Map<Vec2i, Char> {
    val start = Vec2i(0, 0)
    var oxygen: Vec2i? = null

    val map = mutableMapOf<Vec2i, Char>()
    map[start] = 'S'

    var point = start
    var direction = CardinalDirection.EAST
    while (true) {
        val nextPoint = point.next(direction).takeIf { it != start } ?: break

        map[nextPoint] = when (val status = program.run(direction.n)) {
            0L -> {
                direction = direction.ccw()
                '#'
            }

            1L -> {
                if (point != oxygen && point != start) {
                    map[point] = '.'
                }
                point = nextPoint
                direction = direction.cw()
                'D'
            }

            2L -> {
                map[point] = '.'
                oxygen = nextPoint
                point = nextPoint
                direction = direction.cw()
                'O'
            }

            else -> error("Not sure what to do with: $status")
        }
    }
    return map
}

private fun Vec2i.next(dir: CardinalDirection) = when (dir) {
    CardinalDirection.NORTH -> copy(y = y + 1)
    CardinalDirection.SOUTH -> copy(y = y - 1)
    CardinalDirection.WEST -> copy(x = x - 1)
    CardinalDirection.EAST -> copy(x = x + 1)
}

enum class CardinalDirection(val n: Long) {
    NORTH(1), SOUTH(2), WEST(3), EAST(4);

    fun cw() = when (this) {
        NORTH -> EAST
        EAST -> SOUTH
        SOUTH -> WEST
        WEST -> NORTH
    }

    fun ccw() = when (this) {
        NORTH -> WEST
        EAST -> NORTH
        SOUTH -> EAST
        WEST -> SOUTH
    }
}
