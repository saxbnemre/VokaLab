package com.vokalab.app.ui.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vokalab.app.data.repository.MusicBrainzRepository
import com.vokalab.app.model.MbArtist
import com.vokalab.app.model.MbRecording
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MusicSearchType(val label: String) {
    ARTIST("Sanatçı"),
    RECORDING("Kayıt / Parça")
}

data class MusicDiscoveryUiState(
    val searchType: MusicSearchType = MusicSearchType.ARTIST,
    val query: String = "",
    val artists: List<MbArtist> = emptyList(),
    val recordings: List<MbRecording> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val errorMessage: String? = null
)

class MusicDiscoveryViewModel(
    private val repository: MusicBrainzRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MusicDiscoveryUiState())
    val uiState: StateFlow<MusicDiscoveryUiState> = _uiState.asStateFlow()

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value, errorMessage = null) }
    }

    fun onSearchTypeChange(type: MusicSearchType) {
        _uiState.update {
            it.copy(
                searchType = type,
                errorMessage = null,
                hasSearched = false
            )
        }
    }

    fun search(overrideQuery: String? = null) {
        val currentQuery = (overrideQuery ?: _uiState.value.query).trim()
        if (currentQuery.length < 2) {
            _uiState.update { it.copy(errorMessage = "Arama için en az 2 karakter girin.") }
            return
        }

        val targetType = _uiState.value.searchType
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    query = currentQuery,
                    isLoading = true,
                    errorMessage = null
                )
            }

            when (targetType) {
                MusicSearchType.ARTIST -> {
                    repository.searchArtists(currentQuery).fold(
                        onSuccess = { list ->
                            _uiState.update {
                                it.copy(
                                    artists = list,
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
                                    errorMessage = err.localizedMessage ?: "Arama başarısız."
                                )
                            }
                        }
                    )
                }

                MusicSearchType.RECORDING -> {
                    repository.searchRecordings(currentQuery).fold(
                        onSuccess = { list ->
                            _uiState.update {
                                it.copy(
                                    recordings = list,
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
                                    errorMessage = err.localizedMessage ?: "Arama başarısız."
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    companion object {
        fun factory(repository: MusicBrainzRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MusicDiscoveryViewModel(repository) as T
                }
            }
    }
}
