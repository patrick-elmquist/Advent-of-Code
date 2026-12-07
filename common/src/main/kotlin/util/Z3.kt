package util

import com.microsoft.z3.ArithSort
import com.microsoft.z3.BoolSort
import com.microsoft.z3.Context
import com.microsoft.z3.Expr
import com.microsoft.z3.IntExpr
import com.microsoft.z3.IntNum
import com.microsoft.z3.Model
import com.microsoft.z3.RatNum
import com.microsoft.z3.Status

// From: https://github.com/madisp/aoc_kotlin/blob/main/lib/src/main/kotlin/utils/z3.kt

interface Z3Expr {
    val ctx: Context
    val expr: Expr<out ArithSort>
}

class Z3Int(
    override val ctx: Context,
    override val expr: IntExpr,
) : Z3Expr

class Z3ArithExpr(
    override val ctx: Context,
    override val expr: Expr<out ArithSort>
) : Z3Expr

class Z3BoolExpr(
    val ctx: Context,
    val expr: Expr<BoolSort>
)

operator fun Z3Expr.minus(other: Long): Z3Expr {
    return Z3ArithExpr(ctx, ctx.mkSub(expr, ctx.mkInt(other)))
}

operator fun Long.minus(other: Z3Expr): Z3Expr {
    return Z3ArithExpr(other.ctx, other.ctx.mkSub(other.ctx.mkInt(this), other.expr))
}

operator fun Z3Expr.minus(other: Z3Expr): Z3Expr {
    return Z3ArithExpr(other.ctx, other.ctx.mkSub(expr, other.expr))
}

operator fun Z3Expr.plus(other: Long): Z3Expr {
    return Z3ArithExpr(ctx, ctx.mkAdd(expr, ctx.mkInt(other)))
}

operator fun Long.plus(other: Z3Expr): Z3Expr {
    return Z3ArithExpr(other.ctx, other.ctx.mkAdd(other.ctx.mkInt(this), other.expr))
}

operator fun Z3Expr.plus(other: Z3Expr): Z3Expr {
    return Z3ArithExpr(ctx, ctx.mkAdd(expr, other.expr))
}

operator fun Z3Expr.times(other: Long): Z3Expr {
    return Z3ArithExpr(ctx, ctx.mkMul(expr, ctx.mkInt(other)))
}

operator fun Long.times(other: Z3Expr): Z3Expr {
    return Z3ArithExpr(other.ctx, other.ctx.mkMul(other.ctx.mkInt(this), other.expr))
}

operator fun Z3Expr.times(other: Z3Expr): Z3Expr {
    return Z3ArithExpr(ctx, ctx.mkMul(expr, other.expr))
}

operator fun Z3Expr.div(other: Long): Z3Expr {
    return Z3ArithExpr(ctx, ctx.mkDiv(expr, ctx.mkInt(other)))
}

operator fun Long.div(other: Z3Expr): Z3Expr {
    return Z3ArithExpr(other.ctx, other.ctx.mkDiv(other.ctx.mkInt(this), other.expr))
}

operator fun Z3Expr.div(other: Z3Expr): Z3Expr {
    return Z3ArithExpr(other.ctx, other.ctx.mkDiv(expr, other.expr))
}

infix fun Z3Expr.eq(other: Z3Expr): Z3BoolExpr {
    return Z3BoolExpr(ctx, ctx.mkEq(this.expr, other.expr))
}

infix fun Z3Expr.neq(other: Z3Expr): Z3BoolExpr = !(this eq other)

infix fun Z3Expr.le(other: Z3Expr): Z3BoolExpr {
    return Z3BoolExpr(ctx, ctx.mkLe(expr, other.expr))
}

infix fun Z3Expr.lt(other: Z3Expr): Z3BoolExpr {
    return Z3BoolExpr(ctx, ctx.mkLt(expr, other.expr))
}

infix fun Z3Expr.ge(other: Z3Expr): Z3BoolExpr {
    return Z3BoolExpr(ctx, ctx.mkGe(expr, other.expr))
}

infix fun Z3Expr.gt(other: Z3Expr): Z3BoolExpr {
    return Z3BoolExpr(ctx, ctx.mkGt(expr, other.expr))
}

