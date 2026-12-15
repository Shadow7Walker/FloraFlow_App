package com.floraflow.lite.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floraflow.lite.data.model.CropPreset
import com.floraflow.lite.data.model.DeviceCommand
import com.floraflow.lite.data.model.SoilTelemetry
import com.floraflow.lite.data.network.FloraWebSocketClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FloraLiteViewModel(
    private val wsClient: FloraWebSocketClient = FloraWebSocketClient()
) : ViewModel() {

    val isConnected: StateFlow<Boolean> = wsClient.isConnected
    val currentIp: StateFlow<String> = wsClient.connectionUrl
    val telemetry: StateFlow<SoilTelemetry> = wsClient.telemetry

    private val _moisturePercent = MutableStateFlow<Float?>(null)
    val moisturePercent: StateFlow<Float?> = _moisturePercent.asStateFlow()

    private val _rawAdc = MutableStateFlow(0)
    val rawAdc: StateFlow<Int> = _rawAdc.asStateFlow()

    private val _autoModeEnabled = MutableStateFlow(true)
    val autoModeEnabled: StateFlow<Boolean> = _autoModeEnabled.asStateFlow()

    private val _isRelayActive = MutableStateFlow(false)
    val isRelayActive: StateFlow<Boolean> = _isRelayActive.asStateFlow()

    private val _polarityActiveLow = MutableStateFlow(true)
    val polarityActiveLow: StateFlow<Boolean> = _polarityActiveLow.asStateFlow()

    private val _adcDryAir = MutableStateFlow(4095)
    val adcDryAir: StateFlow<Int> = _adcDryAir.asStateFlow()

    private val _adcSubmerged = MutableStateFlow(50)
    val adcSubmerged: StateFlow<Int> = _adcSubmerged.asStateFlow()

    private val _temperature = MutableStateFlow(25.0f)
    val temperature: StateFlow<Float> = _temperature.asStateFlow()

    private val _batteryVoltage = MutableStateFlow(12.0f)
    val batteryVoltage: StateFlow<Float> = _batteryVoltage.asStateFlow()

    private val _waterBurstDurationSeconds = MutableStateFlow(3)
    val waterBurstDurationSeconds: StateFlow<Int> = _waterBurstDurationSeconds.asStateFlow()

    private val _pulseSecondsRemaining = MutableStateFlow<Int?>(null)
    val pulseSecondsRemaining: StateFlow<Int?> = _pulseSecondsRemaining.asStateFlow()

    private val _autoCooldownSeconds = MutableStateFlow(0)
    val autoCooldownSeconds: StateFlow<Int> = _autoCooldownSeconds.asStateFlow()

    val cropPresets = listOf(
        CropPreset(
            id = "demo",
            name = "Bench Demo",
            iconEmoji = "⚙️",
            minMoisture = 38f,
            maxMoisture = 58f,
            description = "Bench-calibrated trigger (< 38%) and cutoff (> 58%)"
        ),
        CropPreset(
            id = "tomato",
            name = "Cherry Tomato",
            iconEmoji = "🍅",
            minMoisture = 45f,
            maxMoisture = 65f,
            description = "Balances heavy foliage with steady fruiting hydration"
        ),
        CropPreset(
            id = "basil",
            name = "Culinary Basil",
            iconEmoji = "🌿",
            minMoisture = 50f,
            maxMoisture = 70f,
            description = "High transpiration requirement, prevents midday wilt"
        ),
        CropPreset(
            id = "mint",
            name = "Mint & Greens",
            iconEmoji = "🥬",
            minMoisture = 70f,
            maxMoisture = 85f,
            description = "Shallow fibrous roots thrive in constant moisture"
        ),
        CropPreset(
            id = "chili",
            name = "Balcony Chilies",
            iconEmoji = "🌶️",
            minMoisture = 40f,
            maxMoisture = 60f,
            description = "Prefers dry root cycles between irrigations"
        )
    )

    private val _activeCropPreset = MutableStateFlow(cropPresets[0])
    val activeCropPreset: StateFlow<CropPreset> = _activeCropPreset.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var statusClearJob: Job? = null
    private var waterPulseJob: Job? = null

    init {
        // Connect to ESP32 Access Point IP on startup
        wsClient.connect("192.168.4.1")

        // Continuously observe incoming telemetry from ESP32
        viewModelScope.launch {
            wsClient.telemetry.collect { tele ->
                _rawAdc.value = tele.rawAdc

                // Compute moisture using calibrated bounds
                val dry = _adcDryAir.value
                val wet = _adcSubmerged.value
                _moisturePercent.value = if (dry > wet && tele.rawAdc > 0) {
                    calculateMoisture(tele.rawAdc, dry, wet)
                } else {
                    tele.moisture
                }

                // Synchronize autoModeEnabled from hardware telemetry
                _autoModeEnabled.value = tele.autoModeEnabled

                // If in Auto Mode or no manual countdown pulse is active, reflect live hardware valve/relay state
                if (tele.autoModeEnabled || _pulseSecondsRemaining.value == null) {
                    _isRelayActive.value = tele.waterValveOpen
                }

                _temperature.value = tele.temperature
                _batteryVoltage.value = tele.batteryVoltage
            }
        }

        // On connection, synchronize active crop profile thresholds and cooldown with ESP32
        viewModelScope.launch {
            wsClient.isConnected.collect { connected ->
                if (connected) {
                    val preset = _activeCropPreset.value
                    wsClient.sendCommand(
                        DeviceCommand(
                            cmd = "SET_CROP_PROFILE",
                            profileId = preset.id,
                            minMoisture = preset.minMoisture,
                            maxMoisture = preset.maxMoisture
                        )
                    )
                    wsClient.sendCommand(
                        DeviceCommand(
                            cmd = "SET_COOLDOWN",
                            cooldownSeconds = _autoCooldownSeconds.value
                        )
                    )
                }
            }
        }
    }

    /**
     * Compute moisture percentage from raw ADC reading using active calibration bounds.
     * Inverted capacitive/resistive curve: Higher ADC = Drier, Lower ADC = Wetter.
     */
    private fun calculateMoisture(rawAdc: Int, dry: Int, submerged: Int): Float {
        if (dry <= submerged) return 0.0f
        if (rawAdc >= dry) return 0.0f
        if (rawAdc <= submerged) return 100.0f
        val percent = ((dry - rawAdc).toFloat() / (dry - submerged).toFloat()) * 100.0f
        return percent.coerceIn(0.0f, 100.0f)
    }

    /**
     * Toggles 12V Pump Relay manually.
     * Sends standard PUMP_ON / PUMP_OFF commands.
     * Automatically disables autonomous irrigation mode while manual control is active.
     */
    fun toggleRelay() {
        setRelay(!_isRelayActive.value)
    }

    fun setRelay(active: Boolean) {
        waterPulseJob?.cancel()
        _pulseSecondsRemaining.value = null
        _isRelayActive.value = active
        if (active) {
            _autoModeEnabled.value = false
            wsClient.sendCommand(DeviceCommand(cmd = "PUMP_ON"))
            showStatus("12V Pump energized (Manual ON)")
        } else {
            wsClient.sendCommand(DeviceCommand(cmd = "PUMP_OFF"))
            showStatus("12V Pump shut off")
        }
    }

    /**
     * Toggles Autonomous Irrigation Mode on the ESP32.
     */
    fun toggleAutoMode() {
        setAutoMode(!_autoModeEnabled.value)
    }

    fun setAutoMode(enabled: Boolean) {
        waterPulseJob?.cancel()
        _pulseSecondsRemaining.value = null
        _autoModeEnabled.value = enabled
        if (enabled) {
            _isRelayActive.value = false
            wsClient.sendCommand(DeviceCommand(cmd = "SET_AUTO_MODE", enabled = true))
            val currentPreset = _activeCropPreset.value
            wsClient.sendCommand(
                DeviceCommand(
                    cmd = "SET_CROP_PROFILE",
                    profileId = currentPreset.id,
                    minMoisture = currentPreset.minMoisture,
                    maxMoisture = currentPreset.maxMoisture
                )
            )
            showStatus("Autonomous Mode: ENABLED")
        } else {
            _isRelayActive.value = false
            wsClient.sendCommand(DeviceCommand(cmd = "SET_AUTO_MODE", enabled = false))
            wsClient.sendCommand(DeviceCommand(cmd = "PUMP_OFF"))
            showStatus("Autonomous Mode: DISABLED (Manual Only)")
        }
    }

    /**
     * Directly configure the hardware relay module polarity.
     * Active-LOW: Pin LOW = ON (Standard for optocoupler relays)
     * Active-HIGH: Pin HIGH = ON (Transistor / logic level relays)
     */
    fun setRelayPolarity(activeLow: Boolean) {
        _polarityActiveLow.value = activeLow
        wsClient.sendCommand(DeviceCommand(cmd = "SET_RELAY_POLARITY", activeLow = activeLow))
        showStatus(if (activeLow) "Relay Polarity: Active-LOW" else "Relay Polarity: Active-HIGH")
    }

    /**
     * Adjust duration for timed water bursts (in seconds).
     */
    fun setWaterBurstDuration(seconds: Int) {
        _waterBurstDurationSeconds.value = seconds.coerceIn(1, 30)
    }

    /**
     * Triggers a timed water pulse.
     * Uses app-managed timing with live countdown display on buttons.
     */
    fun triggerWaterPulse(seconds: Int? = null) {
        val duration = seconds ?: _waterBurstDurationSeconds.value
        _isRelayActive.value = true
        _autoModeEnabled.value = false

        wsClient.sendCommand(DeviceCommand(cmd = "TRIGGER_WATER", durationMs = duration * 1000))
        showStatus("Watering for ${duration}s...")

        // App-level fallback duration timer with live countdown
        waterPulseJob?.cancel()
        waterPulseJob = viewModelScope.launch {
            for (remaining in duration downTo 1) {
                _pulseSecondsRemaining.value = remaining
                delay(1000L)
            }
            _pulseSecondsRemaining.value = null
            setRelay(false)
        }
    }

    /**
     * Emergency Stop: halts pump immediately and cuts all actuation.
     */
    fun emergencyStop() {
        waterPulseJob?.cancel()
        _pulseSecondsRemaining.value = null
        _isRelayActive.value = false
        _autoModeEnabled.value = false
        wsClient.sendCommand(DeviceCommand(cmd = "EMERGENCY_STOP"))
        showStatus("Emergency Stop! Pump halted.")
    }

    /**
     * Calibrate Dry Air (0%) or Submerged Water (100%) sensor thresholds from live reading.
     */
    fun calibrateSensor(mode: String) {
        val currentCount = _rawAdc.value
        if (mode == "dry") {
            _adcDryAir.value = currentCount
            if (_rawAdc.value > 0) {
                _moisturePercent.value = calculateMoisture(_rawAdc.value, currentCount, _adcSubmerged.value)
            }
            wsClient.sendCommand(DeviceCommand(cmd = "CALIBRATE_SENSOR", mode = "dry", value = currentCount))
            showStatus("Calibrated: 0% Dry Air set to $currentCount")
        } else if (mode == "wet") {
            _adcSubmerged.value = currentCount
            if (_rawAdc.value > 0) {
                _moisturePercent.value = calculateMoisture(_rawAdc.value, _adcDryAir.value, currentCount)
            }
            wsClient.sendCommand(DeviceCommand(cmd = "CALIBRATE_SENSOR", mode = "wet", value = currentCount))
            showStatus("Calibrated: 100% Water set to $currentCount")
        }
    }

    /**
     * Manually configure custom Dry (0%) and Water Soaked (100%) sensor calibration bounds.
     */
    fun setCustomCalibration(dryAir: Int, submerged: Int) {
        val safeDry = dryAir.coerceIn(100, 4095)
        val safeWet = submerged.coerceIn(0, safeDry - 10)
        _adcDryAir.value = safeDry
        _adcSubmerged.value = safeWet
        if (_rawAdc.value > 0) {
            _moisturePercent.value = calculateMoisture(_rawAdc.value, safeDry, safeWet)
        }
        wsClient.sendCommand(
            DeviceCommand(
                cmd = "CALIBRATE_SENSOR",
                mode = "manual",
                dry = safeDry,
                wet = safeWet,
                value = safeDry
            )
        )
        wsClient.sendCommand(DeviceCommand(cmd = "CALIBRATE_SENSOR", mode = "dry", value = safeDry))
        wsClient.sendCommand(DeviceCommand(cmd = "CALIBRATE_SENSOR", mode = "wet", value = safeWet))
        showStatus("Calibration set: 0%@$safeDry | 100%@$safeWet")
    }

    /**
     * Reset calibration to defaults (Dry: 4095, Water: 50).
     */
    fun resetCalibrationToDefaults() {
        setCustomCalibration(dryAir = 4095, submerged = 50)
    }

    /**
     * Configure autonomous irrigation cycle cooldown (in seconds). Default is 0s (None).
     */
    fun setAutoCooldown(seconds: Int) {
        val safeSec = seconds.coerceIn(0, 3600)
        _autoCooldownSeconds.value = safeSec
        wsClient.sendCommand(
            DeviceCommand(
                cmd = "SET_COOLDOWN",
                cooldownSeconds = safeSec
            )
        )
        showStatus(if (safeSec == 0) "Autonomous cooldown: None (0s)" else "Autonomous cooldown set to ${safeSec}s")
    }

    /**
     * Select crop preset profile.
     */
    fun selectCropPreset(preset: CropPreset) {
        _activeCropPreset.value = preset
        wsClient.sendCommand(
            DeviceCommand(
                cmd = "SET_CROP_PROFILE",
                profileId = preset.id,
                minMoisture = preset.minMoisture,
                maxMoisture = preset.maxMoisture
            )
        )
        showStatus("Applied preset: ${preset.name} (< ${preset.minMoisture.toInt()}% -> ${preset.maxMoisture.toInt()}%)")
    }

    /**
     * Connect or Reconnect to ESP32 IP.
     */
    fun connect(ip: String = "192.168.4.1") {
        wsClient.connect(ip.trim())
        showStatus("Connecting to ws://${ip.trim()}/ws ...")
    }

    fun disconnect() {
        wsClient.disconnect()
        showStatus("Disconnected from ESP32")
    }

    private fun showStatus(msg: String) {
        _statusMessage.value = msg
        statusClearJob?.cancel()
        statusClearJob = viewModelScope.launch {
            delay(3000)
            if (_statusMessage.value == msg) {
                _statusMessage.value = null
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
        statusClearJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        waterPulseJob?.cancel()
        wsClient.disconnect()
    }
}
