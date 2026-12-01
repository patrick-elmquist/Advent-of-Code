package day05

import day

// answer #1: 11546
// answer #2: 5124

fun main() {
    day(n = 5) {
        part1 { input ->
            val polymer = input.lines.first()
            val combinations = generateCombinations()
            findReducedPolymerLength(polymer, combinations)
        }
        verify {
            expect result 11546
            run test 1 expect 10
        }

        part2 { input ->
            val polymer = input.lines.first()
            val combinations = generateCombinations()
            ('a'..'z').minOf { c ->
                val p = polymer.replace("$c", "").replace(c.uppercase(), "")
                findReducedPolymerLength(p, combinations)
            }
        }
        verify {
            expect result 5124
            run test 1 expect 4
        }
    }
}

private fun generateCombinations(): Set<String> =
    ('a'..'z')
        .flatMap { c -> setOf(c + c.uppercase(), c.uppercase() + c) }
        .toSet()

private fun findReducedPolymerLength(
    initialPolymer: String,
    combinations: Set<String>,
): Int {
    var polymer = initialPolymer
    do {
        val lengthBefore = polymer.length
        combinations.forEach { polymer = polymer.replace(it, "") }
    } while (lengthBefore != polymer.length)
    return polymer.length
}