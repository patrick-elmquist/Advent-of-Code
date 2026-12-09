package day09

import day
import day.grid
import geometry.Vec2i

// answer #1: 7900614718
// answer #2: 8724107804

fun main() = day(n = 9) {
    part1 { input ->
        val grid = input.grid
            .filter { it.value != '#' }
            .toMutableMap()
        quickRepair(grid)
        calculateScore(grid)
    }
    verify {
        expect result 7900614718L
        run test 1 expect 290521L
        run test 2 expect 50104L
        run test 3 expect 1853455L
    }

    part2 { input ->
        val grid = input.grid.filter { it.value != '#' }
        calculateScore(solve(grid))
    }
    verify {
        expect result 8724107804L
        run test 1 expect 662985L
        run test 3 expect 2663193L
    }
}

private fun quickRepair(grid: MutableMap<Vec2i, Char>) {
    while (true) {
        val unknown = grid.entries.sortedBy { it.key }
            .filter { it.value == '.' }
            .map { it.key }

        val queue = ArrayDeque<Vec2i>().apply { addAll(unknown) }
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()

            val left = grid[current.left].takeIf { it != '#' }
            val up = grid[current.up].takeIf { it != '#' }
            val right = grid[current.right].takeIf { it != '#' }
            val down = grid[current.down].takeIf { it != '#' }

            val all = listOf(left, right, down, up)
            if (all.count { it == '.' } > 2) continue

            if (left == null && up == null && right == null && down == null)
                continue

            val upBlocked = setOf(null, 'J', 'L', '-')
            val downBlocked = setOf(null, '7', 'F', '-')
            val leftBlocked = setOf(null, '7', 'J', '|')
            val rightBlocked = setOf(null, 'F', 'L', '|')
            val char = when {
                left in leftBlocked && up in upBlocked -> 'F'
                right in rightBlocked && up in upBlocked -> '7'
                left in leftBlocked && down in downBlocked -> 'L'
                right in rightBlocked && down in downBlocked -> 'J'
                up in upBlocked && down in downBlocked -> '-'
                left in leftBlocked && right in rightBlocked -> '|'

                left in setOf('F', 'L', '-') && right in setOf('7', 'J', '-') -> '-'
                up in setOf('F', '7', '|') && down in setOf('L', 'J', '|') -> '|'

                left in setOf('-', 'F', 'L') -> {
                    when {
                        down in setOf('|', 'L', 'J') -> '7'
                        up in setOf('|', '7', 'F') -> 'J'
                        else -> null
                    }
                }

                right in setOf('-', 'J', '7') -> {
                    when {
                        down in setOf('|', 'L', 'J') -> 'F'
                        up in setOf('|', '7', 'F') -> 'L'
                        else -> null
                    }
                }


                else -> null
            }
            char?.let { grid[current] = it }
        }
        val after = grid.entries.sortedBy { it.key }
            .filter { it.value == '.' }
            .map { it.key }
        if (unknown.size == after.size) break
    }
}

private const val PIPES = "|-F7LJ"

private fun connections(p: Vec2i, ch: Char): List<Vec2i> = when (ch) {
    '|' -> listOf(p.up, p.down)
    '-' -> listOf(p.left, p.right)
    'F' -> listOf(p.right, p.down)
    '7' -> listOf(p.left, p.down)
    'L' -> listOf(p.up, p.right)
    'J' -> listOf(p.up, p.left)
    else -> emptyList()
}

private class Dsu(n: Int) {
    private val parent = IntArray(n) { it }
    fun find(x: Int): Int {
        var root = x
        while (parent[root] != root) root = parent[root]
        return root
    }

    fun union(a: Int, b: Int): Boolean {
        val aRoot = find(a)
        val bRoot = find(b)
        if (aRoot == bRoot) return false
        parent[aRoot] = bRoot
        return true
    }
}

private fun solve(grid: Map<Vec2i, Char>): Map<Vec2i, Char> {
    val tiles = grid.keys.toList()
    val index = tiles.withIndex().associate { [i, p] -> p to i }
    val dsu = Dsu(tiles.size)
    var components = tiles.size

    // Which neighbors could each tile still connect to?
    val possibleConnections = grid.mapValues { [p, ch] ->
        val candidates = if (ch == '.') {
            p.neighbors().filter { it in grid }.toList()
        } else {
            connections(p, ch)
        }
        candidates
            .filter { n ->
                val other = grid.getValue(n)
                other == '.' || p in connections(n, other)
            }
            .toMutableSet()
    }
    // Which connections are decided?
    val fixedConnections = tiles.associateWith { mutableSetOf<Vec2i>() }

    fun commit(a: Vec2i, b: Vec2i): Boolean {
        if (!fixedConnections.getValue(a).add(b)) return false
        fixedConnections.getValue(b).add(a)
        if (dsu.union(index.getValue(a), index.getValue(b))) components--
        return true
    }

    fun forbid(a: Vec2i, b: Vec2i) {
        possibleConnections.getValue(a) -= b
        possibleConnections.getValue(b) -= a
    }

    // Apply the rules until nothing changes
    do {
        var changed = false
        for (tile in tiles) {
            val possible = possibleConnections.getValue(tile).toList()
            val done = fixedConnections.getValue(tile)
            when {
                done.size == 2 ->
                    for (connection in possible) {
                        if (connection !in done) {
                            forbid(tile, connection)
                            changed = true
                        }
                    }

                possible.size == 2 ->
                    for (connection in possible) {
                        if (commit(tile, connection)) {
                            changed = true
                        }
                    }

                else -> for (connection in possible) {
                    // joining two ends of one chain closes a loop, only OK at the very end
                    val tileChain = dsu.find(index.getValue(tile))
                    val connectionChain = dsu.find(index.getValue(connection))
                    val sameChain = tileChain == connectionChain
                    if (connection !in done && sameChain && components > 1) {
                        forbid(tile, connection)
                        changed = true
                    }
                }
            }
        }
    } while (changed)

    return tiles.associateWith { p ->
        PIPES.first { connections(p, it).toSet() == fixedConnections.getValue(p) }
    }
}

private fun calculateScore(grid: Map<Vec2i, Char>): Long {
    val values = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13,
        '#' to 0,
        '.' to 0,
    )

    return grid.entries.sumOf { [p, value] ->
        values.getValue(value) * (1L + p.x * 1000L + p.y)
    }
}
