package day11

import day
import geometry.Vec2i
import legacy.Matrix
import legacy.findInDirection
import legacy.mapGrid
import legacy.toMatrix

// Answer #1: 2275
// Answer #2: 2121

private const val EMPTY = 'L'
private const val OCCUPIED = '#'

fun main() = day(n = 11) {
    part1 { input ->
        var seatMap = input.lines.toMatrix()
        do {
            val old = seatMap.hashCode()
            seatMap = seatMap.tick(4, maxDistance = 1)
        } while (seatMap.hashCode() != old)
        seatMap.flatten().count { seat -> seat == OCCUPIED }
    }
    verify {
        expect result 2275
    }

    part2 { input ->
        var seatMap = input.lines.toMatrix()
        do {
            val old = seatMap.hashCode()
            seatMap = seatMap.tick(5, maxDistance = Int.MAX_VALUE)
        } while (seatMap.hashCode() != old)
        seatMap.flatten().count { seat -> seat == OCCUPIED }
    }
    verify {
        expect result 2121
    }
}

private fun Matrix<Char>.tick(leaveThreshold: Int, maxDistance: Int) =
    mapGrid { point, tile ->
        val count = countOccupiedNeighbours(point, maxDistance)
        when (tile) {
            EMPTY if count == 0 -> OCCUPIED
            OCCUPIED if count >= leaveThreshold -> EMPTY
            else -> tile
        }
    }

private fun Matrix<Char>.countOccupiedNeighbours(point: Vec2i, distance: Int): Int {
    var count = 0
    count += checkDirection(point, 0, -1, distance)
    count += checkDirection(point, 0, 1, distance)
    count += checkDirection(point, -1, 0, distance)
    count += checkDirection(point, 1, 0, distance)
    count += checkDirection(point, -1, -1, distance)
    count += checkDirection(point, 1, -1, distance)
    count += checkDirection(point, -1, 1, distance)
    count += checkDirection(point, 1, 1, distance)
    return count
}

private fun Matrix<Char>.checkDirection(point: Vec2i, xDir: Int, yDir: Int, max: Int) =
    findInDirection(point, xDir, yDir, steps = max) { _, value ->
        when (value) {
            OCCUPIED -> true
            EMPTY -> false
            else -> null
        }
    }?.let { 1 } ?: 0

