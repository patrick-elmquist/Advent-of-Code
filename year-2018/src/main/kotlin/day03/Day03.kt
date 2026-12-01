package day03

import geometry.Vec2i
import day
import day.Input

// answer #1: 115304
// answer #2: 275

fun main() {
    day(n = 3) {
        part1 { input ->
            val [fabric, _] = mapOutClaims(input)
            fabric.count { it.value.size > 1 }
        }
        verify {
            expect result 115304
            run test 1 expect 4
        }

        part2 { input ->
            val [fabric, claims] = mapOutClaims(input)

            claims.firstNotNullOf { [name, squares] ->
                name.takeIf { squares.all { s -> fabric[s]?.size == 1 } }
            }
        }
        verify {
            expect result 275
            run test 1 expect 3
        }
    }
}

private fun mapOutClaims(input: Input): Pair<Map<Vec2i, List<Int>>, Map<Int, Set<Vec2i>>> {
    val fabric = mutableMapOf<Vec2i, MutableList<Int>>()
    val claims = mutableMapOf<Int, Set<Vec2i>>()
    input.lines
        .map { it.split(" ") }
        .forEach { split ->
            val name = split.first().drop(1).toInt()
            val dimensions = split.drop(2)

            val [x0, y0] = dimensions[0]
                .dropLast(1)
                .split(",")
                .map(String::toInt)

            val [w, h] = dimensions[1].split("x").map(String::toInt)

            val squares = mutableSetOf<Vec2i>()
            (0..<h).forEach { y ->
                (0..<w).forEach { x ->
                    val square = Vec2i(x + x0, y + y0)
                    squares += square
                    fabric.getOrPut(square) { mutableListOf() } += name
                }
            }
            claims[name] = squares
        }

    return fabric to claims
}