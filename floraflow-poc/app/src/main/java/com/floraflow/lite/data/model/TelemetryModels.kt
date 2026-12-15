package com.floraflow.lite.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SoilTelemetry(
    val moisture: Float? = null,
    val rawAdc: Int = 0,
    val waterValveOpen: Boolean = false,
    val autoModeEnabled: Boolean = true,
    val adcDryAir: Int = 4095,
    val adcSubmerged: Int = 50,
    val temperature: Float = 25.0f,
    val batteryVoltage: Float = 12.0f,
    val batteryPercent: Int = 100,
    val ph: Float = 6.4f,
    val ec: Float = 1.8f,
    val totalLitersSaved: Float = 0f,
    val activeProfileId: String = "demo",
    val cooldownSeconds: Int = 0,
    val autoDryTrigger: Float? = null,
    val autoSatisfied: Float? = null,
    val isAutoWatering: Boolean? = null,
    val timestamp: Long = 0L
) {
    val isOnline: Boolean get() = moisture != null
}

@Serializable
data class DeviceCommand(
    val cmd: String,
    val enabled: Boolean? = null,
    val durationMs: Int? = null,
    val activeLow: Boolean? = null,
    val mode: String? = null,
    val value: Int? = null,
    val dry: Int? = null,
    val wet: Int? = null,
    val profileId: String? = null,
    val cooldownSeconds: Int? = null,
    val minMoisture: Float? = null,
    val maxMoisture: Float? = null
)

data class CropPreset(
    val id: String,
    val name: String,
    val iconEmoji: String,
    val minMoisture: Float,
    val maxMoisture: Float,
    val description: String
)
