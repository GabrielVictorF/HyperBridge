package com.d4viddf.hyperbridge.service.widget

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaSeekTargetTest {
    private fun matches(
        capturedMediaId: String? = "track-1",
        capturedTitle: String? = "Song",
        capturedDurationMs: Long = 180_000L,
        currentMediaId: String? = "track-1",
        currentTitle: String? = "Song",
        currentDurationMs: Long = 180_000L
    ) = MediaSeekTarget.matchesTrack(
        capturedMediaId,
        capturedTitle,
        capturedDurationMs,
        currentMediaId,
        currentTitle,
        currentDurationMs
    )

    @Test fun sameTrackAndDurationMatches() {
        assertTrue(matches())
    }

    @Test fun differentTrackIsRejected() {
        assertFalse(matches(currentMediaId = "track-2"))
        assertFalse(matches(currentTitle = "Other song"))
        assertFalse(matches(currentMediaId = null))
        assertFalse(matches(currentTitle = null))
    }

    @Test fun changedMetadataToValueIsRejected() {
        assertFalse(matches(capturedMediaId = null, currentMediaId = "track-2"))
        assertFalse(matches(capturedTitle = null, currentTitle = "Other song"))
    }

    @Test fun differentOrUnknownDurationIsRejected() {
        assertFalse(matches(currentDurationMs = 181_000L))
        assertFalse(matches(capturedDurationMs = 0L, currentDurationMs = 0L))
        assertFalse(matches(capturedDurationMs = -1L, currentDurationMs = -1L))
    }

    @Test fun missingTrackIdentityIsRejected() {
        assertFalse(matches(capturedMediaId = null, capturedTitle = null, currentMediaId = null, currentTitle = null))
    }
}
