package com.example.chess2025.engine

import com.example.chess2025.model.*

class Board {

    val grid = Array(8) { arrayOfNulls<Piece>(8) }
    var sideToMove = Color.WHITE
    var enPassantTarget: Square? = null
    var promotionSquare: Square? = null  //  프로모션 대기 칸
    var whiteKingMoved = false
    var blackKingMoved = false
    var whiteRookMoved = mutableMapOf(0 to false, 7 to false)
    var blackRookMoved = mutableMapOf(0 to false, 7 to false)

    init {
        setupInitial()
    }

    /**  초기 말 배치 */
    fun setupInitial() {
        for (i in 0..7) {
            grid[1][i] = Piece(PieceType.PAWN, Color.WHITE)
            grid[6][i] = Piece(PieceType.PAWN, Color.BLACK)
        }
        grid[0][0] = Piece(PieceType.ROOK, Color.WHITE)
        grid[0][7] = Piece(PieceType.ROOK, Color.WHITE)
        grid[7][0] = Piece(PieceType.ROOK, Color.BLACK)
        grid[7][7] = Piece(PieceType.ROOK, Color.BLACK)
        grid[0][1] = Piece(PieceType.KNIGHT, Color.WHITE)
        grid[0][6] = Piece(PieceType.KNIGHT, Color.WHITE)
        grid[7][1] = Piece(PieceType.KNIGHT, Color.BLACK)
        grid[7][6] = Piece(PieceType.KNIGHT, Color.BLACK)
        grid[0][2] = Piece(PieceType.BISHOP, Color.WHITE)
        grid[0][5] = Piece(PieceType.BISHOP, Color.WHITE)
        grid[7][2] = Piece(PieceType.BISHOP, Color.BLACK)
        grid[7][5] = Piece(PieceType.BISHOP, Color.BLACK)
        grid[0][3] = Piece(PieceType.QUEEN, Color.WHITE)
        grid[7][3] = Piece(PieceType.QUEEN, Color.BLACK)
        grid[0][4] = Piece(PieceType.KING, Color.WHITE)
        grid[7][4] = Piece(PieceType.KING, Color.BLACK)
    }

    fun pieceAt(sq: Square) = grid[sq.row][sq.col]

    /**  이동 처리 */
    fun move(from: Square, to: Square): Boolean {
        val movingPiece = pieceAt(from) ?: return false
        val valid = legalMoves(from).contains(to)
        if (!valid) return false

        // 캐슬링 처리
        if (movingPiece.type == PieceType.KING && Math.abs(to.col - from.col) == 2) {
            val rookCol = if (to.col > from.col) 7 else 0
            val rookToCol = if (to.col > from.col) 5 else 3
            val rook = pieceAt(Square(from.row, rookCol))
            grid[from.row][rookToCol] = rook
            grid[from.row][rookCol] = null
        }

        // 앙파상 처리
        if (movingPiece.type == PieceType.PAWN && enPassantTarget == to) {
            val dir = if (movingPiece.color == Color.WHITE) -1 else 1
            grid[to.row + dir][to.col] = null
        }

        // 프로모션 후보 감지
        if (movingPiece.type == PieceType.PAWN) {
            val promotionRank = if (movingPiece.color == Color.WHITE) 7 else 0
            if (to.row == promotionRank) {
                promotionSquare = to
            }
        }

        // 실제 이동
        grid[to.row][to.col] = movingPiece
        grid[from.row][from.col] = null

        // 앙파상 타겟 갱신
        enPassantTarget = null
        if (movingPiece.type == PieceType.PAWN && kotlin.math.abs(to.row - from.row) == 2) {
            val dir = if (movingPiece.color == Color.WHITE) 1 else -1
            enPassantTarget = Square(from.row + dir, from.col)
        }

        // 킹, 룩 이동 상태 기록
        if (movingPiece.type == PieceType.KING) {
            if (movingPiece.color == Color.WHITE) whiteKingMoved = true
            else blackKingMoved = true
        }
        if (movingPiece.type == PieceType.ROOK) {
            if (movingPiece.color == Color.WHITE) whiteRookMoved[from.col] = true
            else blackRookMoved[from.col] = true
        }

        sideToMove = sideToMove.opposite()
        return true
    }

    /**  프로모션 처리 */
    fun promote(to: Square, newType: PieceType) {
        val pawn = pieceAt(to) ?: return
        if (pawn.type != PieceType.PAWN) return
        grid[to.row][to.col] = Piece(newType, pawn.color)
        promotionSquare = null
    }

