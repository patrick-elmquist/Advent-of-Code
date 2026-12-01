package day10

import day.Input
import day
import geometry.Vec2i

// answer #1: NEXPLRXK
//     #....#..######..#....#..#####...#.......#####...#....#..#....#
//     ##...#..#.......#....#..#....#..#.......#....#..#....#..#...#.
//     ##...#..#........#..#...#....#..#.......#....#...#..#...#..#..
//     #.#..#..#........#..#...#....#..#.......#....#...#..#...#.#...
//     #.#..#..#####.....##....#####...#.......#####.....##....##....
//     #..#.#..#.........##....#.......#.......#..#......##....##....
//     #..#.#..#........#..#...#.......#.......#...#....#..#...#.#...
//     #...##..#........#..#...#.......#.......#...#....#..#...#..#..
//     #...##..#.......#....#..#.......#.......#....#..#....#..#...#.
//     #....#..######..#....#..#.......######..#....#..#....#..#....#
// answer #2: 10459

fun main() {
    day(n = 10) {
        part1 { input ->
            val points = parsePoints(input)
            val seconds = calculateSecondsUntilAlignment(points)
            points.forEach { it.set(seconds = seconds) }
            printMap(points)
            seconds
        }
        verify {
            expect result 10459
            run test 1 expect 3
        }

        part2 { input ->
            val points = parsePoints(input)
            calculateSecondsUntilAlignment(points)
        }
        verify {
            expect result 10459
            run test 1 expect 3
        }
    }
}

private data class Point(var pos: Vec2i, val vel: Vec2i) {
    private val default = pos

    fun tick() {
        pos += vel
    }

    fun set(seconds: Int) {
        pos = default + vel * seconds
    }
}

private val regex = """-?\d+""".toRegex()
private fun parsePoints(input: Input): List<Point> =
    input.lines.map { line ->
        regex.findAll(line)
            .map { it.value.toInt() }
            .toList()
            .let { [x, y, vx, vy] -> Point(Vec2i(x, y), Vec2i(vx, vy)) }
    }

private fun calculateSecondsUntilAlignment(points: List<Point>): Int {
    fun distance(): Long =
        points.sumOf { p1 ->
            points.sumOf { p2 ->
                p1.pos.distanceTo(p2.pos).toLong()
            }
        }

    var distance = distance()
    var seconds = 0
    while (true) {
        points.forEach(Point::tick)
        val newDistance = distance()

        if (newDistance > distance) {
            return seconds
        }

        distance = newDistance
        seconds++
    }
}

private fun printMap(points: List<Point>) {
    val minX = points.minOf { it.pos.x }
    val maxX = points.maxOf { it.pos.x }
    val minY = points.minOf { it.pos.y }
    val maxY = points.maxOf { it.pos.y }
    for (y in minY..maxY) {
        for (x in minX..maxX) {
            val point = Vec2i(x, y)
            if (points.any { it.pos == point }) {
                print('#')
            } else {
                print('.')
            }
        }
        println()
    }
    println()
}
