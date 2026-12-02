package day02

import day

// answer #1: 3527
// answer #2: 5851

private const val waypoints = "roygbv"

fun main() = day(n = 2) {
    part1 { input ->
        val program = input.lines.first()
        countSteps(program, waypoints)
    }
    verify {
        expect result 3527
        run test 1 expect 16
    }

    part2 { input ->
        // have the start value be the furthest away when sorting
        val distanceOrder = waypoints.drop(1) + waypoints.take(1)
        val program = input.lines.first()
            .toList()
            .sortedByDescending { distanceOrder.indexOf(it) }
            .joinToString("")
        countSteps(program, waypoints)
    }
    verify {
        expect result 5851
        run test 2 expect 32
        run test 3 expect 33
        run test 4 expect 55
    }
}

private fun countSteps(instructions: String, pattern: String): Int {
    var index = 0
    return instructions.sumOf { char ->
        val target = pattern.indexOf(char)
        // landing on the same char should cost a full lap
        val steps = (target - index - 1).mod(pattern.length) + 1
        index = target
        steps
    }
}
