package com.example.climatecontrolhmi.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.climatecontrolhmi.ClimateControlViewModel

@Composable
fun ClimateControlScreenRouter(
    viewModel: ClimateControlViewModel
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ClimateScreen(
        state = uiState,
        onAction = { viewModel.execute(it) }
    )
}