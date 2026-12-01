package day

import day.implementation.Day
import day.implementation.Implementation
import day.implementation.ImplementationBlock
import kotlin.Result.Companion.failure
import kotlin.Result.Companion.success
import kotlin.system.exitProcess
import kotlin.time.Duration
import kotlin.time.measureTimedValue
import kotlinx.coroutines.runBlocking
import util.Network

typealias Algorithm = (Input) -> Any?

fun solve(
    challenge: Challenge,
    day: Day,
) = solve(
    challenge = challenge,
    impl = day,
)

fun solve(
    challenge: Challenge,
    impl: ImplementationBlock.() -> Unit
) = solve(
    challenge = challenge,
    impl = ImplementationBlock(challenge, impl)
)

private fun solve(
    challenge: Challenge,
    impl: Implementation,
) = runBlocking {
    Network.fetchInputFile(challenge).fold(
        onSuccess = { file ->
            verifyAndRun(
                challenge = challenge,
                input = Input(file),
                impl = impl,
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
            n = i + 1,
            part = part,
            input = input
        )
        if (impl.hasTests && i == 0) out()
    }
}

private fun verifyAndRunPart(n: Int, part: Part, input: Input) {
    val (algorithm, config) = part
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
            onFailure = ::printExceptionAndSinkShip,
        )
    }

    fun printAnswer(message: String) = out("Answer #$n: $message")

    when {
        testResults.any { it == TestResult.Fail } ->
            printAnswer("One or more tests failed.")

        config.breakAfterTest ->
            printAnswer("Break after test.")

        else ->
            algorithm.runTimedWithInput(input).fold(
                onSuccess = { (output, time) ->
                    val message = when (val expected = config.expected) {
                        null -> "$output ($time)"
                        output -> "[PASS] $output ($time)"
                        else -> "[FAIL] Expected: $expected but got $output"
                    }
                    printAnswer(message)
                },
                onFailure = ::printExceptionAndSinkShip,
            )
    }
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

private fun printExceptionAndSinkShip(throwable: Throwable) {
    out("[FAIL] Fatal error: ${throwable.message}")
    throwable.printStackTrace()
    exitProcess(1)
}

private fun printTestPass(test: Test, answer: Answer) {
    out("[PASS] (${answer.time}) Input: ${test.input.lines})")
}

private fun printTestFail(test: Test, answer: Answer) {
    out("[${Emoji.FAIL} FAIL] Input:${test.input.lines}")
    out("  Expected: ${test.expected}")
    out("    Actual: ${answer.output}")
}

private fun out(message: String = "") = println(message)

private data class Answer(
    val output: Any?,
    val time: Duration
)

private object Emoji {
    const val STAR = "⭐️"
    const val UNKNOWN = "❔"
    const val DID_NOT_RUN = "🚫"
    const val FAIL = "❌"
}
