package com.example.chess2025.boardui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as UiColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess2025.model.Square

//  체스판을 그리는 Compose UI 컴포저블
@Composable
fun ChessBoard(
    selected: Square?,
    legalTargets: List<Square>,
    castleTargets: List<Square>,
    enPassantTargets: List<Square>,
    recommendedFrom: Square?,
    recommendedTo: Square?,
    checkmatedKing: Square?, //  체크메이트된 킹 칸 표시용 추가
    pieceAt: (Int, Int) -> String?,
    onSquare: (Int, Int) -> Unit
) {
    // 이동 가능한 칸, 캐슬링 칸, 앙파상 칸 구분용 세트
    val targetSet = remember(legalTargets) { legalTargets.toSet() }
    val castleSet = remember(castleTargets) { castleTargets.toSet() }
    val enPassantSet = remember(enPassantTargets) { enPassantTargets.toSet() }

    // 전체 체스판 박스
    Box(
        modifier = Modifier
            .size(360.dp)
            .border(1.5.dp, UiColor.DarkGray, RoundedCornerShape(8.dp))
            .padding(4.dp)
    ) {
        Column {
            for (r in 7 downTo 0) {
                Row(Modifier.weight(1f)) {
                    for (c in 0..7) {
                        val square = Square(r, c)

                        // 기본 칸 색상
                        val isLight = (r + c) % 2 == 0
                        val baseColor = if (isLight)
                            UiColor(0xFFF5F5DC) //  베이지
                        else
                            UiColor(0xFFB6C4A5) // 올리브그린

                        // 현재 칸 상태 확인
                        val isSelected = selected == square
                        val isTarget = targetSet.contains(square)
                        val isCastle = castleSet.contains(square)
                        val isEnPassant = enPassantSet.contains(square)
                        val isCheckmatedKing = checkmatedKing == square // 🔴 체크메이트된 킹의 칸 여부
                        val isRecommendedFrom = recommendedFrom == square
                        val isRecommendedTo = recommendedTo == square

                        // 칸 배경색 결정
                        val bg = when {
                            isRecommendedFrom -> UiColor(0xFFEFD8F6)   // 💜 추천 시작 칸 (연보라)
                            isRecommendedTo -> UiColor(0xFFCDE7F2)
                            isCheckmatedKing -> UiColor(0xFFFF7F7F) // 🔴 체크메이트된 킹 칸 (연빨강)
                            isSelected -> UiColor(0xFFF2EEA1)      // 🌼 선택 칸 (연노랑)
                            isCastle -> UiColor(0xFFDDD6F6)        // 🏰 캐슬링 칸 (연보라)
                            isEnPassant -> UiColor(0xFFD8F6E3)     // ♟️ 앙파상 칸 (연민트)
                            isTarget -> UiColor(0xFFDCE7F2)        // 💧 일반 이동 칸 (연파랑)
                            else -> baseColor
                        }

                        // 각 칸 렌더링
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(bg)
                                .clickable { onSquare(r, c) },
                            contentAlignment = Alignment.Center
                        ) {
                            val ch = pieceAt(r, c)
                            if (ch != null) {
                                Text(
                                    text = ch,
                                    fontSize = 26.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
