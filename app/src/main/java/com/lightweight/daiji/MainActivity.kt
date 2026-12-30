package com.lightweight.daiji

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lightweight.daiji.ui.DaijiScreen
import com.lightweight.daiji.ui.DaijiViewModel
import com.lightweight.daiji.ui.theme.LightweightSeriesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: DaijiViewModel = viewModel()
            val state by vm.uiState.collectAsState()
            LightweightSeriesTheme(
                accent = state.accent,
                themeMode = state.preferences.themeMode,
                fontSizeScale = state.preferences.fontSizeScale
            ) {
                DaijiScreen(viewModel = vm)
            }
        }
    }
}
