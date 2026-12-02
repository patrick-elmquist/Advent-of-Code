package day07

import day
import day.Input

// answer #1: airlri
// answer #2: 1206

fun main() = day(n = 7) {
    part1 { input ->
        findRoot(input)
    }
    verify {
        expect result "airlri"
        run test 1 expect "tknk"
    }

    part2 { input ->
        val root = findRoot(input)
        val programs = parsePrograms(input)

        val culprit = findImbalance(
            node = programs.getValue(root),
            programs = programs,
        )

        val sibling = culprit.parent!!
            .refs
            .first { it != culprit }

        culprit.weight + (sibling.totalWeight - culprit.totalWeight)
    }
    verify {
        expect result 1206
        run test 1 expect 60
    }
}

private fun parsePrograms(input: Input): Map<String, Program> {
    val refs = mutableListOf<Pair<Program, String>>()
    val programs = input.lines.associate { line ->
        val split = line.split(" -> ")
        val start = split[0].split(" ")
        val name = start.first()
        val weight = start.last().removeSurrounding("(", ")").toInt()

        val program = Program(weight)

        if (split.size == 2) {
            split.last().split(", ").forEach { refs.add(program to it) }
        }

        name to program
    }

    refs.forEach { [parent, child] ->
        val other = programs.getValue(child)
        parent.refs.add(other)
        other.parent = parent
    }
    return programs
}

private fun findRoot(input: Input): String {
    val programs = mutableSetOf<String>()
    val heldUp = mutableSetOf<String>()
    input.lines.forEach { line ->
        val split = line.split(" -> ")
        programs += split[0].split(" ").first()
        if (split.size > 1) {
            heldUp += split.last().split(", ")
        }
    }
    return (programs - heldUp).single()
}

private fun findImbalance(
    node: Program,
    programs: Map<String, Program>,
): Program {
    val groups = node.refs.groupBy { it.totalWeight }
    if (groups.size == 1) {
        return node // I'm the problem
    } else {
        val entry = groups.entries.single { it.value.size == 1 }
        return findImbalance(
            node = entry.value.single(),
            programs = programs,
        )
    }
}

private class Program(
    val weight: Int,
    val refs: MutableList<Program> = mutableListOf(),
    var parent: Program? = null,
) {
    val totalWeight: Int by lazy {
        weight + refs.sumOf { it.totalWeight }
    }
}
