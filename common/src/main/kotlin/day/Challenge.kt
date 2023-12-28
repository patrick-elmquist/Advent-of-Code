package day

data class Challenge(val year: Year, val day: DayOfEvent)

@JvmInline
value class Year(val number: Int) {
    init {
        require(number.toString().length == 4)
    }
}

@JvmInline
value class DayOfEvent(val number: Int) {
    init {
        require(number in 1..25)
    }
}