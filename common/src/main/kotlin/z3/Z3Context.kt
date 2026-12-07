package z3

import com.microsoft.z3.Context
import com.microsoft.z3.Expr
import com.microsoft.z3.Status

class Z3Context(private val ctx: Context) {
    fun int(name: String) = Z3Int(ctx, ctx.mkIntConst(name))

    fun real(name: String) = Z3ArithExpr(ctx, ctx.mkRealConst(name))

    fun const(value: Long) = ctx.literal(value)

    fun sum(exprs: List<Z3Expr>): Z3Expr =
        if (exprs.isEmpty()) const(0) else Z3ArithExpr(ctx, ctx.mkAdd(*exprs.map { it.expr }.toTypedArray()))

    fun distinct(vararg exprs: Z3Expr): Z3BoolExpr {
        val args = exprs.map { it.expr as Expr<*> }.toTypedArray()
        return Z3BoolExpr(ctx, ctx.mkDistinct(*args))
    }

    // Null if the constraints are unsatisfiable, throws if Z3 gives up (UNKNOWN).
    fun solveOrNull(constraints: List<Z3BoolExpr>): Z3Model? {
        val solver = ctx.solverOf(constraints)
        return when (solver.check()) {
            Status.SATISFIABLE -> Z3Model(ctx, solver.model)
            Status.UNSATISFIABLE -> null
            else -> error("Z3 gave up: ${solver.reasonUnknown}")
        }
    }

    fun solve(constraints: List<Z3BoolExpr>): Z3Model =
        solveOrNull(constraints) ?: error("Constraints are unsatisfiable")

    fun minimize(constraints: List<Z3BoolExpr>, objective: Z3Expr): Z3Model =
        optimize(constraints, objective, maximize = false)

    fun maximize(constraints: List<Z3BoolExpr>, objective: Z3Expr): Z3Model =
        optimize(constraints, objective, maximize = true)

    private fun optimize(
        constraints: List<Z3BoolExpr>,
        objective: Z3Expr,
        maximize: Boolean,
    ): Z3Model {
        val optimize = ctx.mkOptimize()
        optimize.Add(*constraints.map { it.expr }.toTypedArray())
        if (maximize) optimize.MkMaximize(objective.expr) else optimize.MkMinimize(objective.expr)

        return when (optimize.Check()) {
            Status.SATISFIABLE -> Z3Model(ctx, optimize.model)
            Status.UNSATISFIABLE -> error("Constraints are unsatisfiable")
            else -> error("Z3 gave up: ${optimize.reasonUnknown}")
        }
    }

    // Indices of a subset of [constraints] that can't hold together, or empty if satisfiable.
    fun unsatCore(constraints: List<Z3BoolExpr>): List<Int> {
        val solver = ctx.mkSolver()
        val labels = constraints.indices.map { ctx.mkBoolConst("constraint$it") }
        constraints.forEachIndexed { i, c -> solver.assertAndTrack(c.expr, labels[i]) }

        if (solver.check() != Status.UNSATISFIABLE) return emptyList()

        val core = solver.unsatCore.map { it.toString() }.toSet()
        return labels.indices.filter { labels[it].toString() in core }
    }
}

fun <R> z3(fn: Z3Context.() -> R): R =
    Context().use { Z3Context(it).run(fn) }
