package day06

import day
import day.Input

// answer #1: 14029
// answer #2: 2765

fun main() = day(n = 6) {
    part1 { input ->
        val memory = input.parseInitialState()
        val states = redistribute(memory)
        states.size
    }
    verify {
        expect result 14029
        run test 1 expect 5
    }

    part2 { input ->
        val memory = input.parseInitialState()
        val states = redistribute(memory)
        val endState = memory.joinToString()
        states.size - states.indexOf(endState)
    }
    verify {
        expect result 2765
        run test 1 expect 4
    }
}

private fun Input.parseInitialState(): IntArray =
    lines.first().split("\\s+".toRegex())
        .map(String::toInt)
        .toIntArray()

private fun redistribute(memory: IntArray): MutableList<String> {
    val seen = mutableListOf<String>()

    while (true) {
        val state = memory.joinToString()
        if (state in seen) break
        seen += state

        val maxIndex = memory.indexOfFirstMax()
        var index = (maxIndex + 1) % memory.size
        var value = memory[maxIndex]
        memory[maxIndex] = 0
        while (value > 0) {
            memory[index]++
            value--
            index = (index + 1) % memory.size
        }
    }

    return seen
}

private fun IntArray.indexOfFirstMax(): Int =
    indices.reduce { maxIndex, index ->
        if (this[index] > this[maxIndex]) index else maxIndex
    }
