package com.github.juliush15.musicplayer.ui.songs

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.juliush15.musicplayer.data.MusicRepository
import com.github.juliush15.musicplayer.model.SongFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SongsUiState {
    data object Loading : SongsUiState
    data class Success(val songs: List<SongFile>) : SongsUiState
    data object Error : SongsUiState
}

class SongsListViewModel(
    private val musicRepository: MusicRepository
) :  ViewModel() {
    private val _uiState = MutableStateFlow<SongsUiState>(SongsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    fun getListOfSongs() {
        viewModelScope.launch {
            _uiState.value = SongsUiState.Loading
            try {
                val songs = musicRepository.getAllSongFiles()
                _uiState.value = SongsUiState.Success(songs)
            } catch (e: Exception) {
                _uiState.value = SongsUiState.Error
            }
        }
    }
}

