package day25

import day

// answer #1: 198
// answer #2: N/A

fun main() = day(n = 25) {
    part1 { input ->
        val instructions = input.lines.toMutableList()
        var n = 0L
        while (true) {
            val register = LongArray(4) { if (it == 0) n else 0 }
            var pointer = 0
            val outputSample = mutableListOf<Long>()
            while (pointer in instructions.indices && outputSample.size < 20) {
                val [p, out] = executeInstruction(instructions, pointer, register)
                pointer += p
                out?.let(outputSample::add)
            }
            if (outputSample.isZeroOneAlternating()) return@part1 n
            n++
        }
    }
    verify {
        expect result 198L
    }

    part2 { input ->
        // No part 2
    }
    verify {
        expect result Unit
    }
}

private fun executeInstruction(
    instructions: MutableList<String>,
    pointer: Int,
    register: LongArray,
): Pair<Int, Long?> {
    val split = instructions[pointer].split(" ")
    return when (split.first()) {
        "out" -> {
            val x = split[1]
            1 to (x.toLongOrNull() ?: register[x.toRegIndex()])
        }

        "cpy" -> {
            val x = split[1]
            if (split[2].first().isLetter()) {
                val y = split[2].toRegIndex()
                register[y] = x.toLongOrNull() ?: register[x.toRegIndex()]
            }
            1 to null
        }

        "inc" -> {
            register[split[1].toRegIndex()]++
            1 to null
        }

        "dec" -> {
            register[split[1].toRegIndex()]--
            1 to null
        }

        "jnz" -> {
            val x = split[1]
            val xValue = x.toLongOrNull() ?: register[x.toRegIndex()]
            if (xValue != 0L) {
                val y = split[2]
                val yValue = (y.toLongOrNull() ?: register[y.toRegIndex()]).toInt()
                yValue to null
            } else {
                1 to null
            }
        }

        "mul" -> {
            val x = split[1]
            val xValue = x.toLongOrNull() ?: register[x.toRegIndex()]

            val y = split[2]
            val yValue = y.toLongOrNull() ?: register[y.toRegIndex()]

            register[split[3].toRegIndex()] = xValue * yValue
            1 to null
        }

        "tgl" -> {
            val x = split[1]
            val xValue = x.toLongOrNull() ?: register[x.toRegIndex()]

            val index = (pointer + xValue).toInt()
            if (index in instructions.indices) {
                val other = instructions[index]
                val updatedInstruction = when (other.split(" ").first()) {
                    "cpy" -> other.replace("cpy", "jnz")
                    "inc" -> other.replace("inc", "dec")
                    "dec" -> other.replace("dec", "inc")
                    "jnz" -> other.replace("jnz", "cpy")
                    "tgl" -> other.replace("tgl", "inc")
                    else -> error("")
                }
                instructions[index] = updatedInstruction
            }
            1 to null
        }

        else -> error("invalid ${split.first()}")
    }
}

private fun String.toRegIndex(): Int = single().code - 'a'.code

private fun List<Long>.isZeroOneAlternating(): Boolean =
    isEmpty() || (first() == 0L && zipWithNext()
        .all { [a, b] -> a == 0L && b == 1L || a == 1L && b == 0L })

