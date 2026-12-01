package day

import day.util.Files
import ext.grid
import ext.sparseGrid
import geometry.Vec2i
import java.io.File

data class Input(
    val lines: List<String>,
    val isTest: Boolean = false,
) {
    constructor(file: File, isTest: Boolean = false) :
            this(file.readLines(), isTest)

    constructor(challenge: Challenge, root: String? = null) :
            this(Files.inputFile(challenge, root), isTest = false)

    constructor(challenge: Challenge, test: Int, root: String? = null) :
            this(Files.testFile(challenge, test, root), isTest = true)

    companion object
}

val Input.grid: Map<Vec2i, Char>
    get() = lines.grid

val Input.bounds: Pair<Int, Int>
    get() = lines.first().length to lines.size

fun Input.sparseGrid(ignore: Set<Char> = setOf(' ', '.')): Map<Vec2i, Char> =
    lines.sparseGrid(ignore)
