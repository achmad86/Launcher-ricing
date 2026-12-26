package com.example.data.media

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import com.example.data.model.MediaPlaybackState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object MediaStateStore {
    private val _state = MutableStateFlow(MediaPlaybackState())
    val state: StateFlow<MediaPlaybackState> = _state.asStateFlow()

    private var activeController: MediaController? = null

    fun hasNotificationAccess(context: Context): Boolean {
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()
        val cn = ComponentName(context, MediaNotificationListenerService::class.java)
        return flat.contains(cn.flattenToString()) || flat.contains(cn.flattenToShortString())
    }

    fun refresh(context: Context) {
        val hasAccess = hasNotificationAccess(context)
        if (!hasAccess) {
            activeController = null
            _state.value = MediaPlaybackState(hasNotificationAccess = false)
            return
        }

        try {
            val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            val cn = ComponentName(context, MediaNotificationListenerService::class.java)
            val controllers = manager?.getActiveSessions(cn).orEmpty()

            val chosen = controllers.firstOrNull { controller ->
                controller.playbackState?.state == PlaybackState.STATE_PLAYING
            } ?: controllers.firstOrNull()

            if (chosen == null) {
                activeController = null
                _state.value = MediaPlaybackState(
                    hasNotificationAccess = true,
                    hasActiveSession = false
                )
                return
            }

            activeController = chosen
            publishFromController(chosen)
        } catch (_: SecurityException) {
            activeController = null
            _state.value = MediaPlaybackState(hasNotificationAccess = false)
        } catch (_: Throwable) {
            activeController = null
            _state.value = MediaPlaybackState(
                hasNotificationAccess = hasAccess,
                hasActiveSession = false
            )
        }
    }

    fun publishFromController(controller: MediaController) {
        activeController = controller
        val meta = controller.metadata
        val pb = controller.playbackState
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: "Unknown Track"
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: controller.packageName
        val album = meta?.getString(MediaMetadata.METADATA_KEY_ALBUM).orEmpty()
        val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L

        _state.value = MediaPlaybackState(
            hasNotificationAccess = true,
            hasActiveSession = true,
            title = title,
            artist = artist,
            album = album,
            appPackage = controller.packageName,
            isPlaying = pb?.state == PlaybackState.STATE_PLAYING,
            positionMs = pb?.position ?: 0L,
            durationMs = duration.coerceAtLeast(0L)
        )
    }

    fun clearSession(context: Context) {
        activeController = null
        _state.value = MediaPlaybackState(
            hasNotificationAccess = hasNotificationAccess(context),
            hasActiveSession = false
        )
    }

    fun togglePlayPause(context: Context) {
        val controller = activeController ?: run {
            refresh(context)
            activeController
        } ?: return
        val state = controller.playbackState?.state
        if (state == PlaybackState.STATE_PLAYING) {
            controller.transportControls.pause()
        } else {
            controller.transportControls.play()
        }
    }

    fun skipNext(context: Context) {
        val controller = activeController ?: run {
            refresh(context)
            activeController
        } ?: return
        controller.transportControls.skipToNext()
    }

    fun skipPrevious(context: Context) {
        val controller = activeController ?: run {
            refresh(context)
            activeController
        } ?: return
        controller.transportControls.skipToPrevious()
    }
}
