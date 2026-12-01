package day13

import day
import day.Input
import ext.priorityQueueOf
import geometry.Direction
import geometry.Vec2i
import geometry.nextCCW
import geometry.nextCW
import geometry.of
import kotlin.comparisons.compareBy

// answer #1: 100,21
// answer #2: 113,109

fun main() = day(n = 13) {
    part1 { input ->
        val [map, carts2] = pair(input)

        val carts = carts2.sortedBy { it.pos }.toMutableList()

        while (true) {
            for (cart in carts) {
                val cart = cart.tick(map)
                if (carts.any { it != cart && it.pos == cart.pos }) {
                    return@part1 cart.pos.let { (x, y) -> "$x,$y" }
                }
            }
            carts.sortBy { it.pos }
        }
    }
    verify {
        expect result "100,21"
        run test 1 expect "7,3"
    }

    part2 { input ->
        val [map, carts2] = pair(input)

        val carts = carts2.sortedBy { it.pos }.toMutableList()

        while (true) {
            val queue = priorityQueueOf(carts, compareBy { it.pos })
            while (queue.isNotEmpty()) {
                val cart = queue.poll().tick(map)
                carts
                    .firstOrNull { it != cart && it.pos == cart.pos }
                    ?.let { crash ->
                        carts -= setOf(cart, crash)
                        queue -= crash
                    }
            }

            if (carts.size == 1) break
        }

        carts.single().pos.let { (x, y) -> "$x,$y" }
    }
    verify {
        expect result "113,109"
        run test 2 expect "6,4"
    }
}

private fun Cart.tick(map: Map<Vec2i, Char>): Cart {
    when (map.getValue(pos)) {
        '/' -> {
            dir = when (dir) {
                Direction.Left -> Direction.Down
                Direction.Right -> Direction.Up
                Direction.Up -> Direction.Right
                Direction.Down -> Direction.Left
            }
        }

        '\\' -> {
            dir = when (dir) {
                Direction.Left -> Direction.Up
                Direction.Right -> Direction.Down
                Direction.Up -> Direction.Left
                Direction.Down -> Direction.Right
            }
        }

        '+' -> {
            dir = when (choice++ % 3) {
                0 -> dir.nextCCW
                1 -> dir
                2 -> dir.nextCW
                else -> error("Invalid choice")
            }
        }

        else -> Unit
    }
    pos = pos.nextInDirection(dir)
    return this
}

private fun pair(input: Input): Pair<Map<Vec2i, Char>, List<Cart>> {
    val map = mutableMapOf<Vec2i, Char>()
    val carts = mutableListOf<Cart>()
    input.lines.forEachIndexed { y, line ->
        line.forEachIndexed { x, c ->
            val vec2i = Vec2i(x, y)
            when (c) {
                ' ' -> Unit
                '<', '>' -> {
                    carts += Cart(vec2i, Direction.of(c))
                    map[vec2i] = '-'
                }

                '^', 'v' -> {
                    carts += Cart(vec2i, Direction.of(c))
                    map[vec2i] = '|'
                }

                else -> {
                    map[vec2i] = c
                }
            }
        }
    }
    return Pair(map, carts)
}

private class Cart(
    var pos: Vec2i,
    var dir: Direction,
    var choice: Int = 0,
)
