package day.implementation

import day.Algorithm
import day.Challenge
import day.Config
import day.Input
import day.Part
import day.Test

class ImplementationBlock(
    private val challenge: Challenge,
    block: ImplementationBlock.() -> Unit,
 ) : Implementation {
    private lateinit var algorithm1: Algorithm
    private var config1: Config? = null

    private lateinit var algorithm2: Algorithm
    private var config2: Config? = null
    private var lastPart = 0

    override val parts: List<Part>
        get() = listOfNotNull(
            Part(algorithm1, config1 ?: Config()),
            if (::algorithm2.isInitialized) {
                Part(algorithm2, config2 ?: Config())
            } else {
                null
            },
        )

    override val hasTests: Boolean
        get() = parts.any { it.config.tests.isNotEmpty() }

    init {
        block(this)
    }

    fun part1(block: (Input) -> Any?) {
        algorithm1 = block
        lastPart = 1
    }

    fun part2(block: (Input) -> Any?) {
        require(::algorithm1.isInitialized)
        algorithm2 = block
        lastPart = 2
    }

    fun verify(block: ConfigBuilder.() -> Unit) {
        val config = ConfigBuilder(challenge).apply(block).build()
        when (lastPart) {
            1 -> {
                require(config1 == null)
                config1 = config
            }
            2 -> {
                require(config2 == null)
                config2 = config
            }
            else -> error("verify must follow part1 or part2")
        }
    }
}

@Suppress("unused")
class ConfigBuilder(private val challenge: Challenge) {
    val run: TestBuilder get() = TestBuilder()
    val expect: ConfigBuilder get() = this

    var ignore: Boolean = false
    var ignoreTests: Boolean = false
    var breakAfterTest: Boolean = false

    /** Still runs from main, but is excluded from the JUnit checks. */
    var skipInJunit: Boolean = false
    private var expectedResult: Any? = null

    private val tests = mutableListOf<Test>()

    infix fun ConfigBuilder.result(result: Any?) =
        apply { expectedResult = result }

    infix fun TestBuilder.test(test: Int): TestBuilder =
        apply { input = Input(challenge, test = test) }

    infix fun TestBuilder.test(lines: List<String>): TestBuilder =
        apply { input = Input(lines) }

    infix fun TestBuilder.expect(expected: Any?) {
        tests += apply { expect = expected }.build()
    }

    class TestBuilder {
        var input: Input? = null
        var expect: Any? = null
        fun build() = Test(requireNotNull(input), expect)
    }

    fun build() = Config(
        expected = expectedResult,
        tests = tests.toList(),
        ignore = ignore,
        ignoreTests = ignoreTests,
        breakAfterTest = breakAfterTest,
        slow = skipInJunit,
    )
}
