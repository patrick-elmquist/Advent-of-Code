package day

import Point
import grid
import java.io.File

data class Input(val lines: List<String>) {
    constructor(file: File) : this(file.readLines())
    constructor(day: Int) : this(inputFileFor(day = day))
    constructor(day: Int, root: String) : this(inputFileFor(day = day, root = root))
    constructor(day: Int, test: Int) : this(testFileFor(day = day, n = test))
    constructor(day: Int, test: Int, root: String) : this(testFileFor(day = day, n = test, root = root))

    companion object
}

val Input.grid: Map<Point, Char>
    get() = lines.grid

val Input.bounds: Pair<Int, Int>
    get() = lines.first().length to lines.size
