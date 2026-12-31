package com.cubeedoo.cube.notation

import org.junit.Assert.assertEquals
import org.junit.Test

class MoveParserTest {
    @Test
    fun parsesFacesAndTurnsAcrossWhitespace() {
        val result = MoveParser.parse(" U R' F2\nD\tL2\u00a0B' ")
        assertEquals(
            MoveParseResult.Success(
                listOf(
                    FaceMove(Face.U, Turn.CLOCKWISE),
                    FaceMove(Face.R, Turn.COUNTERCLOCKWISE),
                    FaceMove(Face.F, Turn.HALF),
                    FaceMove(Face.D, Turn.CLOCKWISE),
                    FaceMove(Face.L, Turn.HALF),
                    FaceMove(Face.B, Turn.COUNTERCLOCKWISE),
                ),
            ),
            result,
        )
    }

    @Test
    fun emptyNotationHasNoMoves() {
        assertEquals(MoveParseResult.Success(emptyList()), MoveParser.parse(" \n\t "))
    }

    @Test
    fun rejectsInvalidTokensWithoutReturningPartialMoves() {
        for (invalid in listOf("X", "r", "R2'", "R3", "R''", "UR", "x", "R’")) {
            assertEquals(
                MoveParseResult.InvalidToken(invalid, 1),
                MoveParser.parse("U $invalid F"),
            )
        }
    }

    @Test
    fun parsesLongSequencesInOrder() {
        val notation = List(300) { if (it % 2 == 0) "R" else "U'" }.joinToString(" ")
        val expected = List(300) {
            if (it % 2 == 0) FaceMove(Face.R, Turn.CLOCKWISE)
            else FaceMove(Face.U, Turn.COUNTERCLOCKWISE)
        }
        assertEquals(MoveParseResult.Success(expected), MoveParser.parse(notation))
    }
}
