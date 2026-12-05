package day15

import day
import day.bounds
import day.grid
import day15.nextInOrder
import ext.arrayDequeOf
import geometry.Vec2i
import util.out

// answer #1:
// answer #2:

private val goblins = 'A'..'Z'
private val elves = 'a'..'z'
private var width: Int = 0
private var height: Int = 0
fun main() = day(n = 15) {
    part1 { input ->
        val grid = input.grid
        width = input.bounds.first
        height = input.bounds.second

        var goblinCount = 0
        var elfCount = 0
        val hp = mutableMapOf<Char, Int>()
        val map = grid
            .filterValues { it !in setOf('#', ' ') }
            .mapValues { (key, value) ->
                when (value) {
                    'G' -> {
                        val name: Char = goblins.toList()[goblinCount++]
                        hp[name] = 200
                        name
                    }

                    'E' -> {
                        val name: Char = elves.toList()[elfCount++]
                        hp[name] = 200
                        name
                    }

                    else -> value
                }
            }
            .toMutableMap()

        printMap(map)

        var rounds = 0
        loop@ while (true) {
            val characters = map.filter { it.value != '.' }.entries.sortedBy { it.key }

            characters.forEachIndexed { index, [position, name] ->
                out("CHAR: $name:$position")
                val enemyType = if (name in goblins) elves else goblins

                if ((hp[name] ?: 0) > 0) {
                    val inRange = map
                        .filterValues { it in enemyType }
                        .mapValues {
                            it.value to it.key.neighbors().filter { map[it] == '.' }.toList()
                        }

                    var target = position.neighbors()
                        .mapNotNull { n ->
                            when (val name = map[n]) {
                                null -> null
                                in enemyType -> Triple(name, n, hp.getValue(name))
                                else -> null
                            }
                        }
                        .toList()
                        .also { out("candidates: $it") }
                        .nextInOrder(position)

                    if (target == null) {
                        val step = nextStep(
                            position,
                            inRange.flatMap { it.value.second }.toSet(),
                            map,
                        )
                        val newPos = if (step != null) {
                            map[position] = '.'
                            map[step] = name
                            step
                        } else {
                            position
                        }

                        target = newPos.neighbors()
                            .mapNotNull { n ->
                                when (val enemy = map[n]) {
                                    null -> null
                                    in enemyType -> Triple(enemy, n, hp.getValue(enemy))
                                    else -> null
                                }
                            }
                            .toList()
                            .nextInOrder(newPos)
                    }

                    if (target != null) {
                        if (target.third - 3 <= 0) {
                            hp.remove(target.first)
                            map[target.second] = '.'
                        } else {
                            hp[target.first] = target.third - 3
                        }
                    }

                    if (map.filterValues { it in enemyType }.isEmpty()) {
                        if (index == characters.lastIndex) {
                            rounds++
                        }
                        printMap(map)
                        out(hp.entries.joinToString { [ch, i] -> "$ch:$i" })
                        break@loop
                    }
                }
            }

            rounds++
            out("Round $rounds ended")
            printMap(map)
            out(hp.entries.joinToString { [ch, i] -> "$ch:$i" })
            out("")
        }
        val sum = hp.values.sum()
        out(sum, rounds)
        sum * rounds
    }
    verify {
//        breakAfterTest = true
        // not 181401, too low
        expect result null
        run test 1 expect 27730
        run test 2 expect 36334
        run test 3 expect 39514
        run test 6 expect 18740
//        run test 4 expect -1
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


private fun distancesFrom(start: Vec2i, map: Map<Vec2i, Char>): Map<Vec2i, Int> {
    val dist = mutableMapOf(start to 0)
    val queue = arrayDequeOf(start)
    while (queue.isNotEmpty()) {
        val p = queue.removeFirst()
        p.neighbors()
            .filter { map[it] == '.' && it !in dist }
            .forEach {
                dist[it] = dist.getValue(p) + 1
                queue += it
            }
    }
    return dist
}

private fun nextStep(
    position: Vec2i,
    targets: Set<Vec2i>,
    map: Map<Vec2i, Char>,
): Vec2i? {
    val fromMe = distancesFrom(position, map)
    // nearest target square, ties broken by reading order
    val chosen = targets
        .filter { it in fromMe }
        .minWithOrNull(compareBy({ fromMe.getValue(it) }, { it }))
        ?: return null

    // first step: neighbor closest to the chosen square, ties by reading order
    val fromTarget = distancesFrom(chosen, map)
    return position.neighbors()
        .filter { it in fromTarget }
        .minWithOrNull(compareBy({ fromTarget.getValue(it) }, { it }))
}

private fun printMap(
    map: Map<Vec2i, Char>,
    alt: Map<Vec2i, Char> = mutableMapOf(),
) {
    println("Lower=Elf, Upper=Goblin")
    for (y in 0..<height) {
        for (x in 0..<width) {
            val p = Vec2i(x, y)
            print(alt[p] ?: map[p] ?: '#')
        }
        println()
    }
}

private val order = compareBy<Triple<Char, Vec2i, Int>>({ it.third }, { it.second })

fun List<Triple<Char, Vec2i, Int>>.nextInOrder(
    current: Vec2i,
    currentValue: Int = 0,
): Triple<Char, Vec2i, Int>? {
    if (isEmpty()) return null
    val currentEntry = Triple(' ', current, currentValue)

    return filter { order.compare(it, currentEntry) > 0 }.minWithOrNull(order)
        ?: minWithOrNull(order)
}
