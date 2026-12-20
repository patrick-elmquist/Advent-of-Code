package v1.day10

import day
import geometry.Vec2i
import kotlin.math.PI
import kotlin.math.atan2

// Answer #1: 303
// Answer #2: 408

fun main() = day(n = 10) {
    part1 { input ->
        findOptimalAsteroidForStation(parseList(input.lines)).second
    }
    verify {
        expect result 303
    }

    part2 { input ->
        vaporizeAsteroids(parseList(input.lines)).second
    }
    verify {
        expect result 408f
    }
}

private fun findOptimalAsteroidForStation(asteroids: List<Vec2i>) =
    asteroids
        .map { origin ->
            origin to asteroids
                .filterNot { it == origin }
                .map { origin.angleTo(it) }
                .distinct()
                .count()
        }
        .maxBy { [_, count] -> count }

private fun vaporizeAsteroids(asteroids: List<Vec2i>): Pair<Vec2i, Float> {
    val station = findOptimalAsteroidForStation(asteroids).first

    val asteroidsForAngle = asteroids.asSequence()
        .filter { target -> target != station }
        .groupBy { target -> (station.angleTo(target) + 270) % 360 }
        .map {
            it.key to it.value.sortedBy { target -> target.distanceTo(station) }.toMutableList()
        }
        .sortedBy { it.first }

    var index = 0
    var vaporized = 0
    while (true) {
        val list = asteroidsForAngle[index].second
        if (list.isNotEmpty()) {
            if (++vaporized == 200) break else list.removeAt(0)
        }
        index = ++index % asteroidsForAngle.size
    }
    return asteroidsForAngle[index].second.first().let { it to (it.x * 100f + it.y) }
}

private fun parseList(input: List<String>) = input.flatMapIndexed { y, row ->
    row.mapIndexedNotNull { x, c -> if (c == '#') Vec2i(x, y) else null }
}

private fun Vec2i.angleTo(target: Vec2i) =
    atan2(y.toFloat() - target.y.toFloat(), x.toFloat() - target.x.toFloat()) * 180f / PI.toFloat()
