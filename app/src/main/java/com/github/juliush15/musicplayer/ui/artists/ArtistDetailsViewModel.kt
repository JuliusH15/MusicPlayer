package com.github.juliush15.musicplayer.ui.artists

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.juliush15.musicplayer.data.MusicRepository
import com.github.juliush15.musicplayer.model.SongFile
import com.github.juliush15.musicplayer.ui.albums.AlbumDetailsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ArtistDetailsUiState {
    data object Loading : ArtistDetailsUiState

    data class Success(
        val tracks: List<SongFile>
    ) : ArtistDetailsUiState {
        // Computed properties that safely pull from the list automatically
        val artistName: String = tracks.firstOrNull()?.artist ?: "Unknown Artist"
    }

    data object Error : ArtistDetailsUiState
}

class ArtistDetailsViewModel(savedStateHandle: SavedStateHandle,
    private val musicRepository: MusicRepository) : ViewModel() {

    // Jetpack Navigation automatically injects the argument into SavedStateHandle
    private val artistId: Long = checkNotNull(savedStateHandle["artistId"])

    private val _uiState = MutableStateFlow<ArtistDetailsUiState>(ArtistDetailsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        // 2. Automatically load the tracks immediately upon creation
        getArtistTracks()
    }

    fun getArtistTracks() {
        viewModelScope.launch {
            _uiState.value = ArtistDetailsUiState.Loading
            try {
                val tracks = musicRepository.getArtistSongs(artistId)
                _uiState.value = ArtistDetailsUiState.Success(tracks = tracks)
            }
            catch (e: Exception) {
                _uiState.value = ArtistDetailsUiState.Error
            }
        }
    }
}