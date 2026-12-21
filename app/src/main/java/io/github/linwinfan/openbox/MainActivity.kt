package io.github.linwinfan.openbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import io.github.linwinfan.openbox.ui.MainScreen
import io.github.linwinfan.openbox.ui.MainViewModel
import io.github.linwinfan.openbox.ui.theme.OpenBoxTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OpenBoxTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
