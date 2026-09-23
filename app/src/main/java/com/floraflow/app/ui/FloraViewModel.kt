package com.floraflow.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floraflow.app.data.model.AgronomicDiagnostic
import com.floraflow.app.data.model.CropProfile
import com.floraflow.app.data.model.DosingEvent
import com.floraflow.app.data.model.SoilTelemetry
import com.floraflow.app.data.repository.FloraRepository
import kotlinx.coroutines.flow.StateFlow

class FloraViewModel(
    private val repository: FloraRepository = FloraRepository()
) : ViewModel() {

    val telemetry: StateFlow<SoilTelemetry> = repository.telemetry
    val activeProfile: StateFlow<CropProfile> = repository.activeProfile
    val diagnostics: StateFlow<List<AgronomicDiagnostic>> = repository.diagnostics
    val isDemoMode: StateFlow<Boolean> = repository.isDemoMode
    val isConnected: StateFlow<Boolean> = repository.isConnected
    val events: StateFlow<List<DosingEvent>> = repository.events

    fun setDemoMode(enabled: Boolean) = repository.setDemoMode(enabled)
    fun connectToEsp32(ip: String) = repository.connectToEsp32(ip)
    fun selectCropProfile(profile: CropProfile) = repository.selectCropProfile(profile)
    fun triggerWater(seconds: Int = 5) = repository.triggerWater(seconds)
    fun triggerFertilizer(doseMl: Int = 10) = repository.triggerFertilizer(doseMl)
    fun triggerPhBuffer(doseMl: Int = 8) = repository.triggerPhBuffer(doseMl)
    fun triggerPulsePurge() = repository.triggerPulsePurge()
    fun emergencyStop() = repository.emergencyStop()

    // Simulation overrides
    fun adjustSimMoisture(value: Float) = repository.adjustSimMoisture(value)
    fun adjustSimPh(value: Float) = repository.adjustSimPh(value)
    fun adjustSimEc(value: Float) = repository.adjustSimEc(value)

    override fun onCleared() {
        super.onCleared()
        repository.cleanup()
    }
}