    /** 합법적 이동 생성 */
    fun legalMoves(from: Square): List<Square> {
        val p = pieceAt(from) ?: return emptyList()
        val moves = mutableListOf<Square>()
        val dir = if (p.color == Color.WHITE) 1 else -1

        when (p.type) {
            PieceType.PAWN -> {
                val one = Square(from.row + dir, from.col)
                if (one.inBounds() && pieceAt(one) == null) moves += one
                val two = Square(from.row + dir * 2, from.col)
                if ((from.row == if (p.color == Color.WHITE) 1 else 6)
                    && pieceAt(one) == null && pieceAt(two) == null) moves += two
                for (dc in listOf(-1, 1)) {
                    val target = Square(from.row + dir, from.col + dc)
                    if (target.inBounds()) {
                        val tp = pieceAt(target)
                        if (tp != null && tp.color != p.color) moves += target
                        if (enPassantTarget == target) moves += target
                    }
                }
            }

            PieceType.KNIGHT -> {
                val deltas = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2,
                    1 to -2, 1 to 2, 2 to -1, 2 to 1)
                for ((dr, dc) in deltas) {
                    val sq = Square(from.row + dr, from.col + dc)
                    if (sq.inBounds() && pieceAt(sq)?.color != p.color) moves += sq
                }
            }

            PieceType.BISHOP, PieceType.ROOK, PieceType.QUEEN -> {
                val dirs = when (p.type) {
                    PieceType.BISHOP -> listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
                    PieceType.ROOK -> listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
                    else -> listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1,
                        -1 to 0, 1 to 0, 0 to -1, 0 to 1)
                }
                for ((dr, dc) in dirs) {
                    var r = from.row + dr
                    var c = from.col + dc
                    while (r in 0..7 && c in 0..7) {
                        val sq = Square(r, c)
                        val tp = pieceAt(sq)
                        if (tp == null) moves += sq
                        else {
                            if (tp.color != p.color) moves += sq
                            break
                        }
                        r += dr; c += dc
                    }
                }
            }

            PieceType.KING -> {
                for (dr in -1..1)
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val sq = Square(from.row + dr, from.col + dc)
                        if (sq.inBounds() && pieceAt(sq)?.color != p.color)
                            moves += sq
                    }

