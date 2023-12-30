package day01

import day.Challenge
import day.DayOfEvent
import day.Input
import day.Year
import kotlin.test.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.MethodOrderer
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.TestMethodOrder

@DisplayName("Day 1")
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class DayOfEvent01Test {
    val day = Day01()

    @Nested
    @DisplayName("Part 1")
    inner class Part1 {
        @Test
        fun `Example 1`() {
            testPart(day::solvePart1, test = 1, expect = 142)
        }

        @Test
        fun `Real input`() {
            runPart(day::solvePart1, expect = 55_834)
        }
    }

    @Nested
    @DisplayName("Part 2")
    inner class Part2 {
        @Test
        fun `Example 2`() {
            testPart(day::solvePart2, test = 2, expect = 281)
        }

        @Test
        fun `Real input`() {
            runPart(day::solvePart2, expect = 53_221)
        }
    }
}

private fun testPart(part: (Input) -> Any?, test: Int, expect: Any?) {
    val input = test(test)
    assertEquals(expect, part(input), "Input failed: ${input.lines}")
}

private fun runPart(part: (Input) -> Any?, expect: Any?) {
    val input = actual()
    assertEquals(expect, part(input), "Input failed: ${input.lines}")
}

private val challenge = Challenge(Year(2023), DayOfEvent(1))
private fun test(n: Int): Input = Input(challenge, test = n, root = "../")
private fun actual() = Input(challenge, root = "../")
