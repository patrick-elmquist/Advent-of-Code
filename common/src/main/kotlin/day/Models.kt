package day

data class Part(
    val algorithm: (Input) -> Any?,
    val config: Config = Config(),
)

data class Config(
    val expected: Any? = null,
    val tests: List<Test> = emptyList(),
    val ignore: Boolean = false,
    val ignoreTests: Boolean = false,
    val breakAfterTest: Boolean = false,
    val slow: Boolean = false,
)

data class Test(
    val input: Input,
    val expected: Any?
)
