package com.cubeedoo.cube.notation

enum class Face {
    U, R, F, D, L, B,
}

enum class Turn {
    CLOCKWISE, COUNTERCLOCKWISE, HALF,
}

data class FaceMove(val face: Face, val turn: Turn)

sealed interface MoveParseResult {
    data class Success(val moves: List<FaceMove>) : MoveParseResult

    data class InvalidToken(val token: String, val tokenIndex: Int) : MoveParseResult
}

object MoveParser {
    fun parse(notation: String): MoveParseResult {
        val tokens = notation.split(Regex("(?U)\\s+")).filter { it.isNotEmpty() }

        val moves = mutableListOf<FaceMove>()
        for ((index, token) in tokens.withIndex()) {
            val face = when (token.first()) {
                'U' -> Face.U
                'R' -> Face.R
                'F' -> Face.F
                'D' -> Face.D
                'L' -> Face.L
                'B' -> Face.B
                else -> return MoveParseResult.InvalidToken(token, index)
            }
            val turn = when (token.substring(1)) {
                "" -> Turn.CLOCKWISE
                "'" -> Turn.COUNTERCLOCKWISE
                "2" -> Turn.HALF
                else -> return MoveParseResult.InvalidToken(token, index)
            }
            moves.add(FaceMove(face, turn))
        }
        return MoveParseResult.Success(moves.toList())
    }
}
