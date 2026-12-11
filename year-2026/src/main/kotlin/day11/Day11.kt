package day11

import day

// answer #1: 20000939
// answer #2: 181611556387898

fun main() = day(n = 11) {
    part1 { input ->
        input.lines.fold(2026L, ::accumulator)
    }
    verify {
        expect result 20000939L
        run test 1 expect 3545L
    }

    part2 { input ->
        input.lines.reversed()
            .fold(setOf(2026L..2026L), ::inverseAccumulator)
            .sumOf { it.last - it.first + 1 }
    }
    verify {
        expect result 181611556387898L
        run test 1 expect 40L
    }
}

private fun accumulator(acc: Long, line: String): Long {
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

private fun inverseAccumulator(acc: Set<LongRange>, line: String): Set<LongRange> {
    val split = line.split(" ")
    val set = acc.flatMap { range ->
        val inverted = range.transform(
            a = split[2],
            sign = split[3],
            b = split[4],
        )

        buildSet {
            if (split.size > 5) {
            val value = split[8].toLong()

            val conditionRange = when (split[7]) {
                "<" -> Long.MIN_VALUE..<value
                else -> (value + 1)..Long.MAX_VALUE
            }
            inverted.intersect(conditionRange)?.let(::add)

            val complement = when (split[7]) {
                "<" -> value..Long.MAX_VALUE
                else -> Long.MIN_VALUE..value
            }
            range.intersect(complement)?.let(::add)
            } else {
                add(inverted)
            }
        }
    }.toSet()

    return if (set.size <= 1) set else mergeRanges(set)
}

private fun mergeRanges(set: Set<LongRange>): Set<LongRange> {
    val sorted = set.sortedBy { it.first }
    val mergedSet = mutableSetOf<LongRange>()
    var current = sorted.first()
    for (range in sorted.drop(1)) {
        if (range.canMerge(current)) {
            current = range.merge(current)
        } else {
            mergedSet += current
            current = range
        }
    }
    return mergedSet + setOf(current)
}

private fun LongRange.transform(a: String, sign: String, b: String): LongRange =
    when {
        a == "acc" -> {
            val sign = sign.let { if (it == "+") "-" else "+" }
            val offset = b.toLong() * if (sign == "-") -1 else 1
            offsetRange(this, offset)
        }

        else -> {
            val offset = a.toLong()
            if (sign == "-") {
                mirrorRange(this, offset)
            } else {
                offsetRange(this, offset * -1)
            }
        }
    }

private fun offsetRange(range: LongRange, offset: Long): LongRange =
    (range.first + offset)..(range.last + offset)

private fun mirrorRange(range: LongRange, offset: Long): LongRange =
    (offset - range.last)..(offset - range.first)

private fun LongRange.intersect(other: LongRange): LongRange? =
    (maxOf(first, other.first)..minOf(last, other.last))
        .takeIf { !it.isEmpty() }

private fun LongRange.canMerge(other: LongRange): Boolean =
    first <= other.last + 1 && other.first <= last + 1

private fun LongRange.merge(other: LongRange): LongRange =
    minOf(first, other.first)..maxOf(last, other.last)
