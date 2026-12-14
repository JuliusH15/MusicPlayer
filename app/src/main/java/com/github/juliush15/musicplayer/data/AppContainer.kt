package com.github.juliush15.musicplayer.data

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer

interface AppContainer {
    val musicRepository: MusicRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val musicRepository: MusicRepository by lazy {
        MusicRepository(context.contentResolver)
    }
}