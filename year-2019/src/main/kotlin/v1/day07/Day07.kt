package v1.day07

import common.IntCode
import day
import ext.permutations

// Answer #1: 118936
// Answer #2: 57660948

fun main() = day(n = 7) {
    part1 { input ->
        val memory = input.lines.first().split(",").map(String::toLong)
        (0..4).permutations()
            .maxOfOrNull { phases ->
                phases
                    .map { it.toLong() }
                    .fold(0L) { output, phase -> IntCode(memory).run(phase, output) }
            }
    }
    verify {
        expect result 118936L
    }

    part2 { input ->
        val memory = input.lines.first().split(",").map(String::toLong)
        (5..9).permutations()
            .map { phases ->
                phases
                    .map { it.toLong() }
                    .map { phase -> IntCode(memory).apply { run(phase) } }
            }
            .maxOfOrNull { amps -> createFeedbackLoop(amps).last().second }
    }
    verify {
        expect result 57660948L
    }
}

private fun createFeedbackLoop(amps: List<IntCode>) =
    generateSequence(0 to 0L) { [index, input] ->
        val amp = amps[index]
        if (amp.hasTerminated && amp == amps.first()) {
            null
        } else {
            (index + 1) % amps.size to amp.run(input)
        }
    }
