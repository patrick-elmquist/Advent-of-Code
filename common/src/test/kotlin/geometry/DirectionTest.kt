package geometry

import geometry.Direction.Down
import geometry.Direction.Left
import geometry.Direction.Right
import geometry.Direction.Up
import strikt.api.expectThat
import strikt.assertions.isEqualTo
import kotlin.test.Test

class DirectionTest {
    @Test
    fun `nextCW turns clockwise`() {
        expectThat(Up.nextCW).isEqualTo(Right)
        expectThat(Right.nextCW).isEqualTo(Down)
        expectThat(Down.nextCW).isEqualTo(Left)
        expectThat(Left.nextCW).isEqualTo(Up)
    }

    @Test
    fun `nextCCW turns counter clockwise`() {
        expectThat(Up.nextCCW).isEqualTo(Left)
        expectThat(Left.nextCCW).isEqualTo(Down)
        expectThat(Down.nextCCW).isEqualTo(Right)
        expectThat(Right.nextCCW).isEqualTo(Up)
    }

    @Test
    fun `opposite flips the direction`() {
        expectThat(Up.opposite).isEqualTo(Down)
        expectThat(Down.opposite).isEqualTo(Up)
        expectThat(Left.opposite).isEqualTo(Right)
        expectThat(Right.opposite).isEqualTo(Left)
    }

    @Test
    fun `four turns in either direction is a full rotation`() {
        Direction.entries.forEach { direction ->
            expectThat(direction.nextCW.nextCW.nextCW.nextCW).isEqualTo(direction)
            expectThat(direction.nextCCW.nextCCW.nextCCW.nextCCW).isEqualTo(direction)
        }
    }

    @Test
    fun `opposite equals two turns`() {
        Direction.entries.forEach { direction ->
            expectThat(direction.opposite).isEqualTo(direction.nextCW.nextCW)
            expectThat(direction.opposite).isEqualTo(direction.nextCCW.nextCCW)
        }
    }
}
