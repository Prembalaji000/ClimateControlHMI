package com.example.climatecontrolhmi.compose

import android.R.attr.contentDescription
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.climatecontrolhmi.ClimateAction
import com.example.climatecontrolhmi.ClimateZone


@Composable
fun ZoneTemperatureControl(
    zone: ClimateZone,
    enabled: Boolean,
    minTemperature: Float,
    maxTemperature: Float,
    temperatureStep: Float,
    rightTemperature: Float,
    leftTemperature: Float,
    modifier: Modifier = Modifier,
    onAction: (ClimateAction) -> Unit
) {
    val isLeft = zone == ClimateZone.FRONT_LEFT

    TemperatureControl(
        title = if (isLeft) {
            "Front left"
        } else {
            "Front right"
        },
        temperature = if (isLeft) {
            leftTemperature
        } else {
            rightTemperature
        },
        minTemperature = minTemperature,
        maxTemperature = maxTemperature,
        step = temperatureStep,
        enabled = enabled,
        modifier = modifier,
        onTemperatureChange = { temperature ->
            onAction(
                ClimateAction.SetTemperature(
                    zone = zone,
                    temperature = temperature
                )
            )
        }
    )
}


@Composable
fun TemperatureControl(
    title: String,
    temperature: Float,
    minTemperature: Float,
    maxTemperature: Float,
    step: Float,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onTemperatureChange: (Float) -> Unit
) {
    val progress = ( (temperature - minTemperature) /
            (maxTemperature - minTemperature)
            ).coerceIn(0f, 1f)
    val temperatureColor =  if (temperature <= 23f) {
        Color(0xFF60BAFF)
    } else {
        Color(0xFFED9560)
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            fontSize = 14.sp
        )

        Box(
            modifier = Modifier.size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val stroke = 8.dp.toPx()
                val radius = (size.minDimension - stroke) / 2f
                val arcSize = Size(radius * 2f, radius * 2f)
                val topLeft = Offset(
                    center.x - radius,
                    center.y - radius
                )

                drawArc(
                    color = trackColor,
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(
                        width = stroke,
                        cap = StrokeCap.Round
                    )
                )

                if (progress > 0f) {
                    drawArc(
                        color = temperatureColor,
                        startAngle = 135f,
                        sweepAngle = progress * 270f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = stroke,
                            cap = StrokeCap.Round
                        )
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "%.1f°".format(temperature),
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "CELSIUS",
                    fontSize = 12.sp
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                enabled = enabled && temperature > minTemperature,
                onClick = {
                    onTemperatureChange(
                        (temperature - step)
                            .coerceAtLeast(minTemperature)
                    )
                },
                modifier = Modifier.size(56.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("−", fontSize = 26.sp)
            }

            OutlinedButton(
                enabled = enabled && temperature < maxTemperature,
                onClick = {
                    onTemperatureChange(
                        (temperature + step)
                            .coerceAtMost(maxTemperature)
                    )
                },
                modifier = Modifier.size(56.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("+", fontSize = 26.sp)
            }
        }
    }
}

@Composable
fun FanSpeedControl(
    fanSpeed: Int,
    maxFanSpeed: Int,
    enabled: Boolean,
    isAutoMode: Boolean,
    onFanSpeedChange: (Int) -> Unit
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Fan speed")
            Text(
                if (isAutoMode) {
                    "AUTO"
                } else {
                    "Level $fanSpeed"
                }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (level in 1..maxFanSpeed) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        /*.semantics {
                            contentDescription = "Fan speed level $level"
                        }*/
                        .clickable(
                            enabled = enabled && !isAutoMode,
                            role = Role.Button,
                            onClick = {
                                onFanSpeedChange(level)
                            }
                        ),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(
                                (10 + level * 5).dp
                            )
                            .background(
                                color = if (level <= fanSpeed) {
                                    MaterialTheme
                                        .colorScheme.primary
                                } else {
                                    MaterialTheme
                                        .colorScheme
                                        .surfaceVariant
                                },
                                shape = RoundedCornerShape(6.dp)
                            )
                    )
                }
            }
        }
        OutlinedButton(
            enabled = enabled && !isAutoMode,
            onClick = {
                onFanSpeedChange(0)
            }
        ) {
            Text("Fan off")
        }
    }
}

@Composable
fun ClimateToggle(
    title: String,
    isSelected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    FilterChip(
        modifier = modifier.heightIn(
            min = 56.dp
        ),
        selected = isSelected,
        enabled = enabled,
        onClick = onClick,
        label = {
            Text(title)
        }
    )
}

@Composable
fun SeatHeatingControl(
    title: String,
    level: Int,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onLevelChange: (Int) -> Unit
) {
    val levelText = when (level) {
        1 -> "LOW"
        2 -> "MEDIUM"
        3 -> "HIGH"
        else -> "OFF"
    }

    OutlinedCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title)

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (index in 1..3) {
                    Box(
                        modifier = Modifier
                            .size(
                                width = 24.dp,
                                height = 6.dp
                            )
                            .background(
                                color = if (index <= level) {
                                    Color(0xFFED9560)
                                } else {
                                    MaterialTheme
                                        .colorScheme
                                        .surfaceVariant
                                },
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                }
            }

            OutlinedButton(
                enabled = enabled,
                onClick = {
                    val nextLevel = (level + 1) % 4
                    onLevelChange(nextLevel)
                }
            ) {
                Text(levelText)
            }
        }
    }
}

