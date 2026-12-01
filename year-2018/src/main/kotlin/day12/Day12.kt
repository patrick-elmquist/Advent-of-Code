package day12

import day.Input
import day
import ext.sliceByBlankLine

// answer #1: 2571
// answer #2: 3100000000655

fun main() {
    day(n = 12) {
        part1 { input ->
            val [patterns, state] = parseInput(input)
            runGenerations(state, patterns, generations = 20)
        }
        verify {
            expect result 2571L
            run test 1 expect 325L
        }

        part2 { input ->
            val [patterns, state] = parseInput(input)

            val [gen100, gen200] = listOf(100, 200).map {
                runGenerations(state, patterns, generations = it)
            }
            // After 100 the score increase by 6200 per 100 generations
            // so we score the first 100 separately and just extrapolate
            // the rest.
            (50_000_000_000 - 100) / 100 * (gen200 - gen100) + gen100
        }
        verify {
            expect result 3100000000655L
        }
    }
}

private fun parseInput(input: Input): Pair<Map<String, String>, List<Node>> {
    val [top, bottom] = input.lines.sliceByBlankLine()

    val state = top.first().split(" ").last()
        .mapIndexed { index, it -> Node(it.toString(), index) }
        .let(::addEmptyPadding)

    val patterns = bottom.associate { line ->
        line.split(" => ").let { [a, b] -> a to b }
    }

    return patterns to state
}

private fun runGenerations(
    initialState: List<Node>,
    patterns: Map<String, String>,
    generations: Int,
): Long {
    var state = initialState
    repeat(generations) {
        state = state
            .windowed(5) { window ->
                val pattern = window.joinToString("") { it.value }
                window[2].copy(value = patterns[pattern] ?: ".")
            }
            .let(::addEmptyPadding)
    }
    return state.filter { it.value == "#" }.sumOf { it.index.toLong() }
}

private data class Node(
    var value: String,
    val index: Int,
)

private fun addEmptyPadding(nodes: List<Node>): List<Node> {
    val firstNonDot = nodes.indexOfFirst { it.value != "." }
    val leadingDots = if (firstNonDot == -1) nodes.size else firstNonDot
    val trailingDots =
        if (firstNonDot == -1) nodes.size else nodes.lastIndex - nodes.indexOfLast { it.value != "." }

    val padFront = (5 - leadingDots).coerceAtLeast(0)
    val padBack = (5 - trailingDots).coerceAtLeast(0)

    return if (padFront == 0 && padBack == 0) nodes else buildList(nodes.size + padFront + padBack) {
        val startIndex = nodes.firstOrNull()?.index ?: 0
        for (i in padFront downTo 1) {
            add(Node(".", startIndex - i))
        }
        addAll(nodes)
        val endIndex = nodes.lastOrNull()?.index ?: -1
        for (i in 1..padBack) {
            add(Node(".", endIndex + i))
        }
    }
}
