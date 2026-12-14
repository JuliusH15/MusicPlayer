package com.github.juliush15.musicplayer.ui.player

import android.content.Context
import androidx.lifecycle.ViewModel
import com.github.juliush15.musicplayer.model.SongFile
import android.content.ComponentName
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.github.juliush15.musicplayer.PlaybackService
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class RepeatMode {
    OFF, ONE, ALL
}

data class PlayerUiState(
    val currentSong: SongFile? = null,
    val queue: List<SongFile> = emptyList(),
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isShuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF
) {
    val hasActiveSong: Boolean get() = currentSong != null
}

class PlayerViewModel(
    context: Context
) : ViewModel() {
    // Cast to applicationContext to signal to Lint that this is safe
    private val appContext = context.applicationContext


    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    private var songQueue: Map<String, SongFile> = emptyMap()
    private var progressJob: Job? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) startProgressPolling() else stopProgressPolling()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val matchedSong = mediaItem?.mediaId?.let { songQueue[it] }
            _uiState.update {
                it.copy(
                    currentSong = matchedSong,
                    currentPositionMs = 0L,
                    durationMs = mediaController?.duration?.coerceAtLeast(0L) ?: 0L
                )
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_READY) {
                _uiState.update {
                    it.copy(durationMs = mediaController?.duration?.coerceAtLeast(0L) ?: 0L)
                }
            }
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _uiState.update { it.copy(isShuffleEnabled = shuffleModeEnabled) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            val mappedMode = when (repeatMode) {
                Player.REPEAT_MODE_ONE -> RepeatMode.ONE
                Player.REPEAT_MODE_ALL -> RepeatMode.ALL
                else -> RepeatMode.OFF
            }
            _uiState.update { it.copy(repeatMode = mappedMode) }
        }
    }

    init {
        connectToPlaybackService(appContext)
    }

    private fun connectToPlaybackService(appContext: Context) {
        val sessionToken = SessionToken(
            appContext,
            ComponentName(appContext, PlaybackService::class.java)
        )
        val future = MediaController.Builder(appContext, sessionToken).buildAsync()
        controllerFuture = future

        future.addListener({
            val controller = future.get()
            mediaController = controller
            controller.addListener(playerListener)
            syncInitialState(controller)
        }, ContextCompat.getMainExecutor(appContext))
    }

    // Restores UI state if music was already playing when the user reopened the app
    private fun syncInitialState(controller: MediaController) {
        val currentId = controller.currentMediaItem?.mediaId
        val matchedSong = currentId?.let { songQueue[it] }
        _uiState.update {
            it.copy(
                currentSong = matchedSong ?: it.currentSong,
                isPlaying = controller.isPlaying,
                currentPositionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = controller.duration.coerceAtLeast(0L),
                isShuffleEnabled = controller.shuffleModeEnabled,
                repeatMode = when (controller.repeatMode) {
                    Player.REPEAT_MODE_ONE -> RepeatMode.ONE
                    Player.REPEAT_MODE_ALL -> RepeatMode.ALL
                    else -> RepeatMode.OFF
                }
            )
        }
        if (controller.isPlaying) startProgressPolling()
    }

    // --- Queue & Playback Actions (Now using mediaController) ---

    fun playPlaylist(songs: List<SongFile>, startIndex: Int = 0) {
        val controller = mediaController ?: return
        songQueue = songs.associateBy { it.id.toString() }
        _uiState.update { it.copy(queue = songs) } // Save queue to UI state

        val mediaItems = songs.map { song ->
            MediaItem.Builder()
                .setMediaId(song.id.toString())
                .setUri(song.contentUri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.artist)
                        .setArtworkUri(song.albumArt)
                        .build()
                )
                .build()
        }

        controller.setMediaItems(mediaItems, startIndex, 0L)
        controller.prepare()
        controller.play()
    }

    fun onSelectQueueItem(index: Int) {
        val controller = mediaController ?: return
        if (index in 0 until controller.mediaItemCount) {
            controller.seekToDefaultPosition(index)
            controller.play()
        }
    }

    fun onPlayPauseClick() {
        val controller = mediaController ?: return
        if (controller.isPlaying) controller.pause() else controller.play()
    }

    fun onSkipNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) controller.seekToNextMediaItem()
        if (!controller.isPlaying) controller.play()
    }

    fun onSkipPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 5000L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else {
            controller.seekTo(0L)
        }

        if (!controller.isPlaying) controller.play()
    }

    fun onSeekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs)
        _uiState.update { it.copy(currentPositionMs = positionMs) }
    }

    fun onToggleShuffle() {
        val controller = mediaController ?: return
        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
    }

    fun onToggleRepeat() {
        val controller = mediaController ?: return
        controller.repeatMode = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (isActive) {
                val controller = mediaController ?: break
                _uiState.update {
                    it.copy(
                        currentPositionMs = controller.currentPosition.coerceAtLeast(0L),
                        durationMs = controller.duration.coerceAtLeast(0L)
                    )
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        stopProgressPolling()
        mediaController?.removeListener(playerListener)
        // Release the controller future, NOT the underlying player (PlaybackService owns it)
        controllerFuture?.let { MediaController.releaseFuture(it) }
    }
}

