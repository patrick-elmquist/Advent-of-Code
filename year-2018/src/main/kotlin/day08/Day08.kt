package day08

import day.Input
import day
import java.util.LinkedList

// answer #1: 37439
// answer #2: 20815

fun main() {
    day(n = 8) {
        part1 { input ->
            solve1(parseNodes(input))
        }
        verify {
            expect result 37439
            run test 1 expect 138
        }

        part2 { input ->
            solve2(parseNodes(input))
        }
        verify {
            expect result 20815
            run test 1 expect 66
        }
    }
}

private fun parseNodes(input: Input): LinkedList<Int> =
    LinkedList(input.lines.first().split(" ").map(String::toInt))

private fun solve1(input: MutableList<Int>): Int {
    val children = input.removeFirst()
    val metadata = input.removeFirst()

    var totalCount = 0
    if (children > 0) {
        repeat(children) { totalCount += solve1(input) }
    }

    totalCount += input.take(metadata).sum()
    repeat(metadata) { input.removeFirst() }
    return totalCount
}

private fun solve2(input: MutableList<Int>): Int {
    val childCount = input.removeFirst()
    val metadataCount = input.removeFirst()

    val value = if (childCount == 0) {
        input.take(metadataCount).sum()
    } else {
        val childValues = (0..<childCount).map { solve2(input) }
        input.take(metadataCount).sumOf { childValues.getOrNull(it - 1) ?: 0 }
    }

    repeat(metadataCount) { input.removeFirst() }
    return value
}
