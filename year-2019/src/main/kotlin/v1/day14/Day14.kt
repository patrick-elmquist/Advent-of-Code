package v1.day14

import day
import kotlin.math.ceil
import kotlin.math.sign

// Answer #1: 220019
// Answer #2: 5650230

fun main() = day(n = 14) {
    part1 { input ->
        calculateOres("FUEL", parseReactionTree(input.lines), 1L)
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

        (0L..ore).binarySearchBy {
            ore.compareTo(calculateOres("FUEL", reactionTree, wantedAmount = it))
        }
    }
    verify {
        expect result 5650230L
        run test 2 expect 5586022L
        run test 3 expect 460664L
    }
}

private fun calculateOres(
    name: String,
    tree: Map<String, Reaction>,
    wantedAmount: Long,
    storage: MutableMap<String, Long> = mutableMapOf(),
): Long {
    val (name, amount, inputs) = tree.getValue(name)

    val needToProduce = wantedAmount - fetchFromStorage(storage, name, wantedAmount)
    if (needToProduce == 0L) {
        // println("No need to produce")
        return 0L
    }

    val repeats = ceil(needToProduce.toFloat() / amount.toFloat()).toLong()
    val producedAmount = repeats * amount

    val leftOvers = producedAmount - needToProduce
    if (leftOvers > 0) {
        storage.merge(name, leftOvers, Long::plus)
    }

    return inputs.map { [name, amount] ->
        if (name == "ORE") {
            amount * repeats
        } else {
            calculateOres(name, tree, amount * repeats, storage)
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

private data class Reaction(
    val name: String,
    val amount: Long,
    val inputs: Map<String, Long>,
)

private fun parseReactionTree(lines: List<String>) =
    lines.map { it.split(" => ").let { it[0].split(", ") to it[1] } }
        .map { [input, output] ->
            val [name, amount] = output.split(" ").let { it[1] to it[0].toLong() }
            val inputs = input.associate { it.split(" ").let { it[1] to it[0].toLong() } }
            Reaction(name, amount, inputs)
        }
        .associateBy { it.name }

private fun LongRange.binarySearchBy(fn: (Long) -> Int): Long {
    var low = first
    var high = last
    while (low <= high) {
        val mid = (low + high) / 2
        when (fn(mid).sign) {
            -1 -> high = mid - 1
            1 -> low = mid + 1
            0 -> return mid
        }
    }
    return low - 1
}
