package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.game.engine.GameViewModel
import com.example.game.ui.MathraAdventureApp
import com.example.ui.theme.MathraAdventureTheme

class MainActivity : ComponentActivity() {

    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBarsForLandscapeGame()
        setContent {
            MathraAdventureTheme {
                MathraAdventureApp(viewModel = gameViewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBarsForLandscapeGame()
        gameViewModel.onAppResume()
    }

    override fun onPause() {
        super.onPause()
        gameViewModel.onAppPause()
    }

    private fun hideSystemBarsForLandscapeGame() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
