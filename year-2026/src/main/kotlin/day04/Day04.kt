package day04

import day

// answer #1: 7984
// answer #2: 1999

fun main() = day(n = 4) {
    part1 { input ->
        input.lines.sumOf(::findInstructionLength)
    }
    verify {
        expect result 7984
        run test 1 expect 16
    }

    part2 { input ->
        val fullBarcode = input.lines.joinToString("")
        findInstructionLength(fullBarcode)
    }
    verify {
        expect result 1999
        run test 2 expect 16
    }
}

private fun findInstructionLength(string: String): Int {
    for (pattern in 1..string.length) {
        (0..<pattern)
            .all { offset ->
                // Check if chars on the same interval are equal
                (offset..<string.length step pattern)
                    .mapNotNull { i -> string[i].takeIf { it != '?' } }
                    .toSet()
                    .let { it.size <= 1 }
            }
            .onTrue { return pattern }
    }
    error("Invalid string: $string")
}
