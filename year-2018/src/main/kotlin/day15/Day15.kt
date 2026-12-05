package day15

import day
import day.grid
import ext.arrayDequeOf
import geometry.Vec2i

// answer #1: 261855
// answer #2: 59568

private val goblins = 'A'..'Z'
private val elves = 'a'..'z'

fun main() = day(n = 15) {
    part1 { input ->
        val map = parseGrid(input.grid).toMutableMap()
        val hp = map.values.filter { it != '.' }
            .associateWith { 200 }
            .toMutableMap()

        val rounds = simulate(map, hp, ap = 3)
        hp.values.sum() * rounds
    }
    verify {
        expect result 261855
        run test 1 expect 27730
        run test 2 expect 36334
        run test 3 expect 39514
        run test 4 expect 18740
    }

    part2 { input ->
        val map = parseGrid(input.grid).toMutableMap()
        val hp = map.values.filter { it != '.' }
            .associateWith { 200 }
            .toMutableMap()

        var ap = 4
        var output: Int
        while (true) {
            val map1 = map.toMutableMap()
            val hp1 = hp.toMutableMap()
            val eBefore = hp1.keys.count { it in elves }
            val rounds = simulate(map1, hp1, ap)
            val eAfter = hp1.keys.count { it in elves }
            if (eBefore == eAfter) {
                output = hp1.values.sum() * rounds
                break
            }
            ap++
        }
        output
    }
    verify {
        expect result 59568
        run test 1 expect 4988
    }
}

private fun parseGrid(grid: Map<Vec2i, Char>): Map<Vec2i, Char> {
    var goblinCount = 0
    var elfCount = 0
    return grid
        .filterValues { it !in setOf('#', ' ') }
        .mapValues { [_, value] ->
            when (value) {
                'G' -> {
                    goblins.toList()[goblinCount++]
                }

                'E' -> {
                    elves.toList()[elfCount++]
                }

                else -> value
            }
        }
}

private fun simulate(
    map: MutableMap<Vec2i, Char>,
    hp: MutableMap<Char, Int>,
    ap: Int,
): Int {
    var rounds = 0
    loop@ while (true) {
        val characters = map.filter { it.value != '.' }.entries.sortedBy { it.key }

        characters.forEachIndexed { index, [position, name] ->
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
                .sortedWith { [_, lPos, lHp], [_, rPos, rHp] ->
                    lHp.compareTo(rHp)
                        .takeIf { it != 0 }
                        ?: lPos.compareTo(rPos)
                }
                .firstOrNull()

            if (target == null) {
                val candidates = filterReachablePoints(
                    position,
                    inRange.flatMap { it.value.second }.toSet(),
                    map,
                )

                if (candidates.isNotEmpty()) {
                    val nearest = candidates.minWith(
                        compareBy({ it.value.minOf { path -> path.size } }, { it.key }),
                    )
                    val minLen = nearest.value.minOf { it.size }
                    val step = nearest.value
                        .filter { it.size == minLen }
                        .minByOrNull { it.first() }

                    val newPos = if (step != null) {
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
                        .sortedWith { [_, lPos, lHp], [_, rPos, rHp] ->
                            lHp.compareTo(rHp)
                                .takeIf { it != 0 }
                                ?: lPos.compareTo(rPos)
                        }
                        .firstOrNull()
                }
            }

            if (target != null) {
                val attackPower = if (enemyType == goblins) {
                    ap
                } else {
                    3
                }
                if (target.third - attackPower <= 0) {
                    hp.remove(target.first)
                    map[target.second] = '.'
                } else {
                    hp[target.first] = target.third - attackPower
                }
            }

            if (map.filterValues { it in enemyType }.isEmpty()) {
                if (index == characters.lastIndex) {
                    rounds++
                }
                break@loop
            }
        }

        rounds++
    }
    return rounds
}


private fun filterReachablePoints(
    start: Vec2i,
    points: Set<Vec2i>,
    map: Map<Vec2i, Char>,
): Map<Vec2i, List<List<Vec2i>>> {
    val copy = map.mapValues { [key, value] ->
        when {
            key == start -> 'S'
            key in points -> '?'
            value == '.' -> value
            else -> '#'
        }
    }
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
