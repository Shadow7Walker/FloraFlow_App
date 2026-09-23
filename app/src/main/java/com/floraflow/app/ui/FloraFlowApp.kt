package com.floraflow.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.floraflow.app.ui.screens.analytics.AnalyticsScreen
import com.floraflow.app.ui.screens.controls.ManualControlsScreen
import com.floraflow.app.ui.screens.crops.CropProfilesScreen
import com.floraflow.app.ui.screens.dashboard.DashboardScreen
import com.floraflow.app.ui.screens.settings.SettingsScreen
import com.floraflow.app.theme.BackgroundDark
import com.floraflow.app.theme.BorderSubtle
import com.floraflow.app.theme.EmeraldLight
import com.floraflow.app.theme.EmeraldPrimary
import com.floraflow.app.theme.SurfaceDark
import com.floraflow.app.theme.SurfaceElevated
import com.floraflow.app.theme.TextMuted
import com.floraflow.app.theme.TextPrimary

enum class AppTab(val title: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Default.Eco),
    CROPS("Crops", Icons.Default.LocalFlorist),
    CONTROLS("Controls", Icons.Default.Build),
    ANALYTICS("Analytics", Icons.Default.Assessment),
    SETTINGS("Settings", Icons.Default.Settings)
}

@Composable
fun FloraFlowApp(
    viewModel: FloraViewModel = viewModel()
) {
    var selectedTab by remember { mutableStateOf(AppTab.DASHBOARD) }

    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnostics.collectAsStateWithLifecycle()
    val isDemoMode by viewModel.isDemoMode.collectAsStateWithLifecycle()
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(BackgroundDark),
        containerColor = BackgroundDark,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                contentColor = TextPrimary,
                tonalElevation = 8.dp
            ) {
                AppTab.values().forEach { tab ->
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
                                fontSize = 10.sp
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
                AppTab.DASHBOARD -> DashboardScreen(
                    telemetry = telemetry,
                    activeProfile = activeProfile,
                    diagnostics = diagnostics,
                    isDemoMode = isDemoMode,
                    isConnected = isConnected,
                    onWaterClick = { viewModel.triggerWater(5) },
                    onFertClick = { viewModel.triggerFertilizer(10) },
                    onPurgeClick = { viewModel.triggerPulsePurge() },
                    onCropCardClick = { selectedTab = AppTab.CROPS }
                )

                AppTab.CROPS -> CropProfilesScreen(
                    activeProfile = activeProfile,
                    onSelectProfile = { viewModel.selectCropProfile(it) },
                    isDemoMode = isDemoMode,
                    currentMoisture = telemetry.moisture,
                    currentPh = telemetry.ph,
                    currentEc = telemetry.ec,
                    onSimMoistureChange = { viewModel.adjustSimMoisture(it) },
                    onSimPhChange = { viewModel.adjustSimPh(it) },
                    onSimEcChange = { viewModel.adjustSimEc(it) }
                )

                AppTab.CONTROLS -> ManualControlsScreen(
                    telemetry = telemetry,
                    onWaterTrigger = { viewModel.triggerWater(it) },
                    onFertilizerTrigger = { viewModel.triggerFertilizer(it) },
                    onBufferTrigger = { viewModel.triggerPhBuffer(it) },
                    onPurgeTrigger = { viewModel.triggerPulsePurge() },
                    onEmergencyStop = { viewModel.emergencyStop() }
                )

                AppTab.ANALYTICS -> AnalyticsScreen(
                    events = events,
                    totalLitersSaved = telemetry.totalLitersSaved,
                    isDemoMode = isDemoMode,
                    isOnline = telemetry.isOnline
                )

                AppTab.SETTINGS -> SettingsScreen(
                    isDemoMode = isDemoMode,
                    isConnected = isConnected,
                    onDemoModeChange = { viewModel.setDemoMode(it) },
                    onConnectToIp = { viewModel.connectToEsp32(it) }
                )
            }
        }
    }
}
