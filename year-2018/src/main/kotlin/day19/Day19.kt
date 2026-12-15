package day19

import day
import day.Input

// answer #1: 1152
// answer #2: 12690000

fun main() = day(n = 19) {
    part1 { input ->
        val [pointerIndex, program] = parseProgram(input)

        var pointer = 0
        val registers = IntArray(6)
        while (pointer in program.indices) {
            val [opCode, input] = program[pointer]

            registers[pointerIndex] = pointer
            run(opCode, input, registers)
            pointer = registers[pointerIndex]

            pointer++
        }

        registers[0]
    }
    verify {
        expect result 1152
        run test 1 expect 6
    }

    part2 {
        runOptimizedProgram()
    }
    verify {
        expect result 12690000L
    }
}

private fun parseProgram(input: Input): Pair<Int, List<Pair<OpCode, List<Int>>>> {
    val reg = input.lines.first().drop(4).take(1).toInt()
    return reg to input.lines
        .drop(1)
        .map {
            val split = it.split(" ")
            val values = split.drop(1).map(String::toInt)
            OpCode.of(split.first()) to values
        }
}

private fun run(
    opCode: OpCode,
    instruction: List<Int>,
    reg: IntArray,
) {
    val [a, b, c] = instruction
    reg[c] = execute(opCode, a, b, reg)
}

private fun execute(op: OpCode, a: Int, b: Int, reg: IntArray): Int =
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
    Eqir, Eqri, Eqrr,
    ;

    companion object {
        fun of(string: String) = OpCode.entries
            .first { string.equals(it.name, ignoreCase = true) }
    }
}

private fun runOptimizedProgram(): Long {
    var r0 = 0L
    val r5 = 10551355L
    for (r1 in 1L..r5) {
        if (r5 % r1 == 0L) r0 += r1
    }
    return r0
}







