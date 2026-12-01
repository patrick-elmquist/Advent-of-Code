import day.Solutions
import day.checks
import day.hasInput
import kotlin.test.assertEquals
import org.junit.jupiter.api.DynamicContainer.dynamicContainer
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory

class Year2026Test {
    @TestFactory
    fun days() = (1..25).mapNotNull { n ->
        val challenge = event2026(n)
        // Loading the class declares the day, which registers it. Days
        // without an input are skipped, as loading would scaffold files.
        if (!challenge.hasInput()) return@mapNotNull null
        val className = "day%02d.Day%02dKt".format(n, n)
        runCatching { Class.forName(className) }.getOrNull()
            ?: return@mapNotNull null

        val checks = Solutions[challenge]?.checks().orEmpty()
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
