package day13

import day
import day.Input

// answer #1: 1844
// answer #2: 3897604

fun main() = day(n = 13) {
    part1 { input ->
        val scanners = parseScanners(input)
        calculateSeverity(scanners)
    }
    verify {
        expect result 1844
        run test 1 expect 24
    }

    part2 { input ->
        val scanners = parseScanners(input)
        findSafeDelay(scanners)
    }
    verify {
        expect result 3897604
        run test 1 expect 10
    }
}

private fun parseScanners(input: Input): Map<Int, Layer> {
    val scanners = input.lines.associate {
        val [id, range] = it.split(": ")
        id.toInt() to Layer(range = range.toInt())
    }
    return scanners
}

private fun calculateSeverity(scanners: Map<Int, Layer>, delay: Int = 0): Int {
    val max = scanners.keys.max()
    var packet = -1 -delay
    var severity = 0
    while (packet <= max) {
        packet++

        val scanner = scanners[packet]
        if (scanner?.scanner == 0) {
            severity += packet * scanner.range
        }

        scanners.values.forEach { it.move() }
    }
    return severity
}

private fun findSafeDelay(scanners: Map<Int, Layer>): Int {
    var delay = 0
    do {
        delay++
        val wasCaught = scanners.any { (key, value) ->
            //    Top interval = range + (range - ends)
            //    0    1    2
            //    [ ]  [ ]  [ ]
            //    [ ]  [ ]  [ ]
            //    [ ]       [ ]
            //    [ ]       ( )
            //    ( )
            //    ( )
            val interval = value.range + (value.range - 2)
            (delay + key) % interval == 0
        }
    } while (wasCaught)
    return delay
}

private data class Layer(
    val range: Int,
    var scanner: Int = 0,
    var movingDown: Boolean = true,
) {
    fun move() {
        if (next() !in 0..<range) movingDown = !movingDown
        scanner = next()
    }

    private fun next() = scanner + if (movingDown) 1 else -1
}
