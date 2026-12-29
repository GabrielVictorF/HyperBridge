package com.d4viddf.hyperbridge.service.widget

import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.PlaybackState

/** Snapshot of the exact session exposed by the rendered notification. */
internal data class MediaSeekTarget(
    val token: MediaSession.Token,
    val packageName: String,
    val mediaId: String?,
    val title: String?,
    val durationMs: Long
) {
    /** Do not seek a stale track, an unknown/live duration, or a session without seek support. */
    fun seek(context: Context, percent: Int): Boolean = runCatching {
        val controller = MediaController(context, token)
        val current = snapshot(controller, token, packageName) ?: return@runCatching false
        if (!matchesTrack(current)) return@runCatching false
        val position = MediaSeekZones.positionMs(current.durationMs, percent) ?: return@runCatching false
        controller.transportControls.seekTo(position)
        true // command dispatched; the next media update is the source of playback truth
    }.getOrDefault(false)

    private fun matchesTrack(current: MediaSeekTarget): Boolean = matchesTrack(
        capturedMediaId = mediaId,
        capturedTitle = title,
        capturedDurationMs = durationMs,
        currentMediaId = current.mediaId,
        currentTitle = current.title,
        currentDurationMs = current.durationMs
    )

    companion object {
        fun capture(context: Context, token: MediaSession.Token?, packageName: String?): MediaSeekTarget? {
            if (token == null || packageName.isNullOrBlank()) return null
            return runCatching {
                snapshot(MediaController(context, token), token, packageName)
            }.getOrNull()
        }

        /** Strict equality so null-to-value metadata transitions also invalidate the snapshot. */
        internal fun matchesTrack(
            capturedMediaId: String?,
            capturedTitle: String?,
            capturedDurationMs: Long,
            currentMediaId: String?,
            currentTitle: String?,
            currentDurationMs: Long
        ): Boolean {
            if (capturedMediaId == null && capturedTitle == null) return false
            return capturedMediaId == currentMediaId &&
                capturedTitle == currentTitle &&
                capturedDurationMs > 0L &&
                capturedDurationMs == currentDurationMs
        }

        private fun snapshot(
            controller: MediaController,
            token: MediaSession.Token,
            packageName: String
        ): MediaSeekTarget? {
            if (controller.packageName != packageName) return null
            val state = controller.playbackState ?: return null
            if (state.state == PlaybackState.STATE_NONE) return null
            if ((state.actions and PlaybackState.ACTION_SEEK_TO) == 0L) return null
            val metadata = controller.metadata ?: return null
            val duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION)
            if (duration <= 0L) return null
            val mediaId = metadata.getString(MediaMetadata.METADATA_KEY_MEDIA_ID)
            val title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE)
            if (mediaId == null && title == null) return null
            return MediaSeekTarget(token, packageName, mediaId, title, duration)
        }
    }
}
