package day07

import day

// Answer #1: 151
// Answer #2: 41559

fun main() = day(n = 7) {
    part1 { input ->
        calculateAncestors(input.lines.toReversedBagGraph(), "shiny gold").last()
    }
    verify {
        expect result 151
    }

    part2 { input ->
        calculateBagCount(input.lines.toBagGraph(), "shiny gold")
    }
    verify {
        expect result 41559
    }
}

private fun calculateAncestors(graph: Map<String, MutableSet<String>>, color: String): Sequence<Int> {
    val parentsToCheck = (graph[color] ?: error("")).toMutableList()
    return generateSequence(mutableSetOf<String>()) { set ->
        if (parentsToCheck.isEmpty()) return@generateSequence null
        val parentColor = parentsToCheck.removeFirst()
        parentsToCheck.addAll(graph[parentColor] ?: emptyList())
        set.apply { add(parentColor) }
    }.map { it.size }
}

private fun calculateBagCount(graph: Map<String, MutableMap<String, Int>>, color: String): Int {
    val bag = graph[color] ?: error("")
    if (bag.isEmpty()) return 0
    return bag.values.sum() + bag.map { [c, n] -> n * calculateBagCount(graph, c) }.sum()
}

private fun List<String>.toBagGraph() =
    filter { "no other" !in it }
        .fold(mutableMapOf<String, MutableMap<String, Int>>()) { bags, line ->
            val color = line.getColor()
            val bag = bags.getOrPut(color) { mutableMapOf() }
            line.getBags().forEach { [otherColor, count] ->
                bags.getOrPut(otherColor) { mutableMapOf() }
                bag[otherColor] = count
            }
            return@fold bags
        }

private fun List<String>.toReversedBagGraph() =
    filter { "no other" !in it }
        .fold(mutableMapOf<String, MutableSet<String>>()) { bags, line ->
            val color = line.getColor()
            bags.putIfAbsent(color, mutableSetOf())
            line.getBags().forEach { [otherColor, _] ->
                bags.getOrPut(otherColor) { mutableSetOf() }.add(color)
            }
            return@fold bags
        }

private fun String.getColor() = split(" ").take(2).joinToString(" ")
private fun String.getBags(): Map<String, Int> {
    val i = indexOfFirst { it.isDigit() }
    val others = drop(i).split(", ").map { it.split(" ") }
    return others.associate {
        it.drop(1).take(2).joinToString(" ") to it.first().toInt()
    }
}
