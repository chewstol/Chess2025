package com.example.chess2025.model


enum class Color { WHITE, BLACK }
enum class PieceType { KING, QUEEN, ROOK, BISHOP, KNIGHT, PAWN }

data class Piece(
    val type: PieceType,
    val color: Color
)

fun Color.opposite(): Color =
    if (this == Color.WHITE) Color.BLACK else Color.WHITE

fun Piece.unicode(): String = when (color to type) {
    Color.WHITE to PieceType.KING   -> "♔"
    Color.WHITE to PieceType.QUEEN  -> "♕"
    Color.WHITE to PieceType.ROOK   -> "♖"
    Color.WHITE to PieceType.BISHOP -> "♗"
    Color.WHITE to PieceType.KNIGHT -> "♘"
    Color.WHITE to PieceType.PAWN   -> "♙"
    Color.BLACK to PieceType.KING   -> "♚"
    Color.BLACK to PieceType.QUEEN  -> "♛"
    Color.BLACK to PieceType.ROOK   -> "♜"
    Color.BLACK to PieceType.BISHOP -> "♝"
    Color.BLACK to PieceType.KNIGHT -> "♞"
    Color.BLACK to PieceType.PAWN   -> "♟"
    else -> "?"
}
