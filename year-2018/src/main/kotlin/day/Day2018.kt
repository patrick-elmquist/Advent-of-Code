package day

import day.implementation.ImplementationBlock

internal fun day(n: Int, impl: ImplementationBlock.() -> Unit) =
    solve(challenge = event2018(n), impl = impl)

private fun event2018(n: Int) =
    Challenge(day = DayOfEvent(n), year = Year(2018))
