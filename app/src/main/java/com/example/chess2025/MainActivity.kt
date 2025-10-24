package com.example.chess2025

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chess2025.model.Square
import com.example.chess2025.viewmodel.ChessViewModel
import com.example.chess2025.boardui.ChessBoard
import com.example.chess2025.boardui.PromotionDialog   // 🆕 추가
import com.example.chess2025.model.unicode

// (Activity)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChessApp()
        }
    }
}

// 전체 UI 구성
@Composable
fun ChessApp(vm: ChessViewModel = viewModel()) {
    val state by vm.state.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Chess 2025",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(6.dp))

            // 현재 상태 텍스트 (체크, 체크메이트 등)
            Text(
                text = state.statusText,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(12.dp))

            // 체스판 표시
            ChessBoard(
                selected = state.selected,
                legalTargets = state.legalTargets,
                recommendedFrom = state.recommendedFrom,
                recommendedTo = state.recommendedTo,
                castleTargets = state.castleTargets,
                enPassantTargets = state.enPassantTargets,
                checkmatedKing = state.checkmatedKing,
                pieceAt = { r, c -> state.board.pieceAt(Square(r, c))?.unicode() },
                onSquare = { r, c -> vm.onSquareTap(Square(r, c)) }
            )

            // 체스판 아래의 빈 공간
            Spacer(Modifier.height(32.dp))

            // 추천 버튼
            Button(
                onClick = { vm.getRecommendedMove() },
                modifier = Modifier
                    .width(180.dp)
            ) {
                Text("Recommend Move")
            }

            // 버튼 사이 간격
            Spacer(Modifier.height(32.dp))

            // 리셋 버튼
            Button(
                onClick = { vm.reset() },
                modifier = Modifier
                    .width(180.dp)
            ) {
                Text("Reset")
            }

            // 화면 최하단 여백
            Spacer(Modifier.height(24.dp))

        }

        // 프로모션 선택 Dialog 표시
        if (state.promotionPending) {
            PromotionDialog { type ->
                vm.onPromote(type)
            }
        }
    }
}
