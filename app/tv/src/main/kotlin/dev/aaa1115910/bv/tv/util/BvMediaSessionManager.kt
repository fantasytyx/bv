package dev.aaa1115910.bv.tv.util

import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper

/**
 * Publishes BV's TV playback state and metadata to Android's system MediaSession so
 * external controllers (e.g., companion remotes, media keys, CEC) can read progress
 * and dispatch seek/play/pause/speed/skip commands.
 */
class BvMediaSessionManager(
    context: Context,
    private val onPlay: () -> Unit,
    private val onPause: () -> Unit,
    private val onSeekTo: (Long) -> Unit,
    private val onFastForward: () -> Unit,
    private val onRewind: () -> Unit,
    private val onSetPlaybackSpeed: (Float) -> Unit,
    private val onSkipToNext: () -> Unit,
    private val onSkipToPrevious: () -> Unit,
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val session = MediaSession(context.applicationContext, SESSION_TAG)

    private var released = false
    private var lastTitle: String? = null
    private var lastSubtitle: String? = null
    private var lastDurationMs: Long = Long.MIN_VALUE

    init {
        session.setCallback(
            object : MediaSession.Callback() {
                override fun onPlay() {
                    if (!released) this@BvMediaSessionManager.onPlay()
                }

                override fun onPause() {
                    if (!released) this@BvMediaSessionManager.onPause()
                }

                override fun onStop() {
                    if (!released) this@BvMediaSessionManager.onPause()
                }

                override fun onSeekTo(pos: Long) {
                    if (!released) this@BvMediaSessionManager.onSeekTo(pos.coerceAtLeast(0L))
                }

                override fun onFastForward() {
                    if (!released) this@BvMediaSessionManager.onFastForward()
                }

                override fun onRewind() {
                    if (!released) this@BvMediaSessionManager.onRewind()
                }

                override fun onSetPlaybackSpeed(speed: Float) {
                    if (!released && speed.isFinite() && speed in MIN_SPEED..MAX_SPEED) {
                        this@BvMediaSessionManager.onSetPlaybackSpeed(speed)
                    }
                }

                override fun onSkipToNext() {
                    if (!released) this@BvMediaSessionManager.onSkipToNext()
                }

                override fun onSkipToPrevious() {
                    if (!released) this@BvMediaSessionManager.onSkipToPrevious()
                }
            },
            mainHandler
        )
        session.isActive = true
    }

    fun updateMetadata(
        title: String,
        subtitle: String,
        durationMs: Long,
        isLive: Boolean,
    ) {
        if (released) return
        val normalizedDuration = if (isLive) -1L else durationMs.coerceAtLeast(0L)
        if (title == lastTitle && subtitle == lastSubtitle && normalizedDuration == lastDurationMs) {
            return
        }
        lastTitle = title
        lastSubtitle = subtitle
        lastDurationMs = normalizedDuration

        val metadata = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, title)
            .putString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE, title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, subtitle)
            .putString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE, subtitle)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, normalizedDuration)
            .build()
        session.setMetadata(metadata)
    }

    fun updatePlaybackState(
        isPlaying: Boolean,
        isBuffering: Boolean,
        positionMs: Long,
        bufferedPositionMs: Long,
        speed: Float,
        isLive: Boolean,
        canSkipNext: Boolean,
        canSkipPrevious: Boolean,
    ) {
        if (released) return
        val state = when {
            isBuffering -> PlaybackState.STATE_BUFFERING
            isPlaying -> PlaybackState.STATE_PLAYING
            else -> PlaybackState.STATE_PAUSED
        }

        var actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_STOP

        if (!isLive) {
            actions = actions or
                PlaybackState.ACTION_SEEK_TO or
                PlaybackState.ACTION_FAST_FORWARD or
                PlaybackState.ACTION_REWIND or
                PlaybackState.ACTION_SET_PLAYBACK_SPEED
        }
        if (canSkipNext) {
            actions = actions or PlaybackState.ACTION_SKIP_TO_NEXT
        }
        if (canSkipPrevious) {
            actions = actions or PlaybackState.ACTION_SKIP_TO_PREVIOUS
        }

        val effectiveSpeed = if (state == PlaybackState.STATE_PLAYING) {
            speed.takeIf { it.isFinite() && it > 0f } ?: 1.0f
        } else {
            0f
        }

        val playbackState = PlaybackState.Builder()
            .setActions(actions)
            .setState(state, positionMs.coerceAtLeast(0L), effectiveSpeed)
            .setBufferedPosition(bufferedPositionMs.coerceAtLeast(0L))
            .build()
        session.setPlaybackState(playbackState)
    }

    fun release() {
        if (released) return
        released = true
        session.setPlaybackState(
            PlaybackState.Builder()
                .setState(PlaybackState.STATE_STOPPED, 0L, 0f)
                .build()
        )
        session.isActive = false
        session.release()
    }

    companion object {
        private const val SESSION_TAG = "BvVideoPlayer"
        private const val MIN_SPEED = 0.25f
        private const val MAX_SPEED = 4.0f
    }
}
