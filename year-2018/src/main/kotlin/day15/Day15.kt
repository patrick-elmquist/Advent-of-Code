package day15

import day
import day.bounds
import day.grid
import ext.arrayDequeOf
import geometry.Vec2i
import util.out

// answer #1:
// answer #2:

fun main() = day(n = 15) {
    part1 { input ->
        val grid = input.grid
        val [w, h] = input.bounds

        val characters = mutableListOf<Character>()
        val map = grid
            .filterValues { it !in setOf('#', ' ') }
            .mapValues { (key, value) ->
                when (value) {
                    'G', 'E' -> {
                        characters += Character(pos = key, type = value)
                        '.'
                    }

                    else -> value
                }
            }

        fun printMap() {
            for (y in 0..<h) {
                for (x in 0..<w) {
                    val p = Vec2i(x, y)
                    val c = characters.firstOrNull { it.pos == p }?.type ?: map[p] ?: '#'
                    print(c)
                }
                println()
            }
            println()
        }

        printMap()

        var rounds = 0
        while (true) {
            characters.sortBy { it.pos }

            characters.forEach { character ->
                character.move(map, characters)

            }

            rounds++
        }
    }
    verify {
        expect result null
        run test 1 expect Unit
    }

    part2 { input ->

    }
    verify {
        expect result null
        run test 1 expect Unit
    }
}

private data class Character(
    val type: Char,
    var pos: Vec2i,
    var hp: Int = 200,
    var ap: Int = 3,
) {
    fun move(map: Map<Vec2i, Char>, characters: MutableList<Character>) {
        val target = findTarget(pos, characters, map)
        out("this", this)
        out("target", target)

        error("")
    }

    private fun findTarget(
        start: Vec2i,
        characters: MutableList<Character>,
        map: Map<Vec2i, Char>,
    ): Pair<Character, Vec2i>? {
        val enemy = if (type == 'G') 'E' else 'G'
        val enemies = characters.filter { it.type == enemy }
        val c = characters.associateBy { it.pos }

        val distances = mutableMapOf<Vec2i, Int>()
        val queue = arrayDequeOf(start to listOf<Vec2i>())
        val e = mutableListOf<Pair<Character, List<Vec2i>>>()
        while (queue.isNotEmpty()) {
            val [pos, steps] = queue.removeFirst()

            out(pos, steps)
            when (c[pos]?.type) {
                enemy -> {
                    e += c[pos]!! to (steps)
                    continue
                }

                type -> {
                    if (pos != start) continue
                }

                else -> Unit
            }

            out("if")
            if (steps.size > (distances[pos] ?: Int.MAX_VALUE)) continue
            distances[pos] = steps.size

            out("queue")
            queue += pos.neighbors()
                .filter { it in map }
                .mapNotNull { p ->
                    val nextSteps = steps.size + 1
                    if (nextSteps < (distances[p] ?: Int.MAX_VALUE)) {
                        p to (steps + pos)
                    } else {
                        null
                    }
                }
        }

        out("e")
        e.forEach { out(it) }
        e.sortWith { l, r ->
            val size = l.second.size.compareTo(r.second.size)
            if (size == 0) {
                l.second.zip(r.second).map { [l1, r1] -> l1.compareTo(r1) }.first { it != 0 }
            } else {
                size
            }
        }
        out("e")
        e.forEach { out(it) }
        return e.firstOrNull()?.let {
            out("route", it.second)
            it.first to it.second.drop(1).first()
        }
    }
}

