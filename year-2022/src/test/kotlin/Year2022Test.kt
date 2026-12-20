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

        // Alternative solutions live in files named like Day03_2.kt, and
        // earlier versions of a day in a v1 package like v1/day03/Day03.kt
        val id = "%02d".format(n)
        val suffixes = listOf("" to "") + (2..9).map { "_$it" to " ($it)" }
        val variants = listOf("" to "", "v1." to " (v1)")
            .flatMap { [prefix, pkgLabel] ->
                suffixes.map { [suffix, label] ->
                    "${prefix}day$id.Day${id}${suffix}Kt" to label + pkgLabel
                }
            }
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
