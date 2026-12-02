package legacy

import geometry.Vec2i

typealias Matrix<T> = List<List<T>>
typealias MutableMatrix<T> = List<MutableList<T>>

fun List<String>.toMatrix() = map { it.toList() }
fun List<String>.toMutableMatrix() = map { it.toMutableList() }

operator fun <T> Matrix<T>.get(point: Vec2i) = get(point.x, point.y)
operator fun <T> Matrix<T>.get(x: Int, y: Int) = this[y][x]
operator fun <T> Matrix<T>.contains(point: Vec2i) = point.x in first().indices && point.y in indices

operator fun <T> MutableMatrix<T>.set(x: Int, y: Int) = this[y][x]

fun <E, T> Matrix<T>.mapGrid(block: (point: Vec2i, value: T) -> E): Matrix<E> =
    mapIndexed { y, list -> list.mapIndexed { x, value -> block(Vec2i(x, y), value) } }

fun <E, T> Matrix<T>.mapGridNotNull(block: (point: Vec2i, value: T) -> E?): Matrix<E> =
    mapIndexed { y, list -> list.mapIndexedNotNull { x, value -> block(Vec2i(x, y), value) } }

fun <T> Matrix<T>.findInDirection(
    point: Vec2i,
    directionX: Int,
    directionY: Int,
    steps: Int = Int.MAX_VALUE,
    predicate: ((Vec2i, T) -> Boolean?)
) = findInDirection(point.x, point.y, directionX, directionY, steps, predicate)

fun <T> Matrix<T>.findInDirection(
    originX: Int,
    originY: Int,
    directionX: Int,
    directionY: Int,
    steps: Int = Int.MAX_VALUE,
    predicate: ((Vec2i, T) -> Boolean?)
): T? {
    val direction = Vec2i(directionX, directionY)
    var count = 0
    var pos = Vec2i(originX, originY)

    while (true) {
        pos += direction

        // verify that the point is within the matrix
        if (pos !in this) return null

        val decision = predicate(pos, this[pos])
        when {
            decision == true -> return this[pos]
            decision == false -> return null
            ++count == steps -> return null
        }
    }
}
