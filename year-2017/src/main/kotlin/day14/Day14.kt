package day14

import day
import day10.knotHash
import ext.arrayDequeOf
import geometry.Vec2i

// answer #1: 8226
// answer #2: 1128

fun main() = day(n = 14) {
    part1 { input ->
        val grid = buildGrid(key = input.lines.first())
        grid.size
    }
    verify {
        expect result 8226
        run test 1 expect 8108
    }

    part2 { input ->
        val key = input.lines.first()

        val grid = buildGrid(key)

        val globalQueue = ArrayDeque(grid)
        var groupCount = 0
        while (globalQueue.isNotEmpty()) {
            val visited = mutableSetOf<Vec2i>()
            val groupQueue = arrayDequeOf(globalQueue.removeFirst())

            while (groupQueue.isNotEmpty()) {
                val node = groupQueue.removeFirst()

                if (node in visited) continue
                visited.add(node)

                groupQueue += node.neighbors(diagonal = false)
                    .filter { it in grid && it !in visited }
            }
            groupCount++

            globalQueue -= visited
        }

        groupCount
    }
    verify {
        expect result 1128
        run test 1 expect 1242
    }
}

private fun buildGrid(key: String): MutableSet<Vec2i> {
    val grid = mutableSetOf<Vec2i>()
    repeat(128) { row ->
        grid += knotHash("$key-$row")
            .map(Char::hexToBits)
            .joinToString("")
            .mapIndexedNotNull { col, c ->
                if (c == '1') Vec2i(col, row) else null
            }
    }
    return grid
}

private fun Char.hexToBits(): String =
    digitToInt(16)
        .toString(2)
        .padStart(4, '0')
