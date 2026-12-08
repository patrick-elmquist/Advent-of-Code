package day08

import day
import kotlin.math.floor
import kotlin.math.sqrt

// answer #1:
// answer #2:

fun main() = day(n = 8) {
    part1 { input ->
        val seed = input.lines[0].split(" ").last()
        val start = input.lines[1].split(" ").last().toLong()
        val length = input.lines[2].split(" ").last().toInt()

        string(seed, start, length)
    }
    verify {
        expect result "hbcqvrhdnhbnvrhb"
        run test 1 expect "dceacbed"
        run test 2 expect "ceacbede"
    }

    part2 { input ->
        val extra = 100000000000000
        val seed = input.lines[0].split(" ").last()
        val start = input.lines[1].split(" ").last().toLong() + extra
        val length = input.lines[2].split(" ").last().toInt()

        string(seed, start, length)
    }
    verify {
        expect result "cqvvnbhdncqhrvnb"
        run test 1 expect "edebcaac"
    }
}

private fun string(seed: String, start: Long, length: Int): String {
    val requiredLength = start + length

    val stepsRequired = stepsToExceed(
        constant = seed.length,
        target = requiredLength,
    )

    val endLength = lengthAfterNSteps(seed, n = stepsRequired)
    val diff = (endLength - requiredLength).toInt()

    return generateWindow(seed, len = stepsRequired)
        .drop(diff)
        .take(length)
        .reversed()
}

private fun stepsToExceed(constant: Int, target: Long, startN: Int = 1): Int {
    if (constant > target) return 0
    val b = startN - 0.5
    val discriminant = b * b + 2.0 * (target - constant)
    val kExact = -b + sqrt(discriminant)
    return floor(kExact).toInt() + 1
}

private fun lengthAfterNSteps(seed: String, n: Int): Int {
    return seed.length + n * (n + 1) / 2
}

private fun generateWindow(seed: String, len: Int): String {
    val builder = StringBuilder(seed)
    var n = 0
    while (builder.length < len * 2) {
        val endIndex = n + n + 1
        val substring = builder.substring(n, endIndex)
        builder.append(substring.reversed())
        n++
    }
    // Initial `len` chars have already been used and are not
    // part of the active window
    return builder.drop(len).toString()
}
