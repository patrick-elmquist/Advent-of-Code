package day13

import day
import day.Input
import ext.match
import ext.minMax
import ext.sliceByBlankLine
import geometry.Vec2i

// answer #1: 618
// answer #2: ALREKFKU

fun main() = day(n = 13) {
    part1 { input ->
        val [sheet, folds] = input.parseSheetAndFolds()
        sheet.fold(folds.first()).count()
    }
    verify {
        expect result 618
    }

    part2 { input ->
        val [defaultSheet, folds] = input.parseSheetAndFolds()
        folds.fold(defaultSheet) { sheet, direction -> sheet.fold(direction) }.print()
        "Check print above!"
    }
}

private fun Input.parseSheetAndFolds(): Pair<Set<Vec2i>, List<Fold>> {
    val [dotsInput, foldInput] = lines.sliceByBlankLine()

    val dotRegex = """(\d+),(\d+)""".toRegex()
    val dots = dotsInput.map { dotRegex.match(it).let { [x, y] -> Vec2i(x, y) } }

    val foldRegex = """fold along ([xy])=(\d+)""".toRegex()
    val folds = foldInput.map { foldRegex.match(it).let { [dir, lines] -> Fold(dir, lines) }}

    return dots.toSet() to folds
}

private fun Set<Vec2i>.fold(dir: Fold): Set<Vec2i> =
    when (dir) {
        is Fold.Up -> {
            val top = filter { (_, y) -> y < dir.line }.toSet()
            val bottom = filter { (_, y) -> y > dir.line }.toSet()
            top + bottom.map { (x, y) -> Vec2i(x, dir.line - (y - dir.line)) }
        }
        is Fold.Left -> {
            val left = filter { (x, _) -> x < dir.line }.toSet()
            val right = filter { (x, _) -> x > dir.line }.toSet()
            left + right.map { (x, y) -> Vec2i(dir.line - (x - dir.line), y) }
        }
    }

private fun Set<Vec2i>.print() {
    val minMaxX = minMax { it.x }
    val minMaxY = minMax { it.y }
    minMaxY.forEach { y ->
        minMaxX.forEach { x ->
            print(if (Vec2i(x, y) in this) "# " else ". ")
        }
        println()
    }
    println()
}

private sealed class Fold {
    abstract val line: Int
    data class Up(override val line: Int) : Fold()
    data class Left(override val line: Int) : Fold()
    companion object {
        operator fun invoke(dir: String, lines: String) = when (dir) {
            "x" -> Left(lines.toInt())
            "y" -> Up(lines.toInt())
            else -> TODO()
        }
    }
}
