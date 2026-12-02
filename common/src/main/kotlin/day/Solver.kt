package day

import day.implementation.Day
import day.implementation.Implementation
import day.implementation.ImplementationBlock
import day.util.Network
import kotlinx.coroutines.runBlocking
import kotlin.Result.Companion.failure
import kotlin.Result.Companion.success
import kotlin.system.exitProcess
import kotlin.time.Duration
import kotlin.time.measureTimedValue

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

internal fun solve(
    challenge: Challenge,
    impl: Implementation,
) = runBlocking {
    printEventHeader(challenge)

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
    val emojis = StringBuilder()
    impl.parts.forEachIndexed { i, part ->
        emojis.append(
            verifyAndRunPart(
                n = i + 1,
                part = part,
                input = input
            )
        )
        if (impl.hasTests) out()
    }
    out(emojis.toString())
}

private fun verifyAndRunPart(n: Int, part: Part, input: Input): String {
    val (algorithm, config) = part
    if (config.ignore) {
        out("[IGNORING] Part $n")
        return Emoji.DID_NOT_RUN
    }

    val tests = if (config.ignoreTests) {
        out("[DISABLED] Verifying Part #$n")
        emptyList()
    } else {
        config.tests
    }
    if (tests.isNotEmpty()) out("Verifying Part #$n")
    val testResults = tests.map { test ->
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

    fun printAnswer(message: String) = out("answer #$n: $message")

    return when {
        testResults.any { it == TestResult.Fail } -> {
            printAnswer("One or more tests failed.")
            Emoji.FAIL
        }

        config.breakAfterTest -> {
            printAnswer("Break added")
            Emoji.DID_NOT_RUN
        }

        else -> algorithm.runTimedWithInput(input).fold(
            onSuccess = { (output, time) ->
                when (val expected = config.expected) {
                    null -> {
                        printAnswer("$output (${time.toMillisString()})")
                        Emoji.UNKNOWN
                    }

                    output -> {
                        printAnswer("$output (${time.toMillisString()})")
                        Emoji.STAR
                    }

                    else -> {
                        printAnswer(
                            "${Emoji.FAIL} FAIL Expected:$expected actual:$output"
                        )
                        Emoji.FAIL
                    }
                }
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

private fun printExceptionAndSinkShip(throwable: Throwable): Nothing {
    out("[FAIL] Fatal error: ${throwable.message}")
    throwable.printStackTrace()
    exitProcess(1)
}

private fun printTestPass(test: Test, answer: Answer) {
    out("[PASS ${answer.time.toMillisString()}] Input: ${test.input.lines}")
}

private fun printTestFail(test: Test, answer: Answer) {
    out("[${Emoji.FAIL} FAIL] Input: ${test.input.lines}")
    out("Expected: ${test.expected}")
    out("Actual: ${answer.output}")
}

private fun Duration.toMillisString() =
    "${inWholeMilliseconds}ms ${inWholeMicroseconds - inWholeMilliseconds * 1000}µs"

private object Emoji {
    const val STAR = "⭐️"
    const val UNKNOWN = "❔"
    const val DID_NOT_RUN = "🚫"
    const val FAIL = "❌"
}

private fun out(message: String = "") = println(message)

private data class Answer(
    val output: Any?,
    val time: Duration
)
