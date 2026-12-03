package day

import day.util.Files

class Check(val name: String, val expected: Any?, val actual: () -> Any?)

/**
 * The checks for a solution, to be asserted by a test runner.
 *
 * A part counts as done once it declares `expect result <answer>`; only
 * those parts are checked, both against their example tests and the real
 * input. Parts marked as ignored or slow are skipped, and parts with ignored
 * tests only check the real input.
 */
fun Solution.checks(): List<Check> =
    implementation.parts.flatMapIndexed { index, (algorithm, config) ->
        val part = index + 1
        val answer = config.expected
        if (config.ignore || config.slow || answer == null) return@flatMapIndexed emptyList()

        val tests = if (config.ignoreTests) emptyList() else config.tests
        val examples = tests.mapIndexed { i, test ->
            Check("part $part example ${i + 1}", test.expected) {
                algorithm(test.input)
            }
        }
        examples + Check("part $part answer", answer) {
            algorithm(Input(challenge))
        }
    }

fun Challenge.hasInput(): Boolean = Files.isNonEmpty(Files.inputFile(this))
