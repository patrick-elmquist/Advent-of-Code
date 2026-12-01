import day.Challenge
import day.DayOfEvent
import day.Year
import day.implementation.ImplementationBlock
import day.solve

internal fun day(n: Int, impl: ImplementationBlock.() -> Unit) =
    solve(
        challenge = Challenge(
            day = DayOfEvent(n),
            year = Year(2018),
        ),
        impl = impl
    )
