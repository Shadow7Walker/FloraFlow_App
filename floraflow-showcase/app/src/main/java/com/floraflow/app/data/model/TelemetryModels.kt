package com.floraflow.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SoilTelemetry(
    val moisture: Float? = null,
    val ph: Float? = null,
    val ec: Float? = null,
    val temperature: Float? = null,
    val waterValveOpen: Boolean = false,
    val fertValveOpen: Boolean = false,
    val phValveOpen: Boolean = false,
    val isPurging: Boolean = false,
    val waterLevelOk: Boolean? = null,
    val npkLevelOk: Boolean? = null,
    val phBufferLevelOk: Boolean? = null,
    val batteryVoltage: Float? = null,
    val batteryPercent: Int? = null,
    val rssi: Int? = null,
    val totalLitersSaved: Float = 0f,
    val activeProfileId: String = "tomato",
    val timestamp: Long = System.currentTimeMillis()
) {
    val isOnline: Boolean get() = moisture != null && ph != null && ec != null
}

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
    DISCONNECTED,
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
