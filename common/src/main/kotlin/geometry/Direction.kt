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
    get() = Direction.entries[(ordinal + 2).mod(Direction.entries.size)]

val Direction.nextCW: Direction
    get() = Direction.entries[(ordinal + 1).mod(Direction.entries.size)]

val Direction.nextCCW: Direction
    get() = Direction.entries[(ordinal - 1).mod(Direction.entries.size)]
