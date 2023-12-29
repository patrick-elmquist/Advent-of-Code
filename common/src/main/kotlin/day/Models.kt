package day

import kotlin.time.Duration

sealed interface Part {
    val n: Int
    val algorithm: (Input) -> Any?
    val config: Config
    data class PartOne(
        override val algorithm: (Input) -> Any?,
        override val config: Config
    ) : Part {
        override val n: Int = 1
    }

    data class PartTwo(
        override val algorithm: (Input) -> Any?,
        override val config: Config
    ) : Part {
        override val n: Int = 2
    }
}

data class Config(
    val expected: Any?,
    val tests: List<Test>,
    val ignore: Boolean,
    val breakAfterTest: Boolean,
)

data class Test(
    val input: Input,
    val expected: Any?
)

data class Answer(
    val output: Any?,
    val time: Duration
)
