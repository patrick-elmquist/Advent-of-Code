package day15

import day
import day.bounds
import day.grid
import ext.arrayDequeOf
import geometry.Vec2i
import util.dbg
import util.out
import util.stop

// answer #1:
// answer #2:

var w: Int = 0
var h: Int = 0
fun main() = day(n = 15) {
    part1 { input ->
        val grid = input.grid
//        val [w, h] = input.bounds
        w = input.bounds.first
        h = input.bounds.second

        var goblins = 0
        var elves = 0
        val characters = mutableListOf<Character>()
        val map = grid
            .filterValues { it !in setOf('#', ' ') }
            .mapValues { (key, value) ->
                when (value) {
                    'G' -> {
                        val name: Char = ('A'..'Z').toList()[goblins++]
                        characters += Character(name = name, pos = key, type = value)
                        '.'
                    }

                    'E' -> {
                        val name: Char = (1..100).toList()[elves++].digitToChar()
                        characters += Character(name = name, pos = key, type = value)
                        '.'
                    }

                    else -> value
                }
            }


        printMap(map, characters)

        var rounds = 0
        loop@ while (true) {
            val [elves, goblins] = characters.partition { it.type == 'E' }

            characters.sortBy { it.pos }
            out("new round:", characters.map { "${it.name}:${it.pos}" })

            val copy = characters.sortedBy { it.pos }
            copy.forEach { character ->
                if (character.hp > 0) {
                    character.move(map, characters)
                }
                if (elves.all { it.hp <= 0 } || goblins.all { it.hp <= 0 }) {
                    break@loop
                }
            }

            rounds++
            out("AFTER $rounds ROUND")
            out(characters.filter { it.hp > 0 }.map { c -> "${c.name}:${c.hp}" })
            printMap(map, characters)
            out("")

        }
//        rounds++
        val sumOf = characters.sumOf { it.hp.coerceAtLeast(0) }
        out(rounds, characters.filter { it.hp > 0 }.map { "${it.name}:${it.hp}" }, sumOf)
        rounds * sumOf
    }
    verify {
        skipInJunit = true
        breakAfterTest = true
        expect result null
//        run test 1 expect 27730
//        run test 2 expect 36334
//        run test 3 expect 39514
//        run test 6 expect 18740
        run test 4 expect -1
    }

    part2 {

    }
    verify {
        skipInJunit = true
        ignore = true
        expect result null
        run test 1 expect Unit
    }
}

private data class Character(
    val type: Char,
    var pos: Vec2i,
    var hp: Int = 200,
    var ap: Int = 3,
    val name: Char,
) {

    fun move(map: Map<Vec2i, Char>, characters: List<Character>) {
        out("MOVING", this.name)
        if (hp <= 0) return

        val [target, nextPos] = findTarget(pos, characters, map)
            ?: return run { dbg("no target found") }
        pos = nextPos
        if (target.pos in pos.neighbors()) {
            val before = target.hp
            target.hp -= this.ap
            out(
                "ATTACK",
                this.name,
                "attacks",
                target.name,
                "for",
                3,
                "bringing it from",
                before,
                "to",
                target.hp,
                if (target.hp <= 0) "DEAD" else "",
            )
        }
        out("")
    }

    private fun findTarget(
        start: Vec2i,
        characters: List<Character>,
        map: Map<Vec2i, Char>,
    ): Pair<Character, Vec2i>? {
        out("find target for", this)

        val enemy = if (type == 'G') 'E' else 'G'
        val c = characters.filter { it.hp > 0 }.associateBy { it.pos }

        val distances = mutableMapOf<Vec2i, Int>()
        val queue = arrayDequeOf(start to listOf<Vec2i>())
        val e = mutableListOf<Pair<Character, List<Vec2i>>>()
        while (queue.isNotEmpty()) {
            val [pos, steps] = queue.removeFirst()
//            out("loop", pos, steps, queue)

//            out(pos, steps)
            when (c[pos]?.type) {
                enemy -> {
                    e += c[pos]!! to steps
                    continue
                }

                type -> {
                    if (pos != start) continue
                }

                else -> Unit
            }

//            out("if")
            if (steps.size > (distances[pos] ?: Int.MAX_VALUE)) continue
            distances[pos] = steps.size

//            out("queue")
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

        e.sortWith { [lChar, lPath], [rChar, rPath] ->
            val distance = lPath.size.compareTo(rPath.size)
            if (distance == 0) {
                if (lPath.size == 1 && rPath.size == 1) {
                    lChar.hp.compareTo(rChar.hp)
                } else {
                    lPath.dropLast(1).last().compareTo(
                        rPath.dropLast(1).last()
                    )
                }
            } else {
                distance
            }
        }
        e.forEach { out("alt", it) }

        return e.firstOrNull()?.let { [target, path] ->
            if (path.isEmpty()) {
                out("path empty")
                this.dbg()
                e.forEach { out("e", it) }
                printMap(map, characters)
            }

            val position = if (path.size == 1) {
                path.first()
            } else {
                path.drop(1).first()
            }
            out("route", target, path, position)

            target to position
        }
    }
}

private fun printMap(map: Map<Vec2i, Char>, characters: List<Character>) {
    println("Number=Elf, Alpha=Goblin")
    for (y in 0..<h) {
        for (x in 0..<w) {
            val p = Vec2i(x, y)
            val c =
                characters.filter { it.hp > 0 }
                    .firstOrNull { it.pos == p }
                    ?.name ?: map[p] ?: '#'
            print(c)
        }
        println()
    }
    println()
}
