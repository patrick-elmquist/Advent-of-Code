import day.Challenge
import day.DayOfEvent
import day.Year
import day.implementation.ImplementationBlock
import day.solve

internal fun day(n: Int, impl: ImplementationBlock.() -> Unit) =
    solve(challenge = event2026(n), impl = impl)

private fun event2026(n: Int) =
    Challenge(day = DayOfEvent(n), year = Year(2026))
