package day20

import day
import day.Input
import geometry.Vec3l
import kotlin.math.absoluteValue

// answer #1: 308
// answer #2: 504

private const val SAMPLES = 1_000

fun main() = day(n = 20) {
    part1 { input ->
        parseParticles(input)
            .onEach { it.update(SAMPLES) }
            .withIndex()
            .minBy { [_, it] -> it.p.distanceToOrigin() }
            .index
    }
    verify {
        expect result 308
        run test 1 expect 0
    }

    part2 { input ->
        val particles = parseParticles(input).toMutableSet()
        repeat(SAMPLES) {
            particles -= particles
                .asSequence()
                .onEach(Particle::update)
                .groupBy { it.p }
                .filter { it.value.size > 1 }
                .flatMap { it.value }
                .toSet()
        }
        particles.size
    }
    verify {
        expect result 504
    }
}

private fun parseParticles(input: Input): List<Particle> {
    val regex = """-?\d+""".toRegex()
    val particles = input.lines.map { line ->
        val [p, v, a] = regex.findAll(line)
            .map { it.value.toLong() }
            .chunked(3)
            .map(::Vec3l)
            .toList()
        Particle(p, v, a)
    }
    return particles
}

private class Particle(
    var p: Vec3l,
    var v: Vec3l,
    val a: Vec3l,
) {
    fun update(steps: Int = 1) =
        repeat(steps) {
            v += a
            p += v
        }

    override fun toString(): String = "Particle(p=$p, v=$v, a=$a)"
}

private fun Vec3l.distanceToOrigin(): Long {
    return x.absoluteValue + y.absoluteValue + z.absoluteValue
}
