package com.floraflow.app.ui.screens.analytics

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.floraflow.app.data.model.DosingEvent
import com.floraflow.app.theme.BackgroundDark
import com.floraflow.app.theme.BorderSubtle
import com.floraflow.app.theme.BufferOrange
import com.floraflow.app.theme.CyanAccent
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnalyticsScreen(
    events: List<DosingEvent>,
    totalLitersSaved: Float,
    isDemoMode: Boolean = false,
    isOnline: Boolean = false,
    modifier: Modifier = Modifier
) {
    val moistCurvePoints = remember {
        listOf(0.52f, 0.48f, 0.45f, 0.62f, 0.58f, 0.51f, 0.47f, 0.64f, 0.59f, 0.53f, 0.56f, 0.61f, 0.54f)
    }
    val ecCurvePoints = remember {
        listOf(0.35f, 0.36f, 0.38f, 0.45f, 0.42f, 0.40f, 0.39f, 0.48f, 0.44f, 0.41f, 0.40f, 0.42f, 0.43f)
    }
    val dateFormat = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Assessment,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Agronomic Analytics & Log",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "7-day hydration efficiency and anti-clogging verification",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Water Conservation ROI Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Savings,
                            contentDescription = null,
                            tint = EmeraldLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "WATER CONSERVED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isOnline || isDemoMode) "${String.format("%.1f", totalLitersSaved)} Liters" else "-- Liters",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isOnline || isDemoMode) TextPrimary else TextMuted,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "vs. 140L/mo surface sprinkler evaporation loss",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldPrimary.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "65% REDUCTION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 7-Day Soil Moisture & EC Canvas Chart
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceDark)
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "7-DAY SOIL HYDRATION CURVE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
                Row {
                    LegendItem("Moisture", WaterBlue)
                    Spacer(modifier = Modifier.width(10.dp))
                    LegendItem("EC Salinity", FertPurple)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!isDemoMode && !isOnline) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Telemetry Disconnected",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Connect phone to ESP32 Wi-Fi to record 7-day hydration curves.",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            } else {
                // Custom Waveform Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                val width = size.width
                val height = size.height

                // Target Band (45% - 65%)
                val bandTop = height * (1f - 0.65f)
                val bandBottom = height * (1f - 0.45f)
                drawRect(
                    color = WaterBlue.copy(alpha = 0.08f),
                    topLeft = Offset(0f, bandTop),
                    size = androidx.compose.ui.geometry.Size(width, bandBottom - bandTop)
                )

                // Grid lines
                drawLine(
                    color = BorderSubtle,
                    start = Offset(0f, height * 0.25f),
                    end = Offset(width, height * 0.25f),
                    strokeWidth = 1f
                )
                drawLine(
                    color = BorderSubtle,
                    start = Offset(0f, height * 0.5f),
                    end = Offset(width, height * 0.5f),
                    strokeWidth = 1f
                )
                drawLine(
                    color = BorderSubtle,
                    start = Offset(0f, height * 0.75f),
                    end = Offset(width, height * 0.75f),
                    strokeWidth = 1f
                )

                // Soil Moisture Curve Path
                val step = width / (moistCurvePoints.size - 1)
                val moistPath = Path()

                moistCurvePoints.forEachIndexed { i, p ->
                    val x = i * step
                    val y = height * (1f - p)
                    if (i == 0) moistPath.moveTo(x, y) else moistPath.lineTo(x, y)
                }

                drawPath(
                    path = moistPath,
                    color = WaterBlue,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                // EC Curve
                val ecStep = width / (ecCurvePoints.size - 1)
                val ecPath = Path()

                ecCurvePoints.forEachIndexed { i, p ->
                    val x = i * ecStep
                    val y = height * (1f - p)
                    if (i == 0) ecPath.moveTo(x, y) else ecPath.lineTo(x, y)
                }

                drawPath(
                    path = ecPath,
                    color = FertPurple,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Day 1", fontSize = 10.sp, color = TextMuted)
                    Text("Day 3", fontSize = 10.sp, color = TextMuted)
                    Text("Day 5", fontSize = 10.sp, color = TextMuted)
                    Text("Today", fontSize = 10.sp, color = EmeraldLight, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dosing & Purge Event Log
        Text(
            text = "DOSING & ANTI-CLOG PURGE LOG",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (events.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceCard)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No Fertigation Events Logged",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Real dosing pulses will appear here when ESP32 valves actuate.",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }
        } else {
            events.forEach { event ->
                val (badgeBg, badgeColor) = when (event.type) {
                    "BIO_NPK" -> FertPurple.copy(alpha = 0.2f) to FertPurple
                    "WATER" -> WaterBlue.copy(alpha = 0.2f) to WaterBlue
                    "PH_BUFFER" -> BufferOrange.copy(alpha = 0.2f) to BufferOrange
                    else -> EmeraldPrimary.copy(alpha = 0.2f) to EmeraldLight
                }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceCard)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(badgeBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = event.type,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = event.volumeOrDuration,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateFormat.format(Date(event.timestamp)),
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                if (event.autoPurged) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldDark.copy(alpha = 0.2f))
                            .border(1.dp, EmeraldDark.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldLight,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "200ms Purged",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldLight
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(24.dp))
}
}

@Composable
private fun LegendItem(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, androidx.compose.foundation.shape.CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 11.sp, color = TextSecondary)
    }
}
