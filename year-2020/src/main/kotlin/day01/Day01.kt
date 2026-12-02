package day01

import day

// Answer #1: 806656
// Answer #2: 230608320

fun main() = day(n = 1) {
    part1 { input ->
        val ints = input.lines.map(String::toInt)
        ints.forEach { n1 ->
            ints.forEach { n2 -> if (n1 + n2 == 2020) return@part1 n1 * n2 }
        }
    }
    verify {
        expect result 806656
    }

    part2 { input ->
        val ints = input.lines.map(String::toInt)
        ints.forEach { n1 ->
            ints.forEach { n2 ->
                ints.forEach { n3 -> if (n1 + n2 + n3 == 2020) return@part2 n1 * n2 * n3 }
            }
        }
    }
    verify {
        expect result 230608320
    }
}
