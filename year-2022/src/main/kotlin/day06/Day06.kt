package day06

import day

// answer #1: 1929
// answer #2: 3298

fun main() = day(n = 6) {
    part1 { input ->
        input.lines.single().findMarker(n = 4)
    }
    verify {
        expect result 1929
    }

    part2 { input ->
        input.lines.single().findMarker(n = 14)
    }
    verify {
        expect result 3298
    }
}

private fun String.findMarker(n: Int): Int =
    n + windowed(size = n, transform = CharSequence::toSet)
        .indexOfFirst { it.size == n }
