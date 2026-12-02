package day04

import day

// answer #1: 547
// answer #2: 843

fun main() = day(n = 4) {
    part1 { input ->
        input.lines
            .toNumberSets()
            .count { [a, b] -> a.containsAll(b) || b.containsAll(a) }
    }
    verify {
        expect result 547
    }

    part2 { input ->
        input.lines
            .toNumberSets()
            .count { [a, b] -> a.intersect(b).isNotEmpty() }
    }
    verify {
        expect result 843
    }
}

private fun List<String>.toNumberSets() =
    map { line ->
        line.split(',').map { pair ->
            val [start, end] = pair.split("-")
            (start.toInt()..end.toInt()).toSet()
        }
    }

