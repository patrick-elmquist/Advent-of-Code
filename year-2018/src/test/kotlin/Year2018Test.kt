import day.Solutions
import day.checks
import day.hasInput
import kotlin.test.assertEquals
import org.junit.jupiter.api.DynamicContainer.dynamicContainer
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory

class Year2018Test {
    @TestFactory
    fun days() = (1..25).mapNotNull { n ->
        val challenge = event2018(n)
        // Days without an input are skipped, as declaring would scaffold files
        if (!challenge.hasInput()) return@mapNotNull null
        val className = "day%02d.Day%02dKt".format(n, n)
        val solution = Solutions.declare(challenge, className)
            ?: return@mapNotNull null

        val checks = solution.checks()
        dynamicContainer(
            "Day %02d".format(n),
            checks.map { check ->
                dynamicTest(check.name) {
                    assertEquals(check.expected, check.actual())
                }
            },
        )
    }
}
