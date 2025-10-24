package com.example.chess2025.viewmodel

import androidx.lifecycle.ViewModel
import com.example.chess2025.engine.Board
import com.example.chess2025.model.*
import com.example.chess2025.network.LichessService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.util.Log
import com.example.chess2025.engine.toFen
import com.example.chess2025.engine.toSquare

data class UiState(
    val board: Board = Board(),
    val selected: Square? = null,
    val legalTargets: List<Square> = emptyList(),
    val castleTargets: List<Square> = emptyList(),
    val enPassantTargets: List<Square> = emptyList(),
    val checkmatedKing: Square? = null,
    val sideToMove: Color = Color.WHITE,
    val statusText: String = "White to move",
    val promotionPending: Boolean = false,
    val promotionSquare: Square? = null,
    val recommendedFrom: Square? = null,
    val recommendedTo: Square? = null
)

class ChessViewModel : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    /**  칸 클릭 처리 */
    fun onSquareTap(sq: Square) {

        _state.update { it.copy(recommendedFrom = null, recommendedTo = null) }

        val s = _state.value
        val b = s.board

        // 말 선택
        if (s.selected == null) {
            val p = b.pieceAt(sq) ?: return
            if (p.color != b.sideToMove) return
            val legal = b.legalMoves(sq)
            _state.update { it.copy(selected = sq, legalTargets = legal) }
            return
        }

        // 이동 수행
        val moved = b.move(s.selected, sq)
        if (moved) {
            // 프로모션 발생 시
            if (b.promotionSquare != null) {
                _state.update {
                    it.copy(
                        promotionPending = true,
                        promotionSquare = b.promotionSquare
                    )
                }
                return
            }

            // 턴 전환 후 체크/메이트 상태 재계산
            val nextSide = b.sideToMove
            val status = when {
                b.isCheckmate(nextSide) -> "Checkmate! ${if (nextSide == Color.WHITE) "Black" else "White"} wins"
                b.isStalemate(nextSide) -> "Stalemate! Draw"
                b.isInCheck(nextSide) -> "${nextSide.name.lowercase().replaceFirstChar { it.uppercase() }} is in Check"
                else -> if (nextSide == Color.WHITE) "White to move" else "Black to move"
            }

            _state.update {
                it.copy(
                    board = b,
                    selected = null,
                    legalTargets = emptyList(),
                    sideToMove = nextSide,
                    statusText = status,
                    checkmatedKing = if (b.isCheckmate(nextSide)) b.findKing(nextSide) else null
                )
            }

            // AI 차례면 Lichess 호출
            maybePlayAiMove()
        } else {
            _state.update { it.copy(selected = null, legalTargets = emptyList()) }
        }
    }

    /** 프로모션 선택 */
    fun onPromote(type: PieceType) {
        val s = _state.value
        val b = s.board
        val sq = s.promotionSquare ?: return

        b.promote(sq, type)

        val nextSide = b.sideToMove
        val status = when {
            b.isCheckmate(nextSide) -> "Checkmate! ${if (nextSide == Color.WHITE) "Black" else "White"} wins"
            b.isStalemate(nextSide) -> "Stalemate! Draw"
            b.isInCheck(nextSide) -> "${nextSide.name.lowercase().replaceFirstChar { it.uppercase() }} is in Check"
            else -> if (nextSide == Color.WHITE) "White to move" else "Black to move"
        }

        _state.update {
            it.copy(
                board = b,
                promotionPending = false,
                promotionSquare = null,
                sideToMove = nextSide,
                statusText = status,
                checkmatedKing = if (b.isCheckmate(nextSide)) b.findKing(nextSide) else null
            )
        }

        // 프로모션 후에도 AI 차례면 실행
        maybePlayAiMove()
    }

    /**  게임 리셋 */
    fun reset() {
        _state.value = UiState()
    }

    fun getRecommendedMove() {
        val s = _state.value
        val b = s.board

        if (b.sideToMove != Color.WHITE) return  // 백 기준 추천

        CoroutineScope(Dispatchers.Main).launch {
            val fen = b.toFen()
            val move = com.example.chess2025.network.LichessService.fetchBestMove(fen)
            if (move != null && move.length >= 4) {
                val from = move.substring(0, 2).toSquare()
                val to = move.substring(2, 4).toSquare()

                _state.update {
                    it.copy(
                        recommendedFrom = from,
                        recommendedTo = to
                    )
                }
            }
        }
    }


    /** Lichess AI가 흑으로 둘 차례라면 API 호출 */
    private fun maybePlayAiMove() {
        val b = _state.value.board
        if (b.sideToMove == Color.BLACK) { // 흑 = AI
            Log.d("AI", "Black, Lichess Calling...")
            CoroutineScope(Dispatchers.Main).launch {
                val fen = b.toFen()
                Log.d("AI", " Sent FEN: $fen")
                val move = LichessService.fetchBestMove(fen)
                Log.d("AI", " Received: $move")

                if (move != null && move.length >= 4) {
                    val from = move.substring(0, 2).toSquare()
                    val to = move.substring(2, 4).toSquare()
                    val movedOk = b.move(from, to)
                    Log.d("AI", " AI Moved: $movedOk ($from → $to)")

                    val nextSide = b.sideToMove
                    val status = when {
                        b.isCheckmate(nextSide) -> "Checkmate! ${if (nextSide == Color.WHITE) "Black" else "White"} wins"
                        b.isStalemate(nextSide) -> "Stalemate! Draw"
                        b.isInCheck(nextSide) -> "${nextSide.name.lowercase().replaceFirstChar { it.uppercase() }} is in Check"
                        else -> if (nextSide == Color.WHITE) "White to move" else "Black to move"
                    }

                    _state.update {
                        it.copy(
                            board = b,
                            selected = null,
                            legalTargets = emptyList(),
                            sideToMove = nextSide,
                            statusText = status,
                            checkmatedKing = if (b.isCheckmate(nextSide)) b.findKing(nextSide) else null
                        )
                    }
                }
            }
        }
    }
}
