package day13

import day

// Answer #1: 2305
// Answer #2: 552612234243498

fun main() = day(n = 13) {
    part1 { input ->
        val timestamp = input.lines.first().toInt()
        input.lines.drop(1).first().split(",")
            .mapNotNull { it.toIntOrNull() }
            .map { it to (timestamp / it + 1) * it - timestamp }
            .minByOrNull { it.second }
            ?.let { [n, m] -> n * m }
    }
    verify {
        expect result 2305
    }

    part2 { input ->
        val map = input.lines.drop(1).first().split(",")
            .mapIndexedNotNull { index, c -> if (c != "x") index.toLong() to c.toLong() else null }

        map.drop(1)
            .fold(map.first().second to 0L) { [step, t], [offset, n] ->
                var time = t
                while ((time + offset) % n != 0L) time += step
                (step * n) to time
            }.second
    }
    verify {
        expect result 552612234243498L
    }
}
