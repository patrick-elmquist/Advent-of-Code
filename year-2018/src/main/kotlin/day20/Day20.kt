package day20

import day
import day.Input
import ext.arrayDequeOf
import geometry.Direction
import geometry.Vec2i
import geometry.isHorizontal
import geometry.of

// answer #1: 3879
// answer #2: 8464

fun main() = day(n = 20) {
    part1 { input ->
        val nodes = parseNodes(input)

        val start = Vec2i(0, 0)
        val map = buildMap {
            put(start, 'X')
            navigateMap(start, nodes)
        }

        measureDistances(start, map).maxOf { it.value }
    }
    verify {
        expect result 3879
        run test 1 expect 10
        run test 2 expect 18
    }

    part2 { input ->
        val nodes = parseNodes(input)

        val start = Vec2i(0, 0)
        val map = buildMap {
            put(start, 'X')
            navigateMap(start, nodes)
        }

        measureDistances(start, map)
            .filter { map[it.key] == '.' }
            .count { it.value >= 1000 }
    }
    verify {
        expect result 8464
    }
}

private fun measureDistances(
    start: Vec2i,
    map: Map<Vec2i, Char>,
): MutableMap<Vec2i, Int> {
    val queue = arrayDequeOf(start to 0)
    val seen = mutableSetOf<Vec2i>()
    val distances = mutableMapOf(start to 0)
    while (queue.isNotEmpty()) {
        val [pos, doors] = queue.removeFirst()

        if (!seen.add(pos)) continue

        if ((distances[pos] ?: Int.MIN_VALUE) > doors) continue
        distances[pos] = doors

        val nextDoors = doors + if (map[pos] in setOf('-', '|')) 1 else 0
        pos.neighbors()
            .filter { it in map }
            .forEach {
                if ((distances[it] ?: Int.MIN_VALUE) < nextDoors) {
                    queue += it to nextDoors
                }
            }
    }
    return distances
}

private fun MutableMap<Vec2i, Char>.navigateMap(
    position: Vec2i,
    nodes: List<Node>,
) {
    var current = position
    nodes.forEach { node ->
        when (node) {
            is Literal -> {
                node.value.map { Direction.of(it) }.forEach { dir ->
                    val nextDoor = current.nextInDirection(dir)
                    this[nextDoor] = if (dir.isHorizontal) '|' else '-'
                    val nextPos = current.nextInDirection(dir, 2)
                    this[nextPos] = '.'
                    current = nextPos
                }
            }

            is Group -> {
                node.branches.forEach { branch ->
                    navigateMap(
                        current,
                        branch,
                    )
                }
            }
        }
    }
}

private fun parseNodes(input: Input): List<Node> =
    input.lines.first().drop(1).dropLast(1).let(::PatternParser).parse().first()

private sealed interface Node {
    data class Literal(val value: String) : Node
    data class Group(val branches: List<List<Node>>) : Node
}

private class PatternParser(private val input: String) {
    private var i = 0

    fun parse(): List<List<Node>> = parseBranches(stopAtGroupEnd = false)

    private fun parseBranches(stopAtGroupEnd: Boolean): List<List<Node>> {
        val branches = mutableListOf<List<Node>>()
        while (true) {
            branches += parseSequence(stopAtGroupEnd)
            if (i < input.length && input[i] == '|') i++ else break
        }
        return branches
    }

    private fun parseSequence(stopAtGroupEnd: Boolean): List<Node> {
        val items = mutableListOf<Node>()
        val literal = StringBuilder()

        fun flushLiteral() {
            if (literal.isNotEmpty()) {
                items += Node.Literal(literal.toString())
                literal.clear()
            }
        }

        while (i < input.length) {
            when (input[i]) {
                '|' -> {
                    flushLiteral()
                    return items
                }

                '(' -> {
                    flushLiteral()
                    i++ // consume '('
                    val branches = parseBranches(stopAtGroupEnd = true)
                    require(i < input.length && input[i] == ')') { "Unclosed '(' at index $i" }
                    i++ // consume ')'
                    items += Node.Group(branches)
                }

                ')' -> {
                    flushLiteral()
                    if (stopAtGroupEnd) return items
                    error("Unexpected ')' at index $i")
                }

                else -> {
                    literal.append(input[i])
                    i++
                }
            }
        }

        flushLiteral()
        return items
    }
}
