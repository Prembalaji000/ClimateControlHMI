package com.example.climatecontrolhmi

sealed interface ClimateAction {

    data class SetTemperature(
        val zone: ClimateZone,
        val temperature: Float
    ) : ClimateAction

    data class SetFanSpeed(
        val speed: Int
    ) : ClimateAction

    data class SetAirDirection(
        val direction: AirDirection
    ) : ClimateAction

    data class SetSeatHeating(
        val zone: ClimateZone,
        val level: Int
    ) : ClimateAction

    data object TogglePower : ClimateAction

    data object ToggleAc : ClimateAction

    data object ToggleAuto : ClimateAction

    data object ToggleSync : ClimateAction

    data object ToggleRecirculation : ClimateAction

    data object ToggleDefrost : ClimateAction
}