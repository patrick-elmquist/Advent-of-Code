package day07

import day.Input
import day
import java.util.PriorityQueue

// answer #1: BKCJMSDVGHQRXFYZOAULPIEWTN
// answer #2: 1040

fun main() {
    day(n = 7) {
        part1 { input ->
            val [unlocks, blocked] = buildDependencies(input)

            val start = findStart(blocked)
            val queue = PriorityQueue(Char::compareTo)
            queue += start
            blocked -= start

            buildString {
                while (queue.isNotEmpty()) {
                    val current = queue.poll()
                    append(current)

                    unlocks[current]?.forEach { next ->
                        blocked.getValue(next) -= current
                    }

                    val unblocked = blocked.filterValues { it.isEmpty() }.keys
                    blocked -= unblocked
                    queue += unblocked
                }
            }
        }
        verify {
            expect result "BKCJMSDVGHQRXFYZOAULPIEWTN"
            run test 1 expect "CABDFE"
        }

        part2 { input ->
            val extra = if (input.isTest) 0 else 60
            val workerCount = if (input.isTest) 2 else 4

            val [unlocks, blocked] = buildDependencies(input)
            val start = findStart(blocked)

            val queue = PriorityQueue(Char::compareTo)
            queue += start
            blocked -= start

            val workers = Array(workerCount) { Worker(extra) }
            var time = -1
            while (queue.isNotEmpty() || workers.any { it.isBusy }) {
                workers
                    .filter(Worker::isBusy)
                    .forEach { worker ->
                        val output = worker.tick()
                        if (output != null) {
                            unlocks[output]?.forEach { next ->
                                blocked.getValue(next) -= output
                            }
                        }
                    }

                val unblocked = blocked.filterValues { it.isEmpty() }.keys
                blocked -= unblocked
                queue += unblocked

                workers
                    .filterNot(Worker::isBusy)
                    .forEach {
                        if (queue.isNotEmpty()) {
                            it.doWork(queue.poll())
                        }
                    }

                time++
            }

            time
        }
        verify {
            expect result 1040
            run test 1 expect 15
        }
    }
}

private fun findStart(needs: MutableMap<Char, MutableSet<Char>>): Char =
    needs
        .filter { it.value.isEmpty() }
        .keys
        .minOf { it }

private fun buildDependencies(input: Input): Pair<MutableMap<Char, MutableSet<Char>>, MutableMap<Char, MutableSet<Char>>> {
    val unlocks = mutableMapOf<Char, MutableSet<Char>>()
    val needs = mutableMapOf<Char, MutableSet<Char>>()
    input.lines.forEach { line ->
        val [a, b] = line.split(" ").let { it[1].first() to it[7].first() }
        needs.getOrPut(b) { mutableSetOf() } += a
        needs.getOrPut(a) { mutableSetOf() }
        unlocks.getOrPut(a) { mutableSetOf() } += b
        unlocks.getOrPut(b) { mutableSetOf() }
    }
    return Pair(unlocks, needs)
}

private class Worker(val extra: Int) {
    var work: Char? = null
    var duration: Int = 0
    var done: Int = 0
    val isBusy: Boolean get() = work != null

    fun doWork(name: Char) {
        work = name
        duration = 0
        done = extra + (name - 'A') + 1
    }

    fun tick(): Char? {
        duration++
        return if (duration == done) {
            duration = 0
            done = 0
            work!!.also { work = null }
        } else {
            null
        }
    }
}
