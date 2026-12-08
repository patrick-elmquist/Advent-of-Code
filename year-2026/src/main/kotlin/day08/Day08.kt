package day08

import day
import util.out
import util.outOf
import kotlin.math.floor
import kotlin.math.sqrt

// answer #1:
// answer #2:

fun main() = day(n = 8) {
    part1 { input ->
        val seed = input.lines[0].split(" ").last()
        val start = input.lines[1].split(" ").last().toInt()
        val length = input.lines[2].split(" ").last().toInt()

        val desiredLength = start + length
        val string = iterate2(seed, desiredLength)
        string.substring(start - 1, desiredLength - 1)
    }
    verify {
        breakAfterTest = true
        expect result "hbcqvrhdnhbnvrhb"
        run test 1 expect "dceacbed"
        run test 2 expect "ceacbede"
    }

    part2 { input ->
//        val extra = 100_000_000_000_000
        val extra = 0
        val seed = input.lines[0].split(" ").last()
        val start = (input.lines[1].split(" ").last().toLong() + extra).out()
        val length = input.lines[2].split(" ").last().toLong().out()


        // abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccdeacbedeaccdceacbedeacc
        // abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccdeacbedeaccdceacbedeacc

        val iterationsNeeded = termsToExceed(
            constant = seed.length.toLong(),
            target = start + length,
        ).out("iterations")

        val string11 = lengthAfterIterations(
            seed = seed,
            n = iterationsNeeded.toInt(),
        ).outOf { "$it (${it.length})" }

        string11.drop(iterationsNeeded.toInt())
            .take((iterationsNeeded - 1).toInt()).out("dropped")
            .reversed()
            .out("reversed")
            .take(length.toInt())
            .out("this?")
    }
    verify {
        breakAfterTest = true
        expect result null
//        run test 1 expect "edebcaac"
        run test 1 expect "dceacbed"
        run test 2 expect "ceacbede"
    }
}

private fun termsToExceed(constant: Long, target: Long, startN: Long = 1): Long {
    if (constant > target) return 0L
    val b = startN - 0.5
    val discriminant = b * b + 2.0 * (target - constant)
    val kExact = -b + sqrt(discriminant)
    return floor(kExact).toLong() + 1L
}

private fun iterate2(
    seed: String,
    length: Int,
): String {
    val builder = StringBuilder(seed)
    var N = 0
    while (builder.length < length) {
        val endIndex = N + N + 1
        val substring = builder.substring(N, endIndex)
        builder.append(substring.reversed())
        N++
    }
    return builder.toString()
}

private fun lengthAfterIterations(
    seed: String,
    n: Int,
): String {
    val builder = StringBuilder(seed)
    repeat(n) { N ->
        val endIndex = N + N + 1
        val substring = builder.substring(N, endIndex)
        builder.append(substring.reversed())
    }
    return builder.toString()
}
