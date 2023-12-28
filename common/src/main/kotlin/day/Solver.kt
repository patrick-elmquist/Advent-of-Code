@file:Suppress("NOTHING_TO_INLINE")

package day

import kotlin.Result.Companion.failure
import kotlin.Result.Companion.success
import kotlin.time.measureTimedValue
import kotlinx.coroutines.runBlocking
import util.Network

typealias Solver = (Input) -> Any?

fun solve(
    challenge: Challenge,
    impl: Implementation.() -> Unit
) = runBlocking {
    Network.fetchInputFile(challenge).fold(
        onSuccess = { file ->
            verifyAndRun(
                challenge = challenge,
                input = Input(file),
                impl = Implementation(challenge).apply(impl),
            )
        },
        onFailure = {
            error(it.message ?: "Unknown error")
        }
    )
}

private inline fun verifyAndRun(
    challenge: Challenge,
    input: Input,
    impl: Implementation,
) {
    println("[${challenge.year.number}] Day ${challenge.day.number}")
    println()
    val parts = impl.parts
    val hasTests = parts.any { it.config.tests.isNotEmpty() }
    parts.forEachIndexed { i, (solution, config) ->
        val n = i + 1

        if (config.ignore) {
            println("[IGNORING] Part $n")
            return@forEachIndexed
        }

        val result = evaluate(
            solution,
            n = n,
            input = input,
            expected = config.expected,
            testOnly = config.breakAfterTest,
            tests = config.tests,
        )
        print("answer #$n: ")
        result.fold(
            onSuccess = {
                println("${it.output} (${it.time.inWholeMilliseconds}ms)")
            },
            onFailure = {
                println(it.message)
            }
        )
        if (hasTests) println()
    }
}

private inline fun evaluate(
    noinline solver: Solver,
    n: Int,
    input: Input,
    expected: Any?,
    testOnly: Boolean,
    tests: List<Test>
): Result<Answer> {
    if (tests.isNotEmpty()) println("Verifying Part #$n")

    val allTestPassed = tests.all {
        val testInput = it.input
        val result = solver.runWithTimer(testInput)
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

    return when {
        !allTestPassed -> failure("One or more tests failed.")
        testOnly -> failure("Break added")
        else -> try {
            val result = solver.runWithTimer(input)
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
}

private inline fun Solver.runWithTimer(input: Input) =
    measureTimedValue { invoke(input) }
        .let { result -> Answer(result.value, result.duration) }

private inline fun failure(message: String) =
    failure<Answer>(AssertionError(message))
