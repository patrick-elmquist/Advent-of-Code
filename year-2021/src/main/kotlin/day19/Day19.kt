package day19

import day
import day.Input
import ext.sliceByBlankLine
import geometry.Vec3i
import kotlin.math.abs

// answer #1: 419
// answer #2: 13210

fun main() = day(n = 19) {
    part1 { input ->
        val [_, base] = localizeScanners(input.parse().toMutableList())
        base.beacons.size
    }
    verify {
        expect result 419
    }

    part2 { input ->
        val [scanners, _] = localizeScanners(input.parse().toMutableList())
        scanners.maxOf { a -> scanners.maxOf { b -> a.distance(b) } }
    }
    verify {
        expect result 13210
    }
}

private fun localizeScanners(
    scanners: MutableList<Scanner>
): Pair<List<Vec3i>, Scanner> {
    var base = scanners.removeFirst()
    val scannerPositions = mutableListOf(Vec3i(0, 0, 0))
    loop@ while (scanners.isNotEmpty()) {
        for (scanner in scanners) {
            for (s in scanner.rotations) {
                val translation = base.findTranslation(s)
                if (translation != null) {
                    scannerPositions.add(translation)
                    base = base.merge(s, translation)
                    scanners.remove(scanner)
                    continue@loop
                }
            }
        }
    }
    return scannerPositions to base
}

private fun Input.parse() =
    lines.sliceByBlankLine().map { s ->
        val points = s.drop(1).map { it.split(",") }
        Scanner(points.map { [x, y, z] -> Vec3i(x, y, z) }.toMutableList())
    }

private data class Scanner(val beacons: List<Vec3i>) {
    val rotations: List<Scanner> by lazy {
        val rotations = MutableList(24) { mutableListOf<Vec3i>() }
        beacons.forEach { beacon ->
            val r = beacon.rotations()
            (0 until 24).forEach { i -> rotations[i].add(r[i]) }
        }
        rotations.map { s -> Scanner(s) }
    }

    fun findTranslation(peer: Scanner): Vec3i? =
        beacons.flatMap { c -> peer.beacons.map { d -> c - d } }
            .groupingBy { it }
            .eachCount()
            .entries
            .firstOrNull { it.value >= 12 }
            ?.key

    fun merge(scanner: Scanner, translation: Vec3i) =
        Scanner(beacons + scanner.beacons
            .map { beacons -> (beacons + translation) }
            .filter { it !in beacons }
        )
}

private fun Vec3i.rotations(): List<Vec3i> =
    buildList {
        var point = this@rotations
        repeat(2) {
            repeat(3) {
                point = point.roll()
                add(point)
                repeat(3) {
                    point = point.turn()
                    add(point)
                }
            }
            point = point.roll().turn().roll()
        }
    }

private fun Vec3i.roll() =
    Vec3i(x, z, -y)

private fun Vec3i.turn() =
    Vec3i(-y, x, z)

fun Vec3i.distance(peer: Vec3i) =
    abs(peer.x - x) + abs(peer.y - y) + abs(peer.z - z)
