package common.util

fun Regex.match(string: String): MatchResult.Destructured =
    matchOrThrow(string).destructured

fun Regex.matchOrThrow(input: CharSequence): MatchResult =
    matchEntire(input) ?: error("Input did util.not match the expected pattern")

fun Regex.findOrThrow(input: CharSequence): MatchResult =
    find(input) ?: error("Input did util.not contain the expected pattern")