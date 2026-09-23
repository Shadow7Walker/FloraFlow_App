package com.floraflow.app

import com.floraflow.app.data.model.CropCatalog
import com.floraflow.app.data.model.DiagnosticSeverity
import com.floraflow.app.data.model.DiagnosticType
import com.floraflow.app.data.model.SoilTelemetry
import com.floraflow.app.domain.AgronomicEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgronomicEngineTest {

    private val tomatoProfile = CropCatalog.getById("tomato")

    @Test
    fun evaluate_nitrogenLockout_triggeredWhenPhBelow5_5() {
        val acidicTelemetry = SoilTelemetry(
            moisture = 55f,
            ph = 5.2f, // Critically low pH
            ec = 2.0f
        )
        val diagnostics = AgronomicEngine.evaluate(acidicTelemetry, tomatoProfile)
        assertTrue(diagnostics.any { it.type == DiagnosticType.NITROGEN_LOCKOUT })
        val lockoutDiag = diagnostics.first { it.type == DiagnosticType.NITROGEN_LOCKOUT }
        assertEquals(DiagnosticSeverity.CRITICAL, lockoutDiag.severity)
        assertTrue(lockoutDiag.message.contains("Yellowing leaves indicate Nitrogen lockout"))
    }

    @Test
    fun evaluate_anaerobicHypoxia_triggeredWhenMoistureSaturated() {
        val waterloggedTelemetry = SoilTelemetry(
            moisture = 86f, // Saturated pot saucer
            ph = 6.4f,
            ec = 2.0f
        )
        val diagnostics = AgronomicEngine.evaluate(waterloggedTelemetry, tomatoProfile)
        assertTrue(diagnostics.any { it.type == DiagnosticType.ANAEROBIC_HYPOXIA })
        val hypoxiaDiag = diagnostics.first { it.type == DiagnosticType.ANAEROBIC_HYPOXIA }
        assertEquals(DiagnosticSeverity.CRITICAL, hypoxiaDiag.severity)
    }

    @Test
    fun evaluate_ecSaltBurn_triggeredWhenEcHigh() {
        val salineTelemetry = SoilTelemetry(
            moisture = 55f,
            ph = 6.4f,
            ec = 3.2f // High mineral salts
        )
        val diagnostics = AgronomicEngine.evaluate(salineTelemetry, tomatoProfile)
        assertTrue(diagnostics.any { it.type == DiagnosticType.EC_SALT_BURN })
    }

    @Test
    fun evaluate_drought_triggeredWhenMoistureBelowCropThreshold() {
        val dryTelemetry = SoilTelemetry(
            moisture = 38f, // Below tomato min 45%
            ph = 6.4f,
            ec = 2.0f
        )
        val diagnostics = AgronomicEngine.evaluate(dryTelemetry, tomatoProfile)
        assertTrue(diagnostics.any { it.type == DiagnosticType.DROUGHT })
    }

    @Test
    fun evaluate_optimal_whenAllParametersWithinCropRange() {
        val optimalTelemetry = SoilTelemetry(
            moisture = 55f, // Range 45-65%
            ph = 6.4f,      // Range 6.0-6.8
            ec = 2.1f       // Range 1.8-2.5
        )
        val diagnostics = AgronomicEngine.evaluate(optimalTelemetry, tomatoProfile)
        assertEquals(1, diagnostics.size)
        assertEquals(DiagnosticType.OPTIMAL, diagnostics.first().type)
    }

    @Test
    fun cropCatalog_containsAll5PreCalibratedProfiles() {
        val profiles = CropCatalog.profiles
        assertEquals(5, profiles.size)
        val ids = profiles.map { it.id }.toSet()
        assertTrue(ids.containsAll(listOf("tomato", "basil", "spinach", "microgreens", "peppers")))
    }
}
