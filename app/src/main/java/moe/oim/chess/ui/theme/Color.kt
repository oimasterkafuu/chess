package moe.oim.chess.ui.theme

import androidx.compose.ui.graphics.Color

// 墨水屏风格 - 纯灰度配色方案

// 棋子颜色
val WhitePiece = Color(0xFFFFFFFF)  // 纯白棋子
val BlackPiece = Color(0xFF000000)  // 纯黑棋子
val PieceOutline = Color(0xFF000000)  // 黑色轮廓

// 棋盘颜色
val WhiteSquare = Color(0xFFFFFFFF)  // 白格纯白
val BlackSquare = Color(0xFFD0D0D0)  // 黑格浅灰（避免纯黑，保持可读性）
val BoardBackground = Color(0xFFE8E8E8)  // 灰白背景

// 高亮颜色
val SelectedSquare = Color(0xFFA0A0A0)  // 选中格中灰
val ValidMove = Color(0xFF909090)  // 可移动位置提示
val LastMove = Color(0xFFB0B0B0)  // 上一走棋提示

// 系统颜色
val Background = Color(0xFFFFFFFF)  // 背景色（与白格相同）
val Surface = Color(0xFFFFFFFF)  // 表面色
val OnBackground = Color(0xFF000000)  // 背景文字
val OnSurface = Color(0xFF000000)  // 表面文字