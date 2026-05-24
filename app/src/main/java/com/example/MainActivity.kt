package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.EntranceScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ObsidianBlack
import com.example.ui.viewmodel.AeroPredictorViewModel
import com.example.ui.viewmodel.ScreenState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable edge-to-edge drawing for premium immersive cinematic viewing
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: AeroPredictorViewModel = viewModel()
                val screenState by viewModel.screenState.collectAsState()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ObsidianBlack
                ) {
                    Crossfade(
                        targetState = screenState,
                        animationSpec = tween(600),
                        label = "cinematic_screen_transition"
                    ) { state ->
                        when (state) {
                            is ScreenState.Entrance -> {
                                EntranceScreen(
                                    viewModel = viewModel,
                                    onEnterClick = { name, phone ->
                                        viewModel.enterAnalysis(name, phone)
                                    }
                                )
                            }
                            is ScreenState.Analysis -> {
                                AnalysisScreen(
                                    viewModel = viewModel,
                                    userName = state.userName,
                                    phoneNumber = state.phoneNumber,
                                    onBackClick = {
                                        viewModel.logout()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
