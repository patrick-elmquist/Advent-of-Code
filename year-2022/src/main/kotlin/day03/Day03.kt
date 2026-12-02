package day03

import day

// answer #1: 7763
// answer #2: 2569

fun main() = day(n = 3) {
    part1 { input ->
        input.lines.sumOf { line ->
            val [left, right] = line.chunked(line.length / 2).map(String::toSet)
            left.intersect(right).single().priority
        }
    }
    verify {
        expect result 7763
    }
    part2 { input ->
        input.lines.chunked(3) { group ->
            val [first, second, third] = group.map(String::toSet)
            first.intersect(second).intersect(third).single().priority
        }.sum()
    }
    verify {
        expect result 2569
    }
}

private val Char.priority: Int
    get() = 1 + if (isUpperCase()) this - 'A' + 26 else this - 'a'
