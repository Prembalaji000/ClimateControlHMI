package com.example.climatecontrolhmi

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class ClimateControlViewModel(
    application: Application
): AndroidViewModel(application) {

    private val viewModelState = MutableStateFlow(
        MyViewModelState(
            isLoading = false
        )
    )

    val uiState = viewModelState
        .map { it.uiState() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, viewModelState.value.uiState())

    fun execute(
        action: ClimateAction
    ) {
        viewModelScope.launch {
            val current = viewModelState.value
            if (!current.isConnected) {
                viewModelState.update {
                    it.copy(
                        errorMessage = "Vehicle disconnected"
                    )
                }
            }

            val allowedWhenOff = action is ClimateAction.TogglePower ||
                    action is ClimateAction.SetSeatHeating

            if (!current.isPowerOn && !allowedWhenOff) {
                viewModelState.update {
                    it.copy(
                        errorMessage = "HVAC power is off"
                    )
                }
            }

            delay(250.milliseconds)

            if (!viewModelState.value.isConnected) {
                viewModelState.update {
                    it.copy(
                        errorMessage = "Vehicle connection lost"
                    )
                }
            }

            viewModelState.update { state ->
                when (action) {
                    is ClimateAction.SetTemperature -> {
                        val temperature = action.temperature.coerceIn(
                            state.minTemperature,
                            state.maxTemperature
                        )
                        when {
                            state.isSyncEnabled -> {
                                state.copy(
                                    leftTemperature = temperature,
                                    rightTemperature = temperature
                                )
                            }

                            action.zone == ClimateZone.FRONT_LEFT -> {
                                state.copy(
                                    leftTemperature = temperature
                                )
                            }

                            else -> {
                                state.copy(
                                    rightTemperature = temperature
                                )
                            }
                        }
                    }

                    is ClimateAction.SetFanSpeed -> {
                        state.copy(
                            fanSpeed = action.speed
                                .coerceIn(
                                    0,
                                    state.maxFanSpeed
                                ),
                            isAutoMode = false
                        )
                    }

                    is ClimateAction.SetAirDirection -> {
                        state.copy(
                            airDirection = action.direction,
                            isAutoMode = false
                        )
                    }

                    is ClimateAction.SetSeatHeating -> {
                        val level = action.level.coerceIn(0, 3)
                        if (action.zone == ClimateZone.FRONT_LEFT) {
                            state.copy(
                                leftSeatHeating = level
                            )
                        } else {
                            state.copy(
                                rightSeatHeating = level
                            )
                        }
                    }

                    ClimateAction.TogglePower -> {
                        state.copy(
                            isPowerOn = !state.isPowerOn
                        )
                    }

                    ClimateAction.ToggleAc -> {
                        state.copy(
                            isAcOn = !state.isAcOn
                        )
                    }

                    ClimateAction.ToggleAuto -> {
                        state.copy(
                            isAutoMode = !state.isAutoMode
                        )
                    }

                    ClimateAction.ToggleSync -> {
                        val enabled = !state.isSyncEnabled
                        state.copy(
                            isSyncEnabled = enabled,
                            rightTemperature = if (enabled) {
                                state.leftTemperature
                            } else {
                                state.rightTemperature
                            }
                        )
                    }

                    ClimateAction.ToggleRecirculation -> {
                        state.copy(
                            isRecirculationOn = !state.isRecirculationOn
                        )
                    }

                    ClimateAction.ToggleDefrost -> {
                        state.copy(
                            isDefrostOn = !state.isDefrostOn
                        )
                    }
                }
            }
        }
    }

    fun setConnectionStatus(
        connected: Boolean
    ) {
        viewModelState.update {
            it.copy(isConnected = connected)
        }
    }

}

data class MyViewModelState(
    val isLoading: Boolean? = false,
    val isPowerOn: Boolean = true,
    val leftTemperature: Float = 22f,
    val rightTemperature: Float = 24f,
    val minTemperature: Float = 16f,
    val maxTemperature: Float = 30f,
    val temperatureStep: Float = 0.5f,
    val fanSpeed: Int = 3,
    val maxFanSpeed: Int = 7,
    val isAcOn: Boolean = true,
    val isAutoMode: Boolean = false,
    val isSyncEnabled: Boolean = false,
    val isRecirculationOn: Boolean = false,
    val isDefrostOn: Boolean = false,
    val airDirection: AirDirection = AirDirection.FACE,
    val leftSeatHeating: Int = 0,
    val rightSeatHeating: Int = 0,
    val outsideTemperature: Float = 35f,
    val isConnected: Boolean = true,
    val pendingAction: ClimateAction? = null,
    val errorMessage: String? = null
){
    fun uiState() = MyUiState(
        isLoading = isLoading,
        isPowerOn = isPowerOn,
        leftSeatHeating = leftSeatHeating,
        rightSeatHeating = rightSeatHeating,
        minTemperature = minTemperature,
        maxTemperature = maxTemperature,
        temperatureStep = temperatureStep,
        fanSpeed = fanSpeed,
        maxFanSpeed = maxFanSpeed,
        isAcOn = isAcOn,
        isSyncEnabled = isSyncEnabled,
        isRecirculationOn = isRecirculationOn,
        isDefrostOn = isDefrostOn,
        airDirection = airDirection,
        leftTemperature = leftTemperature,
        rightTemperature = rightTemperature,
        outsideTemperature = outsideTemperature,
        isConnected = isConnected,
        pendingAction = pendingAction,
        errorMessage = errorMessage,
        isAutoMode = isAutoMode
    )
}

data class MyUiState(
    val isLoading: Boolean?,
    val isPowerOn: Boolean,
    val leftTemperature: Float,
    val rightTemperature: Float,
    val minTemperature: Float,
    val maxTemperature: Float,
    val temperatureStep: Float,
    val fanSpeed: Int,
    val maxFanSpeed: Int,
    val isAcOn: Boolean,
    val isAutoMode: Boolean,
    val isSyncEnabled: Boolean,
    val isRecirculationOn: Boolean,
    val isDefrostOn: Boolean,
    val airDirection: AirDirection,
    val leftSeatHeating: Int,
    val rightSeatHeating: Int,
    val outsideTemperature: Float,
    val isConnected: Boolean,
    val pendingAction: ClimateAction?,
    val errorMessage: String?
)

enum class ClimateZone {
    FRONT_LEFT,
    FRONT_RIGHT
}

enum class AirDirection {
    FACE,
    FEET,
    FACE_AND_FEET,
    DEFROST
}