private fun Z3Expr.lit(value: Long) = Z3ArithExpr(ctx, ctx.mkInt(value))

infix fun Z3Expr.eq(other: Long): Z3BoolExpr = this eq lit(other)
infix fun Z3Expr.neq(other: Long): Z3BoolExpr = this neq lit(other)
infix fun Z3Expr.le(other: Long): Z3BoolExpr = this le lit(other)
infix fun Z3Expr.lt(other: Long): Z3BoolExpr = this lt lit(other)
infix fun Z3Expr.ge(other: Long): Z3BoolExpr = this ge lit(other)
infix fun Z3Expr.gt(other: Long): Z3BoolExpr = this gt lit(other)

infix fun Z3BoolExpr.and(other: Z3BoolExpr): Z3BoolExpr {
    return Z3BoolExpr(ctx, ctx.mkAnd(expr, other.expr))
}

infix fun Z3BoolExpr.or(other: Z3BoolExpr): Z3BoolExpr {
    return Z3BoolExpr(ctx, ctx.mkOr(expr, other.expr))
}

infix fun Z3BoolExpr.implies(other: Z3BoolExpr): Z3BoolExpr {
    return Z3BoolExpr(ctx, ctx.mkImplies(expr, other.expr))
}

operator fun Z3BoolExpr.not(): Z3BoolExpr = Z3BoolExpr(ctx, ctx.mkNot(expr))

class Z3Context(private val ctx: Context) {
    lateinit var model: Model

    fun int(name: String) = Z3Int(ctx, ctx.mkIntConst(name))

    fun real(name: String) = Z3ArithExpr(ctx, ctx.mkRealConst(name))

    fun const(value: Long) = Z3ArithExpr(ctx, ctx.mkInt(value))

    fun distinct(vararg exprs: Z3Expr): Z3BoolExpr {
        val args = exprs.map { it.expr as Expr<ArithSort> }.toTypedArray()
        return Z3BoolExpr(ctx, ctx.mkDistinct(*args))
    }

    fun solve(equations: List<Z3BoolExpr>) {
        val solver = ctx.mkSolver()
        solver.add(*equations.map { it.expr }.toTypedArray())

        require(solver.check() == Status.SATISFIABLE) {
            "Equation set util.not satisfiable"
        }

        this.model = solver.model
    }

    fun minimize(constraints: List<Z3BoolExpr>, objective: Z3Expr): Long {
        return optimize(constraints, objective, maximize = false)
    }

    fun maximize(constraints: List<Z3BoolExpr>, objective: Z3Expr): Long {
        return optimize(constraints, objective, maximize = true)
    }

    private fun optimize(
        constraints: List<Z3BoolExpr>,
        objective: Z3Expr,
        maximize: Boolean,
    ): Long {
        val optimize = ctx.mkOptimize()
        optimize.Add(*constraints.map { it.expr }.toTypedArray())
        if (maximize) optimize.MkMaximize(objective.expr) else optimize.MkMinimize(objective.expr)

        require(optimize.Check() == Status.SATISFIABLE) {
            "Constraint set not satisfiable"
        }

        this.model = optimize.model
        return evalLong(objective)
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

    // Call after solve(): true if another solution exists that differs in any of [variables].
    fun hasAnotherSolution(constraints: List<Z3BoolExpr>, variables: List<Z3Expr>): Boolean {
        val differs = variables.map { v ->
            ctx.mkNot(ctx.mkEq(v.expr, model.eval(v.expr, true)))
        }
        val solver = ctx.mkSolver()
        solver.add(*constraints.map { it.expr }.toTypedArray())
        solver.add(ctx.mkOr(*differs.toTypedArray()))
        return solver.check() == Status.SATISFIABLE
    }

    fun eval(expr: Z3Expr): String {
        return model.eval(expr.expr, true).toString()
    }

    fun evalLong(expr: Z3Expr): Long {
        return when (val value = model.eval(expr.expr, true)) {
            is IntNum -> value.int64
            is RatNum -> {
                require(value.denominator.int64 == 1L) { "Not a whole number: $value" }
                value.numerator.int64
            }

            else -> error("Not a number: $value")
        }
    }
}

fun <R> z3(fn: Z3Context.() -> R): R {
    return Context().use {
        Z3Context(it).fn()
    }
}