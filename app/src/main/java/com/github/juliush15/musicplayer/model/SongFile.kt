package com.github.juliush15.musicplayer.model

import android.net.Uri

data class SongFile(
    val contentUri: Uri?,
    val id: Long,
    val displayName: String,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val albumArt: Uri?,
    val trackNumber: Long
    )
