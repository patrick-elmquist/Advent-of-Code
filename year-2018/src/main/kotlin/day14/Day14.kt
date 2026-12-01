package day14

import day

// answer #1: 3656126723
// answer #2: 20333868

fun main() = day(n = 14) {
    part1 { input ->
        val number = input.lines.first().toInt()
        val elves = IntArray(2) { it }
        val recipes = mutableListOf(3, 7)

        while (recipes.size < number + 10) {
            val current = elves.map { recipes[it % recipes.size] }

            val sum = current.sum()
            if (sum > 9) {
                recipes += sum / 10
            }
            recipes += sum % 10

            current.forEachIndexed { index, steps ->
                elves[index] += steps + 1
                elves[index] %= recipes.size
            }
        }

        recipes.drop(number).take(10).joinToString("")
    }
    verify {
        expect result "3656126723"
        run test 1 expect "5158916779"
        run test 2 expect "0124515891"
    }

    part2 { input ->
        val number = input.lines.first().map { it.digitToInt() }
        val elves = IntArray(2) { it }
        val recipes = mutableListOf(3, 7)

        fun checkForNumber(): Boolean =
            recipes.takeLast(number.size) == number

        while (true) {
            val current = elves.map { recipes[it % recipes.size] }

            val sum = current.sum()
            if (sum > 9) {
                recipes += sum / 10
                if (checkForNumber()) break
            }

            recipes += sum % 10
            if (checkForNumber()) break

            current.forEachIndexed { index, steps ->
                elves[index] += steps + 1
                elves[index] %= recipes.size
            }
        }

        recipes.size - number.size
    }
    verify {
        expect result 20333868
        run test 3 expect 9
    }
}