                // 캐슬링 추가
                moves += castleMoves(p.color)
            }
        }

        //  체크를 피하지 못하는 수 제거
        return moves.filter { !leavesKingInCheck(from, it) }
    }

    /** 이동 후 체크 남는지 검사 */
    private fun leavesKingInCheck(from: Square, to: Square): Boolean {
        val copy = copyBoard()
        val piece = copy.pieceAt(from) ?: return false
        copy.grid[to.row][to.col] = piece
        copy.grid[from.row][from.col] = null
        return copy.isInCheck(piece.color)
    }

    /** 현재 보드 복제 */
    private fun copyBoard(): Board {
        val newBoard = Board()
        for (r in 0..7)
            for (c in 0..7)
                newBoard.grid[r][c] = this.grid[r][c]
        newBoard.sideToMove = this.sideToMove
        newBoard.enPassantTarget = this.enPassantTarget
        return newBoard
    }

    /** 킹 위치 찾기 */
    fun findKing(color: Color): Square? {
        for (r in 0..7)
            for (c in 0..7)
                if (pieceAt(Square(r, c)) == Piece(PieceType.KING, color))
                    return Square(r, c)
        return null
    }

    /** 체크 판정 */
    fun isInCheck(color: Color): Boolean {
        val kingSq = findKing(color) ?: return false
        return isSquareAttacked(kingSq, color.opposite())
    }

    /** 공격 판정 */
    fun isSquareAttacked(sq: Square, byColor: Color): Boolean {
        val pawnDir = if (byColor == Color.WHITE) 1 else -1
        for (dc in listOf(-1, 1)) {
            val r = sq.row - pawnDir
            val c = sq.col + dc
            if (r in 0..7 && c in 0..7) {
                val p = grid[r][c]
                if (p?.color == byColor && p.type == PieceType.PAWN)
                    return true
            }
        }

        val knightMoves = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2,
            1 to -2, 1 to 2, 2 to -1, 2 to 1)
        for ((dr, dc) in knightMoves) {
            val r = sq.row + dr
            val c = sq.col + dc
            if (r in 0..7 && c in 0..7) {
                val p = grid[r][c]
                if (p?.color == byColor && p.type == PieceType.KNIGHT)
                    return true
            }
        }

        val diagDirs = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
        for ((dr, dc) in diagDirs) {
            var r = sq.row + dr
            var c = sq.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = grid[r][c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN))
                        return true
                    break
                }
                r += dr; c += dc
            }
        }

        val straightDirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        for ((dr, dc) in straightDirs) {
            var r = sq.row + dr
            var c = sq.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = grid[r][c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN))
                        return true
                    break
                }
                r += dr; c += dc
            }
        }

        for (dr in -1..1)
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = sq.row + dr
                val c = sq.col + dc
                if (r in 0..7 && c in 0..7) {
                    val p = grid[r][c]
                    if (p?.color == byColor && p.type == PieceType.KING)
                        return true
                }
            }

        return false
    }

    /** 캐슬링 이동 계산 */
    private fun castleMoves(color: Color): List<Square> {
        val moves = mutableListOf<Square>()
        val row = if (color == Color.WHITE) 0 else 7
        val king = pieceAt(Square(row, 4)) ?: return moves
        if (king.type != PieceType.KING) return moves

        val rookCols = listOf(0, 7)
        for (rookCol in rookCols) {
            val rook = pieceAt(Square(row, rookCol)) ?: continue
            if (rook.type != PieceType.ROOK || rook.color != color) continue

            val betweenCols = if (rookCol == 0) 1..3 else 5..6
            if (betweenCols.any { pieceAt(Square(row, it)) != null }) continue

            // 킹이 공격받는 칸 통과 금지
            val passCols = if (rookCol == 0) listOf(2, 3, 4) else listOf(4, 5, 6)
            if (passCols.any { isSquareAttacked(Square(row, it), color.opposite()) }) continue

            val targetCol = if (rookCol == 0) 2 else 6
            moves += Square(row, targetCol)
        }
        return moves
    }

    /** ♔ 체크메이트 판정 */
    fun isCheckmate(color: Color): Boolean {
        if (!isInCheck(color)) return false
        // 해당 색의 모든 합법적 수를 조사
        for (r in 0..7) {
            for (c in 0..7) {
                val from = Square(r, c)
                val piece = pieceAt(from) ?: continue
                if (piece.color != color) continue
                for (to in legalMoves(from)) {
                    val copy = copyBoard()
                    copy.grid[to.row][to.col] = copy.grid[from.row][from.col]
                    copy.grid[from.row][from.col] = null
                    if (!copy.isInCheck(color)) return false
                }
            }
        }
        return true
    }

    /**  스테일메이트 판정 */
    fun isStalemate(color: Color): Boolean {
        if (isInCheck(color)) return false
        for (r in 0..7) {
            for (c in 0..7) {
                val from = Square(r, c)
                val piece = pieceAt(from) ?: continue
                if (piece.color != color) continue
                if (legalMoves(from).isNotEmpty()) return false
            }
        }
        return true
    }


}

/** 현재 보드를 FEN 문자열로 변환 */
fun Board.toFen(): String {
    val rows = mutableListOf<String>()
    for (r in 7 downTo 0) { // FEN은 8번째 rank부터 시작
        var empty = 0
        var rowStr = ""
        for (c in 0..7) {
            val p = grid[r][c]
            if (p == null) empty++
            else {
                if (empty > 0) {
                    rowStr += empty
                    empty = 0
                }
                val ch = when (p.type) {
                    PieceType.KING -> 'k'
                    PieceType.QUEEN -> 'q'
                    PieceType.ROOK -> 'r'
                    PieceType.BISHOP -> 'b'
                    PieceType.KNIGHT -> 'n'
                    PieceType.PAWN -> 'p'
                }
                rowStr += if (p.color == Color.WHITE) ch.uppercaseChar() else ch
            }
        }
        if (empty > 0) rowStr += empty
        rows += rowStr
    }
    val side = if (sideToMove == Color.WHITE) "w" else "b"
    return rows.joinToString("/") + " $side KQkq - 0 1"
}

/** e2, e4 같은 문자열 → Square(row, col) 변환 */
fun String.toSquare(): Square {
    val file = this[0] - 'a'
    val rank = this[1].digitToInt() - 1
    return Square(rank, file)
}