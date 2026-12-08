package day08

import day
import day.Input
import kotlin.math.floor
import kotlin.math.sqrt

// answer #1: hbcqvrhdnhbnvrhb
// answer #2: cqvvnbhdncqhrvnb

fun main() = day(n = 8) {
    part1 { input ->
        val [seed, start, length] = parseInput(input)
        generatePassword(seed, start, length)
    }
    verify {
        expect result "hbcqvrhdnhbnvrhb"
        run test 1 expect "dceacbed"
        run test 2 expect "ceacbede"
    }

    part2 { input ->
        val extra = 100_000_000_000_000
        val [seed, start, length] = parseInput(input)
        generatePassword(seed, start + extra, length)
    }
    verify {
        expect result "cqvvnbhdncqhrvnb"
        run test 1 expect "edebcaac"
    }
}

private fun parseInput(input: Input): Triple<String, Long, Int> {
    val seed = input.lines[0].split(" ").last()
    val start = input.lines[1].split(" ").last().toLong()
    val length = input.lines[2].split(" ").last().toInt()
    return Triple(seed, start, length)
}

private fun generatePassword(seed: String, start: Long, length: Int): String {
    val requiredLength = start + length

    val stepsRequired = stepsToExceed(
        constant = seed.length,
        target = requiredLength,
    )

    val endLength = lengthAfterNSteps(seed, n = stepsRequired)
    val overshoot = (endLength - requiredLength).toInt()

    return generateWindow(seed, len = stepsRequired)
        .drop(overshoot)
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

private fun lengthAfterNSteps(seed: String, n: Int): Long {
    return seed.length + n.toLong() * (n + 1) / 2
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
