package day15

import day

// answer #1: 569
// answer #2: 298

private const val aFactor = 16807L
private const val bFactor = 48271L
private const val divisor = 2147483647L
private const val bitMask = 0xFFFFL

fun main() = day(n = 15) {
    part1 { input ->
        val [aStart, bStart] = input.lines
            .map { it.split(" ").last().toLong() }

        var a = aFactor * aStart % divisor
        var b = bFactor * bStart % divisor

        var matchCount = 0
        repeat(40_000_000) {
            a = aFactor * a % divisor
            b = bFactor * b % divisor
            matchCount += if ((a - b) and bitMask == 0L) 1 else 0
        }
        matchCount
    }
    verify {
        expect result 569
        run test 1 expect 588
    }

    part2 { input ->
        val [aStart, bStart] = input.lines
            .map { it.split(" ").last().toLong() }

        var a = (aFactor * aStart) % divisor
        fun progressA() {
            do a = (aFactor * a) % divisor while (a % 4L != 0L)
        }
        if (a % 4L != 0L) progressA()

        var b = (bFactor * bStart) % divisor
        fun progressB() {
            do b = (bFactor * b) % divisor while (b % 8L != 0L)
        }
        if (b % 8L != 0L) progressB()

        var matchCount = 0
        repeat(5_000_000) {
            matchCount += if ((a - b) and bitMask == 0L) 1 else 0
            progressA()
            progressB()
        }
        matchCount
    }
    verify {
        expect result 298
        run test 1 expect 309
    }
}
