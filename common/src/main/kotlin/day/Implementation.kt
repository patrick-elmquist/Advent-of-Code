package day

import day.Part.PartOne
import day.Part.PartTwo

class Implementation(
    private val challenge: Challenge,
) {
    private lateinit var algorithm1: Algorithm
    private lateinit var config1: Config

    private lateinit var algorithm2: Algorithm
    private lateinit var config2: Config

    val parts: List<Part>
        get() = listOf(PartOne(algorithm1, config1), PartTwo(algorithm2, config2))

    val hasTests: Boolean
        get() = config1.tests.isNotEmpty() || config2.tests.isNotEmpty()

    fun solvePart1(block: (Input) -> Any?) {
        algorithm1 = block
    }

    fun solvePart2(block: (Input) -> Any?) {
        algorithm2 = block
    }

    fun verify(block: ConfigBuilder.() -> Unit) {
        val builder = ConfigBuilder(challenge).apply(block)
        require(::algorithm1.isInitialized)
        if (::config1.isInitialized) {
            require(::algorithm2.isInitialized && !::config2.isInitialized)
            config2 = builder.build()
        } else {
            config1 = builder.build()
        }
    }
}

@Suppress("unused")
class ConfigBuilder(private val challenge: Challenge) {
    val run: TestBuilder get() = TestBuilder()
    val expect: ConfigBuilder get() = this

    var ignore: Boolean = false
    var breakAfterTest: Boolean = false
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
        breakAfterTest = breakAfterTest
    )
}
