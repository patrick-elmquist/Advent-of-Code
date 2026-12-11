package day11

import day
import util.out
import util.outOf
import kotlin.math.sign

// answer #1: 20000939
// answer #2:

fun main() = day(n = 11) {
    part1 { input ->
        input.lines.fold(2026L) { acc, line -> apply(line, acc) }
    }
    verify {
        expect result 20000939L
        run test 1 expect 3545L
    }

    part2 { input ->


        input.lines.reversed().fold(2026L) { acc, line ->
            applyInverse(line, acc)
        }.out("result")
        TODO()

        repeat(10_000) { n ->
            val result = input.lines.fold(n + 1L + -9975500000L) { acc, line -> apply(line, acc) }
            out(n + 1, result)
        }

//        val ma0 = input.lines.fold(-18390000L + 6491) { acc, line -> apply(line, acc) }
//
//        val mb0 = input.lines.fold(-18390000L + 6492) { acc, line -> apply(line, acc) }
//        out(ma0, mb0)
//
//        val ma = input.lines.fold(-9975500000L + 5096) { acc, line -> apply(line, acc) }
//
//        val mb = input.lines.fold(-9975500000L + 5097) { acc, line -> apply(line, acc) }
//        out(ma, mb)

//        val a0 = input.lines.fold(14008936L) { acc, line -> apply(line, acc) }
//        val b0 = input.lines.fold(14008937L) { acc, line -> apply(line, acc) }
//        out(a0, b0)

//        val a = input.lines.fold(55715349000694L) { acc, line -> apply(line, acc) }
//        val b = input.lines.fold(55715349000695L) { acc, line -> apply(line, acc) }
//        out(a, b)

        val prog = -18383509L downTo -9975494903L
        val count: Long = if (prog.isEmpty()) 0L else prog.first - prog.last + 1L // 9957111395L
        count.out("count")
        (5994029L..13452256L).count() + count
    }
    verify {
        // not 9964569623, too low
        expect result null
        run test 1 expect 40
    }
}

private fun apply(line: String, acc: Long): Long {
    val split = line.split(" ")
    if (split.size > 5) {
        val condition = split.last().toLong()
        if (split[7] == "<") {
            if (acc >= condition) return acc
        } else {
            if (acc <= condition) return acc
        }
    }

    val a = if (split[2] == "acc") acc else split[2].toLong()
    val sign = split[3]
    val b = if (split[4] == "acc") acc else split[4].toLong()

    return if (sign == "+") a + b else a - b
}

private fun applyInverse(line: String, acc: Long): Long {
    val split = line.split(" ")

    val a = if (split[2] == "acc") acc else split[2].toLong()
    val sign = split[3].let {
        if (split[2] == "acc" && it == "-") {
            it
        } else {
            if (it == "+") "-" else "+"
        }
    }
    val b = if (split[4] == "acc") acc else split[4].toLong()


    val value = if (sign == "+") a + b else a - b
    return if (split.size > 5) {
        val condition = split.last().toLong()
        if (split[7] == "<") {
            out(acc, a, sign, b, value, value < condition, "out:", if (value < condition) value else acc, line)
            if (value < condition) value else acc
        } else {
            out(acc, a, sign, b, value, value > condition, "out:", if (value > condition) value else acc, line)
            if (value > condition) value else acc
        }
    } else {
        out(acc, a, sign, b, value, "out:", value, line)
        value
    }}
