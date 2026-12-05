
package com.example.dogbreedsgallery.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.BreedRepository
import com.example.dogbreedsgallery.model.Breed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface BreedUiState {
    data object Loading : BreedUiState
    data class Success(val breeds: List<Breed>) : BreedUiState
    data class Error(val message: String) : BreedUiState
}

class BreedViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BreedRepository(application)

    private val _uiState =
        MutableStateFlow<BreedUiState>(BreedUiState.Loading)
    val uiState: StateFlow<BreedUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val filteredBreeds: StateFlow<List<Breed>> =
        combine(_uiState, _searchQuery) { state, query ->
            if (state is BreedUiState.Success) {
                state.breeds.filter { breed ->
                    breed.name.contains(query.trim(), ignoreCase = true)
                }
            } else {
                emptyList()
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        observeBreeds()
        loadBreeds(showRefreshing = false)
    }

    private fun observeBreeds() {
        viewModelScope.launch {
            repository.getBreeds().collect { breeds ->
                if (breeds.isNotEmpty()) {
                    _uiState.value = BreedUiState.Success(breeds)
                } else if (_uiState.value !is BreedUiState.Error) {
                    _uiState.value = BreedUiState.Loading
                }
            }
        }
    }

    private fun loadBreeds(showRefreshing: Boolean) {
        if (showRefreshing && _isRefreshing.value) return

        viewModelScope.launch {
            if (showRefreshing) {
                _isRefreshing.value = true
            }

            try {
                repository.refreshBreeds()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (_uiState.value !is BreedUiState.Success) {
                    _uiState.value = BreedUiState.Error(
                        e.message ?: "Не удалось загрузить список пород"
                    )
                }
            } finally {
                if (showRefreshing) {
                    _isRefreshing.value = false
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun refresh() {
        loadBreeds(showRefreshing = true)
    }

    fun retry() {
        if (_uiState.value !is BreedUiState.Success) {
            _uiState.value = BreedUiState.Loading
        }
        loadBreeds(showRefreshing = true)
    }
}
