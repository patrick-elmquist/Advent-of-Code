package z3

import com.microsoft.z3.ArithSort
import com.microsoft.z3.BoolSort
import com.microsoft.z3.Context
import com.microsoft.z3.Expr
import com.microsoft.z3.IntExpr

// Based on:
// https://github.com/madisp/aoc_kotlin/blob/main/lib/src/main/kotlin/utils/z3.kt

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

internal fun Context.literal(value: Long) = Z3ArithExpr(this, mkInt(value))
