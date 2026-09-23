package com.floraflow.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SoilTelemetry(
    val moisture: Float = 52.0f,
    val ph: Float = 6.4f,
    val ec: Float = 1.9f,
    val temperature: Float = 26.5f,
    val waterValveOpen: Boolean = false,
    val fertValveOpen: Boolean = false,
    val phValveOpen: Boolean = false,
    val isPurging: Boolean = false,
    val waterLevelOk: Boolean = true,
    val npkLevelOk: Boolean = true,
    val phBufferLevelOk: Boolean = true,
    val batteryVoltage: Float = 3.32f,
    val batteryPercent: Int = 88,
    val rssi: Int = -58,
    val totalLitersSaved: Float = 184.5f,
    val activeProfileId: String = "tomato",
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class DeviceCommand(
    val cmd: String,
    val durationMs: Int? = null,
    val doseMl: Int? = null,
    val autoPurgeMs: Int? = null,
    val profileId: String? = null
)

@Serializable
data class CropProfile(
    val id: String,
    val name: String,
    val scientificName: String,
    val minMoisture: Float,
    val maxMoisture: Float,
    val minPh: Float,
    val maxPh: Float,
    val minEc: Float,
    val maxEc: Float,
    val fertFormula: String,
    val description: String
)

enum class DiagnosticType {
    OPTIMAL,
    NITROGEN_LOCKOUT,
    ANAEROBIC_HYPOXIA,
    EC_SALT_BURN,
    DROUGHT
}

enum class DiagnosticSeverity {
    INFO,
    WARNING,
    CRITICAL
}

data class AgronomicDiagnostic(
    val type: DiagnosticType,
    val title: String,
    val message: String,
    val severity: DiagnosticSeverity,
    val actionRecommendation: String
)

data class DosingEvent(
    val id: String,
    val type: String,
    val volumeOrDuration: String,
    val timestamp: Long,
    val autoPurged: Boolean
)
