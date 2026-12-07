package z3

import strikt.api.expectThat
import strikt.assertions.containsExactly
import strikt.assertions.isEmpty
import strikt.assertions.isEqualTo
import strikt.assertions.isFalse
import strikt.assertions.isNull
import strikt.assertions.isTrue
import kotlin.test.Test
import kotlin.test.assertFailsWith

class Z3Test {
    @Test
    fun `inequalities and evalLong`() {
        z3 {
            val x = int("x")
            val model = solve(listOf(x gt 4L, x lt 6L))

            expectThat(model.evalLong(x)).isEqualTo(5L)
        }
    }

    @Test
    fun `minimize finds smallest feasible value`() {
        z3 {
            val a = int("a")
            val b = int("b")
            val objective = 3L * a + 2L * b
            val model = minimize(listOf(a ge 0L, b ge 0L, (a + b) ge 10L), objective)

            expectThat(model.evalLong(objective)).isEqualTo(20L)
            expectThat(model.evalLong(b)).isEqualTo(10L)
        }
    }

    @Test
    fun `maximize finds largest feasible value`() {
        z3 {
            val a = int("a")
            val model = maximize(listOf(a ge 0L, a le 7L), a)

            expectThat(model.evalLong(a)).isEqualTo(7L)
        }
    }

    @Test
    fun `logic operators`() {
        z3 {
            val x = int("x")
            val model = solve(
                listOf(((x eq 1L) or (x eq 2L)) and !(x eq 1L) and ((x gt 0L) implies (x lt 3L)))
            )

            expectThat(model.evalLong(x)).isEqualTo(2L)
        }
    }

    @Test
    fun `distinct forces different values`() {
        z3 {
            val a = int("a")
            val b = int("b")
            val model = solve(listOf(a ge 1L, a le 2L, b ge 1L, b le 2L, distinct(a, b), a eq 1L))

            expectThat(model.evalLong(b)).isEqualTo(2L)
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
            expectThat(solve(unique).hasAnotherSolution(unique, listOf(x, y))).isFalse()

            val underdetermined = listOf(x eq 3L, y gt x)
            expectThat(solve(underdetermined).hasAnotherSolution(underdetermined, listOf(x, y)))
                .isTrue()
        }
    }

    @Test
    fun `solveOrNull is null when unsatisfiable and solve throws`() {
        z3 {
            val x = int("x")
            val constraints = listOf(x gt 1L, x lt 1L)

            expectThat(solveOrNull(constraints)).isNull()
            assertFailsWith<IllegalStateException> { solve(constraints) }
        }
    }

    @Test
    fun `sum adds all expressions`() {
        z3 {
            val vars = listOf(int("a"), int("b"), int("c"))
            val model = solve(vars.map { it eq 4L } + (sum(vars) eq 12L))

            expectThat(model.evalLong(sum(vars))).isEqualTo(12L)
            expectThat(model.evalLong(sum(emptyList()))).isEqualTo(0L)
        }
    }

    @Test
    fun `literals on either side and int literals`() {
        z3 {
            val x = int("x")
            val model = solve(listOf(4L lt x, 6L gt x, 10L eq (x + 5), 2L * x eq 10, 12L - x eq 7, x ge 5))

            expectThat(model.evalLong(x)).isEqualTo(5L)
        }
    }

    @Test
    fun `unary minus, abs, modulo and ite`() {
        z3 {
            val x = int("x")
            val model = solve(listOf(x eq -(const(7))))

            expectThat(model.evalLong(x.abs())).isEqualTo(7L)
            expectThat(model.evalLong(x.abs() % 4L)).isEqualTo(3L)
            expectThat(model.evalLong(ite(x lt 0L, const(1), const(2)))).isEqualTo(1L)
        }
    }
}
