package day18

import day

// answer #1: 7071
// answer #2: 8001

fun main() = day(n = 18) {
    part1 { input ->
        val instructions = input.lines.map { it.split(" ") }
        val output = Program().run(instructions)
        output.last()
    }
    verify {
        expect result 7071L
        run test 1 expect 4L
    }

    part2 { input ->
        val instructions = input.lines.map { it.split(" ") }

        val p0 = Program(registers = mutableMapOf("p" to 0))
        val p1 = Program(registers = mutableMapOf("p" to 1))

        var count = 0
        while (true) {
            val sentByP0 = p0.run(instructions)
            p1.messageQueue.addAll(sentByP0)

            val sentByP1 = p1.run(instructions)
            p0.messageQueue.addAll(sentByP1)
            count += sentByP1.size

            if (p0.isIdle && p1.isIdle) break
        }
        count
    }
    verify {
        expect result 8001
    }
}

private data class Program(
    val registers: MutableMap<String, Long> = mutableMapOf(),
    val messageQueue: MutableList<Long> = mutableListOf(),
) {
    private var current: Int = 0

    val isIdle get() = messageQueue.isEmpty()

    fun run(instructions: List<List<String>>): List<Long> {
        val outputs = mutableListOf<Long>()
        while (true) {
            val instruction = instructions[current]
            val x = instruction[1]

            fun resolveX() = instruction[1].resolve()
            fun resolveY() = instruction[2].resolve()

            when (instruction[0]) {
                "snd" -> outputs += registers.getValue(x)
                "set" -> registers[x] = resolveY()
                "add" -> registers.merge(x, resolveY(), Long::plus)
                "mul" -> registers[x] = (registers[x] ?: 0L) * resolveY()
                "mod" -> registers.merge(x, resolveY(), Long::mod)
                "rcv" if messageQueue.isNotEmpty() -> registers[x] = messageQueue.removeFirst()
                "rcv" -> return outputs
                "jgz" if resolveX() > 0L -> {
                    current += resolveY().toInt()
                    continue
                }
            }

            current++
        }
    }

    private fun String.resolve() =
        when (val yInt = this.toLongOrNull()) {
            null -> registers[this] ?: 0L
            else -> yInt
        }
}

