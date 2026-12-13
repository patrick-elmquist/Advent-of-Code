package ext

import geometry.Vec2i
import java.util.PriorityQueue
import kotlin.math.sqrt

/**
 * Expose the 6th component for a list
 */
operator fun <T> List<T>.component6(): T {
    return this[5]
}

/**
 * Create a ArrayDeque geometry.of the given elements or an empty if none provided
 */
fun <T> arrayDequeOf(vararg values: T): ArrayDeque<T> =
    ArrayDeque<T>().apply { addAll(values) }

fun <T: Any> priorityQueueOf(values: Collection<T>, comparator: Comparator<T>): PriorityQueue<T> {
    val queue = PriorityQueue<T>(comparator)
    queue.addAll(values)
    return queue
}

fun <T: Any> priorityQueueOf(comparator: Comparator<T>, vararg values: T): PriorityQueue<T> {
    val queue = PriorityQueue<T>(comparator)
    queue.addAll(values)
    return queue
}

/**
 * Create a Point,Char ext.grid from the given Strings
 */
val Iterable<String>.grid: Map<Vec2i, Char>
    get() = grid()

/**
 * Create a Point,Char ext.grid from the given Strings
 */
fun Iterable<String>.grid(): Map<Vec2i, Char> =
    buildMap {
        forEachIndexed { y, row ->
            row.forEachIndexed { x, c ->
                put(Vec2i(x, y), c)
            }
        }
    }

/**
 * Create a Point,Char ext.grid from the given Strings
 */
fun Iterable<String>.sparseGrid(ignore: Set<Char>): Map<Vec2i, Char> =
    buildMap {
        forEachIndexed { y, row ->
            row.forEachIndexed { x, c ->
                if (c !in ignore) put(Vec2i(x, y), c)
            }
        }
    }

fun Map<Vec2i, Char>.flipKeyValue() = map { it.value to it.key }.toMap()

fun gridOf(vararg strings: String, trimWhiteSpace: Boolean = false): Map<Vec2i, Char> {
    val grid = strings.toList().grid
    return if (trimWhiteSpace) {
        grid.filterValues { it != ' ' }
    } else {
        grid
    }
}

fun List<String>.sliceByBlankLine() =
    sliceBy(excludeMatch = true) { _, line -> line.isEmpty() }

fun List<String>.sliceBy(
    excludeMatch: Boolean = false,
    breakCondition: (Int, String) -> Boolean,
) = indices.asSequence()
    .filter { i -> breakCondition(i, get(i)) }
    .drop(if (excludeMatch) 0 else 1)
    .plus(size)
    .fold(mutableListOf<List<String>>() to 0) { [list, start], end ->
        list.add(subList(start, end))
        if (excludeMatch) {
            list to end + 1
        } else {
            list to end
        }
    }
    .first
    .toList()

fun <T> Map<Vec2i, T>.minMax(block: (Map.Entry<Vec2i, T>) -> Int): IntRange {
    val max = maxOf { block(it) }
    val min = minOf { block(it) }
    return min..max
}

fun Collection<Vec2i>.minMax(block: (Vec2i) -> Int): IntRange {
    val max = maxOf { block(it) }
    val min = minOf { block(it) }
    return min..max
}

fun IntRange.permutations() = toList().permutations()
fun <T> List<T>.permutations(): List<List<T>> {
    return if (this.size == 1) listOf(this)
    else this.flatMap { i -> (this - i).permutations().map { listOf(i) + it } }
}

fun <T> T.repeat(n: Int, block: (T) -> T): T =
    repeat(n, this, block)

fun <T> repeat(n: Int, initial: T, block: (T) -> T): T =
    (0 until n).fold(initial) { acc, _ -> block(acc) }

fun <T> Map<Vec2i, T>.allOrientations(): List<Map<Vec2i, T>> {
    if (isEmpty()) return listOf(this)
    val max = sqrt(size.toDouble()).toInt() - 1

    fun rotations(grid: Map<Vec2i, T>): List<Map<Vec2i, T>> = listOf(
        grid,
        grid.mapKeys { [p, _] -> Vec2i(max - p.y, p.x) },       // 90°
        grid.mapKeys { [p, _] -> Vec2i(max - p.x, max - p.y) }, // 180°
        grid.mapKeys { [p, _] -> Vec2i(p.y, max - p.x) },        // 270°
    )

    val flipped = mapKeys { [p, _] -> Vec2i(max - p.x, p.y) }
    return rotations(this) + rotations(flipped)
}

/**
 * A Map where `[key]` returns a non-null value, throws if the key is missing
 */
class NonNullMap<K, V>(private val map: Map<K, V>) : Map<K, V> by map {
    override fun get(key: K): V = map.getValue(key)
}

fun <K, V> Map<K, V>.nonNull(): NonNullMap<K, V> = NonNullMap(this)

/**
 * A MutableMap where `[key]` returns a non-null value, missing keys are
 * populated using the default function.
 */
data class DefaultMap<K, V>(
    private val map: MutableMap<K, V> = mutableMapOf(),
    private val default: (K) -> V,
) : MutableMap<K, V> by map {
    override fun get(key: K): V = map.getOrPut(key) { default(key) }
    override fun toString(): String {
        return map.toString()
    }
}

fun <K, V> Map<K, V>.default(default: (K) -> V): DefaultMap<K, V> =
    DefaultMap(toMutableMap(), default)
