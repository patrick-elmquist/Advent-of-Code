package day

import kotlin.Result.Companion.failure
import kotlin.Result.Companion.success
import kotlin.system.exitProcess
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

private sealed class VerificationResult {
    data object Success : VerificationResult()
    data object Failure : VerificationResult()
//    data class Fatal(val throwable: Throwable) : VerificationResult()
}

private fun verifyAndRun(
    challenge: Challenge,
    input: Input,
    impl: Implementation,
) {
    printEventHeader(challenge)

    impl.parts.forEachIndexed { i, part ->
        val n = i + 1

        if (impl.hasTests && n == 2) {
            out()
        }

        val config = part.config
        if (config.ignore) {
            out("[IGNORED] Part $n")
            out()
            return@forEachIndexed
        }

        val results = config.tests.map { test ->
            run(part.algorithm, test.input).fold(
                onSuccess = { answer ->
                    if (answer.output == test.expected) {
                        out("[TEST PASS] (${answer.time}) Input: ${test.input.lines})")
                        VerificationResult.Success
                    } else {
                        printFailure(test.input, test.expected, answer.output)
                        VerificationResult.Failure
                    }
                },
                onFailure = { throwable ->
                    printFatal(throwable)
                    exitProcess(1)
                },
            )
        }

        if (results.any { it is VerificationResult.Failure }) {
            out("Answer #$n: One or more tests failed.")
            return@forEachIndexed
        }

        if (config.breakAfterTest) {
            out("Answer #$n: Break after test.")
            return@forEachIndexed
        }

        run(part.algorithm, input).fold(
            onSuccess = { answer ->
                if (answer.output == part.config.expected) {
                    out("Answer #$n: ${answer.output} (${answer.time})")
                } else {
                    out("Answer #$n: [FAIL] Expected: ${part.config.expected} but got ${answer.output}")
                }
            },
            onFailure = { throwable ->
                printFatal(throwable)
                exitProcess(1)
            },
        )
    }
}
private fun run(algorithm: (Input) -> Any?, input: Input): Result<Answer> {
    return try {
        val answer = measureTimedValue { algorithm.invoke(input) }
            .let { result -> Answer(result.value, result.duration) }
        success(answer)
    } catch (e: Throwable) {
        failure(e)
    }
}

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

private fun printFatal(throwable: Throwable) {
    out("[FAIL] Fatal error: ${throwable.message}")
    throwable.printStackTrace()
}

private fun printFailure(input: Input, expected: Any?, actual: Any?) {
    out("[TEST FAIL] $input")
    out("  Expected: $expected")
    out("    Actual: $actual")
}

private fun out(message: String = "") = println(message)