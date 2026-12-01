package day04

import day
import day.Input

// answer #1: 118599
// answer #2: 33949

fun main() {
    day(n = 4) {
        part1 { input ->
            val logs = parseLogs(input)
            val [id, record] = logs.maxBy { it.value.sum() }
            id * record.indices.maxBy { record[it] }
        }
        verify {
            expect result 118599
            run test 1 expect 240
        }

        part2 { input ->
            parseLogs(input)
                .map { [name, minutes] ->
                    val maxMinute = minutes.indices.maxBy { minutes[it] }
                    minutes[maxMinute] to name * maxMinute
                }
                .maxBy { it.first }
                .second
        }
        verify {
            expect result 33949
            run test 1 expect 4455
        }
    }
}

private fun parseLogs(input: Input): Map<Int, IntArray> =
    buildMap {
        val guardIdRegex = """#(\d+)""".toRegex()
        val minuteRegex = """:(\d{2})""".toRegex()

        var guard: Int? = null
        var start: Int? = null
        input.lines
            .sorted()
            .forEach { line ->
                when {
                    line.endsWith("begins shift") -> {
                        val [id] = guardIdRegex.find(line)!!.destructured
                        guard = id.toInt()
                    }

                    line.endsWith("falls asleep") -> {
                        val [min] = minuteRegex.find(line)!!.destructured
                        start = min.toInt()
                    }

                    line.endsWith("wakes up") -> {
                        val [min] = minuteRegex.find(line)!!.destructured
                        val record = getOrPut(guard!!) { IntArray(60) }
                        (start!!..<min.toInt()).forEach { record[it]++ }
                    }
                }
            }
    }