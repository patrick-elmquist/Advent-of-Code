package ext

import geometry.Vec2i
import java.util.PriorityQueue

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

fun <T> priorityQueueOf(values: Collection<T>, comparator: Comparator<T>): PriorityQueue<T> {
    val queue = PriorityQueue<T>(comparator)
    queue.addAll(values)
    return queue
}

fun <T> priorityQueueOf(comparator: Comparator<T>, vararg values: T): PriorityQueue<T> {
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

fun Map<Vec2i, Char>.ignoreWhitespace() = filterValues { it != ' ' }

fun Map<Vec2i, Char>.flipKeyValue() = map { it.value to it.key }.toMap()

fun gridOf(vararg strings: String, trimWhiteSpace: Boolean = false): Map<Vec2i, Char> {
    val grid = strings.toList().grid
    return if (trimWhiteSpace) {
        grid.filterValues { it != ' ' }
    } else {
        grid
    }
}

fun <T> List<String>.mapWithRegex(
    regex: Regex,
    transform: (MatchResult.Destructured) -> T,
): List<T> =
    this@mapWithRegex.map { line -> transform(regex.find(line)!!.destructured) }

fun List<String>.sliceByBlankLine() =
    sliceBy(excludeMatch = true) { _, line -> line.isEmpty() }

fun List<String>.sliceBy(
    excludeMatch: Boolean = false,
    breakCondition: (Int, String) -> Boolean,
) = indices.asSequence()
    .filter { i -> breakCondition(i, get(i)) }
    .drop(if (excludeMatch) 0 else 1)
    .plus(size)
    .fold(mutableListOf<List<String>>() to 0) { (list, start), end ->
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

fun <K, V> unsafeMapOf(vararg pairs: Pair<K, V>): UnsafeMap<K, V> =
    UnsafeMap<K, V>(pairs.toMap().toMutableMap()).apply { putAll(pairs) }

fun <K, V> Map<K, V>.asUnsafe() = unsafeMapOfAll(this)

fun <K, V> unsafeMapOfAll(map: Map<K, V>): UnsafeMap<K, V> =
    UnsafeMap<K, V>(map.toMutableMap()).apply { putAll(map) }

fun <K, V> unsafeMapOfAll(list: List<Pair<K, V>>): UnsafeMap<K, V> =
    UnsafeMap<K, V>(list.toMap().toMutableMap()).apply { putAll(map) }


fun <K, V> defaultingMapOf(vararg pairs: Pair<K, V>, default: (K) -> V): UnsafeMap<K, V> =
    UnsafeMap<K, V>(pairs.toMap().toMutableMap(), default = default).apply { putAll(pairs) }

data class UnsafeMap<K, V>(
    val map: MutableMap<K, V>,
    val default: ((K) -> V)? = null,
) : MutableMap<K, V> by map {
    override fun get(key: K): V =
        if (default == null) {
            map.getValue(key)
        } else {
            val defaultFn = default
            map.getOrElse(key) { defaultFn(key) }
        }
}

fun <T> List<T>.permutations(): List<List<T>> {
    return if (this.size == 1) listOf(this)
    else this.flatMap { i -> (this - i).permutations().map { listOf(i) + it } }
}

fun String.permutations() = this.toList().permutations().map { it.joinToString("") }
