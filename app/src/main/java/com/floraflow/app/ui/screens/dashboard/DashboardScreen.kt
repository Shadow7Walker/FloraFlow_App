package com.floraflow.app.ui.screens.dashboard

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.floraflow.app.data.model.AgronomicDiagnostic
import com.floraflow.app.data.model.CropProfile
import com.floraflow.app.data.model.SoilTelemetry
import com.floraflow.app.ui.components.DiagnosticAlertCard
import com.floraflow.app.ui.components.PurgeIndicator
import com.floraflow.app.ui.components.SoilMetricCard
import com.floraflow.app.ui.components.ValveStatusChip
import com.floraflow.app.theme.BackgroundDark
import com.floraflow.app.theme.BorderSubtle
import com.floraflow.app.theme.BufferOrange
import com.floraflow.app.theme.CoralDanger
import com.floraflow.app.theme.CyanAccent
import com.floraflow.app.theme.EmeraldDark
import com.floraflow.app.theme.EmeraldLight
import com.floraflow.app.theme.EmeraldPrimary
import com.floraflow.app.theme.FertPurple
import com.floraflow.app.theme.SageSecondary
import com.floraflow.app.theme.SurfaceCard
import com.floraflow.app.theme.SurfaceDark
import com.floraflow.app.theme.SurfaceElevated
import com.floraflow.app.theme.TextMuted
import com.floraflow.app.theme.TextPrimary
import com.floraflow.app.theme.TextSecondary
import com.floraflow.app.theme.WaterBlue

@Composable
fun DashboardScreen(
    telemetry: SoilTelemetry,
    activeProfile: CropProfile,
    diagnostics: List<AgronomicDiagnostic>,
    isDemoMode: Boolean,
    isConnected: Boolean,
    onWaterClick: () -> Unit,
    onFertClick: () -> Unit,
    onPurgeClick: () -> Unit,
    onCropCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOnline = telemetry.isOnline
    val moisture = telemetry.moisture
    val ph = telemetry.ph
    val ec = telemetry.ec

    val isMoistOptimal = moisture != null && moisture in activeProfile.minMoisture..activeProfile.maxMoisture
    val isPhOptimal = ph != null && ph in activeProfile.minPh..activeProfile.maxPh
    val isEcOptimal = ec != null && ec in activeProfile.minEc..activeProfile.maxEc

    val moistStatus = when {
        !isOnline || moisture == null -> "OFFLINE"
        moisture < activeProfile.minMoisture -> "DRY"
        moisture > activeProfile.maxMoisture -> "SATURATED"
        else -> "OPTIMAL"
    }

    val phStatus = when {
        !isOnline || ph == null -> "OFFLINE"
        ph < activeProfile.minPh -> "ACIDIC"
        ph > activeProfile.maxPh -> "ALKALINE"
        else -> "OPTIMAL"
    }

    val ecStatus = when {
        !isOnline || ec == null -> "OFFLINE"
        ec < activeProfile.minEc -> "DEPLETED"
        ec > activeProfile.maxEc -> "SALINE"
        else -> "OPTIMAL"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // --- 1. TOP STATUS HEADER ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Eco,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Flora-Flow",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                }
                Text(
                    text = "Balcony Precision Fertigation",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Connection badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isConnected && (isOnline || isDemoMode)) EmeraldPrimary.copy(alpha = 0.15f) else CoralDanger.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isConnected && (isOnline || isDemoMode)) EmeraldLight else CoralDanger)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isDemoMode) "DEMO TWIN" else if (isConnected && isOnline) "ESP32 ONLINE" else "DISCONNECTED",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isConnected && (isOnline || isDemoMode)) EmeraldLight else CoralDanger,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Battery Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceElevated)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.BatteryFull,
                        contentDescription = null,
                        tint = if (telemetry.batteryPercent != null) SageSecondary else TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = if (telemetry.batteryPercent != null) "${telemetry.batteryPercent}%" else "--%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 2. ACTIVE CROP PROFILE BANNER ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "ACTIVE PROFILE:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = activeProfile.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldLight
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Formula: ${activeProfile.fertFormula}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                OutlinedButton(
                    onClick = onCropCardClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldLight),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = androidx.compose.ui.graphics.SolidColor(BorderSubtle))
                ) {
                    Text("Change", fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- 3. DIAGNOSTIC ALERT BANNER ---
        diagnostics.firstOrNull()?.let { primaryDiagnostic ->
            DiagnosticAlertCard(diagnostic = primaryDiagnostic)
            Spacer(modifier = Modifier.height(14.dp))
        }

        // --- 4. HERO SOIL TELEMETRY METRICS ---
        SoilMetricCard(
            title = "Soil Moisture (Capacitive)",
            valueString = if (isOnline && moisture != null) "${moisture.toInt()}" else "--",
            unit = "%",
            targetRangeString = "${activeProfile.minMoisture.toInt()}% – ${activeProfile.maxMoisture.toInt()}%",
            currentValue = moisture,
            minValue = 0f,
            maxValue = 100f,
            statusText = moistStatus,
            isOptimal = isMoistOptimal,
            isOnline = isOnline,
            accentColor = WaterBlue,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SoilMetricCard(
                title = "Soil pH (BNC)",
                valueString = if (isOnline && ph != null) String.format("%.1f", ph) else "--",
                unit = "pH",
                targetRangeString = "${activeProfile.minPh} – ${activeProfile.maxPh}",
                currentValue = ph,
                minValue = 4.0f,
                maxValue = 10.0f,
                statusText = phStatus,
                isOptimal = isPhOptimal,
                isOnline = isOnline,
                accentColor = BufferOrange,
                modifier = Modifier.weight(1f)
            )

            SoilMetricCard(
                title = "Soil EC Salinity",
                valueString = if (isOnline && ec != null) String.format("%.1f", ec) else "--",
                unit = "mS/cm",
                targetRangeString = "${activeProfile.minEc} – ${activeProfile.maxEc}",
                currentValue = ec,
                minValue = 0.2f,
                maxValue = 4.0f,
                statusText = ecStatus,
                isOptimal = isEcOptimal,
                isOnline = isOnline,
                accentColor = FertPurple,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 5. VALVES & SUBSURFACE DELIVERY NETWORK ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceDark)
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "ACTUATION & ANTI-CLOG DELIVERY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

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

            PurgeIndicator(
                isPurging = telemetry.isPurging,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Reservoir Levels
            val waterTank = when (telemetry.waterLevelOk) { true -> "OK"; false -> "LOW"; null -> "--" }
            val npkTank = when (telemetry.npkLevelOk) { true -> "OK"; false -> "LOW"; null -> "--" }
            val bufTank = when (telemetry.phBufferLevelOk) { true -> "OK"; false -> "LOW"; null -> "--" }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tanks: Water [$waterTank] • Bio-NPK [$npkTank] • Buffer [$bufTank]",
                    fontSize = 11.sp,
                    color = TextMuted,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = if (isOnline) "${telemetry.totalLitersSaved.toInt()}L Saved" else "-- L Saved",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOnline) EmeraldLight else TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 6. QUICK ACTIONS ---
        Text(
            text = "MANUAL OVERRIDE ACTIONS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onWaterClick,
                colors = ButtonDefaults.buttonColors(containerColor = WaterBlue.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Water (5s)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onFertClick,
                colors = ButtonDefaults.buttonColors(containerColor = FertPurple.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Dose NPK", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onPurgeClick,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Purge (200ms)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
