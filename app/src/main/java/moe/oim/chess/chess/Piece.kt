package moe.oim.chess.chess

import moe.oim.chess.R

enum class ChessPieceType {
    PAWN, ROOK, KNIGHT, BISHOP, QUEEN, KING
}

enum class ChessPieceColor {
    WHITE, BLACK
}

data class ChessPiece(
    val type: ChessPieceType,
    val color: ChessPieceColor
) {
    fun getDrawableResource(): Int {
        val colorPrefix = if (color == ChessPieceColor.WHITE) "w" else "b"
        val pieceCode = when (type) {
            ChessPieceType.PAWN -> "p"
            ChessPieceType.ROOK -> "r"
            ChessPieceType.KNIGHT -> "n"
            ChessPieceType.BISHOP -> "b"
            ChessPieceType.QUEEN -> "q"
            ChessPieceType.KING -> "k"
        }
        val resourceName = "${colorPrefix}${pieceCode}"
        return when (resourceName) {
            "wp" -> R.drawable.wp
            "wr" -> R.drawable.wr
            "wn" -> R.drawable.wn
            "wb" -> R.drawable.wb
            "wq" -> R.drawable.wq
            "wk" -> R.drawable.wk
            "bp" -> R.drawable.bp
            "br" -> R.drawable.br
            "bn" -> R.drawable.bn
            "bb" -> R.drawable.bb
            "bq" -> R.drawable.bq
            "bk" -> R.drawable.bk
            else -> R.drawable.wp
        }
    }
}