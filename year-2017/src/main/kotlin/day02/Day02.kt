package day02

import day
import day.Input

// answer #1: 43074
// answer #2: 280

fun main() = day(n = 2) {
    part1 { input ->
        parseNumberRows(input)
            .sumOf { numbers -> numbers.max() - numbers.min() }
    }
    verify {
        expect result 43074
        run test 1 expect 18
    }

    part2 { input ->
        parseNumberRows(input)
            .sumOf { numbers -> findEvenlyDivisible(numbers) }
    }
    verify {
        expect result 280
        run test 2 expect 9
    }
}

private fun parseNumberRows(input: Input) =
    input.lines.map { it.split("\\s+".toRegex()).map(String::toInt) }

private fun findEvenlyDivisible(numbers: List<Int>): Int {
    for (n1 in numbers) {
        for (n2 in numbers) {
            if (n1 == n2) continue
            if (n1 % n2 == 0) return n1 / n2
        }
    }
    error("should never happen")
}
