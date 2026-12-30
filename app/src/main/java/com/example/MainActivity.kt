package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.ColonyApp
import com.example.ui.ColonyViewModel
import com.example.ui.theme.AresColonyTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ColonyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            AresColonyTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                ColonyApp(uiState = uiState, viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        viewModel.onPauseLifecycle()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeLifecycle()
    }
}
