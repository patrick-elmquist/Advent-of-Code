package util

import strikt.api.expectThat
import strikt.assertions.containsExactly
import strikt.assertions.isEmpty
import strikt.assertions.isEqualTo
import strikt.assertions.isFalse
import strikt.assertions.isTrue
import kotlin.test.Test

class Z3Test {
    @Test
    fun `inequalities and evalLong`() {
        z3 {
            val x = int("x")
            solve(listOf(x gt 4L, x lt 6L))

            expectThat(evalLong(x)).isEqualTo(5L)
        }
    }

    @Test
    fun `minimize finds smallest feasible value`() {
        z3 {
            val a = int("a")
            val b = int("b")
            val constraints = listOf(a ge 0L, b ge 0L, (a + b) ge 10L)

            expectThat(minimize(constraints, 3L * a + 2L * b)).isEqualTo(20L)
            expectThat(evalLong(b)).isEqualTo(10L)
        }
    }

    @Test
    fun `maximize finds largest feasible value`() {
        z3 {
            val a = int("a")
            val constraints = listOf(a ge 0L, a le 7L)

            expectThat(maximize(constraints, a)).isEqualTo(7L)
        }
    }

    @Test
    fun `logic operators`() {
        z3 {
            val x = int("x")
            solve(listOf(((x eq 1L) or (x eq 2L)) and !(x eq 1L) and ((x gt 0L) implies (x lt 3L))))

            expectThat(evalLong(x)).isEqualTo(2L)
        }
    }

    @Test
    fun `distinct forces different values`() {
        z3 {
            val a = int("a")
            val b = int("b")
            solve(listOf(a ge 1L, a le 2L, b ge 1L, b le 2L, distinct(a, b), a eq 1L))

            expectThat(evalLong(b)).isEqualTo(2L)
        }
    }

    @Test
    fun `unsatCore returns conflicting constraints`() {
        z3 {
            val x = int("x")
            val constraints = listOf(x gt 10L, x ge 0L, x lt 5L)

            expectThat(unsatCore(constraints)).containsExactly(0, 2)
            expectThat(unsatCore(constraints.drop(1))).isEmpty()
        }
    }

    @Test
    fun `hasAnotherSolution detects uniqueness`() {
        z3 {
            val x = int("x")
            val y = int("y")

            val unique = listOf(x eq 3L, y eq (x + 1L))
            solve(unique)
            expectThat(hasAnotherSolution(unique, listOf(x, y))).isFalse()

            val underdetermined = listOf(x eq 3L, y gt x)
            solve(underdetermined)
            expectThat(hasAnotherSolution(underdetermined, listOf(x, y))).isTrue()
        }
    }
}
