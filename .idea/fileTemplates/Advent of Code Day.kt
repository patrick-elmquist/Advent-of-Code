#set($year = ${AOC_YEAR})
package day#if(${N} < 10)0${N}#else${N}#end

import day.day

// answer #1:
// answer #2:

fun main() {
    day(n = ${N}) {
        part1 { input ->

        }
        verify {
            expect result null
            run test 1 expect Unit
        }

        part2 { input ->

        }
        verify {
            expect result null
            run test 1 expect Unit
        }
    }
}