package v1.day01

import day

// Answer #1: 3334282
// Answer #2: 4998585

fun main() = day(n = 1) {
    part1 { input ->
        input.lines.map(String::toInt).sumOf { calculateFuel(it) }
    }
    verify {
        expect result 3334282
    }

    part2 { input ->
        input.lines.map(String::toInt).sumOf { calculateFuelRecursive(it) }
    }
    verify {
        expect result 4998585
    }
}

private fun calculateFuel(mass: Int): Int = (mass / 3) - 2
private fun calculateFuelRecursive(mass: Int): Int =
    calculateFuel(mass).let { if (it > 0) it + calculateFuelRecursive(it) else 0 }
