package day23

import day

// answer #1: 3025
// answer #2: 915

fun main() = day(n = 23) {
    part1 {
        program(a = 0)
    }
    verify {
        expect result 3025
    }

    part2 {
        // - c = 122700 is constant
        // - b start at 105700 and increment by 17 until b == c
        //   and the program is done.
        // - each outer loop checks if there is a 'e' and 'd' in
        //   `2..b` where `d * e == b` and if so `h` is increased
        //   by 1 that cycle.
        // - we can find `h` by looking through all values of `b`
        //   and check if it's possible to factor it in two.
        (105700..122700)
            .step(17)
            .count { b -> factor(b) }
    }
    verify {
        // not -1
        expect result 915
    }
}

private fun program(a: Int): Int {
    var b = 57
    var c = b
    var d = 0
    var e = 0
    var f = 0
    var h = 0

    if (a != 0) {
        b *= 100
        b += 100_000
        c = b
        c += 17_000
    }

    var mul = 0
    while (true) {
        f = 1
        d = 2

        do {
            e = 2

            do {
                mul++
                if (d * e == b) f = 0
                e += 1
            } while (e != b)

            d += 1
        } while (d != b)

        if (f == 0) h += 1
        if (b == c) return mul
        b += 17
    }
}

private fun factor(n: Int): Boolean {
    if (n < 4) return false
    if (n % 2 == 0) return true
    var i = 3
    while (i <= n / i) {
        if (n % i == 0) return true
        i += 2
    }
    return false
}
