package day03

import geometry.Vec2i
import day
import day.Input

// answer #1: 532445
// answer #2: 79842967

fun main() {
    day(n = 3) {
        part1 { input ->
            val [parts, symbols] = parsePartsAndSymbols(input)
            parts.filter { part -> part.neighbors.any { it in symbols } }
                .sumOf(Part::value)
        }
        verify {
            expect result 532445
            run test 1 expect 4361
        }

        part2 { input ->
            val [parts, symbols] = parsePartsAndSymbols(input)
            symbols.filter { [_, symbol] -> symbol == '*' }
                .keys
                .map { position -> parts.filter { part -> position in part.neighbors }.map(Part::value) }
                .filter { partNumbers -> partNumbers.size == 2 }
                .sumOf { partNumbers -> partNumbers.reduce(Int::times) }
        }
        verify {
            expect result 79842967
            run test 1 expect 467835
        }
    }
}

private fun parsePartsAndSymbols(input: Input): Pair<List<Part>, MutableMap<Vec2i, Char>> {
    val pattern = """(\d+)""".toRegex()
    val parts = mutableListOf<Part>()
    val symbols = mutableMapOf<Vec2i, Char>()
    input.lines.forEachIndexed { y, line ->
        symbols += line.withIndex()
            .filter { [_, c] -> !c.isDigit() && c != '.' }
            .map { [x, symbol] -> Vec2i(x, y) to symbol }

        parts += pattern.findAll(line).map { Part(it.value, Vec2i(it.range.first, y)) }
    }
    return parts to symbols
}

private data class Part(private val number: String, private val point: Vec2i) {
    val value = number.toInt()
    val neighbors = buildSet {
        add(point.copy(x = point.x - 1))
        add(point.copy(x = point.x + number.length))
        for (x in (point.x - 1)..(point.x + number.length)) {
            add(Vec2i(x, point.y - 1))
            add(Vec2i(x, point.y + 1))
        }
    }
}
