
package com.example.streaming.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streaming.data.MockDataSource
import com.example.streaming.data.Track
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class FlowState {
    object Loading : FlowState()
    data class Success(
        val tracks: List<Track>,
        val selectedTrack: Track? = null
    ) : FlowState()
    data class Error(val message: String) : FlowState()
}

class FlowViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<FlowState>(FlowState.Loading)
    val uiState: StateFlow<FlowState> = _uiState

    init {
        loadTracks()
    }

    fun loadTracks() {
        viewModelScope.launch {
            _uiState.value = FlowState.Loading
            delay(1000)
            val data = MockDataSource.getTrendingTracks()
            _uiState.value = FlowState.Success(tracks = data)
        }
    }

    fun selectTrack(track: Track?) {
        val currentState = _uiState.value
        if (currentState is FlowState.Success) {
            _uiState.value = currentState.copy(selectedTrack = track)
        }
    }

    fun toggleLike(trackId: String) {
        val currentState = _uiState.value
        if (currentState is FlowState.Success) {
            val updatedTracks = currentState.tracks.map {
                if (it.id == trackId) it.copy(isLiked = !it.isLiked) else it
            }
            val updatedSelectedTrack = if (currentState.selectedTrack?.id == trackId) {
                currentState.selectedTrack.copy(isLiked = !currentState.selectedTrack.isLiked)
            } else {
                currentState.selectedTrack
            }
            _uiState.value = currentState.copy(
                tracks = updatedTracks,
                selectedTrack = updatedSelectedTrack
            )
        }
    }
}
