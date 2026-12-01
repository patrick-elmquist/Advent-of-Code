package day09

import day

// answer #1: 405143
// answer #2: 3411514667

fun main() {
    day(n = 9) {
        part1 { input ->
            val [playerCount, max] = input.lines.first().split(" ")
                .let { it[0].toInt() to it[6].toInt() }

            lng(playerCount, max)
        }
        verify {
            expect result 405143L
            run test 1 expect 32L
        }

        part2 { input ->
            val [playerCount, max] = input.lines.first().split(" ")
                .let { it[0].toInt() to it[6].toInt() }

            lng(playerCount, max * 100)
        }
        verify {
            expect result 3411514667L
        }
    }
}

private class Node(
    val value: Int,
    var left: Node? = null,
    var right: Node? = null,
)

private fun lng(playerCount: Int, marbles: Int): Long {
    var player = 0
    val scores = LongArray(playerCount)
    var current = Node(0)
    current.left = current
    current.right = current

    repeat(marbles) {
        val value = it + 1

        current = if (value % 23 == 0) {
            var marble = current
            repeat(7) { marble = marble.left!! }
            val nodeLeft = marble.left!!
            val nodeRight = marble.right!!
            nodeLeft.right = nodeRight
            nodeRight.left = nodeLeft

            scores[player] += (value + marble.value)
            nodeRight
        } else {
            val nodeLeft = current.right!!
            val nodeRight = current.right!!.right!!
            val node = Node(value)
            nodeLeft.right = node
            node.left = nodeLeft
            nodeRight.left = node
            node.right = nodeRight
            node
        }

        player = (player + 1) % playerCount
    }

    return scores.max()
}
