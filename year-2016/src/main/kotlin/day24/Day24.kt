package day24

import day
import day.grid
import geometry.Vec2i
import util.out
import java.util.PriorityQueue

// answer #1:
// answer #2:

fun main() = day(n = 24) {
    part1 { input ->
        val map = input.grid.filter { it.value != '#' }

        val pois = map.filterValues { it != '.' }

        out(pois.size)
        out(pois)

        val allDistances = pois.map { poi ->
            val paths = pathsToPointsOfInterest(poi, map)
            out("paths: $poi, paths: ${paths.filter { it.key in pois && it.key != poi.key }.entries.sortedBy { it.key }}")
            paths
        }
//            out(allDistances)


    }
    verify {
        expect result null
        run test 1 expect 14
    }

    part2 { input ->

    }
    verify {
        expect result null
        run test 1 expect Unit
    }
}

private fun pathsToPointsOfInterest(
    from: Map.Entry<Vec2i, Char>,
    map: Map<Vec2i, Char>,
): Map<Vec2i, Int> {

    val queue = PriorityQueue<Pair<Vec2i, Int>>(compareBy { it.second })
    queue += from.key to 0

    val seen = mutableMapOf<Vec2i, Int>()

    while (queue.isNotEmpty()) {
        val (pos, steps) = queue.poll()

        val seenValue = seen[pos]
        if (seenValue != null && steps > seenValue) {
            continue
        }

        pos.neighbors()
            .filter { it in map }
            .forEach {
                val distance = steps + 1
                if (distance < (seen[it] ?: Int.MAX_VALUE)) {
                    seen[it] = distance
                    queue.add(it to distance)
                }
            }
    }
    return seen
}
