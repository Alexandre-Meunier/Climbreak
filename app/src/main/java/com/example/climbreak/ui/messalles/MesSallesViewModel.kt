package com.example.climbreak.ui.messalles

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

class MesSallesViewModel(
    private val salleRepository: SalleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MesSallesUiState>(MesSallesUiState.Chargement)
    val uiState: StateFlow<MesSallesUiState> = _uiState.asStateFlow()

    private var chargement: Job? = null

    init {
        charger()
    }

    fun charger() {
        chargement?.cancel()
        _uiState.value = MesSallesUiState.Chargement
        chargement = viewModelScope.launch {
            salleRepository.observeSallesSuivies()
                .catch { _uiState.value = MesSallesUiState.Erreur("Impossible de lire la base.") }
                .collect { salles ->
                    _uiState.value =
                        if (salles.isEmpty()) MesSallesUiState.Vide else MesSallesUiState.Succes(salles)
                }
        }
    }

    fun nePlusSuivre(salleId: String) {
        viewModelScope.launch { salleRepository.setSuivie(salleId, false) }
    }

    companion object {
        fun factory(salleRepository: SalleRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { MesSallesViewModel(salleRepository) }
            }
    }
}
