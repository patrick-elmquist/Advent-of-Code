package day14

import day
import kotlin.math.ceil

// Answer #1: 220019
// Answer #2: 5650230

fun main() = day(n = 14) {
    part1 { input ->
        calculateOres(parseReactionTree(input.lines), mutableMapOf(), "FUEL", 1L)
    }
    verify {
        expect result 220019L
        run test 1 expect 13312L
        run test 2 expect 180697L
        run test 3 expect 2210736L
    }

    part2 { input ->
        val ore = 1_000_000_000_000L
        val reactionTree = parseReactionTree(input.lines)
        val storage = mutableMapOf<String, Long>()

        var fuel = 0L
        var remaining = ore
        while (remaining > 0) {
            remaining -= calculateOres(reactionTree, storage, "FUEL", 1)
            fuel++
        }
        fuel - 1
    }
    verify {
        // TODO improve, this takes a reeeeally long time to run
        skipInJunit = true
        expect result 5650230L
        run test 1 expect 82892753L
        run test 2 expect 5586022L
        run test 3 expect 460664L
    }
}

private fun calculateOres(
    tree: Map<String, Reaction>,
    storage: MutableMap<String, Long>,
    name: String,
    wantedAmount: Long
): Long {
    val reaction = tree[name] ?: error("Couldn't find reaction for $name")

    val needToProduce = wantedAmount - fetchFromStorage(storage, name, wantedAmount)
    if (needToProduce == 0L) {
        // println("No need to produce")
        return 0L
    }

    val repeats = ceil(needToProduce.toFloat() / reaction.smallestAmount.toFloat()).toLong()
    val producedAmount = repeats * reaction.smallestAmount

    val leftOvers = producedAmount - needToProduce
    if (leftOvers > 0) {
        storage.merge(name, leftOvers, Long::plus)
    }

    return reaction.inputs.map { [name, amount] ->
        if (name == "ORE") {
            amount * repeats
        } else {
            calculateOres(tree, storage, name, amount * repeats)
        }
    }.sum()
}

private fun fetchFromStorage(storage: MutableMap<String, Long>, name: String, amount: Long): Long {
    val spare = storage[name]
    return when {
        spare == null -> 0
        spare <= amount -> {
            storage.remove(name)
            spare
        }
        spare > amount -> {
            storage[name] = spare - amount
            amount
        }
        else -> error("What did you do? name:$name spare:$spare amount:$amount")
    }
}

private data class Reaction(val name: String, val smallestAmount: Long, val inputs: Map<String, Long>)

private fun parseReactionTree(lines: List<String>) =
    lines.map { it.split(" => ").let { it[0].split(", ") to it[1] } }
        .map { [input, output] ->
            val [name, amount] = output.split(" ").let { it[1] to it[0].toLong() }
            val inputs = input.associate { it.split(" ").let { it[1] to it[0].toLong() } }
            Reaction(name, amount, inputs)
        }
        .associateBy { it.name }
