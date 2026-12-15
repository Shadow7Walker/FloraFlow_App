package com.floraflow.lite.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floraflow.lite.data.model.CropPreset
import com.floraflow.lite.ui.FloraLiteViewModel
import com.floraflow.lite.ui.theme.AmberWarning
import com.floraflow.lite.ui.theme.BackgroundDark
import com.floraflow.lite.ui.theme.BorderSubtle
import com.floraflow.lite.ui.theme.CoralDanger
import com.floraflow.lite.ui.theme.CyanAccent
import com.floraflow.lite.ui.theme.EmeraldDark
import com.floraflow.lite.ui.theme.EmeraldLight
import com.floraflow.lite.ui.theme.EmeraldPrimary
import com.floraflow.lite.ui.theme.SurfaceCard
import com.floraflow.lite.ui.theme.SurfaceDark
import com.floraflow.lite.ui.theme.SurfaceElevated
import com.floraflow.lite.ui.theme.TextMuted
import com.floraflow.lite.ui.theme.TextPrimary
import com.floraflow.lite.ui.theme.TextSecondary
import com.floraflow.lite.ui.theme.WaterBlue

enum class LiteTab(val title: String, val icon: ImageVector) {
    DASHBOARD("Live", Icons.Default.Eco),
    CONTROLS("Controls", Icons.Default.WaterDrop),
    SETTINGS("Setup & Cal", Icons.Default.Settings)
}

@Composable
fun FloraLiteScreen(
    viewModel: FloraLiteViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(LiteTab.DASHBOARD) }
    var showIpDialog by remember { mutableStateOf(false) }

    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val currentIp by viewModel.currentIp.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundDark,
        topBar = {
            TopAppBar(
                isConnected = isConnected,
                currentIp = currentIp,
                onConnectionChipClick = { showIpDialog = true }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                contentColor = TextPrimary,
                tonalElevation = 6.dp
            ) {
                LiteTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BackgroundDark,
                            selectedTextColor = EmeraldLight,
                            indicatorColor = EmeraldPrimary,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                LiteTab.DASHBOARD -> DashboardTab(viewModel = viewModel)
                LiteTab.CONTROLS -> ControlsTab(viewModel = viewModel)
                LiteTab.SETTINGS -> SettingsTab(viewModel = viewModel)
            }

            // Floating feedback banner for user actions
            AnimatedVisibility(
                visible = statusMessage != null,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
            ) {
                statusMessage?.let { msg ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(SurfaceElevated)
                            .border(1.dp, EmeraldPrimary.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldLight
                        )
                    }
                }
            }
        }
    }

    if (showIpDialog) {
        IpConfigDialog(
            currentIp = currentIp,
            isConnected = isConnected,
            onDismiss = { showIpDialog = false },
            onConnect = { newIp ->
                viewModel.connect(newIp)
                showIpDialog = false
            },
            onDisconnect = {
                viewModel.disconnect()
                showIpDialog = false
            }
        )
    }
}

// =============================================================================
// 1. TOP APP BAR
// =============================================================================
@Composable
private fun TopAppBar(
    isConnected: Boolean,
    currentIp: String,
    onConnectionChipClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceDark)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(EmeraldPrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Eco,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "FloraFlow Lite",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.2f))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "BENCH",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldLight,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                    Text(
                        text = "Single-Pot Bench Controller",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }

            // Live Connection Badge with quick IP dialog tap
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isConnected) EmeraldPrimary.copy(alpha = 0.12f) else CoralDanger.copy(alpha = 0.12f))
                    .border(
                        width = 1.dp,
                        color = if (isConnected) EmeraldPrimary.copy(alpha = 0.35f) else CoralDanger.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onConnectionChipClick() }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isConnected) EmeraldLight else CoralDanger)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isConnected) currentIp else "OFFLINE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isConnected) EmeraldLight else CoralDanger,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

