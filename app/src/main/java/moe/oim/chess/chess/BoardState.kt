package moe.oim.chess.chess

import com.github.bhlangonijr.chesslib.*
import com.github.bhlangonijr.chesslib.move.Move

data class BoardState(
    val board: Board = Board(),
    val selectedSquare: Square? = null,
    val validMoves: List<Square> = emptyList(),
    val isWhiteTurn: Boolean = true,
    val isGameOver: Boolean = false,
    val gameResult: String? = null
) {
    fun getPieceAt(square: Square): ChessPiece? {
        val piece = board.getPiece(square)
        if (piece.pieceType == com.github.bhlangonijr.chesslib.PieceType.NONE) return null

        val pieceType = when (piece.pieceType) {
            com.github.bhlangonijr.chesslib.PieceType.PAWN -> ChessPieceType.PAWN
            com.github.bhlangonijr.chesslib.PieceType.ROOK -> ChessPieceType.ROOK
            com.github.bhlangonijr.chesslib.PieceType.KNIGHT -> ChessPieceType.KNIGHT
            com.github.bhlangonijr.chesslib.PieceType.BISHOP -> ChessPieceType.BISHOP
            com.github.bhlangonijr.chesslib.PieceType.QUEEN -> ChessPieceType.QUEEN
            com.github.bhlangonijr.chesslib.PieceType.KING -> ChessPieceType.KING
            else -> return null
        }

        val pieceColor = if (piece.pieceSide == Side.WHITE) ChessPieceColor.WHITE else ChessPieceColor.BLACK
        return ChessPiece(pieceType, pieceColor)
    }

    fun getLegalMoves(square: Square): List<Square> {
        return board.legalMoves()
            .filter { it.from == square }
            .map { it.to }
    }

    fun makeMove(from: Square, to: Square): BoardState {
        val move = Move(from, to)
        return if (board.legalMoves().contains(move)) {
            val newBoard = board.clone()
            newBoard.doMove(move)
            val newIsWhiteTurn = newBoard.sideToMove == Side.WHITE
            val newIsGameOver = newBoard.isDraw || newBoard.isMated || newBoard.isStaleMate
            val newGameResult = when {
                newBoard.isMated -> if (newIsWhiteTurn) "黑方获胜" else "白方获胜"
                newBoard.isDraw || newBoard.isStaleMate -> "平局"
                else -> null
            }
            BoardState(
                board = newBoard,
                selectedSquare = null,
                validMoves = emptyList(),
                isWhiteTurn = newIsWhiteTurn,
                isGameOver = newIsGameOver,
                gameResult = newGameResult
            )
        } else {
            this
        }
    }

    fun selectSquare(square: Square): BoardState {
        if (selectedSquare == square) {
            return copy(selectedSquare = null, validMoves = emptyList())
        }

        val pieceAtSquare = getPieceAt(square)
        if (pieceAtSquare == null) {
            return if (square in validMoves) {
                makeMove(selectedSquare!!, square)
            } else {
                this
            }
        }

        val isCurrentPlayerPiece = (pieceAtSquare.color == ChessPieceColor.WHITE && isWhiteTurn) ||
                                   (pieceAtSquare.color == ChessPieceColor.BLACK && !isWhiteTurn)

        return if (isCurrentPlayerPiece) {
            copy(
                selectedSquare = square,
                validMoves = getLegalMoves(square)
            )
        } else if (square in validMoves) {
            makeMove(selectedSquare!!, square)
        } else {
            this
        }
    }

    // 获取被将军一方的国王位置
    fun getCheckedKingSquare(): Square? {
        val sideToMove = board.sideToMove
        
        // 如果游戏已经结束（将死或和棋），不显示将军提示
        if (isGameOver) return null
        
        // 找到国王位置
        val squares = Square.values()
        var kingSquare: Square? = null
        
        for (square in squares) {
            val piece = board.getPiece(square)
            if (piece.pieceType == com.github.bhlangonijr.chesslib.PieceType.KING && 
                piece.pieceSide == sideToMove) {
                kingSquare = square
                break
            }
        }
        
        if (kingSquare == null) return null
        
        // 检查国王是否被攻击
        val opponentSide = if (sideToMove == Side.WHITE) Side.BLACK else Side.WHITE
        
        // 使用对手的所有合法移动，检查是否有移动的终点是国王位置
        val allMoves = board.legalMoves()
        val isAttacked = allMoves.any { move ->
            board.getPiece(move.from).pieceSide == opponentSide && move.to == kingSquare
        }
        
        return if (isAttacked) kingSquare else null
    }

    // 获取所有国王的位置（用于将军提示）
    fun getAllKingSquares(): List<Square> {
        val checkedKing = getCheckedKingSquare()
        return if (checkedKing != null) listOf(checkedKing) else emptyList()
    }
    
    // 获取被将死的王的位置
    fun getMatedKingSquare(): Square? {
        // 只有在将死时才返回被将死的王的位置
        if (!isGameOver || gameResult == null) return null
        
        // 检查是否是将死（而不是平局）
        if (!board.isMated) return null
        
        // 找到被将死一方的国王
        val sideToMove = board.sideToMove
        val squares = Square.values()
        
        for (square in squares) {
            val piece = board.getPiece(square)
            if (piece.pieceType == com.github.bhlangonijr.chesslib.PieceType.KING && 
                piece.pieceSide == sideToMove) {
                return square
            }
        }
        
        return null
    }
}