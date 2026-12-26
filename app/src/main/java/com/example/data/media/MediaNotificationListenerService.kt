package com.example.data.media

import android.content.ComponentName
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MediaNotificationListenerService : NotificationListenerService() {

    private var sessionManager: MediaSessionManager? = null
    private var trackedController: MediaController? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            trackedController?.let { MediaStateStore.publishFromController(it) }
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            trackedController?.let { MediaStateStore.publishFromController(it) }
        }

        override fun onSessionDestroyed() {
            detachController()
            MediaStateStore.refresh(this@MediaNotificationListenerService)
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            updateTrackedSession(controllers.orEmpty())
        }

    override fun onListenerConnected() {
        super.onListenerConnected()
        val manager = getSystemService(MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
        sessionManager = manager
        val component = ComponentName(this, MediaNotificationListenerService::class.java)
        runCatching {
            manager.addOnActiveSessionsChangedListener(sessionsChangedListener, component)
            updateTrackedSession(manager.getActiveSessions(component))
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        detachController()
        runCatching { sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener) }
        MediaStateStore.clearSession(this)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Re-check active media sessions whenever a media notification updates
        MediaStateStore.refresh(this)
    }

    override fun onDestroy() {
        detachController()
        runCatching { sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener) }
        super.onDestroy()
    }

    private fun updateTrackedSession(controllers: List<MediaController>) {
        val preferred = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull()

        if (preferred == null) {
            detachController()
            MediaStateStore.clearSession(this)
            return
        }

        if (trackedController?.sessionToken != preferred.sessionToken) {
            detachController()
            trackedController = preferred
            preferred.registerCallback(controllerCallback)
        }
        MediaStateStore.publishFromController(preferred)
    }

    private fun detachController() {
        runCatching { trackedController?.unregisterCallback(controllerCallback) }
        trackedController = null
    }
}
