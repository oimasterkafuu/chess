package moe.oim.chess.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// 墨水屏风格 - 纯灰度配色方案
private val EInkColorScheme = lightColorScheme(
    primary = BlackPiece,
    secondary = SelectedSquare,
    tertiary = ValidMove,
    background = Background,
    surface = Surface,
    onPrimary = WhitePiece,
    onSecondary = OnBackground,
    onTertiary = OnBackground,
    onBackground = OnBackground,
    onSurface = OnSurface
)

@Composable
fun ChessTheme(
    content: @Composable () -> Unit
) {
    // 墨水屏应用始终使用灰度配色方案
    MaterialTheme(
        colorScheme = EInkColorScheme,
        typography = Typography,
        content = content
    )
}