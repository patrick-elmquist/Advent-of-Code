package day

internal fun day(n: Int, impl: Implementation.() -> Unit) =
    solve(
        challenge = Challenge(
            day = DayOfEvent(n),
            year = Year(2023)
        ),
        impl = impl,
    )