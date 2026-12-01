package day02

import day

// answer #1: 8118
// answer #2: jbbenqtlaxhivmwyscjukztdp

fun main() {
    day(n = 2) {
        part1 { input ->
            var twoLetters = 0
            var threeLetters = 0

            input.lines.forEach { line ->
                val counts = line.groupingBy { it }.eachCount()
                twoLetters += if (counts.values.any { it == 2 }) 1 else 0
                threeLetters += if (counts.values.any { it == 3 }) 1 else 0
            }

            twoLetters * threeLetters
        }
        verify {
            expect result 8118
        }

        part2 { input ->
            var match: String? = null
            outer@ for (l1 in input.lines) {
                for (l2 in input.lines) {
                    val f = l1.zip(l2).filter { [a, b] -> a == b }
                    if (l1.length - f.size == 1) {
                        match = f.map { it.first }.joinToString("")
                        break@outer
                    }
                }
            }
            match
        }
        verify {
            expect result "jbbenqtlaxhivmwyscjukztdp"
        }
    }
}