package day06

import day
import kotlin.collections.reduce

// answer #1: 6295830249262
// answer #2: 9194682052782

fun main() = day(n = 6) {
    part1 { input ->
        val lines = input.lines
            .map(String::trim)
            .map { it.split("\\s+".toRegex()).map(String::trim) }

        val operators = lines.last().map { it.first() }
        val lists = List(operators.size) { mutableListOf<Long>() }
        lines.dropLast(1).forEach { line ->
            line.forEachIndexed { i, number -> lists[i].add(number.toLong()) }
        }

        operators.zip(lists)
            .sumOf { [operator, numbers] -> numbers.reduce(operator) }
    }
    verify {
        expect result 6295830249262L
        run test 1 expect 4277556L
    }

    part2 { input ->
        val lines = input.lines.map { "$it " }
        var operator: Char? = null
        val numbers = mutableListOf<Long>()
        lines.first().indices.sumOf { columnIndex ->
            val column = lines.map { it[columnIndex] }
            if (column.all(Char::isWhitespace)) {
                numbers.reduce(operator!!)
            } else {
                if (column.last() in setOf('*', '+')) {
                    operator = column.last()
                    numbers.clear()
                }
                numbers.add(column.dropLast(1).joinToString("").trim().toLong())
                0L
            }
        }
    }
    verify {
        expect result 9194682052782L
        run test 1 expect 3263827L
    }
}

private fun List<Long>.reduce(operator: Char): Long =
    reduce(
        when (operator) {
            '*' -> Long::times
            else -> Long::plus
        },
    )
