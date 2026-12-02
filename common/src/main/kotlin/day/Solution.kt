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
    fun run() {
        if (!Solutions.isDeclareOnly) solve(challenge, implementation)
    }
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

    private val declareOnly = ThreadLocal.withInitial { false }

    internal val isDeclareOnly: Boolean get() = declareOnly.get()

    /**
     * Declares the challenge by loading [className] and invoking its `main`,
     * with [Solution.run] turned into a no-op. Also covers days that
     * declare their solution as a top-level property.
     */
    fun declare(challenge: Challenge, className: String): Solution? {
        // Variants of a day share a challenge, so drop any previous one
        registered.remove(challenge)
        declareOnly.set(true)
        try {
            val type = runCatching { Class.forName(className) }.getOrNull()
                ?: return null
            runCatching { type.getMethod("main") }.getOrNull()?.invoke(null)
        } finally {
            declareOnly.set(false)
        }
        return get(challenge)
    }
}
