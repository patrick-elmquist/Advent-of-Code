package day07

import day
import geometry.Vec2i
import z3.Z3ArithExpr
import z3.eq
import z3.plus
import z3.times
import z3.z3

// answer #1: 18890,14567
// answer #2: 10034,12343

fun main() = day(n = 7) {
    part1 { input ->
        val instructions = input.lines.toMutableList()
        resolveTarget(instructions, "SHOVEL").let { (x, y) -> "$x,$y" }
    }
    verify {
        expect result "18890,14567"
        run test 1 expect "10185,13797"
    }

    part2 { input ->
        solveWithZ3(input.lines).let { (x, y) -> "$x,$y" }
    }
    verify {
        expect result "10034,12343"
    }
}

private fun resolveTarget(instructions: List<String>, target: String): Vec2i {
    val instructions = instructions.toMutableList()
    val values = mutableMapOf<String, Vec2i>()

    while (instructions.isNotEmpty() && target !in values) {
        val current = instructions.removeFirst()

        val split = current.split(" ")
        val id = split.first()
        when (split[2]) {
            "at" -> values[id] = split[3].let(::Vec2i)

            "between" -> {
                val b = values[split[3]]
                val c = values[split[5]]
                if (b == null || c == null) {
                    instructions += current
                } else {
                    values[id] = Vec2i((b.x + c.x) / 2, (b.y + c.y) / 2)
                }
            }

            else -> {
                val b = values[split[4]]
                if (b == null) {
                    instructions += current
                } else {
                    val offset = split[2].let(::Vec2i)
                    values[id] = b + offset
                }
            }
        }
    }

    return values.getValue(target)
}

private fun solveWithZ3(lines: List<String>): Vec2i = z3 {
    val xs = mutableMapOf<String, Z3ArithExpr>()
    val ys = mutableMapOf<String, Z3ArithExpr>()
    fun x(id: String) = xs.getOrPut(id) { real("$id.x") }
    fun y(id: String) = ys.getOrPut(id) { real("$id.y") }

    val equations = relevantTo("X", lines).flatMap { line ->
        val split = line.split(" ")
        val id = split.first()
        when (split[2]) {
            // "A is at 1,2"
            "at" -> {
                val [px, py] = split.last().split(",").map(String::toLong)
                listOf(x(id) eq const(px), y(id) eq const(py))
            }

            // "A is between B and C"  =>  2A = B + C
            "between" -> {
                val b = split[3]
                val c = split[5]
                listOf(
                    2L * x(id) eq (x(b) + x(c)),
                    2L * y(id) eq (y(b) + y(c)),
                )
            }

            // "A is +1,-2 from B"  =>  A = B + offset
            else -> {
                val [dx, dy] = split[2].split(",").map(String::toLong)
                val b = split.last()
                listOf(x(id) eq (x(b) + dx), y(id) eq (y(b) + dy))
            }
        }
    }
    val model = solve(equations)
    Vec2i(model.eval(x("X")), model.eval(y("X")))
}

private fun relevantTo(target: String, lines: List<String>): List<String> {
    // The input has unrelated instructions that may contradict each other, so
    // only keep the lines reachable from [target] through shared ids.
    val idRegex = Regex("""\b[A-Z]+\b""")
    val idsPerLine = lines.associateWith {
        idRegex.findAll(it)
            .map { m -> m.value }
            .toSet()
    }

    val known = mutableSetOf(target)
    do {
        val before = known.size
        known += idsPerLine.values
            .filter { ids -> ids.any { it in known } }
            .flatten()
    } while (known.size != before)

    return lines.filter { line ->
        idsPerLine.getValue(line)
            .any { it in known }
    }
}
