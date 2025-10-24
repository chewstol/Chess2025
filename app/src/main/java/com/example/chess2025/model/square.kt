package com.example.chess2025.model


data class Square(val row: Int, val col: Int) {
    fun inBounds() = row in 0..7 && col in 0..7
}
