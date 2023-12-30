package day

import day.implementation.Day
import day.implementation.ImplementationBlock

internal fun day(n: Int, impl: ImplementationBlock.() -> Unit) =
    solve(challenge = event2023(n), impl = impl)

internal fun day(n: Int, day: Day) =
    solve(challenge = event2023(n), day = day)

private fun event2023(n: Int) =
    Challenge(day = DayOfEvent(n), year = Year(2023))
