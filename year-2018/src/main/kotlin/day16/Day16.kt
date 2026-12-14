package day16

import day
import day.Input

// answer #1: 509
// answer #2: 496

fun main() = day(n = 16) {
    part1 { input ->
        parseScenarios(input)
            .count { it.candidates.size >= 3 }
    }
    verify {
        expect result 509
        run test 1 expect 1
    }

    part2 { input ->
        val scenarios = parseScenarios(input)
        val program = parseProgram(input)
        val mapping = mapOpCodes(scenarios.toList())
        val register = IntArray(4)
        program.forEach { run(it, register, mapping) }
        register[0]
    }
    verify {
        expect result 496
    }
}

private fun parseProgram(input: Input): List<List<Int>> {
    val program = input.lines
        .asSequence()
        .chunked(4)
        .dropWhile { it.first().isNotEmpty() }
        .flatten()
        .drop(2)
        .map { it.split(" ").map(String::toInt) }
        .toList()
    return program
}

private fun parseScenarios(input: Input): Sequence<Scenario> = input.lines
    .asSequence()
    .chunked(4)
    .takeWhile { it.first().isNotEmpty() }
    .map { [a, b, c] ->
        val before = parseRegister(a)
        val after = parseRegister(c)
        val instruction = b.split(" ").map(String::toInt)
        Scenario(
            before = before,
            after = after,
            instruction = instruction,
            candidates = countMatches(
                before = before,
                after = after,
                instruction = instruction,
            ).toMutableSet(),
        )
    }

private fun mapOpCodes(scenarios: List<Scenario>): Map<Int, OpCode> =
    buildMap {
        val remaining = scenarios.toMutableList()
        do {
            (val instruction, val candidates) =
                remaining.minWith(compareBy { it.candidates.size })

            val opCode = candidates.single()
            val opCodeNumber = instruction.first()
            this[opCodeNumber] = opCode

            remaining.removeIf { it.candidates.singleOrNull() == opCode }
            remaining.forEach { it.candidates -= opCode }
        } while (remaining.isNotEmpty())
    }

private data class Scenario(
    val before: List<Int>,
    val after: List<Int>,
    val instruction: List<Int>,
    val candidates: MutableSet<OpCode>,
)

private fun parseRegister(line: String) =
    line.drop(8)
        .removeSurrounding("[", "]")
        .split(", ")
        .map(String::toInt)

private fun countMatches(
    before: List<Int>,
    instruction: List<Int>,
    after: List<Int>,
): Set<OpCode> {
    val [_, a, b, c] = instruction
    return OpCode.entries
        .filter { execute(it, a, b, before) == after[c] }
        .toSet()
}

private fun run(
    instruction: List<Int>,
    reg: IntArray,
    mapping: Map<Int, OpCode>,
) {
    val [opCode, a, b, c] = instruction
    reg[c] = execute(mapping.getValue(opCode), a, b, reg.asList())
}

private fun execute(op: OpCode, a: Int, b: Int, reg: List<Int>): Int =
    when (op) {
        Addr -> reg[a] + reg[b]
        Addi -> reg[a] + b
        Mulr -> reg[a] * reg[b]
        Muli -> reg[a] * b
        Banr -> reg[a] and reg[b]
        Bani -> reg[a] and b
        Borr -> reg[a] or reg[b]
        Bori -> reg[a] or b
        Setr -> reg[a]
        Seti -> a
        Gtir -> if (a > reg[b]) 1 else 0
        Gtri -> if (reg[a] > b) 1 else 0
        Gtrr -> if (reg[a] > reg[b]) 1 else 0
        Eqir -> if (a == reg[b]) 1 else 0
        Eqri -> if (reg[a] == b) 1 else 0
        Eqrr -> if (reg[a] == reg[b]) 1 else 0
    }

private enum class OpCode {
    Addr, Addi,
    Mulr, Muli,
    Banr, Bani,
    Borr, Bori,
    Setr, Seti,
    Gtir, Gtri, Gtrr,
    Eqir, Eqri, Eqrr
}
