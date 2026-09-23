package com.floraflow.app.data.network

import com.floraflow.app.data.model.DosingEvent
import com.floraflow.app.data.model.SoilTelemetry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

class MockTelemetryEngine(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) {
    private val _telemetry = MutableStateFlow(
        SoilTelemetry(
            moisture = 52.0f,
            ph = 6.4f,
            ec = 1.9f,
            temperature = 27.2f,
            waterValveOpen = false,
            fertValveOpen = false,
            phValveOpen = false,
            isPurging = false,
            batteryPercent = 92,
            batteryVoltage = 3.34f,
            rssi = -62,
            totalLitersSaved = 184.5f,
            activeProfileId = "tomato"
        )
    )
    val telemetry: StateFlow<SoilTelemetry> = _telemetry.asStateFlow()

    private val _events = MutableStateFlow(generateInitialEvents())
    val events: StateFlow<List<DosingEvent>> = _events.asStateFlow()

    private var simulationJob: Job? = null

    fun startSimulation() {
        if (simulationJob?.isActive == true) return
        simulationJob = scope.launch {
            while (isActive) {
                delay(2000)
                val current = _telemetry.value
                if (!current.waterValveOpen && !current.fertValveOpen && !current.phValveOpen && !current.isPurging) {
                    // Small ambient oscillations
                    val moistureJitter = (Random.nextFloat() - 0.52f) * 0.4f
                    val phJitter = (Random.nextFloat() - 0.5f) * 0.04f
                    val ecJitter = (Random.nextFloat() - 0.5f) * 0.02f

                    val curMoist = current.moisture ?: 52.0f
                    val curPh = current.ph ?: 6.4f
                    val curEc = current.ec ?: 1.9f

                    _telemetry.value = current.copy(
                        moisture = (curMoist + moistureJitter).coerceIn(20f, 95f),
                        ph = (curPh + phJitter).coerceIn(4.5f, 9.0f),
                        ec = (curEc + ecJitter).coerceIn(0.2f, 4.0f),
                        timestamp = System.currentTimeMillis()
                    )
                }
            }
        }
    }

    fun stopSimulation() {
        simulationJob?.cancel()
        simulationJob = null
    }

    fun triggerWater(durationSeconds: Int = 5) {
        scope.launch {
            _telemetry.value = _telemetry.value.copy(waterValveOpen = true)
            addEvent("WATER", "${durationSeconds}s Capillary Seep", false)
            
            // Gradually increase moisture
            repeat(durationSeconds) {
                delay(1000)
                val curM = _telemetry.value.moisture ?: 50f
                _telemetry.value = _telemetry.value.copy(
                    moisture = (curM + 2.5f).coerceAtMost(90f),
                    totalLitersSaved = _telemetry.value.totalLitersSaved + 0.4f
                )
            }
            _telemetry.value = _telemetry.value.copy(waterValveOpen = false)
        }
    }

    fun triggerFertilizerWithPurge(doseMl: Int = 10) {
        scope.launch {
            // Phase 1: Open Bio-NPK Valve
            _telemetry.value = _telemetry.value.copy(fertValveOpen = true)
            delay(2000)
            val curE = _telemetry.value.ec ?: 1.8f
            _telemetry.value = _telemetry.value.copy(
                fertValveOpen = false,
                ec = (curE + 0.35f).coerceAtMost(3.8f)
            )

            // Phase 2: Automated 200ms Clear-Water Pulse Purge
            delay(300)
            _telemetry.value = _telemetry.value.copy(
                isPurging = true,
                waterValveOpen = true
            )
            delay(200) // The signature 200ms anti-clog burst
            _telemetry.value = _telemetry.value.copy(
                isPurging = false,
                waterValveOpen = false
            )

            addEvent("BIO_NPK", "${doseMl}mL Seaweed Extract", autoPurged = true)
        }
    }

    fun triggerPhBuffer(doseMl: Int = 8) {
        scope.launch {
            _telemetry.value = _telemetry.value.copy(phValveOpen = true)
            delay(1500)
            val curP = _telemetry.value.ph ?: 6.2f
            _telemetry.value = _telemetry.value.copy(
                phValveOpen = false,
                ph = (curP + 0.3f).coerceAtMost(7.5f)
            )
            addEvent("PH_BUFFER", "${doseMl}mL pH 6.5 Base", false)
        }
    }

    fun triggerManualPurge() {
        scope.launch {
            _telemetry.value = _telemetry.value.copy(
                isPurging = true,
                waterValveOpen = true
            )
            delay(200)
            _telemetry.value = _telemetry.value.copy(
                isPurging = false,
                waterValveOpen = false
            )
            addEvent("PULSE_PURGE", "200ms Hydro-Pulse", autoPurged = true)
        }
    }

    fun emergencyStop() {
        _telemetry.value = _telemetry.value.copy(
            waterValveOpen = false,
            fertValveOpen = false,
            phValveOpen = false,
            isPurging = false
        )
    }

    fun setProfile(profileId: String) {
        _telemetry.value = _telemetry.value.copy(activeProfileId = profileId)
    }

    fun setManualMoisture(value: Float) {
        _telemetry.value = _telemetry.value.copy(moisture = value.coerceIn(10f, 98f))
    }

    fun setManualPh(value: Float) {
        _telemetry.value = _telemetry.value.copy(ph = value.coerceIn(4.0f, 9.5f))
    }

    fun setManualEc(value: Float) {
        _telemetry.value = _telemetry.value.copy(ec = value.coerceIn(0.2f, 4.5f))
    }

    private fun addEvent(type: String, volumeOrDuration: String, autoPurged: Boolean) {
        val newEvent = DosingEvent(
            id = UUID.randomUUID().toString(),
            type = type,
            volumeOrDuration = volumeOrDuration,
            timestamp = System.currentTimeMillis(),
            autoPurged = autoPurged
        )
        _events.value = listOf(newEvent) + _events.value.take(25)
    }

    private fun generateInitialEvents(): List<DosingEvent> {
        val now = System.currentTimeMillis()
        return listOf(
            DosingEvent(UUID.randomUUID().toString(), "BIO_NPK", "10mL Seaweed Extract", now - 3600000 * 3, true),
            DosingEvent(UUID.randomUUID().toString(), "WATER", "15s Subsurface Seep", now - 3600000 * 7, false),
            DosingEvent(UUID.randomUUID().toString(), "PH_BUFFER", "8mL Base Buffer", now - 3600000 * 18, false),
            DosingEvent(UUID.randomUUID().toString(), "PULSE_PURGE", "200ms Hydro-Purge", now - 3600000 * 24, true)
        )
    }
}
