package com.github.juliush15.musicplayer.model

import android.net.Uri

data class AlbumFile(
    val id: Long,
    val albumId: Long,
    val title: String,
    val artist: String,
    val numberOfSongs: Long,
    val yearReleased: Long,
    val albumArt: Uri,
)
