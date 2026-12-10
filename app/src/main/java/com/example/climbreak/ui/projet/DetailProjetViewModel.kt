package com.example.climbreak.ui.projet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.climbreak.data.repository.BlocVoieRepository
import com.example.climbreak.data.repository.SalleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class DetailProjetViewModel(
    private val projetId: String,
    private val blocVoieRepository: BlocVoieRepository,
    private val salleRepository: SalleRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailProjetUiState>(DetailProjetUiState.Chargement)
    val uiState: StateFlow<DetailProjetUiState> = _uiState.asStateFlow()

    private var chargement: Job? = null

    init {
        charger()
    }

    fun charger() {
        chargement?.cancel()
        _uiState.value = DetailProjetUiState.Chargement
        chargement = viewModelScope.launch {
            combine(
                blocVoieRepository.observeBlocVoie(projetId),
                salleRepository.observeSalles(),
            ) { projet, salles ->
                val salle = salles.find { it.id == projet?.salleId }
                if (projet == null || salle == null) {
                    DetailProjetUiState.Erreur("Projet introuvable.")
                } else {
                    DetailProjetUiState.Succes(projet, salle)
                }
            }
                .catch { emit(DetailProjetUiState.Erreur("Impossible de lire la base.")) }
                .collect { _uiState.value = it }
        }
    }

    fun enregistrerNotes(notes: String) {
        val projet = (_uiState.value as? DetailProjetUiState.Succes)?.projet ?: return
        viewModelScope.launch {
            blocVoieRepository.enregistrer(projet.copy(notes = notes))
        }
    }

    fun supprimer() {
        val projet = (_uiState.value as? DetailProjetUiState.Succes)?.projet ?: return
        chargement?.cancel()
        _uiState.value = DetailProjetUiState.Supprime
        viewModelScope.launch {
            blocVoieRepository.supprimer(projet)
        }
    }

    companion object {
        fun factory(
            projetId: String,
            blocVoieRepository: BlocVoieRepository,
            salleRepository: SalleRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { DetailProjetViewModel(projetId, blocVoieRepository, salleRepository) }
        }
    }
}
