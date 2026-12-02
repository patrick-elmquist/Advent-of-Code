package day09
import day
import geometry.Vec2i

// answer #1: 6642
// answer #2: 2765

fun main() = day(n = 9) {
    part1 { input ->
        val motions = input.lines.map(String::toDirectionAndDistance)
        val rope = Array(2) { Vec2i(0, 0) }
        trackTail(rope, motions).size
    }
    verify {
        expect result 6642
        run test 1 expect 13
    }

    part2 { input ->
        val motions = input.lines.map(String::toDirectionAndDistance)
        val rope = Array(10) { Vec2i(0, 0) }
        trackTail(rope, motions).size
    }
    verify {
        expect result 2765
        run test 2 expect 36
    }
}

private fun trackTail(rope: Array<Vec2i>, instructions: List<Pair<String, Int>>): Set<Vec2i> =
    buildSet {
        instructions.forEach { [dir, dist] ->
            repeat(dist) {
                rope[0] = rope.first().moveInDirection(dir)
                for (i in 1 until rope.size) {
                    rope[i] = rope[i].follow(rope[i - 1])
                }
                add(rope.last())
            }
        }
    }

private fun Vec2i.moveInDirection(dir: String) =
    when (dir) {
        "L" -> copy(x = x - 1)
        "R" -> copy(x = x + 1)
        "U" -> copy(y = y - 1)
        "D" -> copy(y = y + 1)
        else -> error("unknown dir:$dir")
    }

private fun Vec2i.follow(head: Vec2i): Vec2i {
    if (head in neighbors(diagonal = true, includeSelf = true)) {
        return this
    }

    val offsetX = if (head.x < x) -1 else 1
    val offsetY = if (head.y < y) -1 else 1
    return when {
        head.x == x -> copy(y = y + offsetY)
        head.y == y -> copy(x = x + offsetX)
        else -> Vec2i(x = x + offsetX, y = y + offsetY)
    }
}

private fun String.toDirectionAndDistance(): Pair<String, Int> =
    split(" ").let { [dir, dist] -> dir to dist.toInt() }
