package day

import Vec2i
import grid
import sparseGrid
import util.Files
import java.io.File

data class Input(val lines: List<String>) {
    constructor(file: File) : this(file.readLines())

    constructor(challenge: Challenge, root: String? = null) :
            this(Files.inputFile(challenge, root))

    constructor(challenge: Challenge, test: Int, root: String? = null) :
            this(Files.testFile(challenge, test, root))

    companion object
}

val Input.grid: Map<Vec2i, Char>
    get() = lines.grid

val Input.bounds: Pair<Int, Int>
    get() = lines.first().length to lines.size

fun Input.sparseGrid(ignore: Set<Char> = setOf(' ', '.')): Map<Vec2i, Char> =
    lines.sparseGrid(ignore)