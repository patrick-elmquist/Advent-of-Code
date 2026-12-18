package geometry

import kotlin.math.abs
import kotlin.math.sqrt

data class Vec3i(val x: Int, val y: Int, val z: Int) : Comparable<Vec3i> {

    constructor(xyz: List<Int>) : this(xyz[0], xyz[1], xyz[2])

    constructor(xyz: String) : this(xyz.split(",").map { it.trim().toInt() })

    constructor(x: String, y: String, z: String) : this(x.toInt(), y.toInt(), z.toInt())

    override fun compareTo(other: Vec3i): Int =
        compareValuesBy(this, other, { it.z }, { it.y }, { it.x })

    operator fun plus(point: Vec3i) = Vec3i(x + point.x, y + point.y, z + point.z)
    operator fun minus(point: Vec3i) = Vec3i(x - point.x, y - point.y, z - point.z)
    operator fun times(scalar: Int) = Vec3i(x * scalar, y * scalar, z * scalar)

    fun distanceTo(other: Vec3i): Float {
        val x = (x - other.x) * (x - other.x)
        val y = (y - other.y) * (y - other.y)
        val z = (z - other.z) * (z - other.z)
        return sqrt(x.toFloat() + y.toFloat() + z.toFloat())
    }

    fun neighbors(
        diagonal: Boolean = false,
        includeSelf: Boolean = false,
    ) = sequence {
        for (dz in -1..1) for (dy in -1..1) for (dx in -1..1) {
            val steps = listOf(dx, dy, dz).count { it != 0 }
            when {
                steps == 0 -> if (includeSelf) yield(this@Vec3i)
                steps == 1 || diagonal -> yield(Vec3i(x + dx, y + dy, z + dz))
            }
        }
    }

    companion object {
        val Zero = Vec3i(0, 0, 0)
        val Origin = Zero
    }
}

data class Vec3l(val x: Long, val y: Long, val z: Long) : Comparable<Vec3l> {

    constructor(xyz: List<Long>) : this(xyz[0], xyz[1], xyz[2])

    constructor(xyz: String) : this(xyz.split(",").map { it.trim().toLong() })

    constructor(x: Int, y: Int, z: Int) : this(x.toLong(), y.toLong(), z.toLong())

    constructor(x: String, y: String, z: String) : this(x.toLong(), y.toLong(), z.toLong())

    override fun compareTo(other: Vec3l): Int =
        compareValuesBy(this, other, { it.z }, { it.y }, { it.x })

    operator fun plus(point: Vec3l) = Vec3l(x + point.x, y + point.y, z + point.z)
    operator fun minus(point: Vec3l) = Vec3l(x - point.x, y - point.y, z - point.z)
    operator fun times(scalar: Long) = Vec3l(x * scalar, y * scalar, z * scalar)

    fun distanceTo(other: Vec3l): Float {
        val x = (x - other.x) * (x - other.x)
        val y = (y - other.y) * (y - other.y)
        val z = (z - other.z) * (z - other.z)
        return sqrt(x.toFloat() + y.toFloat() + z.toFloat())
    }

    fun manhattanDistanceTo(other: Vec3l): Long =
        abs(other.x - x) + abs(other.y - y) + abs(other.z - z)

    fun neighbors(
        diagonal: Boolean = false,
        includeSelf: Boolean = false,
    ) = sequence {
        for (dz in -1..1) for (dy in -1..1) for (dx in -1..1) {
            val steps = listOf(dx, dy, dz).count { it != 0 }
            when {
                steps == 0 -> if (includeSelf) yield(this@Vec3l)
                steps == 1 || diagonal -> yield(Vec3l(x + dx, y + dy, z + dz))
            }
        }
    }

    companion object {
        val Zero = Vec3l(0, 0, 0)
        val Origin = Zero
    }
}

val Vec3i.xy: Vec2i
    get() = Vec2i(x = x, y = y)

val Vec3l.xy: Vec2l
    get() = Vec2l(x = x, y = y)
