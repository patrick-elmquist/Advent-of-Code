package ext

/**
 * Used for getting all rotations and flips geometry.of a ext.grid like:
 * .#.
 * ..#
 * ###
 */
fun String.allOrientations(): Set<String> {
    val grid = lines()
    val n = grid.size

    fun List<String>.rotate90() = List(n) { r ->
        CharArray(n) { c -> this[n - 1 - c][r] }.concatToString()
    }

    fun List<String>.rotations() = generateSequence(this) { it.rotate90() }.take(4)

    return (grid.rotations() + grid.reversed().rotations())
        .map { it.joinToString("\n") }
        .toSet()
}

fun String.permutations() = this.toList().permutations().map { it.joinToString("") }
