package day23

import day
import day.Input
import ext.match
import geometry.Vec3l
import java.util.PriorityQueue

// answer #1: 408
// answer #2: 121167568

fun main() = day(n = 23) {
    part1 { input ->
        val points = parseBots(input)
        val [point, radius] = points.maxBy { [_, radius] -> radius }
        points.count { [pos, _] -> pos.manhattanDistanceTo(point) <= radius }
    }
    verify {
        expect result 408
        run test 1 expect 7
    }

    part2 { input ->
        val points = parseBots(input)
        closestPointInMostRanges(points)
    }
    verify {
        expect result 121167568L
        run test 2 expect 36L
    }
}

private val regex = """pos=<(-?\d+),(-?\d+),(-?\d+)>, r=(-?\d+)""".toRegex()
private fun parseBots(input: Input): List<Pair<Vec3l, Long>> =
    input.lines.map { line ->
        regex.match(line).let { [x, y, z, r] ->
            Vec3l(x, y, z) to r.toLong()
        }
    }

/** A cube of integer points: [x, x + size) on each axis. */
private data class Cube(val x: Long, val y: Long, val z: Long, val size: Long) {
    /** Manhattan distance from [p] to the closest point in this cube. */
    fun distanceTo(p: Vec3l): Long =
        gap(p.x, x) + gap(p.y, y) + gap(p.z, z)

    private fun gap(value: Long, start: Long): Long {
        val end = start + size - 1
        return maxOf(0L, start - value, value - end)
    }

    fun split(): List<Cube> {
        val half = size / 2
        return buildList {
            for (dx in 0..1) for (dy in 0..1) for (dz in 0..1) {
                add(Cube(x + dx * half, y + dy * half, z + dz * half, half))
            }
        }
    }
}

/** A cube together with how good a point inside it could possibly be. */
private class Candidate(val cube: Cube, bots: List<Pair<Vec3l, Long>>) {
    // Upper bound: the most bots any single point in the cube can be in range of.
    val maxBots = bots.count { [pos, radius] -> cube.distanceTo(pos) <= radius }
    val originDistance = cube.distanceTo(Vec3l.Zero)
}

private fun closestPointInMostRanges(bots: List<Pair<Vec3l, Long>>): Long {
    fun candidate(cube: Cube) = Candidate(cube, bots)

    // Best first: most bots, then closest to origin, then smallest cube.
    val queue = PriorityQueue(
        compareBy<Candidate>({ -it.maxBots }, { it.originDistance }, { it.cube.size }),
    )
    queue.add(candidate(boundingCube(bots)))

    // The first single point we pop can't be beaten by anything left in the queue.
    while (true) {
        val best = queue.poll()
        if (best.cube.size == 1L) return best.originDistance
        best.cube.split().forEach { queue.add(candidate(it)) }
    }
}

/** Smallest power-of-two cube that contains every bot position. */
private fun boundingCube(bots: List<Pair<Vec3l, Long>>): Cube {
    val min = bots.minOf { [pos, _] -> minOf(pos.x, pos.y, pos.z) }
    val max = bots.maxOf { [pos, _] -> maxOf(pos.x, pos.y, pos.z) }
    var size = 1L
    while (size < max - min + 1) size *= 2
    return Cube(min, min, min, size)
}
