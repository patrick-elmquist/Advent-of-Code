package v1.day08

import day

// Answer #1: 2016
// Answer #2:
// #  # ####  ##  #### #  #
// #  #    # #  #    # #  #
// ####   #  #      #  #  #
// #  #  #   #     #   #  #
// #  # #    #  # #    #  #
// #  # ####  ##  ####  ##

private const val WIDTH = 25
private const val HEIGHT = 6
fun main() = day(n = 8) {
    part1 { input ->
        input.lines.first().chunked(WIDTH * HEIGHT)
            .map { layer ->
                layer.count { it == '0' } to
                    layer.count { it == '1' } * layer.count { it == '2' }
            }
            .minBy { it.first }
            .second
    }
    verify {
        expect result 2016
    }

    part2 { input ->
        input.lines.first().chunked(WIDTH * HEIGHT)
            .reversed()
            .fold(MutableList(WIDTH * HEIGHT) { '2' }) { image, layer ->
                applyLayer(image, layer)
            }
            .map { if (it == '1') '#' else ' ' }
            .chunked(WIDTH) { row -> row.joinToString("") }
            .joinToString("\n", prefix = "\n")
    }
    verify {
        expect result listOf(
            "#  # ####  ##  #### #  #",
            "#  #    # #  #    # #  #",
            "####   #  #      #  #  #",
            "#  #  #   #     #   #  #",
            "#  # #    #  # #    #  #",
            "#  # ####  ##  ####  ##",
        ).joinToString("\n", prefix = "\n") { it.padEnd(WIDTH) }
    }
}

private fun applyLayer(image: MutableList<Char>, layer: String) =
    layer.foldIndexed(image) { i, img, c -> img.also { img[i] = if (c != '2') c else img[i] } }
