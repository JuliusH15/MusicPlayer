package com.github.juliush15.musicplayer.ui.artists

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.juliush15.musicplayer.data.MusicRepository
import com.github.juliush15.musicplayer.model.AlbumFile
import com.github.juliush15.musicplayer.model.ArtistFile
import com.github.juliush15.musicplayer.ui.albums.AlbumDetailsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ArtistsUiState {
    data object Loading : ArtistsUiState
    data class Success(val artistsList: List<ArtistFile>) : ArtistsUiState
    data object Error : ArtistsUiState
}

class ArtistsViewModel(private val musicRepository: MusicRepository): ViewModel() {
    private val _uiState = MutableStateFlow<ArtistsUiState>(ArtistsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    fun getListOfAlbums() {
        viewModelScope.launch {
            _uiState.value = ArtistsUiState.Loading
            try {
                val artistsList = musicRepository.getAllArtists()
                _uiState.value = ArtistsUiState.Success(artistsList = artistsList)
            } catch (e: Exception) {
                _uiState.value = ArtistsUiState.Error
            }
        }
    }
}