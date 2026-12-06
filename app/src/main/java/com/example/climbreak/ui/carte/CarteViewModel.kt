package com.example.climbreak.ui.carte

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.climbreak.data.repository.SalleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class CarteViewModel(
    private val salleRepository: SalleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CarteUiState>(CarteUiState.Chargement)
    val uiState: StateFlow<CarteUiState> = _uiState.asStateFlow()

    private var chargement: Job? = null

    init {
        charger()
    }

    fun charger() {
        chargement?.cancel()
        _uiState.value = CarteUiState.Chargement
        chargement = viewModelScope.launch {
            try {
                salleRepository.initialiser()
            } catch (e: Exception) {
                _uiState.value = CarteUiState.Erreur("Impossible de charger les salles.")
                return@launch
            }
            salleRepository.observeSalles()
                .catch { _uiState.value = CarteUiState.Erreur("Impossible de lire la base.") }
                .collect { salles ->
                    _uiState.value =
                        if (salles.isEmpty()) CarteUiState.Vide else CarteUiState.Succes(salles)
                }
        }
    }

    companion object {
        fun factory(salleRepository: SalleRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { CarteViewModel(salleRepository) }
            }
    }
}