package day05

import day
import day.Input
import ext.arrayDequeOf

// answer #1: 29224
// answer #2: 38184659

fun main() = day(n = 5) {
    part1 { input ->
        val buttons = parseButtons(input)
        val seen = mutableSetOf<String>()
        for (b1 in buttons) {
            for (b2 in buttons) {
                for (b3 in buttons) {
                    val sequence = listOf(b1, b2, b3)
                    seen += sequence.fold("0", ::pressButton)
                }
            }
        }
        seen.sumOf(String::toInt)
    }
    verify {
        expect result 29224
        run test 1 expect 4268
    }

    part2 { input ->
        val buttons = parseButtons(input)
        val seen = mutableSetOf<String>()
        val queue = arrayDequeOf(*buttons.map { it to "0" }.toTypedArray())
        while (queue.isNotEmpty()) {
            val [button, display] = queue.removeFirst()

            val output = pressButton(display, button)
            if (output.length <= 4 && output != display) {
                if (output !in seen) {
                    queue += buttons.map { it to output }
                }
                seen += output
            }
        }
        seen.sumOf(String::toInt)
    }
    verify {
        expect result 38184659
        run test 1 expect 35332647
    }
}

private fun parseButtons(input: Input): List<String> =
    input.lines.first().split(" ")
        .map { it.removeSurrounding("[", "]") } + listOf("noop")

private fun pressButton(display: String, button: String): String =
    when {
        button == "bksp" ->
            if (display.length == 1) "0" else display.dropLast(1)

        button == "oct" ->
            display.toInt().toString(8)

        button.toIntOrNull() != null ->
            when {
                display == "0" -> button
                else -> display + button
            }

        button.startsWith("*") -> {
            val value = button.drop(1).toInt()
            val displayValue = display.toInt()
            (value * displayValue).toString()
        }

        button.startsWith("/") -> {
            val value = button.drop(1).toInt()
            val displayValue = display.toInt()
            (displayValue / value).toString()
        }

        "->" in button -> {
            val [a, b] = button.split("->")
            display.replace(a, b)
        }

        else -> display
    }
