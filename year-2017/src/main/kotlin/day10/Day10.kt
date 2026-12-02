package day10

import day

// answer #1: 212
// answer #2: 96de9657665675b51cd03f0b3528ba26

fun main() = day(n = 10) {
    part1 { input ->
        val data = IntArray(256) { it }
        runHashRound(
            lengths = input.lines.first().split(",").map(String::toInt),
            data = data,
        )
        data[0] * data[1]
    }
    verify {
        expect result 212
    }

    part2 { input ->
        knotHash(input.lines.first())
    }
    verify {
        expect result "96de9657665675b51cd03f0b3528ba26"
    }
}

fun knotHash(input: String): String {
    val data = IntArray(256) { it }

    runHashRound(
        n = 64,
        lengths = input.map { it.code } + listOf(17, 31, 73, 47, 23),
        data = data,
    )

    return data.toList()
        .chunked(16)
        .joinToString("") { "%02x".format(it.reduce(Int::xor)) }
}

private fun runHashRound(
    lengths: List<Int>,
    data: IntArray,
    n: Int = 1,
) {
    var current = 0
    var skip = 0
    repeat(n) {
        for (length in lengths) {
            val end = current + length - 1

            var n = 0
            while (n < length / 2) {
                val a = (current + n) % data.size
                val b = (end - n) % data.size
                data[a] = data[b].also { data[b] = data[a] }
                n++
            }

            current = (current + length + skip) % data.size
            skip++
        }
    }
}
