package day23

import day
import geometry.Vec2i
import day.grid

// answer #1: 4052
// answer #2: 978

fun main() = day(n = 23) {
    part1 { input ->
        val startPositions = input.grid.filterValues { it == '#' }.keys
        val [elves, _] = solve(startPositions, rounds = 10)
        val width = elves.maxOf { it.x } - elves.minOf { it.x } + 1
        val height = elves.maxOf { it.y } - elves.minOf { it.y } + 1
        width * height - elves.size
    }
    verify {
        expect result 4052
        run test 1 expect 110
        run test 2 expect 25
    }

    part2 { input ->
        val startPositions = input.grid.filterValues { it == '#' }.keys
        val [_, round] = solve(startPositions, rounds = Int.MAX_VALUE)
        round
    }
    verify {
        expect result 978
        run test 1 expect 20
    }
}

private val directions = listOf(
    listOf(Vec2i(0, -1), Vec2i(1, -1), Vec2i(-1, -1)),  // N, NE, NW
    listOf(Vec2i(0, 1), Vec2i(1, 1), Vec2i(-1, 1)),     // S, SE, SW
    listOf(Vec2i(-1, 0), Vec2i(-1, -1), Vec2i(-1, 1)),  // W, NW, SW
    listOf(Vec2i(1, 0), Vec2i(1, -1), Vec2i(1, 1))      // E, NE, SE
)

private fun solve(startingPositions: Set<Vec2i>, rounds: Int): Pair<Set<Vec2i>, Int> {
    var elves = startingPositions

    repeat(times = rounds) { i ->
        val proposedMovements = elves.map { from ->
            val to = if (from.neighbors(diagonal = true).none { it in elves }) {
                from
            } else {
                val offset = directions.indices.map { directions[(it + i) % directions.size] }
                    .firstOrNull { dirs -> dirs.none { from + it in elves } }
                    ?.first()
                    ?: Vec2i(0, 0)
                from + offset
            }
            from to to
        }

        val elvesPerCell = proposedMovements.groupingBy { [_, to] -> to }.eachCount()

        elves = proposedMovements
            .map { [from, to] -> to.takeIf { elvesPerCell[it] == 1 } ?: from }
            .toSet()
            .takeIf { it != elves } ?: return elves to i + 1
    }

    return elves to rounds
}
