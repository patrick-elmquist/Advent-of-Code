package day24

import day
import day.Input
import geometry.Vec2l

// Answer #1: 495
// Answer #2: 4012

private val W = Vec2l(-2, 0)
private val E = Vec2l(2, 0)
private val NW = Vec2l(-1, 1)
private val NE = Vec2l(1, 1)
private val SW = Vec2l(-1, -1)
private val SE = Vec2l(1, -1)

fun main() = day(n = 24) {
    part1 { input ->
        input.createMap().groupingBy { it }.eachCount().count { it.value % 2 == 1 }
    }
    verify {
        expect result 495
    }

    part2 { input ->
        var blackTiles = input.createMap().groupingBy { it }.eachCount().filter { it.value % 2 == 1 }.keys
        repeat(100) {
            val whiteAdjacentTiles = mutableListOf<Vec2l>()
            val remainingBlackTiles = blackTiles.mapNotNull {
                whiteAdjacentTiles.addAll(blackTiles.getAdjacentWhiteTiles(it))
                if (blackTiles.countAdjacentBlackTiles(it) in 1..2) it else null
            }.toSet()

            val flippedWhiteTiles = whiteAdjacentTiles.mapNotNull {
                if (blackTiles.countAdjacentBlackTiles(it) == 2) it else null
            }.toSet()

            blackTiles = remainingBlackTiles + flippedWhiteTiles
        }
        blackTiles.count()
    }
    verify {
        expect result 4012
    }
}

private fun Set<Vec2l>.countAdjacentBlackTiles(p: Vec2l) =
    listOf(p + W, p + E, p + NW, p + NE, p + SW, p + SE).count { it in this }

private fun Set<Vec2l>.getAdjacentWhiteTiles(p: Vec2l) =
    listOf(p + W, p + E, p + NW, p + NE, p + SW, p + SE).filter { it !in this }

private fun Input.createMap() = lines.map {
    val line = it.toMutableList()
    var point = Vec2l.Zero
    while (line.isNotEmpty()) {
        when (line.removeFirst()) {
            'e' -> point += Vec2l(2, 0)
            'w' -> point += Vec2l(-2, 0)
            'n' -> when (line.removeFirst()) {
                'e' -> point += Vec2l(1, 1)
                'w' -> point += Vec2l(-1, 1)
            }
            's' -> when (line.removeFirst()) {
                'e' -> point += Vec2l(1, -1)
                'w' -> point += Vec2l(-1, -1)
            }
        }
    }
    point
}
