package day17

import day

// answer #1: 866
// answer #2: 11995607

fun main() = day(n = 17) {
    part1 { input ->
        val steps = input.lines.first().toInt()

        var current = Node(0)
        current.left = current
        current.right = current

        repeat(2017) {
            repeat(steps) {
                current = current.right!!
            }
            val node = Node(it + 1)
            val currentRight = current.right!!
            current.right = node
            currentRight.left = node
            node.left = current
            node.right = currentRight
            current = node
        }

        current.right!!.n
    }
    verify {
        expect result 866
        run test 1 expect 638
    }

    part2 { input ->
        val steps = input.lines.first().toInt()
        var valueAtIndex = Int.MIN_VALUE
        var current = 0
        for (i in 1 until 50_000_000) {
            current = (current + steps) % i
            if (current == 0) valueAtIndex = i
            current = (current + 1) % (i + 1)
        }
        valueAtIndex
    }
    verify {
        // Original solution used brute forced in 153s
        expect result 11995607
    }
}

private class Node(
    val n: Int,
    var left: Node? = null,
    var right: Node? = null,
) {
    override fun toString(): String {
        return "Node(n=$n, left=${left!!.n}, right=${right!!.n})"
    }
}
