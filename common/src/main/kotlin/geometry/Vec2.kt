package geometry

import kotlin.math.abs

/**
 * Class representing a point in 2 dimensions
 */
data class Vec2i(val x: Int, val y: Int) : Comparable<Vec2i> {

    constructor(xy: List<Int>) : this(xy[0], xy[1])

    constructor(xy: String) : this(xy.split(",").map(String::toInt))

    override fun compareTo(other: Vec2i): Int =
        compareValuesBy(this, other, { it.y }, { it.x })

    operator fun plus(point: Vec2i) = Vec2i(x + point.x, y + point.y)
    operator fun minus(point: Vec2i) = Vec2i(x - point.x, y - point.y)
    operator fun times(scalar: Int) = Vec2i(x * scalar, y * scalar)

    fun distanceTo(other: Vec2i): Int =
        abs(other.x - x) + abs(other.y - y)

    val left get() = copy(x = x - 1)
    val right get() = copy(x = x + 1)
    val up get() = copy(y = y - 1)
    val down get() = copy(y = y + 1)

    fun nextInDirection(direction: Direction, steps: Int = 1): Vec2i =
        when (direction) {
            Direction.Left -> copy(x = x - steps)
            Direction.Up -> copy(y = y - steps)
            Direction.Right -> copy(x = x + steps)
            Direction.Down -> copy(y = y + steps)
        }

    fun neighbors(
        diagonal: Boolean = false,
        includeSelf: Boolean = false,
    ) = sequence {
        if (diagonal) yield(Vec2i(x - 1, y - 1))
        yield(up)
        if (diagonal) yield(Vec2i(x + 1, y - 1))

        yield(left)
        if (includeSelf) yield(this@Vec2i)
        yield(right)

        if (diagonal) yield(Vec2i(x - 1, y + 1))
        yield(down)
        if (diagonal) yield(Vec2i(x + 1, y + 1))
    }

    companion object {
        val Zero = Vec2i(0, 0)
        val Origin = Zero
    }
}

fun Vec2i(x: String, y: String) =
    Vec2i(x.toInt(), y.toInt())

fun Vec2i(match: MatchResult.Destructured) =
    match.let { [x, y] -> Vec2i(x.toInt(), y.toInt()) }

fun Vec2i.toVec2l() = Vec2l(x, y)

operator fun Vec2i.plus(dir: Direction) = this + dir.point
operator fun Vec2i.minus(dir: Direction) = this - dir.point

/**
 * Class representing a point in 2 dimensions, backed by Long
 */
data class Vec2l(val x: Long, val y: Long) : Comparable<Vec2l> {

    constructor(xy: List<Long>) : this(xy[0], xy[1])

    constructor(x: Int, y: Int) : this(x.toLong(), y.toLong())

    constructor(xy: String) : this(xy.split(",").map(String::toLong))

    override fun compareTo(other: Vec2l): Int =
        compareValuesBy(this, other, { it.y }, { it.x })

    operator fun plus(point: Vec2l) = Vec2l(x + point.x, y + point.y)
    operator fun minus(point: Vec2l) = Vec2l(x - point.x, y - point.y)
    operator fun times(scalar: Long) = Vec2l(x * scalar, y * scalar)

    fun distanceTo(other: Vec2l): Long =
        abs(other.x - x) + abs(other.y - y)

    val left get() = copy(x = x - 1L)
    val right get() = copy(x = x + 1L)
    val up get() = copy(y = y - 1L)
    val down get() = copy(y = y + 1L)

    fun nextInDirection(direction: Direction, steps: Long = 1): Vec2l =
        when (direction) {
            Direction.Left -> copy(x = x - steps)
            Direction.Up -> copy(y = y - steps)
            Direction.Right -> copy(x = x + steps)
            Direction.Down -> copy(y = y + steps)
        }

    fun neighbors(
        diagonal: Boolean = false,
        includeSelf: Boolean = false,
    ) = sequence {
        if (diagonal) yield(Vec2l(x - 1L, y - 1L))
        yield(up)
        if (diagonal) yield(Vec2l(x + 1L, y - 1L))

        yield(left)
        if (includeSelf) yield(this@Vec2l)
        yield(right)

        if (diagonal) yield(Vec2l(x - 1L, y + 1L))
        yield(down)
        if (diagonal) yield(Vec2l(x + 1L, y + 1L))
    }

    companion object {
        val Zero = Vec2l(0L, 0L)
        val Origin = Zero
    }
}

fun Vec2l(x: String, y: String) =
    Vec2l(x.toLong(), y.toLong())

fun Vec2l(vec2i: Vec2i) =
    Vec2l(vec2i.x, vec2i.y)

fun Vec2l(match: MatchResult.Destructured) =
    match.let { (x, y) -> Vec2l(x.toLong(), y.toLong()) }

operator fun Vec2l.plus(dir: Direction) = this + dir.vec2l
operator fun Vec2l.minus(dir: Direction) = this - dir.vec2l
