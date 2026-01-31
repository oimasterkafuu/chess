package moe.oim.chess.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.PieceType
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import moe.oim.chess.R
import moe.oim.chess.chess.BoardState
import moe.oim.chess.chess.ChessPieceColor
import moe.oim.chess.chess.ChessPieceType
import moe.oim.chess.ui.components.ChessBoard
import moe.oim.chess.ui.theme.Background
import moe.oim.chess.ui.theme.OnBackground

// 升变选择
enum class PromotionChoice {
    QUEEN,
    ROOK,
    BISHOP,
    KNIGHT
}

// 升变移动信息
data class PromotionMove(
    val from: Square,
    val to: Square,
    val isWhite: Boolean
)

@Composable
fun ChessBoardScreen() {
    var boardState by remember { mutableStateOf(BoardState()) }
    var pendingPromotion by remember { mutableStateOf<PromotionMove?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // 棋盘（填满宽度）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .align(Alignment.Center)
        ) {
            ChessBoard(
                boardState = boardState,
                onSquareClick = { square ->
                    // 如果正在等待升变选择，忽略其他点击
                    if (pendingPromotion != null) return@ChessBoard
                    
                    val selectedSquare = boardState.selectedSquare
                    
                    // 如果已选择棋子，检查是否是升变移动
                    if (selectedSquare != null && square in boardState.validMoves) {
                        val selectedPiece = boardState.getPieceAt(selectedSquare)
                        
                        // 检查是否是兵的升变移动
                        if (selectedPiece?.type == ChessPieceType.PAWN) {
                            val isWhitePawn = selectedPiece.color == ChessPieceColor.WHITE
                            val targetRank = square.rank.name
                            
                            // 白兵到达第8行或黑兵到达第1行
                            val isPromotion = if (isWhitePawn) {
                                targetRank == "RANK_8"
                            } else {
                                targetRank == "RANK_1"
                            }
                            
                            if (isPromotion) {
                                // 保存升变移动信息
                                pendingPromotion = PromotionMove(selectedSquare, square, isWhitePawn)
                                return@ChessBoard
                            }
                        }
                    }
                    
                    // 普通移动
                    boardState = boardState.selectSquare(square)
                }
            )
        }

        // 顶部黑方控制区域
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // 黑方回合文字（反转）
            Text(
                text = if (boardState.isWhiteTurn) "白方回合" else "黑方回合",
                fontSize = 12.sp,
                color = OnBackground,
                modifier = Modifier.rotate(180f)
            )
            // 黑方重置按钮
            Button(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = OnBackground,
                    contentColor = Background
                ),
                modifier = Modifier
                    .height(36.dp)
                    .rotate(180f)
            ) {
                Text(text = "重置棋盘", fontSize = 12.sp)
            }
        }

        // 底部白方控制区域
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // 白方重置按钮
            Button(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = OnBackground,
                    contentColor = Background
                ),
                modifier = Modifier.height(36.dp)
            ) {
                Text(text = "重置棋盘", fontSize = 12.sp)
            }
            // 白方回合文字
            Text(
                text = if (boardState.isWhiteTurn) "白方回合" else "黑方回合",
                fontSize = 12.sp,
                color = OnBackground
            )
        }

        // 升变菜单
        if (pendingPromotion != null) {
            val promotionMove = pendingPromotion!!
            PromotionMenu(
                isWhite = promotionMove.isWhite,
                onClick = { choice ->
                    // 执行升变移动
                    boardState = boardState.makePromotionMove(promotionMove.from, promotionMove.to, choice)
                    pendingPromotion = null
                }
            )
        }

        // 重置弹窗
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("确认重置") },
                text = { Text("确定要重置棋盘吗？") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            boardState = BoardState()
                            pendingPromotion = null
                            showResetDialog = false
                        }
                    ) {
                        Text("确定")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }
    }
}

