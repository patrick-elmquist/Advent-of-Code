package day16

import day
import ext.match
import ext.sliceByBlankLine

// Answer #1: 20231
// Answer #2: 1940065747861

private val CONDITION_REGEX =
    "(^[^:]*): ([0-9]{1,3})-([0-9]{1,3}) or ([0-9]{1,3})-([0-9]{1,3})".toRegex()

fun main() = day(n = 16) {
    part1 { input ->
        val [rules, _, tickets] = input.lines.sliceByBlankLine()
        val ranges = rules.toConditions().values.flatten()

        tickets.drop(1)
            .toTickets()
            .sumOf {
                it.filter { n -> ranges.all { range -> n !in range } }.sum()
            }
    }
    verify {
        expect result 20231
    }

    part2 { input ->
        val [rules, my, otherTickets] = input.lines.sliceByBlankLine()
        val conditions = rules.toConditions()
        val myTicket = my.drop(1).toTickets().first()
        val tickets = otherTickets.drop(1).toTickets()
        val ranges = conditions.values.flatten()
        val validTickets = filterValidTickets(tickets, ranges)

        findNameToColumnMap(validTickets, conditions)
            .getDepartureValuesForTicket(myTicket)
            .reduce { acc, i -> acc * i }
    }
    verify {
        expect result 1940065747861L
    }
}

private fun filterValidTickets(tickets: List<List<Int>>, ranges: List<IntRange>) =
    tickets.filter { ticket -> ticket.all { number -> ranges.any { range -> number in range } } }

private fun List<String>.toConditions(): Map<String, List<IntRange>> =
    associate { it.toCondition() }

private fun Map<String, Int>.getDepartureValuesForTicket(myTicket: List<Int>) =
    filterKeys { it.contains("departure") }.values.map { myTicket[it].toLong() }

private fun List<String>.toTickets() = map { it.split(",").map(String::toInt) }
private fun String.toCondition() =
    CONDITION_REGEX
        .match(this).let { [name, s1, e1, s2, e2] ->
            name to listOf(
                s1.toInt()..e1.toInt(),
                s2.toInt()..e2.toInt(),
            )
        }

private fun findNameToColumnMap(
    tickets: List<List<Int>>,
    conditions: Map<String, List<IntRange>>,
): Map<String, Int> {
    val matchingConditions = tickets.first().indices
        .map { i -> i to findMatchingConditions(conditions, tickets, i) }
        .toMutableList()

    val columnToNameMap = mutableMapOf<String, Int>()
    while (matchingConditions.isNotEmpty()) {
        val entry = matchingConditions.minByOrNull { [_, conditions] -> conditions.size }
            ?: error("")

        val condition = entry.second.keys.first()
        matchingConditions.apply { remove(entry) }
            .forEach { [_, conditions] -> conditions.remove(condition) }

        columnToNameMap[condition] = entry.first
    }
    return columnToNameMap
}

private fun List<List<Int>>.getColumn(index: Int) = map { it[index] }
private fun findMatchingConditions(
    conditions: Map<String, List<IntRange>>,
    tickets: List<List<Int>>,
    index: Int,
) =
    conditions.filterValues { ranges ->
        tickets.getColumn(index).all { field -> ranges.any { range -> field in range } }
    }.toMutableMap()
