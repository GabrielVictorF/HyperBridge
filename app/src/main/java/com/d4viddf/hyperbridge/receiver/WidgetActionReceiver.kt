package com.d4viddf.hyperbridge.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.session.MediaSession
import com.d4viddf.hyperbridge.service.widget.MediaSeekTarget
import androidx.core.app.NotificationManagerCompat

/** Handles a [com.d4viddf.hyperbridge.models.widget.ButtonAction.Dismiss] button inside a custom micro-widget. */
class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_NOOP) return
        if (intent.action == ACTION_DISMISS) {
            val bridgeId = intent.getIntExtra(EXTRA_BRIDGE_ID, -1)
            if (bridgeId != -1) {
                NotificationManagerCompat.from(context).cancel(bridgeId)
            }
            return
        }
        if (intent.action == ACTION_MEDIA_SEEK) {
            val token = intent.getParcelableExtra(EXTRA_MEDIA_TOKEN, MediaSession.Token::class.java) ?: return
            val packageName = intent.getStringExtra(EXTRA_MEDIA_PACKAGE) ?: return
            val target = MediaSeekTarget(
                token = token,
                packageName = packageName,
                mediaId = intent.getStringExtra(EXTRA_MEDIA_ID),
                title = intent.getStringExtra(EXTRA_MEDIA_TITLE),
                durationMs = intent.getLongExtra(EXTRA_MEDIA_DURATION, -1L)
            )
            // seek() re-validates session, track and capability; stale taps are dropped silently.
            runCatching { target.seek(context, intent.getIntExtra(EXTRA_SEEK_PERCENT, -1)) }
            return
        }
        if (intent.action == ACTION_MEDIA_CONTROL) {
            val command = intent.getStringExtra(EXTRA_MEDIA_COMMAND) ?: "play_pause"
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
            val keyCode = when (command.lowercase()) {
                "play" -> android.view.KeyEvent.KEYCODE_MEDIA_PLAY
                "pause" -> android.view.KeyEvent.KEYCODE_MEDIA_PAUSE
                "next", "skip_next" -> android.view.KeyEvent.KEYCODE_MEDIA_NEXT
                "previous", "skip_previous", "prev" -> android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS
                "stop" -> android.view.KeyEvent.KEYCODE_MEDIA_STOP
                else -> android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
            }
            audioManager?.dispatchMediaKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, keyCode))
            audioManager?.dispatchMediaKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, keyCode))
        }
    }

    companion object {
        const val ACTION_DISMISS = "com.d4viddf.hyperbridge.action.WIDGET_DISMISS"
        const val ACTION_MEDIA_CONTROL = "com.d4viddf.hyperbridge.action.MEDIA_CONTROL"
        const val ACTION_MEDIA_SEEK = "com.d4viddf.hyperbridge.action.MEDIA_SEEK"
        const val EXTRA_MEDIA_TOKEN = "media_token"
        const val EXTRA_MEDIA_PACKAGE = "media_package"
        const val EXTRA_MEDIA_ID = "media_id"
        const val EXTRA_MEDIA_TITLE = "media_title"
        const val EXTRA_MEDIA_DURATION = "media_duration"
        const val EXTRA_SEEK_PERCENT = "seek_percent"
        const val ACTION_NOOP = "com.d4viddf.hyperbridge.action.WIDGET_NOOP"
        const val EXTRA_BRIDGE_ID = "bridge_id"
        const val EXTRA_MEDIA_COMMAND = "media_command"
    }
}
