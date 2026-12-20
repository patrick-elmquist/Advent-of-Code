package v1.day04

import day

// Answer #1: 475
// Answer #2: 297

fun main() = day(n = 4) {
    part1 { input ->
        val range = input.lines.first().split("-")
        (range[0].toInt()..range[1].toInt()).count { checkRules(it) }
    }
    verify {
        expect result 475
    }

    part2 { input ->
        val range = input.lines.first().split("-")
        (range[0].toInt()..range[1].toInt())
            .count { checkRules(it, allowLargerGroups = false) }
    }
    verify {
        expect result 297
    }
}

private fun checkRules(password: Int, allowLargerGroups: Boolean = true): Boolean {
    val [_, groups] = password.toString().toByteArray()
        .fold(Pair(Byte.MIN_VALUE, mutableMapOf<Byte, Int>())) { [previous, groups], byte ->
            if (byte < previous) return false
            if (byte == previous) groups[byte] = (groups[byte] ?: 1) + 1
            Pair(byte, groups)
        }
    return groups.isNotEmpty() && allowLargerGroups || groups.values.any { it == 2 }
}
