package z3

import com.microsoft.z3.Context
import com.microsoft.z3.IntNum
import com.microsoft.z3.Model
import com.microsoft.z3.RatNum
import com.microsoft.z3.Solver
import com.microsoft.z3.Status

internal fun Context.solverOf(constraints: List<Z3BoolExpr>): Solver =
    mkSolver().apply { add(*constraints.map { it.expr }.toTypedArray()) }

class Z3Model internal constructor(
    private val ctx: Context,
    private val model: Model,
) {
    fun eval(expr: Z3Expr): String =
        model.eval(expr.expr, true).toString()

    fun evalLong(expr: Z3Expr): Long =
        when (val value = model.eval(expr.expr, true)) {
            is IntNum -> value.int64
            is RatNum -> {
                require(value.denominator.int64 == 1L) { "Not a whole number: $value" }
                value.numerator.int64
            }

            else -> error("Not a number: $value")
        }

    // True if [constraints] also allow a solution differing in any of [variables].
    fun hasAnotherSolution(constraints: List<Z3BoolExpr>, variables: List<Z3Expr>): Boolean {
        val differs = variables.map { v ->
            ctx.mkNot(ctx.mkEq(v.expr, model.eval(v.expr, true)))
        }
        val solver = ctx.solverOf(constraints)
        solver.add(ctx.mkOr(*differs.toTypedArray()))
        return solver.check() == Status.SATISFIABLE
    }
}
