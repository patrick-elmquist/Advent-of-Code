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
    @Nested
    @DisplayName("Part 1")
    inner class Part1 {
        @Test
        fun `Example 1`() {
            val input = test(1)
            val day = Day01(input)
            assertEquals(
                142,
                day.solvePart1(),
                "Input failed: ${input.lines}"
                )
        }

        @Test
        fun `Real input`() {
            val day = Day01(actual())
            assertEquals(55_834, day.solvePart1())
        }
    }

    @Nested
    @DisplayName("Part 2")
    inner class Part2 {
        @Test
        fun `Example 2`() {
            val day = Day01(test(2))
            assertEquals(281, day.solvePart2())
        }

        @Test
        fun `Real input`() {
            val day = Day01(actual())
            assertEquals(53_221, day.solvePart2())
        }
    }
}

private val challenge = Challenge(Year(2023), DayOfEvent(1))
private fun test(n: Int): Input = Input(challenge, test = n, root = "../")
private fun actual() = Input(challenge, root = "../")
