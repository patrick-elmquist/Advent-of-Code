import Vec3i
import kotlin.math.absoluteValue
import kotlin.math.sqrt

data class Vec3i(val x: Int, val y: Int, val z: Int) : Comparable<Vec3i> {

    constructor(xyz: List<Int>) : this(xyz[0], xyz[1], xyz[2])

    constructor(x: String, y: String, z: String) : this(x.toInt(), y.toInt(), z.toInt())

    override fun compareTo(other: Vec3i): Int =
        compareValuesBy(this, other, { it.z }, { it.y }, { it.x })

    operator fun plus(point: Vec3i) = Vec3i(x + point.x, y + point.y, z + point.z)
    operator fun minus(point: Vec3i) = Vec3i(x - point.x, y - point.y, z - point.z)

    fun distanceTo(other: Vec3i): Float {
        val x = (x - other.x) * (x - other.x)
        val y = (y - other.y) * (y - other.y)
        val z = (z - other.z) * (z - other.z)
        return sqrt(x.toFloat() + y.toFloat() + z.toFloat())
    }

    fun distanceToD(other: Vec3i): Int {
        return x.absoluteValue + y.absoluteValue + z.absoluteValue
    }

    companion object {
        val Zero = Vec3i(0, 0, 0)
        val Origin = Zero
    }
}

data class Vec3l(val x: Long, val y: Long, val z: Long) : Comparable<Vec3l> {

    constructor(xyz: List<Long>) : this(xyz[0], xyz[1], xyz[2])

    constructor(x: String, y: String, z: String) : this(x.toLong(), y.toLong(), z.toLong())

    override fun compareTo(other: Vec3l): Int =
        compareValuesBy(this, other, { it.z }, { it.y }, { it.x })

    operator fun plus(point: Vec3l) = Vec3l(x + point.x, y + point.y, z + point.z)
    operator fun minus(point: Vec3l) = Vec3l(x - point.x, y - point.y, z - point.z)

    fun distanceTo(other: Vec3l): Float {
        val x = (x - other.x) * (x - other.x)
        val y = (y - other.y) * (y - other.y)
        val z = (z - other.z) * (z - other.z)
        return sqrt(x.toFloat() + y.toFloat() + z.toFloat())
    }

    fun distanceToD(other: Vec3l): Long {
        return x.absoluteValue + y.absoluteValue + z.absoluteValue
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
