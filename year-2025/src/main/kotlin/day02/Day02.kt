package day02

import day
import day.Input

// answer #1: 13919717792
// answer #2: 14582313461

fun main() = day(n = 2) {
    part1 { input ->
        input.toRanges()
            .parallelStream()
            .map { range ->
                range.sumOf { number ->
                    val string = number.toString()
                    when {
                        string.length % 2 != 0 -> 0L
                        string.isRepeating(string.length / 2) -> number
                        else -> 0L
                    }
                }
            }
            .reduce(0L, Long::plus)
    }
    verify {
        expect result 13919717792L
        run test 1 expect 1227775554L
    }

    part2 { input ->
        input.toRanges()
            .parallelStream()
            .map { range -> range.filter { hasRepeatingChunk(it) }.sum() }
            .reduce(0L, Long::plus)
    }
    verify {
        expect result 14582313461
        run test 1 expect 4174379265L
    }
}

private fun hasRepeatingChunk(number: Long): Boolean {
    val string = number.toString()
    var n = string.length / 2
    while (n > 0) {
        if (string.length % n == 0 && string.isRepeating(n)) {
            return true
        }
        n--
    }
    return false
}

private fun String.isRepeating(chunkSize: Int): Boolean =
    chunked(chunkSize).distinct().size == 1

private fun Input.toRanges(): List<LongRange> = lines.first()
    .split(",")
    .map { it.split("-").let { [start, end] -> start.toLong()..end.toLong() } }
