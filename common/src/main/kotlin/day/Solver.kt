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

private fun verifyAndRun(
    challenge: Challenge,
    input: Input,
    impl: Implementation,
) {
    printEventHeader(challenge)

    impl.parts.forEachIndexed { i, part ->
        val n = i + 1

        val config = part.config
        if (config.ignore) {
            println("[IGNORED] Part $n")
            println()
            return@forEachIndexed
        }

        val verificationResult = if (config.tests.isNotEmpty()) {
            println("Verifying Part #$n")
            val result = verify(part = part, tests = config.tests)

            if (config.breakAfterTest) {
                failure("Break after test")
            } else {
                result
            }
        } else {
            success(true)
        }

        verificationResult
            .mapCatching { runWithInput(part.algorithm, input, config.expected).getOrThrow() }
            .fold(
                onSuccess = { answer -> "${answer.output} (${answer.time})" },
                onFailure = { throwable -> throwable.message }
            ).let { message -> println("answer #$n: $message") }

        if (impl.hasTests && i == 0) println()
    }
}
private fun verify(
    part: Part,
    tests: List<Test>,
): Result<Part> {
    val allTestPassed = tests.all { test ->
        runWithInput(part.algorithm, test.input, test.expected)
            .fold(
                onSuccess = { result ->
                    val testPassed = result.output == test.expected
                    print("[${if (testPassed) "PASS ${result.time}" else "FAIL"}]")
                    print(" Input: ${test.input.lines}")
                    println()
                    if (!testPassed) {
                        println("Expected: ${test.expected}")
                        println("Actual: ${result.output}")
                    }
                    result.output == test.expected
                },
                onFailure = {
                    println(it.message)
                    false
                },
            )
    }

    return when {
        !allTestPassed -> failure("One or more tests failed.")
        else -> success(part)
    }
}

private fun runWithInput(solver: Solver, input: Input, expected: Any?): Result<Answer> = try {
    val result = solver.runWithTimer(input)
    if (expected == null || result.output == expected) {
        success(result)
    } else {
        failure("FAIL Expected:$expected actual:${result.output}")
    }
} catch (e: Throwable) {
    e.printStackTrace(System.out)
    failure(e)
}

private fun Solver.runWithTimer(input: Input) =
    measureTimedValue { invoke(input) }
        .let { result -> Answer(result.value, result.duration) }

private fun <T> failure(message: String) =
    failure<T>(AssertionError(message))

private fun printEventHeader(challenge: Challenge) {
    val date = "${challenge.year} Day ${challenge.day}"
    val line = date.map { '-' }.joinToString("")
    println(
        """
            /-$line-+
            | $date |
            +-$line-/
        """.trimIndent()
    )
}

