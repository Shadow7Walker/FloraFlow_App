package com.floraflow.app.data.repository

import com.floraflow.app.data.model.AgronomicDiagnostic
import com.floraflow.app.data.model.CropCatalog
import com.floraflow.app.data.model.CropProfile
import com.floraflow.app.data.model.DeviceCommand
import com.floraflow.app.data.model.DosingEvent
import com.floraflow.app.data.model.SoilTelemetry
import com.floraflow.app.data.network.FloraWebSocketClient
import com.floraflow.app.data.network.MockTelemetryEngine
import com.floraflow.app.domain.AgronomicEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FloraRepository(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val wsClient = FloraWebSocketClient(scope)
    private val mockEngine = MockTelemetryEngine(scope)

    private val _isDemoMode = MutableStateFlow(false) // Default to Live Hardware Mode!
    val isDemoMode: StateFlow<Boolean> = _isDemoMode.asStateFlow()

    private val _activeProfile = MutableStateFlow(CropCatalog.profiles.first())
    val activeProfile: StateFlow<CropProfile> = _activeProfile.asStateFlow()

    init {
        // Attempt connecting to ESP32 SoftAP address by default
        wsClient.connect("192.168.4.1")
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val telemetry: StateFlow<SoilTelemetry> = _isDemoMode.flatMapLatest { demo ->
        if (demo) mockEngine.telemetry else wsClient.telemetry
    }.stateIn(scope, SharingStarted.Eagerly, SoilTelemetry())

    val isConnected: StateFlow<Boolean> = combine(_isDemoMode, wsClient.isConnected) { demo, liveConnected ->
        if (demo) true else liveConnected
    }.stateIn(scope, SharingStarted.Eagerly, false)

    private val _liveEvents = MutableStateFlow<List<DosingEvent>>(emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val events: StateFlow<List<DosingEvent>> = _isDemoMode.flatMapLatest { demo ->
        if (demo) mockEngine.events else _liveEvents
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    val diagnostics: StateFlow<List<AgronomicDiagnostic>> = combine(telemetry, activeProfile) { tel, prof ->
        AgronomicEngine.evaluate(tel, prof)
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    fun setDemoMode(enabled: Boolean) {
        _isDemoMode.value = enabled
        if (!enabled) {
            mockEngine.stopSimulation()
            wsClient.connect()
        } else {
            mockEngine.startSimulation()
            wsClient.disconnect()
        }
    }

    fun cleanup() {
        mockEngine.stopSimulation()
        wsClient.disconnect()
    }

    fun connectToEsp32(ip: String) {
        _isDemoMode.value = false
        wsClient.connect(ip)
    }

    fun selectCropProfile(profile: CropProfile) {
        _activeProfile.value = profile
        if (_isDemoMode.value) {
            mockEngine.setProfile(profile.id)
        } else {
            wsClient.sendCommand(DeviceCommand(cmd = "SET_CROP_PROFILE", profileId = profile.id))
        }
    }

    fun triggerWater(seconds: Int = 5) {
        if (_isDemoMode.value) {
            mockEngine.triggerWater(seconds)
        } else {
            wsClient.sendCommand(DeviceCommand(cmd = "TRIGGER_WATER", durationMs = seconds * 1000))
        }
    }

    fun triggerFertilizer(doseMl: Int = 10) {
        if (_isDemoMode.value) {
            mockEngine.triggerFertilizerWithPurge(doseMl)
        } else {
            wsClient.sendCommand(DeviceCommand(cmd = "TRIGGER_FERT", doseMl = doseMl, autoPurgeMs = 200))
        }
    }

    fun triggerPhBuffer(doseMl: Int = 8) {
        if (_isDemoMode.value) {
            mockEngine.triggerPhBuffer(doseMl)
        } else {
            wsClient.sendCommand(DeviceCommand(cmd = "TRIGGER_BUFFER", doseMl = doseMl))
        }
    }

    fun triggerPulsePurge() {
        if (_isDemoMode.value) {
            mockEngine.triggerManualPurge()
        } else {
            wsClient.sendCommand(DeviceCommand(cmd = "TRIGGER_PURGE", durationMs = 200))
        }
    }

    fun emergencyStop() {
        if (_isDemoMode.value) {
            mockEngine.emergencyStop()
        } else {
            wsClient.sendCommand(DeviceCommand(cmd = "EMERGENCY_STOP"))
        }
    }

    fun adjustSimMoisture(moist: Float) = mockEngine.setManualMoisture(moist)
    fun adjustSimPh(phVal: Float) = mockEngine.setManualPh(phVal)
    fun adjustSimEc(ecVal: Float) = mockEngine.setManualEc(ecVal)
}
