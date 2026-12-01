package geometry

enum class Direction(val point: Vec2i) {
    Left(Vec2i(-1, 0)),
    Up(Vec2i(0, -1)),
    Right(Vec2i(1, 0)),
    Down(Vec2i(0, 1));

    val vec2l = Vec2l(point.x, point.y)

    companion object
}

fun Direction.Companion.of(char: Char): Direction =
    ofOrNull(char) ?: error("Can't create direction $char")

fun Direction.Companion.ofOrNull(char: Char): Direction? = when (char) {
    '^', 'u', 'U', 'n', 'N' -> Direction.Up
    'v', 'd', 'D', 's', 'S' -> Direction.Down
    '<', 'l', 'L', 'w', 'W' -> Direction.Left
    '>', 'r', 'R', 'e', 'E' -> Direction.Right
    else -> null
}

val Direction.isHorizontal
    get() = this == Direction.Left || this == Direction.Right

val Direction.isVertical
    get() = this == Direction.Up || this == Direction.Down

val Direction.opposite
    get() = when (this) {
        Direction.Left -> Direction.Right
        Direction.Up -> Direction.Down
        Direction.Right -> Direction.Left
        Direction.Down -> Direction.Up
    }

val Direction.nextCW: Direction
    get() = when (this) {
        Direction.Left -> Direction.Up
        Direction.Up -> Direction.Right
        Direction.Right -> Direction.Down
        Direction.Down -> Direction.Left
    }

val Direction.nextCCW: Direction
    get() = when (this) {
        Direction.Left -> Direction.Down
        Direction.Up -> Direction.Left
        Direction.Right -> Direction.Up
        Direction.Down -> Direction.Right
    }
