package com.example.climbreak.ui.projet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.climbreak.data.repository.BlocVoieRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ListeProjetsViewModel(
    private val blocVoieRepository: BlocVoieRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ListeProjetsUiState>(ListeProjetsUiState.Chargement)
    val uiState: StateFlow<ListeProjetsUiState> = _uiState.asStateFlow()

    private var chargement: Job? = null

    init {
        charger()
    }

    fun charger() {
        chargement?.cancel()
        _uiState.value = ListeProjetsUiState.Chargement
        chargement = viewModelScope.launch {
            blocVoieRepository.observeAllBlocsVoies()
                .catch { _uiState.value = ListeProjetsUiState.Erreur("Impossible de lire la base.") }
                .collect { projets ->
                    _uiState.value =
                        if (projets.isEmpty()) ListeProjetsUiState.Vide else ListeProjetsUiState.Succes(projets)
                }
        }
    }

    companion object {
        fun factory(blocVoieRepository: BlocVoieRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { ListeProjetsViewModel(blocVoieRepository) }
            }
    }
}
