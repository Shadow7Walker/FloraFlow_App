package com.floraflow.app.ui.screens.crops

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.floraflow.app.data.model.CropCatalog
import com.floraflow.app.data.model.CropProfile
import com.floraflow.app.theme.BackgroundDark
import com.floraflow.app.theme.BorderSubtle
import com.floraflow.app.theme.BufferOrange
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
fun CropProfilesScreen(
    activeProfile: CropProfile,
    onSelectProfile: (CropProfile) -> Unit,
    isDemoMode: Boolean,
    currentMoisture: Float?,
    currentPh: Float?,
    currentEc: Float?,
    onSimMoistureChange: (Float) -> Unit,
    onSimPhChange: (Float) -> Unit,
    onSimEcChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Eco,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Agronomic Crop Presets",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Target recipe thresholds calibrated for balcony pots (not sensor readings)",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Crop Profile Cards
        CropCatalog.profiles.forEach { profile ->
            val isSelected = profile.id == activeProfile.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        1.dp,
                        if (isSelected) EmeraldPrimary else BorderSubtle,
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { onSelectProfile(profile) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) SurfaceElevated else SurfaceCard
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = profile.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = profile.scientificName,
                                fontSize = 11.sp,
                                color = TextMuted,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }

                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = BackgroundDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = profile.description,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Target Metric Bands
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TargetBandPill(
                            label = "Moist",
                            range = "${profile.minMoisture.toInt()}-${profile.maxMoisture.toInt()}%",
                            color = WaterBlue,
                            modifier = Modifier.weight(1f)
                        )
                        TargetBandPill(
                            label = "pH",
                            range = "${profile.minPh}-${profile.maxPh}",
                            color = BufferOrange,
                            modifier = Modifier.weight(1f)
                        )
                        TargetBandPill(
                            label = "EC",
                            range = "${profile.minEc}-${profile.maxEc}",
                            color = FertPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "NPK Formula: ${profile.fertFormula}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = EmeraldLight
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (isDemoMode) {
            // Interactive Simulator Bench (Only active in Demo Twin Mode)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "DEMO TWIN: TEST BENCH SLIDERS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldLight,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Demo Mode is ON: drag sliders to simulate sensor extremes for ${activeProfile.name}:",
                    fontSize = 11.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Moisture Slider
                val moist = currentMoisture ?: 50f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Soil Moisture", fontSize = 12.sp, color = TextPrimary)
                    Text(
                        "${moist.toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = WaterBlue,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Slider(
                    value = moist,
                    onValueChange = onSimMoistureChange,
                    valueRange = 10f..95f,
                    colors = SliderDefaults.colors(
                        thumbColor = WaterBlue,
                        activeTrackColor = WaterBlue,
                        inactiveTrackColor = SurfaceElevated
                    )
                )

                // pH Slider
                val phVal = currentPh ?: 6.5f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Soil pH", fontSize = 12.sp, color = TextPrimary)
                    Text(
                        String.format("%.1f pH", phVal),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BufferOrange,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Slider(
                    value = phVal,
                    onValueChange = onSimPhChange,
                    valueRange = 4.0f..9.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = BufferOrange,
                        activeTrackColor = BufferOrange,
                        inactiveTrackColor = SurfaceElevated
                    )
                )

                // EC Slider
                val ecVal = currentEc ?: 1.8f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Soil EC Salinity", fontSize = 12.sp, color = TextPrimary)
                    Text(
                        String.format("%.1f mS/cm", ecVal),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = FertPurple,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Slider(
                    value = ecVal,
                    onValueChange = onSimEcChange,
                    valueRange = 0.2f..4.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = FertPurple,
                        activeTrackColor = FertPurple,
                        inactiveTrackColor = SurfaceElevated
                    )
                )
            }
        } else {
            // Live Hardware Stream Info Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "LIVE HARDWARE TELEMETRY ACTIVE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldLight,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "All thresholds are dynamically monitored against physical ADC readings on GPIO 34 (Moisture), GPIO 35 (pH), and GPIO 32 (EC). To manually test algorithms with sliders, enable 'Demo Twin' in Settings.",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun TargetBandPill(
    label: String,
    range: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "TARGET $label".uppercase(),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = range,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
