package day10

import day
import day.Input
import day.grid
import ext.arrayDequeOf
import geometry.Vec2i

// answer #1: 557
// answer #2: 1062

fun main() = day(n = 10) {
    part1 { input ->
        val map = parseMap(input)
        val zeroes = map.filter { [_, value] -> value == 0 }.keys
        zeroes.sumOf { findTrails(it, map).toSet().size }
    }
    verify {
        expect result 557
        run test 1 expect 4
    }

    part2 { input ->
        val map = parseMap(input)
        val zeroes = map.filter { [_, value] -> value == 0 }.keys
        zeroes.sumOf { findTrails(it, map).size }
    }
    verify {
        expect result 1062
        run test 1 expect 13
    }
}

private fun parseMap(input: Input): Map<Vec2i, Int> =
    input.grid
        .filterValues { c -> c != '.' }
        .mapValues { [_, c] -> c.digitToInt() }

private fun findTrails(zero: Vec2i, map: Map<Vec2i, Int>): List<Vec2i> =
    buildList {
        val queue = arrayDequeOf(zero)
        while (queue.isNotEmpty()) {
            val tile = queue.removeFirst()
            val value = map.getValue(tile)
            if (value == 9) {
                add(tile)
            } else {
                queue.addAll(tile.neighbors().filter { map[it] == value + 1 })
            }
        }
    }

