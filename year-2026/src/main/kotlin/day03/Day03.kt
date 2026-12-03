package day03

import day
import day.Input
import ext.grid
import geometry.Vec2i

// answer #1: 312
// answer #2: 1417

fun main() = day(n = 3) {
    part1 { input ->
        findSquares(
            trees = parseForest(input),
            allowRotated = false,
        ).size
    }
    verify {
        expect result 312
        run test 1 expect 1
        run test 2 expect 1
        run test 3 expect 2
        run test 4 expect 5
    }

    part2 { input ->
        findSquares(
            trees = parseForest(input),
            allowRotated = true,
        ).size
    }
    verify {
        expect result 1417
        run test 5 expect 1
        run test 1 expect 1
        run test 2 expect 5
        run test 6 expect 6
    }
}

private fun parseForest(input: Input): Set<Vec2i> =
    input.lines.grid.filterValues { it == '#' }.keys

private fun findSquares(trees: Set<Vec2i>, allowRotated: Boolean) =
    buildSet {
        val sorted = trees.sorted()
        for (p1 in sorted) {
            for (p2 in sorted) {
                val (x, y) = p2
                val isValid = if (allowRotated)
                    x >= p1.x && y >= p1.y
                else
                    x == p1.x || y == p1.y

                if (!isValid) continue

                val dx = p1.x - p2.x
                val dy = p1.y - p2.y
                val p3 = Vec2i(p2.x + dy, p2.y - dx)
                val p4 = Vec2i(p1.x + dy, p1.y - dx)
                val square = setOf(p1, p2, p3, p4)
                if (square.size == 4 && trees.containsAll(square)) add(square)
            }
        }
    }
