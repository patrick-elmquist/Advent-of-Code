package day12

import day

// answer #1: 115
// answer #2: 221

fun main() = day(n = 12) {
    part1 { input ->
        val programsWithLinks = input.lines.associate { line ->
            line.split(" <-> ").let { [a, b] -> a to b.split(", ") }
        }

        findGroup("0", programsWithLinks).size
    }
    verify {
        expect result 115
        run test 1 expect 6
    }

    part2 { input ->
        val programsWithLinks = input.lines.associate { line ->
            line.split(" <-> ").let { [a, b] -> a to b.split(", ") }
        }

        var groups = 0
        val programs = programsWithLinks.keys.toMutableList()
        while (programs.isNotEmpty()) {
            val start = programs.removeFirst()
            programs -= findGroup(start, programsWithLinks)
            groups++
        }
        groups
    }
    verify {
        expect result 221
    }
}

private fun findGroup(
    start: String,
    programsWithLinks: Map<String, List<String>>,
): MutableSet<String> {
    val visited = mutableSetOf<String>()
    val queue = mutableListOf(start)
    while (queue.isNotEmpty()) {
        val id = queue.removeFirst()
        visited += id
        queue.addAll(programsWithLinks.getValue(id) - visited)
    }
    return visited
}
