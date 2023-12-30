package day.implementation

import day.Input
import day.Part

interface Day : Implementation {
    val n: Int
    fun solvePart1(input: Input): Any?
    fun solvePart2(input: Input): Any?

    override val parts: List<Part>
        get() = listOf(Part(::solvePart1), Part(::solvePart2))

    override val hasTests: Boolean
        get() = false
}
