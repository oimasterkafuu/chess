package moe.oim.chess.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import moe.oim.chess.chess.ChessPiece

@Composable
fun ChessPiece(
    piece: ChessPiece,
    isWhiteTurn: Boolean,
    isMatedKing: Boolean = false,
    modifier: Modifier = Modifier
) {
    // 白方回合时棋子正常（0度），黑方回合时所有棋子翻转180度
    val rotation = if (isWhiteTurn) 0f else 180f
    
    // 如果是被将死的王，额外逆时针旋转90度
    val extraRotation = if (isMatedKing) -90f else 0f
    
    val totalRotation = rotation + extraRotation

    Image(
        painter = painterResource(id = piece.getDrawableResource()),
        contentDescription = "${piece.color.name.lowercase()} ${piece.type.name.lowercase()}",
        modifier = modifier
            .rotate(totalRotation)
            .size(40.dp),
        contentScale = ContentScale.Fit,
        colorFilter = null
    )
}