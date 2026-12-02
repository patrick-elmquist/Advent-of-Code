package day21

import day
import day.Input
import ext.allOrientations
import geometry.Vec2i

// answer #1: 150
// answer #2: 2606275

private val initial = setOf(
    /*        */ Vec2i(1, 0),
    /*                     */ Vec2i(2, 1),
    Vec2i(0, 2), Vec2i(1, 2), Vec2i(2, 2),
)

fun main() = day(n = 21) {
    part1 { input ->
        solve(parseRules(input), if (input.isTest) 2 else 5)
    }
    verify {
        expect result 150
        run test 1 expect 12
    }

    part2 { input ->
        solve(parseRules(input), 18)
    }
    verify {
        expect result 2606275
    }
}

private val twoByTwo = setOf(
    Vec2i(0, 0), Vec2i(1, 0),
    Vec2i(0, 1), Vec2i(1, 1),
)

private val threeByThree = setOf(
    Vec2i(0, 0), Vec2i(1, 0), Vec2i(2, 0),
    Vec2i(0, 1), Vec2i(1, 1), Vec2i(2, 1),
    Vec2i(0, 2), Vec2i(1, 2), Vec2i(2, 2),
)

private fun solve(
    rules: List<Rule>,
    iterations: Int,
    startState: Set<Vec2i> = initial,
): Int {
    var gridSize = 3
    var grid = startState
    repeat(iterations) {
        val [size, squareTemplate] = when {
            gridSize % 2 == 0 -> 2 to twoByTwo
            else -> 3 to threeByThree
        }

        val newGrid = mutableSetOf<Vec2i>()
        for (row in 0..<gridSize / size) {
            for (col in 0..<gridSize / size) {
                val offset = Vec2i(col * size, row * size)
                val chunk = squareTemplate
                    .filter { it + offset in grid }
                    .toSet()

                val rule = rules.first { rule -> chunk in rule.orientations }

                val newGridOffset = offset + Vec2i(col, row)
                newGrid += rule.output(newGridOffset)
            }
        }
        grid = newGrid
        gridSize += (gridSize / size)
    }

    return grid.size
}

private fun parseRules(input: Input): List<Rule> {
    val rules = input.lines.map {
        val [pattern, output] = it.split(" => ")
        Rule(pattern, output)
    }
    return rules
}

private data class Rule(
    val pattern: String,
    val output: String,
) {
    val base = buildSet {
        output.split("/").forEachIndexed { y, line ->
            line.forEachIndexed { x, ch ->
                if (ch == '#') add(Vec2i(x, y))
            }
        }
    }

    val orientations = pattern
        .replace("/", "\n")
        .allOrientations()
        .map { string ->
            buildSet {
                string.split("\n").forEachIndexed { y, line ->
                    line.forEachIndexed { x, ch ->
                        if (ch == '#') add(Vec2i(x, y))
                    }
                }
            }
        }
        .toSet()

    fun output(offset: Vec2i): Set<Vec2i> =
        base.map { it + offset }.toSet()
}
