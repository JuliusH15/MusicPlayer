package com.github.juliush15.musicplayer

import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.google.common.util.concurrent.SettableFuture

@UnstableApi
class PlaybackResumptionCallback : MediaSession.Callback {
    // [START implement_playback_resumption]
    override fun onPlaybackResumption(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        isForPlayback: Boolean,
    ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
        val settableFuture = SettableFuture.create<MediaSession.MediaItemsWithStartPosition>()
        settableFuture.addListener(
            {
                // Your app is responsible for storing the playlist, metadata (like title
                // and artwork) of the current item and the start position to use here.
                val resumptionPlaylist = restorePlaylist()
                settableFuture.set(resumptionPlaylist)
            },
            MoreExecutors.directExecutor(),
        )
        return settableFuture
    }

    // [END implement_playback_resumption]

    private fun restorePlaylist(): MediaSession.MediaItemsWithStartPosition = TODO()
}