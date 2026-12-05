package day15

import day
import day.bounds
import day.grid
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
                if ((hp[name] ?: 0) <= 0) return@forEachIndexed
                val enemyType = if (name in goblins) elves else goblins
                val inRange = map
                    .filterValues { it in enemyType }
                    .mapValues { it.value to it.key.neighbors().filter { map[it] == '.' }.toList() }


                var target = position.neighbors()
                    .mapNotNull { n ->
                        when (val name = map[n]) {
                            null -> null
                            in enemyType -> Triple(name, n, hp.getValue(name))
                            else -> null
                        }
                    }
                    .sortedWith { lh, rh ->
                        val result = lh.third.compareTo(rh.third)
                        if (result == 0) {
                            lh.second.compareTo(rh.second)
                        } else {
                            result
                        }
                    }
                    .firstOrNull()

                if (target == null) {
                    out(inRange)
                    val candidates = filterReachablePoints(
                        position,
                        inRange.flatMap { it.value.second }.toSet(),
                        map,
                    )

                    out("Reachable")
                    candidates.forEach { i, lists ->
                        out(i, lists)
                    }

                    out("Shortest")
                    if (candidates.isNotEmpty()) {
                        val nearest = candidates.minWith(
                            compareBy({ it.value.minOf { path -> path.size } }, { it.key })
                        )
                        val minLen = nearest.value.minOf { it.size }
                        val step = nearest.value
                            .filter { it.size == minLen }
                            .sortedBy { it.first() }
                            .firstOrNull()
                        out("step", step)

                        val newPos = if (step != null) {
                            out("moving from $position -> ${step.first()}")
                            map[position] = '.'
                            val pos = step.first()
                            map[pos] = name
                            pos
                        } else {
                            position
                        }

                        target = newPos.neighbors()
                            .mapNotNull { n ->
                                when (val name = map[n]) {
                                    null -> null
                                    in enemyType -> Triple(name, n, hp.getValue(name))
                                    else -> null
                                }
                            }
                            .sortedWith { lh, rh ->
                                val result = lh.third.compareTo(rh.third)
                                if (result == 0) {
                                    lh.second.compareTo(rh.second)
                                } else {
                                    result
                                }
                            }
                            .firstOrNull()
                    }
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

            rounds++
            out("Round $rounds ended")
            printMap(map)
            out(hp.entries.joinToString { [ch, i] -> "$ch:$i" })
            out("")
        }
        val sum = hp.values.sum()
        println("$sum, $rounds")
        sum * rounds
    }
    verify {
//        breakAfterTest = true
        expect result 261855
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


private fun filterReachablePoints(
    start: Vec2i,
    points: Set<Vec2i>,
    map: Map<Vec2i, Char>,
): Map<Vec2i, List<List<Vec2i>>> {
    val copy = map.mapValues { [key, value] ->
        when {
            key == start -> 'S'
//            value in elves || value in goblins -> '#'
            key in points -> '?'
            value == '.' -> value
            else -> '#'
        }
    }
//    printMap(copy)
    val found = mutableMapOf<Vec2i, MutableList<List<Vec2i>>>()
    val queue = arrayDequeOf(start to listOf<Vec2i>())
    val distances = mutableMapOf<Vec2i, Int>()

    while (queue.isNotEmpty()) {
        val [p, path] = queue.removeFirst()

        if (path.size >= distances.getOrDefault(p, Int.MAX_VALUE)) continue
        distances[p] = path.size

        if (p in points) {
            found.getOrPut(p) { mutableListOf() }.add(path + p)
            continue
        }

        p.neighbors()
            .filter {
                val v = copy[it]
                v != null && v != '#'
            }
            .forEach { n ->
                val steps = path.size + 1
                if (steps < (distances.getOrDefault(n, Int.MAX_VALUE))) {
                    queue += (n to path + p)
                }
            }
    }
    return found.mapValues { it.value.map { it.drop(1) } }
}

private fun printMap(
    map: Map<Vec2i, Char>,
    alt: Map<Vec2i, Char> = mutableMapOf(),
) {
    if (true) return
    println("Lower=Elf, Upper=Goblin")
    for (y in 0..<height) {
        for (x in 0..<width) {
            val p = Vec2i(x, y)
            print(alt[p] ?: map[p] ?: '#')
        }
        println()
    }
}
