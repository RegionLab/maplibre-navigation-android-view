package org.maplibre.navigation.android.navigation.ui.v5.map

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Before
import org.junit.Test
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.navigation.android.navigation.ui.v5.camera.NavigationCamera
import org.maplibre.navigation.core.navigation.MapLibreNavigation
import org.maplibre.navigation.core.navigation.NavigationEventListener

class NavigationMapLibreMapPaddingTest {

    private val mapLibreMap = mockk<MapLibreMap>(relaxed = true)
    private val camera = mockk<NavigationCamera>(relaxed = true)
    private val navigation = mockk<MapLibreNavigation>(relaxed = true)
    private val eventListener = slot<NavigationEventListener>()
    private val navigationMap = NavigationMapLibreMap(
        mapLibreMap,
        mockk(relaxed = true),
        MapPaddingAdjustor(mapLibreMap, intArrayOf(0, 400, 0, 0)),
        mockk(relaxed = true),
        mockk(relaxed = true),
        camera,
        mockk(relaxed = true),
    )

    @Before
    fun setUp() {
        every { camera.isTrackingEnabled } returns true
        every { navigation.addNavigationEventListener(capture(eventListener)) } returns Unit
        navigationMap.addProgressChangeListener(navigation)
    }

    @Test
    fun newMap_leavesPaddingUntouched() {
        verifyPaddingUntouched()
    }

    @Test
    fun updateBottomInset_beforeNavigation_leavesPaddingUntouched() {
        navigationMap.updateBottomInset(300)

        verifyPaddingUntouched()
    }

    @Test
    fun resetPadding_appliesDefaultPadding() {
        startNavigation()

        navigationMap.resetPadding()

        verify { mapLibreMap.setPadding(0, 400, 0, 0) }
    }

    @Test
    fun updateBottomInset_whileNavigating_appliesDefaultPadding() {
        startNavigation()

        navigationMap.updateBottomInset(300)

        verify { mapLibreMap.setPadding(0, 400, 0, 0) }
    }

    @Test
    fun updateBottomInset_whileNavigatingWithoutTracking_leavesPaddingUntouched() {
        every { camera.isTrackingEnabled } returns false
        startNavigation()

        navigationMap.updateBottomInset(300)

        verifyPaddingUntouched()
    }

    @Test
    fun updateBottomInset_afterNavigationStopped_leavesPaddingUntouched() {
        startNavigation()
        eventListener.captured.onRunning(false)

        navigationMap.updateBottomInset(300)

        verifyPaddingUntouched()
    }

    @Test
    fun restoreFrom_defaultPaddingBeforeNavigation_setsZeroPadding() {
        navigationMap.restoreFrom(buildStateWithDefaultPadding())

        verify(exactly = 1) { mapLibreMap.setPadding(any(), any(), any(), any()) }
        verify { mapLibreMap.setPadding(0, 0, 0, 0) }
    }

    @Test
    fun restoreFrom_defaultPaddingWhileNavigating_appliesDefaultPadding() {
        startNavigation()

        navigationMap.restoreFrom(buildStateWithDefaultPadding())

        verify { mapLibreMap.setPadding(0, 400, 0, 0) }
    }

    @Test
    fun restoreFrom_customPadding_isRestored() {
        val settings = NavigationMapSettings().apply {
            updateCurrentPadding(intArrayOf(1, 2, 3, 4))
            updateShouldUseDefaultPadding(false)
        }

        navigationMap.restoreFrom(NavigationMapLibreMapInstanceState(settings))

        verify { mapLibreMap.setPadding(1, 2, 3, 4) }
    }

    private fun startNavigation() = eventListener.captured.onRunning(true)

    private fun buildStateWithDefaultPadding(): NavigationMapLibreMapInstanceState {
        val settings = NavigationMapSettings().apply { updateShouldUseDefaultPadding(true) }
        return NavigationMapLibreMapInstanceState(settings)
    }

    private fun verifyPaddingUntouched() {
        verify(exactly = 0) { mapLibreMap.setPadding(any(), any(), any(), any()) }
    }
}
