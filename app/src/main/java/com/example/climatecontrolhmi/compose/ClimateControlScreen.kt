package com.example.climatecontrolhmi.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.climatecontrolhmi.AirDirection
import com.example.climatecontrolhmi.ClimateAction
import com.example.climatecontrolhmi.ClimateZone
import com.example.climatecontrolhmi.MyUiState


@Composable
fun ClimateScreen(
    state: MyUiState,
    onAction: (ClimateAction) -> Unit
) {
    val canSendCommand = state.isConnected && state.pendingAction == null
    val climateEnabled = canSendCommand && state.isPowerOn

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        val isWide = maxWidth >= 840.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Climate Control",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Text(
                        text = if (state.isConnected) {
                            "Outside: " +
                                    "${state.outsideTemperature}°C"
                        } else {
                            "Vehicle disconnected"
                        }
                    )
                }

                Button(
                    enabled = canSendCommand,
                    onClick = {
                        onAction(
                            ClimateAction.TogglePower
                        )
                    }
                ) {
                    Text(
                        if (state.isPowerOn) {
                            "Power ON"
                        } else {
                            "Power OFF"
                        }
                    )
                }
            }

            if (state.pendingAction != null) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Waiting for vehicle response")
            }

            state.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (!state.isConnected) {
                Text(
                    text = "Displayed settings may be stale",
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZoneTemperatureControl(
                        zone = ClimateZone.FRONT_LEFT,
                        leftTemperature = state.leftTemperature,
                        rightTemperature = state.rightTemperature,
                        minTemperature = state.minTemperature,
                        maxTemperature = state.maxTemperature,
                        temperatureStep = state.temperatureStep,
                        enabled = climateEnabled,
                        onAction = onAction,
                        modifier = Modifier.weight(1f)
                    )

                    ClimateToggle(
                        title = "SYNC",
                        isSelected = state.isSyncEnabled,
                        enabled = climateEnabled,
                        onClick = {
                            onAction(
                                ClimateAction.ToggleSync
                            )
                        }
                    )

                    ZoneTemperatureControl(
                        zone = ClimateZone.FRONT_RIGHT,
                        leftTemperature = state.leftTemperature,
                        rightTemperature = state.rightTemperature,
                        minTemperature = state.minTemperature,
                        maxTemperature = state.maxTemperature,
                        temperatureStep = state.temperatureStep,
                        enabled = climateEnabled && !state.isSyncEnabled,
                        onAction = onAction,
                        modifier = Modifier.weight(1f)
                    )
                }

            } else {
                ZoneTemperatureControl(
                    zone = ClimateZone.FRONT_LEFT,
                    leftTemperature = state.leftTemperature,
                    rightTemperature = state.rightTemperature,
                    minTemperature = state.minTemperature,
                    maxTemperature = state.maxTemperature,
                    temperatureStep = state.temperatureStep,
                    enabled = climateEnabled,
                    onAction = onAction,
                    modifier = Modifier.fillMaxWidth()
                )

                ZoneTemperatureControl(
                    zone = ClimateZone.FRONT_RIGHT,
                    leftTemperature = state.leftTemperature,
                    rightTemperature = state.rightTemperature,
                    minTemperature = state.minTemperature,
                    maxTemperature = state.maxTemperature,
                    temperatureStep = state.temperatureStep,
                    enabled = climateEnabled && !state.isSyncEnabled,
                    onAction = onAction,
                    modifier = Modifier.fillMaxWidth()
                )

                ClimateToggle(
                    title = "SYNC",
                    isSelected = state.isSyncEnabled,
                    enabled = climateEnabled,
                    onClick = {
                        onAction(
                            ClimateAction.ToggleSync
                        )
                    }
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                ClimateToggle(
                    title = "A/C",
                    isSelected = state.isAcOn,
                    enabled = climateEnabled,
                    onClick = {
                        onAction(ClimateAction.ToggleAc)
                    }
                )

                ClimateToggle(
                    title = "AUTO",
                    isSelected = state.isAutoMode,
                    enabled = climateEnabled,
                    onClick = {
                        onAction(ClimateAction.ToggleAuto)
                    }
                )

                ClimateToggle(
                    title = "Recirculation",
                    isSelected = state.isRecirculationOn,
                    enabled = climateEnabled,
                    onClick = {
                        onAction(
                            ClimateAction.ToggleRecirculation
                        )
                    }
                )

                ClimateToggle(
                    title = "Front defrost",
                    isSelected = state.isDefrostOn,
                    enabled = climateEnabled,
                    onClick = {
                        onAction(
                            ClimateAction.ToggleDefrost
                        )
                    }
                )
            }

            HorizontalDivider()

            FanSpeedControl(
                fanSpeed = if (state.isPowerOn) {
                    state.fanSpeed
                } else {
                    0
                },
                maxFanSpeed = state.maxFanSpeed,
                enabled = climateEnabled,
                isAutoMode = state.isAutoMode,
                onFanSpeedChange = { speed ->
                    onAction(
                        ClimateAction.SetFanSpeed(speed)
                    )
                }
            )

            Text(
                text = "Air distribution",
                style = MaterialTheme.typography.titleMedium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                AirDirection.entries.forEach { direction ->
                    val title = when (direction) {
                        AirDirection.FACE -> "Face"
                        AirDirection.FEET -> "Feet"
                        AirDirection.FACE_AND_FEET -> "Face + Feet"
                        AirDirection.DEFROST -> "Windshield"
                    }

                    ClimateToggle(
                        title = title,
                        isSelected = state.airDirection == direction,
                        enabled = climateEnabled && !state.isAutoMode,
                        onClick = {
                            onAction(
                                ClimateAction
                                    .SetAirDirection(
                                        direction
                                    )
                            )
                        }
                    )
                }
            }

            HorizontalDivider()

            Text(
                text = "Seat comfort",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                SeatHeatingControl(
                    title = "Left seat",
                    level = state.leftSeatHeating,
                    enabled = canSendCommand,
                    modifier = Modifier.weight(1f),
                    onLevelChange = { level ->
                        onAction(
                            ClimateAction.SetSeatHeating(
                                zone = ClimateZone.FRONT_LEFT,
                                level = level
                            )
                        )
                    }
                )

                SeatHeatingControl(
                    title = "Right seat",
                    level = state.rightSeatHeating,
                    enabled = canSendCommand,
                    modifier = Modifier.weight(1f),
                    onLevelChange = { level ->
                        onAction(
                            ClimateAction.SetSeatHeating(
                                zone = ClimateZone.FRONT_RIGHT,
                                level = level
                            )
                        )
                    }
                )
            }
        }
    }
}