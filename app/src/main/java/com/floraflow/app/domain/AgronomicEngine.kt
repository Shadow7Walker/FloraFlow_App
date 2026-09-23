package com.floraflow.app.domain

import com.floraflow.app.data.model.AgronomicDiagnostic
import com.floraflow.app.data.model.CropProfile
import com.floraflow.app.data.model.DiagnosticSeverity
import com.floraflow.app.data.model.DiagnosticType
import com.floraflow.app.data.model.SoilTelemetry

object AgronomicEngine {

    fun evaluate(telemetry: SoilTelemetry, profile: CropProfile): List<AgronomicDiagnostic> {
        val diagnostics = mutableListOf<AgronomicDiagnostic>()

        // 1. pH Imbalance & Nitrogen Lockout Check (Slide 1 Paradox)
        if (telemetry.ph < 5.5f) {
            diagnostics.add(
                AgronomicDiagnostic(
                    type = DiagnosticType.NITROGEN_LOCKOUT,
                    title = "pH Lockout (Yellow Leaf Paradox)",
                    message = "Soil pH (${String.format("%.1f", telemetry.ph)}) is critically acidic. Yellowing leaves indicate Nitrogen lockout, NOT drought.",
                    severity = DiagnosticSeverity.CRITICAL,
                    actionRecommendation = "Do not add excess water. Dose pH 6.5 base buffer & liquid NPK via subsurface tube."
                )
            )
        } else if (telemetry.ph > profile.maxPh) {
            diagnostics.add(
                AgronomicDiagnostic(
                    type = DiagnosticType.NITROGEN_LOCKOUT,
                    title = "Alkaline Drift",
                    message = "Soil pH (${String.format("%.1f", telemetry.ph)}) is above optimal ${profile.name} range (${profile.minPh}-${profile.maxPh}).",
                    severity = DiagnosticSeverity.WARNING,
                    actionRecommendation = "Apply mild organic humic buffer to lower root zone pH."
                )
            )
        }

        // 2. Anaerobic Root Hypoxia Check
        if (telemetry.moisture > 82f) {
            diagnostics.add(
                AgronomicDiagnostic(
                    type = DiagnosticType.ANAEROBIC_HYPOXIA,
                    title = "Anaerobic Root Hypoxia Risk",
                    message = "Subsurface moisture is saturated (${telemetry.moisture.toInt()}%). Feeder roots risk suffocating within 36 hours.",
                    severity = DiagnosticSeverity.CRITICAL,
                    actionRecommendation = "Irrigation paused. Capillary line draining pot saucers."
                )
            )
        }

        // 3. EC Mineral Salt Burn Check
        if (telemetry.ec > profile.maxEc + 0.4f || telemetry.ec > 3.0f) {
            diagnostics.add(
                AgronomicDiagnostic(
                    type = DiagnosticType.EC_SALT_BURN,
                    title = "EC Mineral Salt Spike",
                    message = "Soil conductivity is ${String.format("%.1f", telemetry.ec)} mS/cm (Target: ${profile.minEc}-${profile.maxEc} mS/cm). Mineral salts risk burning root tips.",
                    severity = DiagnosticSeverity.WARNING,
                    actionRecommendation = "Flush root zone with pure water to lower EC below ${profile.maxEc} mS/cm."
                )
            )
        }

        // 4. Moisture Deficit (Normal Watering Needed)
        if (telemetry.moisture < profile.minMoisture) {
            diagnostics.add(
                AgronomicDiagnostic(
                    type = DiagnosticType.DROUGHT,
                    title = "Capacitive Moisture Deficit",
                    message = "Soil moisture (${telemetry.moisture.toInt()}%) has fallen below ${profile.name} threshold (${profile.minMoisture.toInt()}%).",
                    severity = DiagnosticSeverity.INFO,
                    actionRecommendation = "Capacitive hysteresis triggered subsurface capillary seepage."
                )
            )
        }

        if (diagnostics.isEmpty()) {
            diagnostics.add(
                AgronomicDiagnostic(
                    type = DiagnosticType.OPTIMAL,
                    title = "Root Zone Equilibrium",
                    message = "Moisture, pH, and EC are perfectly calibrated for ${profile.name}.",
                    severity = DiagnosticSeverity.INFO,
                    actionRecommendation = "Subsurface soaker lines idle. Standalone battery autonomy active."
                )
            )
        }

        return diagnostics
    }
}
