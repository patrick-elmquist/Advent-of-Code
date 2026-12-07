package z3

import com.microsoft.z3.ArithSort
import com.microsoft.z3.BoolSort
import com.microsoft.z3.Context
import com.microsoft.z3.Expr
import com.microsoft.z3.IntExpr

private typealias ArithExpr = Expr<out ArithSort>

private inline fun Z3Expr.arith(
    other: Z3Expr,
    op: Context.(ArithExpr, ArithExpr) -> ArithExpr,
) = Z3ArithExpr(ctx, ctx.op(expr, other.expr))

private inline fun Z3Expr.compare(
    other: Z3Expr,
    op: Context.(ArithExpr, ArithExpr) -> Expr<BoolSort>,
) = Z3BoolExpr(ctx, ctx.op(expr, other.expr))

operator fun Z3Expr.plus(other: Z3Expr): Z3Expr = arith(other) { a, b -> mkAdd(a, b) }
operator fun Z3Expr.minus(other: Z3Expr): Z3Expr = arith(other) { a, b -> mkSub(a, b) }
operator fun Z3Expr.times(other: Z3Expr): Z3Expr = arith(other) { a, b -> mkMul(a, b) }

// On Int sorted expressions this is integer division, on Real it is exact.
operator fun Z3Expr.div(other: Z3Expr): Z3Expr = arith(other) { a, b -> mkDiv(a, b) }

// Integer modulo; both sides must be Int sorted.
operator fun Z3Expr.rem(other: Z3Expr): Z3Expr =
    Z3ArithExpr(ctx, ctx.mkMod(expr as IntExpr, other.expr as IntExpr))

operator fun Z3Expr.unaryMinus(): Z3Expr = Z3ArithExpr(ctx, ctx.mkUnaryMinus(expr))

operator fun Z3Expr.plus(other: Long): Z3Expr = this + ctx.literal(other)
operator fun Z3Expr.minus(other: Long): Z3Expr = this - ctx.literal(other)
operator fun Z3Expr.times(other: Long): Z3Expr = this * ctx.literal(other)
operator fun Z3Expr.div(other: Long): Z3Expr = this / ctx.literal(other)
operator fun Z3Expr.rem(other: Long): Z3Expr = this % ctx.literal(other)

operator fun Long.plus(other: Z3Expr): Z3Expr = other.ctx.literal(this) + other
operator fun Long.minus(other: Z3Expr): Z3Expr = other.ctx.literal(this) - other
operator fun Long.times(other: Z3Expr): Z3Expr = other.ctx.literal(this) * other
operator fun Long.div(other: Z3Expr): Z3Expr = other.ctx.literal(this) / other

infix fun Z3Expr.eq(other: Z3Expr): Z3BoolExpr = compare(other) { a, b -> mkEq(a, b) }
infix fun Z3Expr.neq(other: Z3Expr): Z3BoolExpr = !(this eq other)
infix fun Z3Expr.le(other: Z3Expr): Z3BoolExpr = compare(other) { a, b -> mkLe(a, b) }
infix fun Z3Expr.lt(other: Z3Expr): Z3BoolExpr = compare(other) { a, b -> mkLt(a, b) }
infix fun Z3Expr.ge(other: Z3Expr): Z3BoolExpr = compare(other) { a, b -> mkGe(a, b) }
infix fun Z3Expr.gt(other: Z3Expr): Z3BoolExpr = compare(other) { a, b -> mkGt(a, b) }

infix fun Z3Expr.eq(other: Long): Z3BoolExpr = this eq ctx.literal(other)
infix fun Z3Expr.neq(other: Long): Z3BoolExpr = this neq ctx.literal(other)
infix fun Z3Expr.le(other: Long): Z3BoolExpr = this le ctx.literal(other)
infix fun Z3Expr.lt(other: Long): Z3BoolExpr = this lt ctx.literal(other)
infix fun Z3Expr.ge(other: Long): Z3BoolExpr = this ge ctx.literal(other)
infix fun Z3Expr.gt(other: Long): Z3BoolExpr = this gt ctx.literal(other)

infix fun Long.eq(other: Z3Expr): Z3BoolExpr = other.ctx.literal(this) eq other
infix fun Long.neq(other: Z3Expr): Z3BoolExpr = other.ctx.literal(this) neq other
infix fun Long.le(other: Z3Expr): Z3BoolExpr = other.ctx.literal(this) le other
infix fun Long.lt(other: Z3Expr): Z3BoolExpr = other.ctx.literal(this) lt other
infix fun Long.ge(other: Z3Expr): Z3BoolExpr = other.ctx.literal(this) ge other
infix fun Long.gt(other: Z3Expr): Z3BoolExpr = other.ctx.literal(this) gt other

infix fun Z3BoolExpr.and(other: Z3BoolExpr): Z3BoolExpr =
    Z3BoolExpr(ctx, ctx.mkAnd(expr, other.expr))

infix fun Z3BoolExpr.or(other: Z3BoolExpr): Z3BoolExpr =
    Z3BoolExpr(ctx, ctx.mkOr(expr, other.expr))

infix fun Z3BoolExpr.implies(other: Z3BoolExpr): Z3BoolExpr =
    Z3BoolExpr(ctx, ctx.mkImplies(expr, other.expr))

operator fun Z3BoolExpr.not(): Z3BoolExpr =
    Z3BoolExpr(ctx, ctx.mkNot(expr))

fun ite(condition: Z3BoolExpr, then: Z3Expr, otherwise: Z3Expr): Z3Expr =
    Z3ArithExpr(then.ctx, then.ctx.mkITE(condition.expr, then.expr, otherwise.expr))

fun Z3Expr.abs(): Z3Expr = ite(this ge 0L, this, -this)
