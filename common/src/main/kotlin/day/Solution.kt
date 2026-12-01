package day

import day.implementation.Implementation
import day.implementation.ImplementationBlock
import java.util.concurrent.ConcurrentHashMap

/**
 * A declared challenge. Declaring has no side effects besides registering
 * the solution, so it can be either run from `main` or verified by tests.
 */
class Solution internal constructor(
    val challenge: Challenge,
    val implementation: Implementation,
) {
    fun run() = solve(challenge, implementation)
    operator fun invoke() = run()
}

fun define(
    challenge: Challenge,
    impl: ImplementationBlock.() -> Unit,
): Solution =
    Solution(challenge, ImplementationBlock(challenge, impl))
        .also(Solutions::register)

object Solutions {
    private val registered = ConcurrentHashMap<Challenge, Solution>()

    internal fun register(solution: Solution) {
        registered[solution.challenge] = solution
    }

    operator fun get(challenge: Challenge): Solution? = registered[challenge]
}
