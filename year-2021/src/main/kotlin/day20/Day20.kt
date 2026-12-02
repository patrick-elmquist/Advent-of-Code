package day20

import day
import day.Input
import ext.minMax
import ext.repeat
import ext.sliceByBlankLine
import geometry.Vec2i

// answer #1: 5259
// answer #2: 15287

fun main() = day(n = 20) {
    part1 { input ->
        val [lookup, image] = input.parseLookupAndImage()
        image.enhance(n = 2, lookup).count { it.value == 1 }
    }
    verify {
        expect result 5259
    }

    part2 { input ->
        val [lookup, image] = input.parseLookupAndImage()
        image.enhance(n = 50, lookup).count { it.value == 1 }
    }
    verify {
        expect result 15287
    }
}

private fun Input.parseLookupAndImage() =
    lines.sliceByBlankLine().let { [inLookup, inImage] ->
        // Translates # and . to 1 and 0
        fun Char.translate() = if (this == '#') 1 else 0

        val lookup = inLookup.first().map { c -> c.translate() }.toIntArray()
        val image = inImage.flatMapIndexed { y, row ->
            row.mapIndexedNotNull { x, c -> Vec2i(x, y) to c.translate() }
        }.toMap()

        lookup to image
    }

private fun Map<Vec2i, Int>.enhance(n: Int, lookup: IntArray) =
    (this to 0).repeat(n = n) { [image, void] ->
        val pixels = image.keys

        // Grow the canvas 1 step in each direction
        val widthIndices = pixels.minMax { it.x }.let { it.first - 1..it.last + 1 }
        val heightIndices = pixels.minMax { it.y }.let { it.first - 1..it.last + 1 }

        val enhancedImage = heightIndices.flatMap { y -> widthIndices.map { x -> Vec2i(x, y) } }
            .associateWith { pixel ->
                val lookupIndex = pixel.neighbors(diagonal = true, includeSelf = true)
                    .map { image.getOrDefault(it, void) }
                    .toList()
                    .toBinary()
                lookup[lookupIndex]
            }
            // Only keep pixels that are part of the actual image
            .filterKeys { (x, y) -> x in widthIndices && y in heightIndices }

        enhancedImage to calculateNextVoid(lookup, void)
    }.first

// Calculate a maxed out block to determine what it will end up as the next iteration
private fun calculateNextVoid(lookup: IntArray, void: Int): Int =
    (0 until 9).map { void }.toBinary().let { lookup[it] }

private fun List<Int>.toBinary() = joinToString("").toInt(2)
