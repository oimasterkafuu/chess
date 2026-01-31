package moe.oim.chess.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.github.bhlangonijr.chesslib.Square
import moe.oim.chess.chess.BoardState
import moe.oim.chess.ui.theme.*

@Composable
fun ChessBoard(
    boardState: BoardState,
    onSquareClick: (Square) -> Unit,
    modifier: Modifier = Modifier
) {
    var dragStartSquare = remember { mutableStateOf<Square?>(null) }
    val checkedKingSquare = boardState.getCheckedKingSquare()
    val matedKingSquare = boardState.getMatedKingSquare()
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .aspectRatio(1f)
    ) {
        // 棋盘内容
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxSize()
        ) {
            val squares = Square.values()
            for (row in 0..7) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.weight(1f)
                ) {
                    for (col in 0..7) {
                        val squareIndex = (7 - row) * 8 + col
                        val square = squares[squareIndex]
                        val isBlackSquare = (row + col) % 2 == 1
                        val isSelected = boardState.selectedSquare == square
                        val isValidMove = square in boardState.validMoves
                        val allKingSquares = boardState.getAllKingSquares()
                        val isCheckedKing = square in allKingSquares

                        val squareColor = when {
                            isSelected -> SelectedSquare
                            isBlackSquare -> BlackSquare
                            else -> WhiteSquare
                        }

                        val piece = boardState.getPieceAt(square)

                        ChessSquare(
                            square = square,
                            piece = piece,
                            squareColor = squareColor,
                            isWhiteTurn = boardState.isWhiteTurn,
                            isValidMove = isValidMove,
                            isCheckedKing = isCheckedKing,
                            isMatedKing = square == matedKingSquare,
                            dragStartSquare = dragStartSquare.value,
                            onDragStart = { if (piece != null) dragStartSquare.value = square },
                            onDragEnd = { targetSquare ->
                                val start = dragStartSquare.value
                                if (start != null && start != targetSquare) {
                                    onSquareClick(start)
                                    onSquareClick(targetSquare)
                                }
                                dragStartSquare.value = null
                            },
                            onClick = { onSquareClick(square) },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChessSquare(
    square: com.github.bhlangonijr.chesslib.Square,
    piece: moe.oim.chess.chess.ChessPiece?,
    squareColor: Color,
    isWhiteTurn: Boolean,
    isValidMove: Boolean,
    isCheckedKing: Boolean,
    isMatedKing: Boolean,
    dragStartSquare: com.github.bhlangonijr.chesslib.Square?,
    onDragStart: () -> Unit,
    onDragEnd: (com.github.bhlangonijr.chesslib.Square) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(squareColor)
            .clickable(onClick = onClick)
            .pointerInput(square) {
                detectDragGestures(
                    onDragStart = { if (dragStartSquare == null) onDragStart() },
                    onDrag = { change, _ -> change.consume() },
                    onDragEnd = { onDragEnd(square) },
                    onDragCancel = { onDragEnd(square) }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        piece?.let {
            ChessPiece(
                piece = it,
                isWhiteTurn = isWhiteTurn,
                isMatedKing = isMatedKing,
                modifier = Modifier
                    .fillMaxSize(0.8f)
                    .aspectRatio(1f)
            )
        }
        
        // 将军提示：在被将军的国王位置显示半透明实心圆灰色叠加层
        if (isCheckedKing) {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.85f)
                    .background(
                        Color(0x80999999),  // 半透明灰色
                        CircleShape
                    )
            )
        }
        
        // 在可走位置显示标记
        if (isValidMove) {
            if (piece != null) {
                // 吃子：显示圈起来的圆圈，将被吃的棋子圈起来
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.95f)
                        .drawBehind {
                            drawCircle(
                                color = Color(0xFF999999),
                                style = Stroke(width = 7.dp.toPx())
                            )
                        }
                )
            } else {
                // 普通走法：显示小圆点
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(
                            Color(0xFF999999),
                            CircleShape
                        )
                        .drawBehind {
                            drawCircle(
                                color = Color(0xFF999999),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                )
            }
        }
    }
}