package day18

import day
import day.grid
import geometry.Vec2i

// answer #1: 505895
// answer #2: 139590

fun main() = day(n = 18) {
    part1 { input ->
        var state = input.grid
        repeat(10) { state = evolve(state) }
        state.count { it.value == '#' } * state.count { it.value == '|' }
    }
    verify {
        expect result 505895
        run test 1 expect 1147
    }

    part2 { input ->
        var state = input.grid

        val states = mutableListOf<Map<Vec2i, Char>>()
        while (state !in states) {
            states += state
            state = evolve(state)
        }

        val minutes = 1_000_000_000
        val firstRepeat = states.indexOf(state)
        val interval = (states.size - firstRepeat)
        val index = firstRepeat + (minutes - (firstRepeat - 1)) % interval - 1
        val endState = states[index]

        endState.count { it.value == '#' } * endState.count { it.value == '|' }
    }
    verify {
        expect result 139590
    }
}

private fun evolve(grid: Map<Vec2i, Char>): Map<Vec2i, Char> =
    grid.mapValues { [pos, value] ->
        val n = pos.neighbors(diagonal = true)
            .mapNotNull { grid[it] }
        when (value) {
            '.' -> {
                if (n.count { it == '|' } >= 3) '|' else value
            }

            '|' -> {
                if (n.count { it == '#' } >= 3) '#' else value
            }

            '#' -> {
                if (n.count { it == '#' } >= 1 && n.count { it == '|' } >= 1) '#' else '.'
            }

            else -> error("")
        }
    }
