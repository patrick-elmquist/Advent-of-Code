package v1.day06

import day

// Answer #1: 344238
// Answer #2: 436

fun main() = day(n = 6) {
    part1 { input ->
        val orbits = input.lines.map { it.split(")") }.associate { it[1] to it[0] }
        orbits.keys.sumOf { planet -> pathToRoot(planet, orbits).count() - 1 }
    }
    verify {
        expect result 344238
    }

    part2 { input ->
        val orbits = input.lines.map { it.split(")") }.associate { it[1] to it[0] }
        val you = pathToRoot(orbits["YOU"], orbits).toSet()
        val santa = pathToRoot(orbits["SAN"], orbits).toSet()
        you.size + santa.size - 2 * you.intersect(santa).size
    }
    verify {
        expect result 436
    }
}

private fun pathToRoot(id: String?, map: Map<String, String>) = generateSequence(id) { map[it] }
