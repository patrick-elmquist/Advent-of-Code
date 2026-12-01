import day.Challenge
import day.DayOfEvent
import day.Solution
import day.Year
import day.define
import day.implementation.ImplementationBlock

internal fun day(n: Int, impl: ImplementationBlock.() -> Unit): Solution =
    define(challenge = event2026(n), impl = impl)

internal fun event2026(n: Int) =
    Challenge(day = DayOfEvent(n), year = Year(2026))
