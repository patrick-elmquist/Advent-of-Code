package day

fun day2023(
    n: Int,
    block: Solution.() -> Unit,
) = solution(
    challenge = Challenge(
        day = DayOfMonth(number = n),
        year = Year(number = 2023)
    ),
    block = block,
)
