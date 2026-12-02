package day09

import day
import day.Input

// answer #1: 13154
// answer #2: 6369

fun main() = day(n = 9) {
    part1 { input ->
        val [score, _] = cleanupStream(input)
        score
    }
    verify {
        expect result 13154
        run test 1 expect 6
    }

    part2 { input ->
        val [_, garbage] = cleanupStream(input)
        garbage
    }
    verify {
        expect result 6369
        run test 2 expect 10
    }
}

private fun cleanupStream(input: Input): Pair<Int, Int> {
    val line = input.lines.first()
    var canceled = false
    var level = 0
    var garbage = false

    var groups = 0
    var score = 0
    var garbageCount = 0

    for (ch in line) {
        if (canceled) {
            canceled = false
            continue
        }

        when {
            ch == '!' -> canceled = true

            ch == '>' && garbage -> garbage = false
            garbage -> garbageCount++
            ch == '<' -> garbage = true

            ch == '{' -> {
                level++
                groups++
            }
            ch == '}' -> {
                score += level
                level--
            }
        }
    }
    return score to garbageCount
}
