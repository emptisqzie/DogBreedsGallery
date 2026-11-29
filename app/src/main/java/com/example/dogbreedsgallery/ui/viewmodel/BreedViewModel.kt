package com.example.dogbreedsgallery.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.BreedRepository
import com.example.dogbreedsgallery.model.Breed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface BreedUiState {
    data object Loading : BreedUiState

    data class Success(
        val breeds: List<Breed>
    ) : BreedUiState

    data class Error(
        val message: String
    ) : BreedUiState
}

class BreedViewModel : ViewModel() {

    private val repository = BreedRepository()

    private val _uiState = MutableStateFlow<BreedUiState>(
        BreedUiState.Loading
    )

    val uiState: StateFlow<BreedUiState> = _uiState.asStateFlow()

    init {
        loadBreeds()
    }

    private fun loadBreeds() {
        viewModelScope.launch {
            _uiState.value = BreedUiState.Loading

            try {
                val breeds = repository.getBreeds()
                _uiState.value = BreedUiState.Success(breeds)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.value = BreedUiState.Error(
                    e.message ?: "Не удалось загрузить список пород"
                )
            }
        }
    }

    fun retry() {
        loadBreeds()
    }
}
