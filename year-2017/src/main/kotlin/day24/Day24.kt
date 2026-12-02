package day24

import day

// answer #1: 1695
// answer #2: 1673

fun main() = day(n = 24) {
    part1 { input ->
        val connectors = input.lines
            .map { line ->
                line.split("/")
                    .map { it.toInt() }
                    .let { [a, b] -> a to b }
            }

        makeBridges(connectors = connectors).maxOf { it.second }
    }
    verify {
        expect result 1695
        run test 1 expect 31
    }

    part2 { input ->
        val connectors = input.lines
            .map { line ->
                line.split("/")
                    .map { it.toInt() }
                    .let { [a, b] -> a to b }
            }

        makeBridges(connectors = (connectors))
            .groupBy { it.first }
            .maxBy { it.key }
            .value
            .maxOf { it.second }
    }
    verify {
        expect result 1673
        run test 1 expect 19
    }
}

private fun makeBridges(
    connectors: List<Pair<Int, Int>>,
    bridge: List<Pair<Int, Int>> = emptyList(),
): Set<Pair<Int, Int>> {
    val last = bridge.lastOrNull()?.second

    val options = connectors
        .filter { [a, b] ->
            if (last == null) {
                a == 0 || b == 0
            } else {
                a == last || b == last
            }
        }

    if (options.isEmpty()) {
        return setOf(bridge.size to bridge.sumOf { [a, b] -> a + b })
    }

    return options
        .flatMap { connector ->
            val next = when (connector.first) {
                connector.second -> connector
                last -> connector
                else -> if (last == null) connector.sorted() else connector.flip()
            }

            makeBridges(
                connectors = connectors - connector,
                bridge = bridge + next,
            )
        }
        .toSet()
}

private fun Pair<Int, Int>.flip(): Pair<Int, Int> =
    second to first

private fun Pair<Int, Int>.sorted(): Pair<Int, Int> =
    if (first < second) this else second to first
