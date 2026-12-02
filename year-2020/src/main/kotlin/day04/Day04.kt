package day04

import day
import ext.sliceByBlankLine

// Answer #1: 213
// Answer #2: 147

fun main() = day(n = 4) {
    part1 { input ->
        input.lines.sliceByBlankLine()
            .toPassports()
            .filterHasRequiredFields()
            .count()
    }
    verify {
        expect result 213
    }

    part2 {input ->
        input.lines.sliceByBlankLine()
            .toPassports()
            .filterHasRequiredFields()
            .filterHasValidFields()
            .count()
    }
    verify {
        expect result 147
    }
}

private fun List<List<String>>.toPassports() =
    map { it.joinToString(" ") }
        .map { p -> p.split(" ").map { it.split(":") } }
        .map { p -> p.associateBy({ it[0] }, { it[1] }) }

private fun List<Map<String, String>>.filterHasRequiredFields() =
    filter { p -> listOf("byr", "iyr", "eyr", "hgt", "hcl", "ecl", "pid").all { it in p.keys } }

private fun List<Map<String, String>>.filterHasValidFields() =
    filter { passport ->
        passport.all { (key, value) ->
            when (key) {
                "byr" -> value.toInt() in 1920..2002
                "iyr" -> value.toInt() in 2010..2020
                "eyr" -> value.toInt() in 2020..2030
                "hgt" -> when {
                    value.endsWith("cm") -> value.dropLast(2).toInt() in 150..193
                    value.endsWith("in") -> value.dropLast(2).toInt() in 59..76
                    else -> false
                }
                "hcl" -> value.startsWith("#") && value.drop(1).toIntOrNull(radix = 16) != null
                "ecl" -> value in setOf("amb", "blu", "brn", "gry", "grn", "hzl", "oth")
                "pid" -> value.length == 9 && value.toIntOrNull() != null
                else -> "cid" == key
            }
        }
    }
