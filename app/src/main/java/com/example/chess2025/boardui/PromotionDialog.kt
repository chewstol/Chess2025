package com.example.chess2025.boardui


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess2025.model.PieceType

@Composable
fun PromotionDialog(
    onSelect: (PieceType) -> Unit
) {
    AlertDialog(
        onDismissRequest = { },
        confirmButton = {},
        title = { Text("Choose a promotion piece") },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(
                    PieceType.QUEEN to "♕",
                    PieceType.ROOK to "♖",
                    PieceType.BISHOP to "♗",
                    PieceType.KNIGHT to "♘"
                ).forEach { (type, symbol) ->
                    Text(
                        text = symbol,
                        fontSize = 32.sp,
                        modifier = Modifier
                            .clickable { onSelect(type) }
                            .padding(8.dp)
                    )
                }
            }
        }
    )
}
