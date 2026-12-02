package day19

import day
import ext.sliceByBlankLine

// Answer #1: 195
// Answer #2: 309

fun main() = day(n = 19) {
    part1 { input ->
        val [rulesInput, data] = input.lines.sliceByBlankLine()
        val regex = rulesInput.parse().patternFor(key = 0).toRegex()
        data.count(regex::matches)
    }
    verify {
        expect result 195
    }

    part2 { input ->
        val [rulesInput, data] = input.lines.sliceByBlankLine()
        val rules = rulesInput.parse()
        val p31 = rules.patternFor(key = 31)
        val p42 = rules.patternFor(key = 42)
        val n = data.maxOfOrNull { it.length } ?: 0
        val regex = (1..(n - 1) / 2)
            .joinToString("|") { i -> "(?:$p42){${i + 1},}(?:$p31){$i}" }
            .toRegex()
        data.count(regex::matches)
    }
    verify {
        expect result 309
    }
}

private fun List<String>.parse() = associate { it.toRule() }

private fun String.toRule(): Pair<Int, List<List<Rule>>> {
    val [lhs, rhs] = split(":")
    return lhs.toInt() to rhs.split("|").map { branch ->
        branch.split(" ").mapNotNull { item ->
            when {
                item.isEmpty() -> null
                item.contains("\"") -> Rule.Letter(item.drop(1).dropLast(1))
                else -> Rule.Reference(item.toInt())
            }
        }
    }
}

private fun Map<Int, List<List<Rule>>>.patternFor(key: Int): String =
    (get(key) ?: error("no value for: $key"))
        .joinToString(separator = "|", prefix = "(?:", postfix = ")") { branch ->
            branch.joinToString("") { item ->
                when (item) {
                    is Rule.Letter -> Regex.escape(item.name)
                    is Rule.Reference -> patternFor(item.key)
                }
            }
        }

sealed class Rule {
    data class Letter(val name: String) : Rule()
    data class Reference(val key: Int) : Rule()
}
