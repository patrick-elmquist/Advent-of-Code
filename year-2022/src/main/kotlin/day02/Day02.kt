package day02

import day.Input
import day

// answer #1: 11906
// answer #2: 11186

fun main() = day(n = 2) {
    part1 { input ->
        input.parseToPacket().sumOf { [opponent, player] ->
            score(opponent, player)
        }
    }
    verify {
        expect result 11906
    }

    part2 { input ->
        input.parseToPacket().sumOf { [opponent, outcome] ->
            score(opponent, counterMoveForOutcome(opponent, outcome))
        }
    }
    verify {
        expect result 11186
    }
}

private fun Input.parseToPacket() = lines.map { it[0] - 'A' + 1 to it[2] - 'X' + 1 }

private fun counterMoveForOutcome(opponent: Int, outcome: Int): Int {
    return 1 + (opponent + outcome).mod(3)
}

private fun score(opponent: Int, player: Int): Int {
    return (1 + player - opponent).mod(3) * 3 + player
}
