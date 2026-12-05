package day15

import day
import day.grid
import ext.arrayDequeOf
import geometry.Vec2i
import kotlin.collections.filterValues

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

        val rounds = simulate(map, hp, elfAttackPower = 3)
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
        val characterHp = map.values.filter { it != '.' }
            .associateWith { 200 }
            .toMutableMap()

        var elfAttackPower = 4
        var output: Int
        val elvesBefore = characterHp.keys.count { it in elves }
        while (true) {
            val hp = characterHp.toMutableMap()
            val rounds = simulate(
                map = map.toMutableMap(),
                hp = hp,
                elfAttackPower = elfAttackPower,
            )
            val elvesAfter = hp.keys.count { it in elves }
            if (elvesBefore == elvesAfter) {
                output = hp.values.sum() * rounds
                break
            }
            elfAttackPower++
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
                'G' -> goblins.toList()[goblinCount++]
                'E' -> elves.toList()[elfCount++]
                else -> value
            }
        }
}

private fun simulate(
    map: MutableMap<Vec2i, Char>,
    hp: MutableMap<Char, Int>,
    elfAttackPower: Int,
): Int {
    var rounds = 0
    loop@ while (true) {
        val characters = map.filter { it.value != '.' }
            .entries.sortedBy { it.key }

        characters.forEachIndexed { index, [position, name] ->
            if ((hp[name] ?: 0) <= 0) return@forEachIndexed
            val enemyType = if (name in goblins) elves else goblins
            val attackPower = if (enemyType == goblins) {
                elfAttackPower
            } else {
                3
            }
            val target = map.findTarget(position, hp)
                ?: map.move(position, name, hp)

            if (target != null) {
                map.attack(target, attackPower, hp)
            }

            if (map.filterValues { it in enemyType }.isEmpty()) {
                if (index == characters.lastIndex) rounds++
                break@loop
            }
        }

        rounds++
    }
    return rounds
}

private fun MutableMap<Vec2i, Char>.attack(
    target: Triple<Char, Vec2i, Int>,
    attackPower: Int,
    hp: MutableMap<Char, Int>,
) {
    val [name, position, targetHp] = target
    val updatedHp = targetHp - attackPower
    if (updatedHp <= 0) {
        hp.remove(name)
        this[position] = '.'
    } else {
        hp[name] = updatedHp
    }
}

private fun MutableMap<Vec2i, Char>.move(
    position: Vec2i,
    name: Char,
    hp: MutableMap<Char, Int>,
): Triple<Char, Vec2i, Int>? {
    val enemyType = getEnemyType(position)
    val inRange = this
        .filterValues { it in enemyType }
        .mapValues { it.value to it.key.neighbors().filter { this[it] == '.' }.toList() }

    val candidates = filterReachablePoints(
        position,
        inRange.flatMap { it.value.second }.toSet(),
    )
    if (candidates.isEmpty()) return null

    val nearest = candidates.minWith(
        compareBy({ it.value.minOf { path -> path.size } }, { it.key }),
    )
    val minLen = nearest.value.minOf { it.size }
    val step = nearest.value
        .filter { it.size == minLen }
        .minByOrNull { it.first() }

    return ifOrNull(step != null) {
        val newPosition = step.first()
        this[position] = '.'
        this[newPosition] = name
        findTarget(newPosition, hp)
    }
}

private fun MutableMap<Vec2i, Char>.findTarget(
    position: Vec2i,
    hp: MutableMap<Char, Int>,
): Triple<Char, Vec2i, Int>? {
    val enemyType = getEnemyType(position)
    return position.neighbors()
        .mapNotNull { n ->
            when (val name = this[n]) {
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

private fun MutableMap<Vec2i, Char>.getEnemyType(position: Vec2i): CharRange =
    if (getValue(position) in goblins) elves else goblins

private fun Map<Vec2i, Char>.filterReachablePoints(
    start: Vec2i,
    points: Set<Vec2i>,
): Map<Vec2i, List<List<Vec2i>>> {
    val plainMap = mapValues { [_, value] ->
        when {
            value == '.' -> '.'
            else -> '#'
        }
    }
    val found = mutableMapOf<Vec2i, MutableList<List<Vec2i>>>()
    val queue = arrayDequeOf(start to listOf<Vec2i>())
    val distances = mutableMapOf<Vec2i, Int>()

    while (queue.isNotEmpty()) {
        val [p, path] = queue.removeFirst()

        if (path.size >= (distances[p] ?: Int.MAX_VALUE)) continue
        distances[p] = path.size

        if (p in points) {
            found.getOrPut(p) { mutableListOf() }.add(path + p)
            continue
        }

        p.neighbors()
            .filter {
                val v = plainMap[it]
                v != null && v != '#'
            }
            .forEach { n ->
                val distance = distances[n] ?: Int.MAX_VALUE
                if (path.size + 1 < distance) {
                    queue += (n to path + p)
                }
            }
    }
    return found.mapValues { it.value.map { it.drop(1) } }
}
