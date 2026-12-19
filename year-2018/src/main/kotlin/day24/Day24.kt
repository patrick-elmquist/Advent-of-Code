package day24

import day
import day.Input
import ext.sliceByBlankLine
import kotlin.comparisons.compareBy

// answer #1: 21891
// answer #2: 7058

fun main() = day(n = 24) {
    part1 { input ->
        val [_, remaining] = simulate(input)
        remaining
    }
    verify {
        expect result 21891
        run test 1 expect 5216
    }

    part2 { input ->
        var boost = 1
        while(true) {
            val [immuneWon, remaining] = simulate(input, boost)
            if (immuneWon) return@part2 remaining
            boost++
        }
    }
    verify {
        expect result 7058
        run test 1 expect 51
    }
}

private fun simulate(input: Input, boost: Int = 0): Pair<Boolean, Int> {
    val [immuneSystem, infection] = input.lines.sliceByBlankLine()
        .map { it.drop(1).mapIndexed { index, it -> parseLine(index, it) }.toMutableList() }

    immuneSystem.forEach { it.dmg += boost }
    while (true) {
        if (immuneSystem.all { it.units <= 0 } || infection.all { it.units <= 0 })
            break

        val unitsBefore = (immuneSystem + infection).sumOf { it.units }
        val all = (immuneSystem + infection).toList()
        val pickOrder = all
            .filter { it.units > 0 }
            .sortedWith(
                compareByDescending<Group> { it.effectivePower }
                    .thenByDescending { it.initiative },
            )

        val availableInfection = infection.filter { it.units > 0 }.toMutableList()
        val availableImmuneSystem = immuneSystem.filter { it.units > 0 }.toMutableList()
        val attacks = mutableListOf<Pair<Group, Group>>()
        pickOrder.forEach { attacker ->
            val enemies = if (attacker in immuneSystem) {
                availableInfection
            } else {
                availableImmuneSystem
            }

            val enemy = enemies
                .map { enemy ->
                    val damage = when (attacker.dmgType) {
                        in enemy.immunities -> 0
                        in enemy.weaknesses -> attacker.effectivePower * 2
                        else -> attacker.effectivePower
                    }
                    enemy to damage
                }
                .filter { it.second > 0 }
                .maxWithOrNull(
                    compareBy<Pair<Group, Int>> { it.second }
                        .thenBy { it.first.effectivePower }
                        .thenBy { it.first.initiative },
                )

            if (enemy != null) {
                enemies.remove(enemy.first)
                attacks += attacker to enemy.first
            }
        }

        attacks
            .sortedByDescending { it.first.initiative }
            .forEach { [attacker, enemy] ->
                val damage = when (attacker.dmgType) {
                    in enemy.immunities -> 0
                    in enemy.weaknesses -> attacker.effectivePower * 2
                    else -> attacker.effectivePower
                }

                if (attacker.units > 0 && damage > 0) {
                    val killedUnits = (damage / enemy.hp).coerceIn(0..enemy.units)
                    enemy.units -= killedUnits
                }
            }

        val unitsAfter = (immuneSystem + infection).sumOf { it.units }
        if (unitsAfter == unitsBefore) break // stalemate
    }

    val remainingUnits = (immuneSystem + infection)
        .map { it.units }.reduce(Int::plus)
    return infection.all { it.units <= 0 } to remainingUnits
}

private val groupRegex = Regex(
    """^(\d+) units each with (\d+) hit points (?:\(([^)]+)\) )?with an attack that does (\d+) (\w+) damage at initiative (\d+)$""",
)

private data class Group(
    val id: Int,
    var units: Int,
    val hp: Int,
    var dmg: Int,
    val dmgType: String,
    val initiative: Int,
    val weaknesses: Set<String>,
    val immunities: Set<String>,
) {
    val effectivePower: Int get() = units * dmg
}

private fun parseLine(index: Int, line: String): Group {
    val m = groupRegex.matchEntire(line) ?: error("No match: $line")
    val [units, hp, modifiers, damage, damageType, initiative] = m.destructured

    val parts = modifiers.takeIf { it.isNotEmpty() }?.split("; ").orEmpty()
    val immunities = parts.firstOrNull { it.startsWith("immune to ") }
        ?.removePrefix("immune to ")?.split(", ").orEmpty()
    val weaknesses = parts.firstOrNull { it.startsWith("weak to ") }
        ?.removePrefix("weak to ")?.split(", ").orEmpty()

    return Group(
        id = index + 1,
        units = units.toInt(),
        hp = hp.toInt(),
        dmg = damage.toInt(),
        dmgType = damageType,
        initiative = initiative.toInt(),
        weaknesses = weaknesses.toSet(),
        immunities = immunities.toSet(),
    )
}
