package day21

import day
import day.Input

// answer #1: 202209
// answer #2: 11777564

fun main() = day(n = 21) {
    part1 {
        runOptimizedProgram().first
    }
    verify {
        expect result 202209L
    }

    part2 {
        runOptimizedProgram().last
    }
    verify {
        expect result 11777564L
    }
}

private fun runOptimizedProgram(): LinkedHashSet<Long> {
    val seen = LinkedHashSet<Long>()
    // translated and simplified the input
    var r5 = 0L
    while (true) {
        var r3 = r5 or 65536L
        r5 = 10828530L
        while (true) {
            r5 = (((r5 + (r3 and 255L)) and 0xFFFFFF) * 65899L) and 0xFFFFFF
            if (r3 < 256L) break
            r3 /= 256L
        }
        if (!seen.add(r5)) break // cycle found
    }
    return seen
}
