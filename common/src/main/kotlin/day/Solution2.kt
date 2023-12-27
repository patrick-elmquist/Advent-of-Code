@file:Suppress("NOTHING_TO_INLINE")

package day

import kotlinx.coroutines.runBlocking
import kotlin.time.measureTimedValue
import util.Network

typealias Solver = (Input) -> Any?

// TODO should I combine these into one at some point
//      as they are sent together basically everywhere except
//      for in Day2023
@JvmInline
value class Year(val number: Int) {
    init {
        require(number.toString().length == 4)
    }
}

@JvmInline
value class DayOfMonth(val number: Int) {
    init {
        require(number in 1..25)
    }
}

data class Challenge(val year: Year, val day: DayOfMonth)

fun solution(challenge: Challenge, block: Solution.() -> Unit) =
    runBlocking {
        if (Network.fetchInputFileIfNeeded(challenge)) {
            Solution(challenge).apply(block).verifyAndRun()
        } else {
            println("Input file is not available")
        }
    }

private inline fun Solution.verifyAndRun() {
    val input = Input(challenge)

    println("[${challenge.year.number}] Day ${challenge.day.number}")
    println()
    val hasTests = parts.any { it.config.tests.isNotEmpty() }
    parts.forEachIndexed { i, (solution, config) ->
        val n = i + 1

        if (config.ignore) {
            println("[IGNORING] Part $n")
            return@forEachIndexed
        }

        val result = solution.evaluate(
            n = n,
            input = input,
            expected = config.expected,
            testOnly = config.breakAfterTest,
            tests = config.tests,
        )
        print("answer #$n: ")
        result
            .onSuccess {
                println("${it.output} (${it.time.inWholeMilliseconds}ms)")
            }
            .onFailure {
                println(it.message)
            }
        if (hasTests) println()
    }
}

private inline fun Solver.evaluate(
    n: Int,
    input: Input,
    expected: Any?,
    testOnly: Boolean,
    tests: List<Test>
): Result<Answer> {
    if (tests.isNotEmpty()) println("Verifying Part #$n")

    val testsPassed = tests.all {
        val testInput = it.input
        val result = runWithTimer(testInput)
        val testPassed = result.output == it.expected

        print("[${if (testPassed) "PASS" else "FAIL"}]")
        print(" Input: ${testInput.lines}")
        println()
        if (!testPassed) {
            println("Expected: ${it.expected}")
            println("Actual: ${result.output}")
        }

        testPassed
    }

    if (!testsPassed) {
        return failure("One or more tests failed.")
    }

    if (testOnly) {
        return failure("Break added")
    }

    return try {
        val result = runWithTimer(input)
        if (expected == null || result.output == expected) {
            success(result)
        } else {
            failure("FAIL Expected:$expected actual:${result.output}")
        }
    } catch (e: Throwable) {
        e.printStackTrace()
        failure(e)
    }
}

private inline fun Solver.runWithTimer(input: Input) =
    measureTimedValue { invoke(input) }
        .let { result -> Answer(result.value, result.duration) }

private inline fun success(answer: Answer) = Result.success(answer)
private inline fun failure(message: String) = Result.failure<Answer>(AssertionError(message))
private inline fun failure(throwable: Throwable) = Result.failure<Answer>(throwable)
