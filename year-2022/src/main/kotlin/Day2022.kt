import day.Challenge
import day.DayOfEvent
import day.Year
import day.define
import day.implementation.ImplementationBlock

internal fun day(n: Int, impl: ImplementationBlock.() -> Unit) =
    define(challenge = event2022(n), impl = impl).run()

internal fun event2022(n: Int) =
    Challenge(day = DayOfEvent(n), year = Year(2022))
