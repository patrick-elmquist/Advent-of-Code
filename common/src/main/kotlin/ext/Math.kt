package ext

import kotlin.math.pow

fun Int.isBitSet(index: Int): Boolean = (this shr index) and 1 != 0

fun Int.getBit(index: Int): Int = if (isBitSet(index)) 1 else 0

operator fun Int.set(index: Int, bit: Int): Int {
    check(index >= 0 && index < Int.SIZE_BITS)
    return when (bit) {
        0 -> this and (1 shl index).inv()
        1 -> this or (1 shl index)
        else -> error("can only set values 0 and 1")
    }
}

operator fun Long.set(index: Int, bit: Int): Long {
    check(index >= 0 && index < Long.SIZE_BITS)
    return when (bit) {
        0 -> this and (1L shl index).inv()
        1 -> this or (1L shl index)
        else -> error("can only set values 0 and 1")
    }
}

fun Int.pow(n: Int): Int = this.toFloat().pow(n).toInt()
fun Long.pow(n: Int): Long = this.toFloat().pow(n).toLong()

fun leastCommonMultiple(a: Int, b: Int): Int {
    return a * b / greatestCommonDivisor(a, b)
}

fun leastCommonMultiple(a: Long, b: Long): Long {
    return a * b / greatestCommonDivisor(a, b)
}

fun leastCommonMultiple(first: Int, second: Int, vararg rest: Int): Int =
    rest.fold(leastCommonMultiple(first, second), ::leastCommonMultiple)

fun leastCommonMultiple(first: Long, second: Long, vararg rest: Long): Long =
    rest.fold(leastCommonMultiple(first, second), ::leastCommonMultiple)

tailrec fun greatestCommonDivisor(a: Int, b: Int): Int {
    return if (b == 0) a
    else greatestCommonDivisor(b, a % b)
}

tailrec fun greatestCommonDivisor(a: Long, b: Long): Long {
    return if (b == 0L) a
    else greatestCommonDivisor(b, a % b)
}
