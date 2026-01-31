package moe.oim.chess

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import moe.oim.chess.ui.ChessBoardScreen
import moe.oim.chess.ui.theme.Background
import moe.oim.chess.ui.theme.ChessTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 配置全屏模式
        setupFullScreen()

        setContent {
            ChessTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Background
                ) {
                    ChessBoardScreen()
                }
            }
        }
    }

    private fun setupFullScreen() {
        // 让内容绘制到系统栏后面
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // 获取 WindowInsetsController
        val controller = WindowInsetsControllerCompat(window, window.decorView)

        // 隐藏系统栏（状态栏和导航栏）
        controller.hide(WindowInsetsCompat.Type.systemBars())

        // 配置系统栏行为：滑动时临时显示
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

@Preview(showBackground = true)
@Composable
fun ChessBoardPreview() {
    ChessTheme {
        ChessBoardScreen()
    }
}