@Composable
fun PromotionMenu(
    isWhite: Boolean,
    onClick: (PromotionChoice) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .padding(bottom = if (isWhite) 100.dp else 0.dp)
            .padding(top = if (!isWhite) 100.dp else 0.dp),
        contentAlignment = if (isWhite) Alignment.BottomCenter else Alignment.TopCenter
    ) {
        Row(
            modifier = Modifier
                .background(Color(0xFFF0F0F0), RoundedCornerShape(8.dp))
                .padding(10.dp)
                .then(if (!isWhite) Modifier.rotate(180f) else Modifier),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(
                PromotionChoice.QUEEN to if (isWhite) "wq" else "bq",
                PromotionChoice.ROOK to if (isWhite) "wr" else "br",
                PromotionChoice.BISHOP to if (isWhite) "wb" else "bb",
                PromotionChoice.KNIGHT to if (isWhite) "wn" else "bn"
            ).forEach { (choice, imageName) ->
                Box(
                    modifier = Modifier
                        .size(55.dp)
                        .background(Color.White, RoundedCornerShape(4.dp))
                        .clickable { onClick(choice) }
                ) {
                    Image(
                        painter = painterResource(
                            id = getDrawableResourceName(imageName)
                        ),
                        contentDescription = choice.name,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

// 扩展函数：执行升变移动
fun BoardState.makePromotionMove(from: Square, to: Square, choice: PromotionChoice): BoardState {
    val pieceType = when (choice) {
        PromotionChoice.QUEEN -> PieceType.QUEEN
        PromotionChoice.ROOK -> PieceType.ROOK
        PromotionChoice.BISHOP -> PieceType.BISHOP
        PromotionChoice.KNIGHT -> PieceType.KNIGHT
    }
    
    // 使用完整的 SAN 记谱法：例如 "a8=Q"
    val san = "${to.name.lowercase()}=${when (choice) {
        PromotionChoice.QUEEN -> "Q"
        PromotionChoice.ROOK -> "R"
        PromotionChoice.BISHOP -> "B"
        PromotionChoice.KNIGHT -> "N"
    }}"
    
    val newBoard = board.clone()
    val side = if (isWhiteTurn) Side.WHITE else Side.BLACK
    
    // 检查移动是否合法
    val legalMoves = newBoard.legalMoves()
    val validMove = legalMoves.find { 
        it.from == from && 
        it.to == to && 
        it.promotion?.pieceType == pieceType
    }
    
    if (validMove != null) {
        newBoard.doMove(validMove)
    } else {
        // 如果找不到精确匹配，尝试使用 SAN
        try {
            newBoard.doMove(san)
        } catch (e: Exception) {
            // 如果 SAN 失败，尝试构建移动
            val promotionPiece = Piece.make(side, pieceType)
            val move = com.github.bhlangonijr.chesslib.move.Move(from, to, promotionPiece)
            if (legalMoves.contains(move)) {
                newBoard.doMove(move)
            }
        }
    }
    
    val newIsWhiteTurn = newBoard.sideToMove == Side.WHITE
    val newIsGameOver = newBoard.isDraw || newBoard.isMated || newBoard.isStaleMate
    val newGameResult = when {
        newBoard.isMated -> if (newIsWhiteTurn) "黑方获胜" else "白方获胜"
        newBoard.isDraw || newBoard.isStaleMate -> "平局"
        else -> null
    }
    
    return BoardState(
        board = newBoard,
        selectedSquare = null,
        validMoves = emptyList(),
        isWhiteTurn = newIsWhiteTurn,
        isGameOver = newIsGameOver,
        gameResult = newGameResult
    )
}

// 获取棋子图片资源名称
fun getDrawableResourceName(name: String): Int {
    return when (name) {
        "wk" -> R.drawable.wk
        "wq" -> R.drawable.wq
        "wr" -> R.drawable.wr
        "wb" -> R.drawable.wb
        "wn" -> R.drawable.wn
        "wp" -> R.drawable.wp
        "bk" -> R.drawable.bk
        "bq" -> R.drawable.bq
        "br" -> R.drawable.br
        "bb" -> R.drawable.bb
        "bn" -> R.drawable.bn
        "bp" -> R.drawable.bp
        else -> R.drawable.wq
    }
}