// =============================================================================
// 2. DASHBOARD TAB
// =============================================================================
@Composable
private fun DashboardTab(viewModel: FloraLiteViewModel) {
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val moisture by viewModel.moisturePercent.collectAsStateWithLifecycle()
    val rawAdc by viewModel.rawAdc.collectAsStateWithLifecycle()
    val adcDryAir by viewModel.adcDryAir.collectAsStateWithLifecycle()
    val adcSubmerged by viewModel.adcSubmerged.collectAsStateWithLifecycle()
    val autoMode by viewModel.autoModeEnabled.collectAsStateWithLifecycle()
    val isRelayActive by viewModel.isRelayActive.collectAsStateWithLifecycle()
    val temperature by viewModel.temperature.collectAsStateWithLifecycle()
    val batteryVoltage by viewModel.batteryVoltage.collectAsStateWithLifecycle()
    val activePreset by viewModel.activeCropPreset.collectAsStateWithLifecycle()
    val pulseRemaining by viewModel.pulseSecondsRemaining.collectAsStateWithLifecycle()
    val autoCooldownSeconds by viewModel.autoCooldownSeconds.collectAsStateWithLifecycle()

    val statusText = when {
        !isConnected -> "DISCONNECTED"
        moisture == null -> "OFFLINE"
        rawAdc <= 5 && adcSubmerged > 20 -> "SENSOR UNPLUGGED"
        (moisture ?: 0f) < activePreset.minMoisture -> "DRY (WATER NEEDED)"
        (moisture ?: 0f) > activePreset.maxMoisture -> "SATURATED / WET"
        else -> "OPTIMAL MOISTURE"
    }

    val statusColor = when {
        !isConnected || (rawAdc <= 5 && adcSubmerged > 20) -> CoralDanger
        moisture == null -> TextMuted
        (moisture ?: 0f) < activePreset.minMoisture -> AmberWarning
        (moisture ?: 0f) > activePreset.maxMoisture -> WaterBlue
        else -> EmeraldLight
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // --- HERO MOISTURE CARD ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = WaterBlue,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "SOIL MOISTURE (D34)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = statusText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Large moisture readout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = if (moisture != null) "${moisture?.toInt()}" else "--",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black,
                        color = statusColor,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "%",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 8.dp, start = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Linear Moisture Bar
                LinearProgressIndicator(
                    progress = { ((moisture ?: 0f) / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = statusColor,
                    trackColor = SurfaceElevated
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Calibration range & ADC details
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceElevated)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live ADC: $rawAdc",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldLight
                    )
                    Text(
                        text = "Cal: 0%@$adcDryAir | 100%@$adcSubmerged",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Environment Auxiliary Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AuxiliaryBadge(
                        icon = Icons.Default.Thermostat,
                        label = "Board Temp",
                        value = "%.1f°C".format(temperature),
                        tint = AmberWarning,
                        modifier = Modifier.weight(1f)
                    )
                    AuxiliaryBadge(
                        icon = Icons.Default.BatteryFull,
                        label = "12V Supply",
                        value = "%.1fV".format(batteryVoltage),
                        tint = CyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                    AuxiliaryBadge(
                        icon = Icons.Default.LocalFlorist,
                        label = "Active Preset",
                        value = activePreset.name,
                        tint = EmeraldLight,
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }

        // --- HARDWARE CONTROLS CARD ---
        val relayCardBorder by animateColorAsState(
            targetValue = if (isRelayActive) WaterBlue.copy(alpha = 0.9f) else BorderSubtle,
            label = "border_anim"
        )
        val relayCardBg by animateColorAsState(
            targetValue = if (isRelayActive) WaterBlue.copy(alpha = 0.10f) else SurfaceCard,
            label = "bg_anim"
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = relayCardBg),
            border = androidx.compose.foundation.BorderStroke(if (isRelayActive) 1.5.dp else 1.dp, relayCardBorder)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "HARDWARE ACTUATORS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                )

                // 1. 12V Pump Relay Switch
                ActuatorSwitchRow(
                    title = "12V Pump Relay (D16)",
                    subtitle = if (isRelayActive) {
                        "Relay CLOSED - 12V Motor Energized"
                    } else if (autoMode) {
                        "Relay OPEN - Idle (Toggling disables Auto Mode)"
                    } else {
                        "Relay OPEN - Manual Standby"
                    },
                    icon = if (isRelayActive) Icons.Default.Bolt else Icons.Default.PowerSettingsNew,
                    iconTint = if (isRelayActive) WaterBlue else TextMuted,
                    isChecked = isRelayActive,
                    onCheckedChange = { viewModel.setRelay(it) },
                    switchColors = SwitchDefaults.colors(
                        checkedThumbColor = BackgroundDark,
                        checkedTrackColor = WaterBlue,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = SurfaceElevated
                    )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderSubtle.copy(alpha = 0.5f))
                )

                // 2. Autonomous Closed-Loop Irrigation Switch
                ActuatorSwitchRow(
                    title = "Autonomous Irrigation",
                    subtitle = if (autoMode) {
                        val cd = if (autoCooldownSeconds == 0) "None" else "${autoCooldownSeconds}s"
                        "Auto-waters when soil < ${activePreset.minMoisture.toInt()}% (cooldown: $cd)"
                    } else {
                        "Disabled (Manual Controls Only)"
                    },
                    icon = Icons.Default.Eco,
                    iconTint = if (autoMode) EmeraldLight else TextMuted,
                    isChecked = autoMode,
                    onCheckedChange = { viewModel.setAutoMode(it) },
                    switchColors = SwitchDefaults.colors(
                        checkedThumbColor = BackgroundDark,
                        checkedTrackColor = EmeraldPrimary,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = SurfaceElevated
                    )
                )
            }
        }

        // --- QUICK ACTION BUTTONS ---
        val isPumpingPulse = pulseRemaining != null && pulseRemaining!! > 0

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (isPumpingPulse) {
                        viewModel.setRelay(false)
                    } else {
                        viewModel.triggerWaterPulse(3)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPumpingPulse) EmeraldPrimary else WaterBlue
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1.3f)
                    .height(42.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = BackgroundDark
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPumpingPulse) "Watering: ${pulseRemaining}s" else "Quick Water 3s",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BackgroundDark
                )
            }

            Button(
                onClick = { viewModel.emergencyStop() },
                colors = ButtonDefaults.buttonColors(containerColor = CoralDanger),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.StopCircle,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Stop",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // --- AUTONOMOUS IRRIGATION COOLDOWN SLIDER (BOTTOM OF FIRST PAGE) ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = if (autoCooldownSeconds == 0) EmeraldLight else AmberWarning,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "AUTONOMOUS COOLDOWN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Text(
                        text = if (autoCooldownSeconds == 0) "0s (Continuous)" else "${autoCooldownSeconds}s Delay",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (autoCooldownSeconds == 0) EmeraldLight else AmberWarning,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Slider(
                    value = autoCooldownSeconds.toFloat().coerceIn(0f, 60f),
                    onValueChange = { viewModel.setAutoCooldown(it.toInt()) },
                    valueRange = 0f..60f,
                    steps = 11,
                    colors = SliderDefaults.colors(
                        thumbColor = if (autoCooldownSeconds == 0) EmeraldPrimary else AmberWarning,
                        activeTrackColor = if (autoCooldownSeconds == 0) EmeraldPrimary else AmberWarning,
                        inactiveTrackColor = SurfaceElevated
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf(0, 5, 15, 30, 60).forEach { sec ->
                        val isSelected = autoCooldownSeconds == sec
                        Text(
                            text = if (sec == 0) "0s" else "${sec}s",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) EmeraldLight else TextMuted,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { viewModel.setAutoCooldown(sec) }
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// 3. CONTROLS TAB
// =============================================================================
@Composable
private fun ControlsTab(viewModel: FloraLiteViewModel) {
    val durationSeconds by viewModel.waterBurstDurationSeconds.collectAsStateWithLifecycle()
    val activePreset by viewModel.activeCropPreset.collectAsStateWithLifecycle()
    val isRelayActive by viewModel.isRelayActive.collectAsStateWithLifecycle()
    val pulseRemaining by viewModel.pulseSecondsRemaining.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- TIMED WATER BURST CONTROLLER ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TIMED WATER PULSE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${durationSeconds}s (~${durationSeconds * 20} mL)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = WaterBlue,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Slider(
                    value = durationSeconds.toFloat(),
                    onValueChange = { viewModel.setWaterBurstDuration(it.toInt()) },
                    valueRange = 1f..20f,
                    steps = 18,
                    colors = SliderDefaults.colors(
                        thumbColor = WaterBlue,
                        activeTrackColor = WaterBlue,
                        inactiveTrackColor = SurfaceElevated
                    )
                )

                // Quick preset duration chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(1, 2, 3, 5, 10).forEach { sec ->
                        FilterChip(
                            selected = durationSeconds == sec,
                            onClick = { viewModel.setWaterBurstDuration(sec) },
                            label = { Text(text = "${sec}s", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WaterBlue.copy(alpha = 0.2f),
                                selectedLabelColor = WaterBlue,
                                containerColor = SurfaceElevated,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = durationSeconds == sec,
                                borderColor = if (durationSeconds == sec) WaterBlue else BorderSubtle
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val isPumpingPulse = pulseRemaining != null && pulseRemaining!! > 0

                Button(
                    onClick = {
                        if (isPumpingPulse) {
                            viewModel.setRelay(false)
                        } else {
                            viewModel.triggerWaterPulse()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPumpingPulse) EmeraldPrimary else WaterBlue
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = BackgroundDark
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPumpingPulse) "Watering in progress... (${pulseRemaining}s left)" else "Deliver ${durationSeconds}s Water Burst",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BackgroundDark
                    )
                }
            }
        }

        // --- CROP PRESETS SELECTOR ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "CROP PROFILES (DIGITAL TWIN)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Selecting a profile automatically adjusts the closed-loop autonomous irrigation setpoint.",
                    fontSize = 11.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(4.dp))

                viewModel.cropPresets.forEach { preset ->
                    val isSelected = preset.id == activePreset.id
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) EmeraldPrimary.copy(alpha = 0.12f) else SurfaceElevated)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) EmeraldPrimary else BorderSubtle,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.selectCropPreset(preset) }
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = preset.iconEmoji,
                                    fontSize = 22.sp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.padding(end = 8.dp)) {
                                    Text(
                                        text = preset.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) EmeraldLight else TextPrimary
                                    )
                                    Text(
                                        text = preset.description,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        lineHeight = 13.sp
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) EmeraldPrimary else SurfaceCard)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${preset.minMoisture.toInt()}%–${preset.maxMoisture.toInt()}%",
                                    maxLines = 1,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) BackgroundDark else TextSecondary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- HARDWARE SAFETY & EMERGENCY STOP ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "EMERGENCY SAFETY INTERLOCK",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoralDanger,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "The ESP32 firmware includes a hard 15-minute continuous run safety cutoff. In case of tube detachment or overflow, hit Emergency Stop to kill the relay immediately.",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 15.sp
                )
                Button(
                    onClick = { viewModel.emergencyStop() },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.StopCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "EMERGENCY CUTOFF (ALL OFF)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// =============================================================================
// 4. SETTINGS & CALIBRATION TAB
// =============================================================================
@Composable
private fun SettingsTab(viewModel: FloraLiteViewModel) {
    val rawAdc by viewModel.rawAdc.collectAsStateWithLifecycle()
    val adcDryAir by viewModel.adcDryAir.collectAsStateWithLifecycle()
    val adcSubmerged by viewModel.adcSubmerged.collectAsStateWithLifecycle()
    val polarityActiveLow by viewModel.polarityActiveLow.collectAsStateWithLifecycle()
    val currentIp by viewModel.currentIp.collectAsStateWithLifecycle()
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()

    var ipInputText by remember(currentIp) { mutableStateOf(currentIp) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. SENSOR CALIBRATION MONITOR ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "CAPACITIVE SENSOR CALIBRATION (D34)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "Capacitive v1.2 sensor measures inverted analog dielectric permittivity (Higher ADC = Drier, Lower ADC = Wetter).",
                    fontSize = 11.sp,
                    color = TextMuted,
                    lineHeight = 15.sp
                )

                // Current Live ADC Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceElevated)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CURRENT SENSOR READING",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "$rawAdc",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = EmeraldLight
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "STORED BENCH LIMITS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Dry Air (0%): $adcDryAir",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextSecondary
                        )
                        Text(
                            text = "Water (100%): $adcSubmerged",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = WaterBlue
                        )
                    }
                }

                // Two Calibration Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.calibrateSensor("dry") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Set 0% (Air)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.calibrateSensor("wet") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Set 100% (Water)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = WaterBlue
                        )
                    }
                }

                // --- MANUAL CALIBRATION LIMITS INPUTS ---
                var inputDryText by remember(adcDryAir) { mutableStateOf(adcDryAir.toString()) }
                var inputWetText by remember(adcSubmerged) { mutableStateOf(adcSubmerged.toString()) }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderSubtle.copy(alpha = 0.5f))
                )

                Text(
                    text = "MANUAL CALIBRATION LIMITS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "Default bench limits: Dry Air is ~4095, Water Soaked is ~50. You can type custom limits below.",
                    fontSize = 11.sp,
                    color = TextMuted,
                    lineHeight = 15.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = inputDryText,
                        onValueChange = { inputDryText = it.filter { c -> c.isDigit() } },
                        label = { Text("Dry (0% Air)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = EmeraldPrimary,
                            unfocusedLabelColor = TextSecondary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = inputWetText,
                        onValueChange = { inputWetText = it.filter { c -> c.isDigit() } },
                        label = { Text("Wet (100% Water)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WaterBlue,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = WaterBlue,
                            unfocusedLabelColor = TextSecondary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val dryVal = inputDryText.toIntOrNull() ?: 4095
                            val wetVal = inputWetText.toIntOrNull() ?: 50
                            viewModel.setCustomCalibration(dryVal, wetVal)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = BackgroundDark
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Save Calibration",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BackgroundDark
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.resetCalibrationToDefaults()
                            inputDryText = "4095"
                            inputWetText = "50"
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Reset (4095/50)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // --- 2. RELAY POLARITY CONFIGURATION ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "HARDWARE RELAY POLARITY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                ActuatorSwitchRow(
                    title = "Active-LOW Relay Logic",
                    subtitle = if (polarityActiveLow) {
                        "Active-LOW: Pin D16 LOW closes relay (standard 5V optocoupler module)."
                    } else {
                        "Active-HIGH: Pin D16 HIGH closes relay (transistor driver module)."
                    },
                    icon = Icons.Default.Build,
                    iconTint = if (polarityActiveLow) EmeraldLight else AmberWarning,
                    isChecked = polarityActiveLow,
                    onCheckedChange = { viewModel.setRelayPolarity(it) },
                    switchColors = SwitchDefaults.colors(
                        checkedThumbColor = BackgroundDark,
                        checkedTrackColor = EmeraldPrimary,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = SurfaceElevated
                    )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(AmberWarning.copy(alpha = 0.1f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Tip: Most Arduino/ESP32 5V blue relay modules use Active-LOW optocouplers. Keep enabled unless your relay clicks reverse.",
                        fontSize = 10.sp,
                        color = AmberWarning,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        // --- 3. WI-FI & IP CONNECTION SETTINGS ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "ESP32 WI-FI & WEBSOCKET",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                OutlinedTextField(
                    value = ipInputText,
                    onValueChange = { ipInputText = it },
                    label = { Text("ESP32 IP Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = EmeraldPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.connect(ipInputText) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = BackgroundDark
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isConnected) "Reconnect" else "Connect",
                            fontWeight = FontWeight.Bold,
                            color = BackgroundDark
                        )
                    }

                    if (isConnected) {
                        OutlinedButton(
                            onClick = { viewModel.disconnect() },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(0.8f)
                        ) {
                            Text(
                                text = "Disconnect",
                                color = CoralDanger,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = "SoftAP SSID: FloraFlow-Setup (Pass: floraflow123)\nDefault Gateway: 192.168.4.1 (Port 80 ws://)",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextMuted,
                    lineHeight = 14.sp
                )
            }
        }

        // --- 4. BENCH HARDWARE PINOUT CHEAT-SHEET ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "BENCH PROTOTYPE PINOUT REFERENCE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                PinoutRow("GPIO 16 (D16)", "5V Relay Module 'IN'", "Controls 12V Water Pump")
                PinoutRow("GPIO 34 (D34)", "Capacitive Moisture 'AOUT'", "Analog Soil Dielectric (ADC1)")
                PinoutRow("GPIO 2  (D2)",  "Onboard Status LED", "Blinks during active pumping")
                PinoutRow("Power 12V/5V", "LM2596 Buck -> VIN (5V)", "Relay VCC to 5V, Sensor to 3.3V")
                PinoutRow("Relay Out", "Terminals 'NO' and 'COM'", "Motor stays open until energized")
            }
        }
    }
}

// =============================================================================
// HELPER COMPONENTS
// =============================================================================

@Composable
private fun ActuatorSwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchColors: androidx.compose.material3.SwitchColors
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!isChecked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.padding(end = 8.dp)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    lineHeight = 13.sp
                )
            }
        }

        Switch(
            checked = isChecked,
            onCheckedChange = null,
            colors = switchColors
        )
    }
}

@Composable
private fun AuxiliaryBadge(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    fontSize = 9.sp,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun PinoutRow(pin: String, function: String, note: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = pin,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = EmeraldLight
            )
            Text(
                text = function,
                fontSize = 10.sp,
                color = TextPrimary
            )
        }
        Text(
            text = note,
            fontSize = 9.sp,
            color = TextSecondary
        )
    }
}

@Composable
private fun IpConfigDialog(
    currentIp: String,
    isConnected: Boolean,
    onDismiss: () -> Unit,
    onConnect: (String) -> Unit,
    onDisconnect: () -> Unit
) {
    var ipText by remember { mutableStateOf(currentIp) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "ESP32 Connection",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter the IP address of your ESP32 controller (SoftAP default: 192.168.4.1):",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = ipText,
                    onValueChange = { ipText = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Text(
                    text = if (isConnected) "Status: ✅ Connected" else "Status: ❌ Offline",
                    fontSize = 11.sp,
                    color = if (isConnected) EmeraldLight else CoralDanger,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConnect(ipText) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("Connect", color = BackgroundDark, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            if (isConnected) {
                TextButton(onClick = onDisconnect) {
                    Text("Disconnect", color = CoralDanger)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        },
        containerColor = SurfaceCard
    )
}
