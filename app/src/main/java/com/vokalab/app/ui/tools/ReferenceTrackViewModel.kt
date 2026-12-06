package com.vokalab.app.ui.tools

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vokalab.app.data.repository.DeezerRepository
import com.vokalab.app.model.DeezerTrack
import com.vokalab.app.model.DeezerTrackDetail
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ReferenceTrackUiState(
    val query: String = "",
    val tracks: List<DeezerTrack> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val errorMessage: String? = null,
    val selectedTrack: DeezerTrack? = null,
    val selectedDetail: DeezerTrackDetail? = null,
    val isLoadingDetail: Boolean = false,
    val playingTrackId: Long? = null,
    val isBuffering: Boolean = false,
    val isPlaying: Boolean = false,
    val playbackProgress: Float = 0f
)

class ReferenceTrackViewModel(
    private val repository: DeezerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReferenceTrackUiState())
    val uiState: StateFlow<ReferenceTrackUiState> = _uiState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value, errorMessage = null) }
    }

    fun search(overrideQuery: String? = null) {
        val clean = (overrideQuery ?: _uiState.value.query).trim()
        if (clean.length < 2) {
            _uiState.update { it.copy(errorMessage = "Arama için en az 2 karakter girin.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    query = clean,
                    isLoading = true,
                    errorMessage = null
                )
            }
            repository.searchTracks(clean).fold(
                onSuccess = { list ->
                    _uiState.update {
                        it.copy(
                            tracks = list,
                            isLoading = false,
                            hasSearched = true,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            hasSearched = true,
                            errorMessage = err.localizedMessage ?: "Parça araması başarısız oldu."
                        )
                    }
                }
            )
        }
    }

    fun selectAndTogglePlay(track: DeezerTrack) {
        val currentState = _uiState.value
        val isSameTrack = currentState.playingTrackId == track.id

        if (currentState.selectedTrack?.id != track.id) {
            loadTrackDetail(track)
        }

        if (isSameTrack) {
            val player = mediaPlayer
            if (player != null) {
                if (currentState.isPlaying) {
                    runCatching { player.pause() }
                    progressJob?.cancel()
                    _uiState.update { it.copy(isPlaying = false) }
                } else if (!currentState.isBuffering) {
                    runCatching { player.start() }
                    _uiState.update { it.copy(isPlaying = true) }
                    startProgressTicker()
                }
                return
            }
        }

        if (track.preview.isBlank()) {
            _uiState.update {
                it.copy(
                    selectedTrack = track,
                    errorMessage = "Bu parça için 30 sn ses önizlemesi bulunmuyor."
                )
            }
            return
        }

        startNewPreview(track)
    }

    fun inspectTrackOnly(track: DeezerTrack) {
        if (_uiState.value.selectedTrack?.id != track.id) {
            loadTrackDetail(track)
        }
    }

    fun stopPlayback() {
        progressJob?.cancel()
        progressJob = null
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        _uiState.update {
            it.copy(
                playingTrackId = null,
                isBuffering = false,
                isPlaying = false,
                playbackProgress = 0f
            )
        }
    }

    private fun loadTrackDetail(track: DeezerTrack) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedTrack = track,
                    selectedDetail = null,
                    isLoadingDetail = true
                )
            }
            repository.getTrackDetail(track.id).fold(
                onSuccess = { detail ->
                    if (_uiState.value.selectedTrack?.id == track.id) {
                        _uiState.update {
                            it.copy(selectedDetail = detail, isLoadingDetail = false)
                        }
                    }
                },
                onFailure = {
                    if (_uiState.value.selectedTrack?.id == track.id) {
                        _uiState.update { it.copy(isLoadingDetail = false) }
                    }
                }
            )
        }
    }

    private fun startNewPreview(track: DeezerTrack) {
        stopPlayback()
        _uiState.update {
            it.copy(
                selectedTrack = track,
                playingTrackId = track.id,
                isBuffering = true,
                isPlaying = false,
                playbackProgress = 0f,
                errorMessage = null
            )
        }

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { mp ->
                mp.start()
                _uiState.update { it.copy(isBuffering = false, isPlaying = true) }
                startProgressTicker()
            }
            setOnCompletionListener {
                progressJob?.cancel()
                _uiState.update { it.copy(isPlaying = false, playbackProgress = 0f) }
            }
            setOnErrorListener { _, _, _ ->
                stopPlayback()
                _uiState.update {
                    it.copy(errorMessage = "Ses önizlemesi oynatılamadı. Lütfen tekrar deneyin.")
                }
                true
            }
        }

        mediaPlayer = player
        runCatching {
            player.setDataSource(track.preview)
            player.prepareAsync()
        }.onFailure {
            stopPlayback()
            _uiState.update {
                it.copy(errorMessage = "Ses akışı başlatılamadı.")
            }
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (isActive) {
                val player = mediaPlayer
                if (player != null && _uiState.value.isPlaying) {
                    val duration = runCatching { player.duration }.getOrDefault(0)
                    val current = runCatching { player.currentPosition }.getOrDefault(0)
                    val ratio = if (duration > 0) (current.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
                    _uiState.update { it.copy(playbackProgress = ratio) }
                }
                delay(200L)
            }
        }
    }

    override fun onCleared() {
        stopPlayback()
        super.onCleared()
    }

    companion object {
        fun factory(repository: DeezerRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ReferenceTrackViewModel(repository) as T
                }
            }
    }
}
