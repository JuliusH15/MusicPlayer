package com.github.juliush15.musicplayer.ui.albums

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.github.juliush15.musicplayer.data.MusicRepository
import com.github.juliush15.musicplayer.model.SongFile
import com.github.juliush15.musicplayer.ui.AlbumDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AlbumDetailsUiState {
    data object Loading : AlbumDetailsUiState

    data class Success(
        val songs: List<SongFile>
    ) : AlbumDetailsUiState {
        // Computed properties that safely pull from the list automatically
        val albumName: String = songs.firstOrNull()?.album ?: "Unknown Album"
        val artistName: String = songs.firstOrNull()?.artist ?: "Unknown Artist"
    }

    data object Error : AlbumDetailsUiState
}

class AlbumDetailsViewModel(savedStateHandle: SavedStateHandle,
    private val musicRepository: MusicRepository) : ViewModel() {

    // Automatically reconstructs the entire AlbumDetails object!
    private val args = savedStateHandle.toRoute<AlbumDetails>()

    private val _uiState = MutableStateFlow<AlbumDetailsUiState>(AlbumDetailsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        // 2. Automatically load the tracks immediately upon creation
        getAlbumTracks()
    }

    fun getAlbumTracks() {
        viewModelScope.launch {
            _uiState.value = AlbumDetailsUiState.Loading
            try {
                val songs = musicRepository.getAlbumSongs(args.albumId)
                _uiState.value = AlbumDetailsUiState.Success(songs = songs)
            }
            catch (e: Exception) {
                _uiState.value = AlbumDetailsUiState.Error
            }
        }
    }
}