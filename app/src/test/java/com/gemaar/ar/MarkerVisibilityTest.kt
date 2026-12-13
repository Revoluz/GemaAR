package com.gemaar.ar

import com.google.ar.core.TrackingState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkerVisibilityTest {
    @Test
    fun `tracking marker is visible`() {
        assertTrue(isMarkerVisible(TrackingState.TRACKING))
    }

    @Test
    fun `paused marker is not visible`() {
        assertFalse(isMarkerVisible(TrackingState.PAUSED))
    }

    @Test
    fun `stopped marker is not visible`() {
        assertFalse(isMarkerVisible(TrackingState.STOPPED))
    }

    @Test
    fun `missing image is not visible`() {
        assertFalse(isMarkerVisible(null))
    }
}
