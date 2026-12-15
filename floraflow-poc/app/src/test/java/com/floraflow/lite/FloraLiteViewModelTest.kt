package com.floraflow.lite

import com.floraflow.lite.ui.FloraLiteViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FloraLiteViewModelTest {

    @Test
    fun testToggleRelayDisablesAutoModeWhenActive() {
        val viewModel = FloraLiteViewModel()

        // Initially autoMode is true and relay is false
        assertTrue(viewModel.autoModeEnabled.value)
        assertFalse(viewModel.isRelayActive.value)

        // User taps relay to turn it ON
        viewModel.toggleRelay()

        // Relay should now be active, and Auto Mode MUST be disabled
        assertTrue(viewModel.isRelayActive.value)
        assertFalse(viewModel.autoModeEnabled.value)

        // User taps relay again to turn it OFF
        viewModel.toggleRelay()

        // Relay is now off, auto mode remains disabled (manual mode)
        assertFalse(viewModel.isRelayActive.value)
        assertFalse(viewModel.autoModeEnabled.value)
    }

    @Test
    fun testToggleAutoMode() {
        val viewModel = FloraLiteViewModel()
        assertTrue(viewModel.autoModeEnabled.value)

        // Disable
        viewModel.toggleAutoMode()
        assertFalse(viewModel.autoModeEnabled.value)

        // Re-enable
        viewModel.toggleAutoMode()
        assertTrue(viewModel.autoModeEnabled.value)
    }

    @Test
    fun testEmergencyStopCutsRelay() {
        val viewModel = FloraLiteViewModel()
        viewModel.toggleRelay()
        assertTrue(viewModel.isRelayActive.value)

        viewModel.emergencyStop()
        assertFalse(viewModel.isRelayActive.value)
    }
}
