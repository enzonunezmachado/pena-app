package com.pena.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.pena.app.ui.PenaScreen
import com.pena.app.ui.PenaViewModel
import com.pena.app.ui.theme.DarkBackground
import com.pena.app.ui.theme.PenaTheme

class MainActivity : ComponentActivity() {

    private val viewModel: PenaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PenaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkBackground
                ) {
                    PenaScreen(viewModel = viewModel)
                }
            }
        }
    }
}
