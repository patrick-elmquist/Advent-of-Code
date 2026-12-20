package v1.day12

import day
import ext.leastCommonMultiple
import geometry.Vec3i
import kotlin.math.abs

// Answer #1: 10944
// Answer #2: 484244804958744

fun main() = day(n = 12) {
    part1 { input ->
        val steps = generate1000Steps(moons = input.lines.map { Moon.parse(it) })
        steps.last().second.sumOf { (pos, vel) -> pos.absSum() * vel.absSum() }
    }
    verify {
        expect result 10944
    }

    part2 { input ->
        val state =
            generateRepeatedSequence(moons = input.lines.map { Moon.parse(it) }).last()
        leastCommonMultiple(state.x!!.toLong(), state.y!!.toLong(), state.z!!.toLong())
    }
    verify {
        expect result 484244804958744L
    }
}

private fun generate1000Steps(moons: List<Moon>) =
    generateSequence(0 to moons) { [n, moons] -> if (n < 1000) n + 1 to step(moons) else null }

private fun generateRepeatedSequence(moons: List<Moon>) =
    generateSequence(State(moons, 1)) { state ->
        val step = step(state.moons)

        val x = step.mapIndexed { i, moon -> moon.pos.x == moons[i].pos.x && moon.vel.x == moons[i].vel.x }.all { it }
        if (x && state.x == null) state.x = state.n

        val y = step.mapIndexed { i, moon -> moon.pos.y == moons[i].pos.y && moon.vel.y == moons[i].vel.y }.all { it }
        if (y && state.y == null) state.y = state.n

        val z = step.mapIndexed { i, moon -> moon.pos.z == moons[i].pos.z && moon.vel.z == moons[i].vel.z }.all { it }
        if (z && state.z == null) state.z = state.n

        state.copy(moons = step, n = state.n + 1).takeIf { state.x == null || state.y == null || state.z == null }
    }

private fun step(moons: List<Moon>) =
    moons.map { moon -> moon to moons.filter { it != moon } }
        .map { [moon, moons] ->
            // Update velocity
            val positions = moons.map { it.pos }
            val velX = positions.sumOf { comparePosition(moon.pos.x, it.x) }
            val velY = positions.sumOf { comparePosition(moon.pos.y, it.y) }
            val velZ = positions.sumOf { comparePosition(moon.pos.z, it.z) }
            val vel = moon.vel + Vec3i(velX, velY, velZ)
            val pos = moon.pos + Vec3i(vel.x, vel.y, vel.z)
            Moon(pos = pos, vel = vel)
        }

private fun comparePosition(origin: Int, target: Int) =
    when {
        origin < target -> 1
        origin > target -> -1
        else -> 0
    }

private fun Vec3i.absSum() = abs(x) + abs(y) + abs(z)

private data class State(val moons: List<Moon>, val n: Int, var x: Int? = null, var y: Int? = null, var z: Int? = null)

private data class Moon(val pos: Vec3i, val vel: Vec3i = Vec3i.Zero) {
    companion object {
        private val trash = listOf('<', '>', ' ')
        fun parse(input: String) =
            input.filterNot { it in trash }
                .split(",")
                .map { it.split("=")[1].toInt() }
                .let { Moon(Vec3i(it[0], it[1], it[2])) }
    }
}
