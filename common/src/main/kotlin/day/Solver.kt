package day

import kotlin.Result.Companion.failure
import kotlin.Result.Companion.success
import kotlin.system.exitProcess
import kotlin.time.measureTimedValue
import kotlinx.coroutines.runBlocking
import util.Network

typealias Algorithm = (Input) -> Any?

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
        verifyAndRunPart(
            part = part,
            input = input
        )
        if (impl.hasTests && i == 0) newline()
    }
}

private fun verifyAndRunPart(part: Part, input: Input) {
    val n = part.n
    val config = part.config
    val algorithm = part.algorithm

    if (config.ignore) {
        return out("[IGNORE] Part $n\n")
    }

    val testResults = config.tests.map { test ->
        algorithm.runTimedWithInput(test.input).fold(
            onSuccess = { answer ->
                if (answer.output == test.expected) {
                    printTestPass(test, answer)
                    TestResult.Pass
                } else {
                    printTestFail(test, answer)
                    TestResult.Fail
                }
            },
            onFailure = ::logExceptionAndSinkShip,
        )
    }

    if (testResults.any { it == TestResult.Fail }) {
        return printAnswer(n) { "One or more tests failed." }
    }

    if (config.breakAfterTest) {
        return printAnswer(n) { "Break after test." }
    }

    algorithm.runTimedWithInput(input).fold(
        onSuccess = { (output, time) ->
            if (output == config.expected) {
                printAnswer(n) { "$output ($time)" }
            } else {
                printAnswer(n) { "[FAIL] Expected: ${config.expected} but got $output" }
            }
        },
        onFailure = ::logExceptionAndSinkShip,
    )
}

private fun Algorithm.runTimedWithInput(input: Input): Result<Answer> =
    try {
        val (result, duration) = measureTimedValue { invoke(input) }
        success(Answer(result, duration))
    } catch (e: Throwable) {
        failure(e)
    }

private enum class TestResult { Pass, Fail }

private fun printEventHeader(challenge: Challenge) {
    val date = "${challenge.year} Day ${challenge.day}"
    val line = date.map { '-' }.joinToString("")
    out(
        """
            /-$line-+
            | $date |
            +-$line-/
            
        """.trimIndent()
    )
}

private fun logExceptionAndSinkShip(throwable: Throwable) {
    out("[FAIL] Fatal error: ${throwable.message}")
    throwable.printStackTrace()
    exitProcess(1)
}

private fun printAnswer(n: Int, message: () -> String) {
    out("Answer #$n: ${message()}")
}

private fun printTestPass(test: Test, answer: Answer) {
    out("[TEST PASS] (${answer.time}) Input: ${test.input.lines})")
}

private fun printTestFail(test: Test, answer: Answer) {
    out("[TEST FAIL] ${test.input}")
    out("  Expected: ${test.expected}")
    out("    Actual: ${answer.output}")
}

private fun out(message: String) = println(message)

private fun newline() = println()