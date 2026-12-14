package com.github.juliush15.musicplayer.ui

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.github.juliush15.musicplayer.MusicPlayerApplication
import com.github.juliush15.musicplayer.ui.albums.AlbumDetailsViewModel
import com.github.juliush15.musicplayer.ui.albums.AlbumsViewModel
import com.github.juliush15.musicplayer.ui.artists.ArtistDetailsViewModel
import com.github.juliush15.musicplayer.ui.artists.ArtistsViewModel
import com.github.juliush15.musicplayer.ui.player.PlayerViewModel
import com.github.juliush15.musicplayer.ui.songs.SongsListViewModel

/**
 * Provides Factory to create instance of ViewModel for the entire Music Player app
 */
object AppViewModelProvider {
    //Initializer for SongsListViewModel
    val Factory = viewModelFactory {
        initializer {
            SongsListViewModel(musicPlayerApplication().container.musicRepository)
        }

        //Initializer for AlbumsViewModel
        initializer {
            AlbumsViewModel(musicPlayerApplication().container.musicRepository)
        }

        //Initializer for AlbumDetailsViewModel
        initializer {
            val savedStateHandle = this.createSavedStateHandle()

            AlbumDetailsViewModel(musicRepository = musicPlayerApplication().container.musicRepository,
                savedStateHandle = savedStateHandle)
        }

        //Initializer for ArtistsViewModel
        initializer {
            ArtistsViewModel(musicPlayerApplication().container.musicRepository)
        }

        //Initializer for ArtistDetailsViewModel
        initializer {
            val savedStateHandle = this.createSavedStateHandle()

            ArtistDetailsViewModel(musicRepository = musicPlayerApplication().container.musicRepository,
                savedStateHandle = savedStateHandle)
        }

        initializer {
            PlayerViewModel(
                context = musicPlayerApplication().applicationContext
            )
        }
    }
}

/**
 * Extension function to queries for [Application] object and returns an instance of
 * [MusicPlayerApplication].
 */
fun CreationExtras.musicPlayerApplication(): MusicPlayerApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as MusicPlayerApplication)