package day02

import day
import ext.match

// Answer #1: 582
// Answer #2: 729

private val REGEX = "([0-9]+)-([0-9]+) ([a-z]): ([a-z]+)".toRegex()

fun main() = day(n = 2) {
    part1 { input ->
        input.lines.count { line ->
            REGEX.match(line).let { [min, max, c, s] ->
                val letter = c.first()
                val minMax = min.toInt()..max.toInt()
                s.count { it == letter } in minMax
            }
        }
    }
    verify {
        expect result 582
    }

    part2 { input ->
        input.lines.count { line ->
            REGEX.match(line).let { [i1, i2, c, s] ->
                val letter = c.first()
                val indices = listOf(i1.toInt(), i2.toInt())
                indices.count { s[it - 1] == letter } == 1
            }
        }
    }
    verify {
        expect result 729
    }
}
