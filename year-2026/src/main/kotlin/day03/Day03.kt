package day03

import day
import ext.grid
import geometry.Vec2i

// answer #1: 312
// answer #2: 1417

fun main() = day(n = 3) {
    part1 { input ->
        val treeSet = input.lines.grid.filterValues { it == '#' }.keys
        findSquares(treeSet, allowRotated = false).size
    }
    verify {
        expect result 312
        run test 1 expect 1
        run test 2 expect 1
        run test 3 expect 2
        run test 4 expect 5
    }

    part2 { input ->
        val treeSet = input.lines.grid.filterValues { it == '#' }.keys
        findSquares(treeSet, allowRotated = true).size
    }
    verify {
        expect result 1417
        run test 5 expect 1
        run test 1 expect 1
        run test 2 expect 5
        run test 6 expect 6
    }
}

private fun findSquares(
    treeSet: Set<Vec2i>,
    allowRotated: Boolean = false,
) = buildSet {
    val sorted = treeSet.sorted()
    for (p1 in sorted) {
        val p2Candidates = sorted.filter { (x, y) ->
            if (allowRotated) {
                x >= p1.x && y >= p1.y
            } else {
                x == p1.x || y == p1.y
            }
        }

        for (p2 in p2Candidates) {
            if (p1 == p2) continue

            val dx = p1.x - p2.x
            val dy = p1.y - p2.y
            val set = setOf(
                p1,
                p2,
                Vec2i(p2.x + dy, p2.y - dx),
                Vec2i(p1.x + dy, p1.y - dx),
            )
            if (set.size == 4 && set.all { it in treeSet }) add(set)
        }
    }
}
