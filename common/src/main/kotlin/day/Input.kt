package day

import Point
import grid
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

val Input.grid: Map<Point, Char>
    get() = lines.grid

val Input.bounds: Pair<Int, Int>
    get() = lines.first().length to lines.size
