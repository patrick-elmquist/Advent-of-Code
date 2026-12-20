import day.Solutions
import day.checks
import day.hasInput
import org.junit.jupiter.api.DynamicContainer.dynamicContainer
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.assertEquals

class Year2022Test {
    @TestFactory
    fun days() = (1..25).flatMap { n ->
        val challenge = event2022(n)
        // Days without an input are skipped, as declaring would scaffold files
        if (!challenge.hasInput()) return@flatMap emptyList()

        // Alternative solutions live in files named like Day03_2.kt, or in
        // a v2 package like day03/v2/Day03.kt
        val id = "%02d".format(n)
        val variants = listOf("day$id.Day${id}Kt" to "") +
            (2..9).map { "day$id.Day${id}_${it}Kt" to " ($it)" } +
            ("day$id.v2.Day${id}Kt" to " (v2)")
        variants.mapNotNull { [className, nameSuffix] ->
            val solution = Solutions.declare(challenge, className)
                ?: return@mapNotNull null

            val checks = try {
                solution.checks()
            } catch (e: Throwable) {
                println(className)
                throw IllegalStateException("Class:$className", e)
            }
            dynamicContainer(
                "Day %02d%s".format(n, nameSuffix),
                checks.map { check ->
                    dynamicTest(check.name) {
                        assertEquals(check.expected, check.actual())
                    }
                },
            )
        }
    }
}
