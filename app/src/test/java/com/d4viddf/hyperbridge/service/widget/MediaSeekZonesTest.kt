package com.d4viddf.hyperbridge.service.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaSeekZonesTest {
    @Test fun tenEqualMidpoints() {
        assertEquals(listOf(5, 15, 25, 35, 45, 55, 65, 75, 85, 95),
            (0 until MediaSeekZones.COUNT).map(MediaSeekZones::midpointPercent))
    }

    @Test fun mapsToTrackDuration() {
        assertEquals(15_000L, MediaSeekZones.positionMs(300_000, 5))
        assertEquals(165_000L, MediaSeekZones.positionMs(300_000, 55))
        assertEquals(285_000L, MediaSeekZones.positionMs(300_000, 95))
        assertEquals(0L, MediaSeekZones.positionMs(300_000, 0))
        assertEquals(Long.MAX_VALUE, MediaSeekZones.positionMs(Long.MAX_VALUE, 100))
    }

    @Test fun rejectsInvalidInputs() {
        assertNull(MediaSeekZones.positionMs(0, 50))
        assertNull(MediaSeekZones.positionMs(-1, 50))
        assertNull(MediaSeekZones.positionMs(300_000, -1))
        assertNull(MediaSeekZones.positionMs(300_000, 101))
    }
}
