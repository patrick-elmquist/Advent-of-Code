package day05

import day
import day.Input
import ext.arrayDequeOf

// answer #1: 29224
// answer #2: 38184659

fun main() = day(n = 5) {
    part1 { input ->
        val buttons = parseButtons(input)
        val seen = mutableSetOf(0)

        val queue = arrayDequeOf(*buttons.map { Triple(it, 0, 1) }.toTypedArray())
        while (queue.isNotEmpty()) {
            val [button, display, taps] = queue.removeFirst()

            val output = pressButton(display, button)
            if (output != display) {
                if (seen.add(output) && taps + 1 <= 3) {
                    queue += buttons.map { Triple(it, output, taps + 1) }
                }
            }
        }
        seen.sum()
    }
    verify {
        expect result 29224
        run test 1 expect 4268
    }

    part2 { input ->
        val buttons = parseButtons(input)
        val seen = mutableSetOf(0)
        val queue = arrayDequeOf(*buttons.map { it to 0 }.toTypedArray())
        while (queue.isNotEmpty()) {
            val [button, display] = queue.removeFirst()

            val output = pressButton(display, button)
            if (output < 10_000 && output != display) {
                if (seen.add(output)) {
                    queue += buttons.map { it to output }
                }
            }
        }
        seen.sum()
    }
    verify {
        expect result 38184659
        run test 1 expect 35332647
    }
}

private fun parseButtons(input: Input): List<String> =
    input.lines.first().split(" ")
        .map { it.removeSurrounding("[", "]") }

private fun pressButton(display: Int, button: String): Int =
    when {
        button == "bksp" -> display / 10
        button == "oct" -> display.toString(8).toInt()
        button.toIntOrNull() != null -> display * 10 + button.toInt()
        button.startsWith("*") -> display * button.drop(1).toInt()
        button.startsWith("/") -> display / button.drop(1).toInt()
        button.contains("->") ->
            button.split("->").let { [a, b] ->
                display.toString().replace(a, b).toInt()
            }
        else -> display
    }
