package com.floraflow.app.ui.screens.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.floraflow.app.data.model.SoilTelemetry
import com.floraflow.app.ui.components.PurgeIndicator
import com.floraflow.app.ui.components.ValveStatusChip
import com.floraflow.app.theme.BackgroundDark
import com.floraflow.app.theme.BorderSubtle
import com.floraflow.app.theme.BufferOrange
import com.floraflow.app.theme.CoralDanger
import com.floraflow.app.theme.EmeraldDark
import com.floraflow.app.theme.EmeraldLight
import com.floraflow.app.theme.EmeraldPrimary
import com.floraflow.app.theme.FertPurple
import com.floraflow.app.theme.SurfaceCard
import com.floraflow.app.theme.SurfaceDark
import com.floraflow.app.theme.SurfaceElevated
import com.floraflow.app.theme.TextMuted
import com.floraflow.app.theme.TextPrimary
import com.floraflow.app.theme.TextSecondary
import com.floraflow.app.theme.WaterBlue

@Composable
fun ManualControlsScreen(
    telemetry: SoilTelemetry,
    onWaterTrigger: (Int) -> Unit,
    onFertilizerTrigger: (Int) -> Unit,
    onBufferTrigger: (Int) -> Unit,
    onPurgeTrigger: () -> Unit,
    onEmergencyStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var waterSeconds by remember { mutableIntStateOf(5) }
    var fertMl by remember { mutableIntStateOf(10) }
    var bufferMl by remember { mutableIntStateOf(8) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Build,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Manual Actuation Console",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Direct micro-solenoid and anti-clogging controls",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Valves Status Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ValveStatusChip(
                name = "V1: Water",
                isOpen = telemetry.waterValveOpen,
                activeColor = WaterBlue,
                modifier = Modifier.weight(1f)
            )
            ValveStatusChip(
                name = "V2: Bio-NPK",
                isOpen = telemetry.fertValveOpen,
                activeColor = FertPurple,
                modifier = Modifier.weight(1f)
            )
            ValveStatusChip(
                name = "V3: Buffer",
                isOpen = telemetry.phValveOpen,
                activeColor = BufferOrange,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        PurgeIndicator(isPurging = telemetry.isPurging, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(20.dp))

        // Control 1: Water Solenoid (GPIO 26)
        ActuatorControlCard(
            title = "VALVE 1: CLEAR WATER IRRIGATION (GPIO 26)",
            description = "Direct-acting gravity seep to subsurface porous capillary tubes.",
            sliderLabel = "Duration: ${waterSeconds}s",
            sliderValue = waterSeconds.toFloat(),
            valueRange = 1f..30f,
            onValueChange = { waterSeconds = it.toInt() },
            activeColor = WaterBlue,
            buttonText = "Trigger ${waterSeconds}s Irrigation",
            icon = Icons.Default.Opacity,
            onAction = { onWaterTrigger(waterSeconds) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Control 2: Bio-NPK Solenoid (GPIO 27) with Automated Purge
        ActuatorControlCard(
            title = "VALVE 2: LIQUID BIO-NPK DOSING (GPIO 27)",
            description = "Calibrated seaweed/humic extract dose. Followed by automated 200ms clear-water pulse purge to eliminate valve gumming.",
            sliderLabel = "Dose: ${fertMl} mL",
            sliderValue = fertMl.toFloat(),
            valueRange = 2f..25f,
            onValueChange = { fertMl = it.toInt() },
            activeColor = FertPurple,
            buttonText = "Dose ${fertMl}mL + Auto Purge",
            icon = Icons.Default.Science,
            onAction = { onFertilizerTrigger(fertMl) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Control 3: pH Base Buffer Solenoid (GPIO 25)
        ActuatorControlCard(
            title = "VALVE 3: pH BASE BUFFER (GPIO 25)",
            description = "Corrects acidic soil drift (< 5.5 pH) to resolve Nitrogen lockout.",
            sliderLabel = "Dose: ${bufferMl} mL",
            sliderValue = bufferMl.toFloat(),
            valueRange = 2f..20f,
            onValueChange = { bufferMl = it.toInt() },
            activeColor = BufferOrange,
            buttonText = "Dose ${bufferMl}mL Buffer",
            icon = Icons.Default.Science,
            onAction = { onBufferTrigger(bufferMl) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Control 4: Direct Anti-Clog Hydro-Pulse
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CleaningServices,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "STANDALONE 200ms PULSE PURGE",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Manual test purge: fires Valve 1 at maximum line pressure for 200ms to clear organic bio-crystals from the mixing manifold.",
                fontSize = 11.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onPurgeTrigger,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Execute 200ms Hydro-Pulse", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Emergency All-Stop Button
        Button(
            onClick = onEmergencyStop,
            colors = ButtonDefaults.buttonColors(containerColor = CoralDanger),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(
                imageVector = Icons.Default.StopCircle,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "EMERGENCY ALL VALVES CLOSED",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ActuatorControlCard(
    title: String,
    description: String,
    sliderLabel: String,
    sliderValue: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    activeColor: androidx.compose.ui.graphics.Color,
    buttonText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = activeColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = description,
            fontSize = 11.sp,
            color = TextMuted,
            lineHeight = 15.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Adjustment", fontSize = 11.sp, color = TextSecondary)
            Text(
                text = sliderLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = activeColor,
                fontFamily = FontFamily.Monospace
            )
        }

        Slider(
            value = sliderValue,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = activeColor,
                activeTrackColor = activeColor,
                inactiveTrackColor = SurfaceElevated
            )
        )

        Button(
            onClick = onAction,
            colors = ButtonDefaults.buttonColors(containerColor = activeColor.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(buttonText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}
