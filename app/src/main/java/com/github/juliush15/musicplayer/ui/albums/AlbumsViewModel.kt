package com.github.juliush15.musicplayer.ui.albums

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.juliush15.musicplayer.data.MusicRepository
import com.github.juliush15.musicplayer.model.AlbumFile
import com.github.juliush15.musicplayer.ui.songs.SongsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AlbumsUiState {
    data object Loading : AlbumsUiState
    data class Success(val albums: List<AlbumFile>) : AlbumsUiState
    data object Error : AlbumsUiState
}

class AlbumsViewModel(private val musicRepository: MusicRepository): ViewModel() {
    private val _uiState = MutableStateFlow<AlbumsUiState>(AlbumsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    fun getListOfAlbums() {
        viewModelScope.launch {
            _uiState.value = AlbumsUiState.Loading
            try {
                val albums = musicRepository.getAllAlbums()
                _uiState.value = AlbumsUiState.Success(albums)
            } catch (e: Exception) {
                _uiState.value = AlbumsUiState.Error
            }
        }
    }
}