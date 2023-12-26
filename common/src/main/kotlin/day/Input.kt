package day

import Point
import grid
import util.Files
import java.io.File

data class Input(val lines: List<String>) {
    constructor(file: File) :
            this(file.readLines())

    constructor(year: Year, day: Day, root: String? = null) :
            this(Files.inputFile(year = year, day = day, root = root))

    constructor(year: Year, day: Day, test: Int, root: String? = null) :
            this(Files.testFile(year = year, day = day, n = test, root = root))

    companion object
}

val Input.grid: Map<Point, Char>
    get() = lines.grid

val Input.bounds: Pair<Int, Int>
    get() = lines.first().length to lines.size
