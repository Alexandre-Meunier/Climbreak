package com.example.climbreak.ui.carte

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.climbreak.data.EtatOuverture
import com.example.climbreak.data.etatOuverture
import com.example.climbreak.data.local.Horaire
import com.example.climbreak.data.local.Salle
import com.example.climbreak.data.maintenant
import com.example.climbreak.data.repository.SalleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SalleSelectionnee(
    val salle: Salle,
    val horaires: List<Horaire> = emptyList(),
    val etat: EtatOuverture = EtatOuverture.Inconnu,
    val jourActuel: Int = 1,
)

class CarteViewModel(
    private val salleRepository: SalleRepository,
    private val horloge: () -> Pair<Int, Int> = ::maintenant,
) : ViewModel() {

    private val _uiState = MutableStateFlow<CarteUiState>(CarteUiState.Chargement)
    val uiState: StateFlow<CarteUiState> = _uiState.asStateFlow()

    private val _selection = MutableStateFlow<SalleSelectionnee?>(null)
    val selection: StateFlow<SalleSelectionnee?> = _selection.asStateFlow()

    private var chargement: Job? = null
    private var chargementSelection: Job? = null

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
                    _selection.update { selection ->
                        val aJour = salles.find { it.id == selection?.salle?.id }
                        if (selection != null && aJour != null) selection.copy(salle = aJour) else selection
                    }
                }
        }
    }

    fun selectionnerSalle(id: String) {
        val salle = (_uiState.value as? CarteUiState.Succes)?.salles?.find { it.id == id } ?: return
        chargementSelection?.cancel()
        _selection.value = SalleSelectionnee(salle)
        chargementSelection = viewModelScope.launch {
            val horaires = try {
                salleRepository.observeHoraires(id).first()
            } catch (e: Exception) {
                emptyList()
            }
            val (jour, minutes) = horloge()
            _selection.value = SalleSelectionnee(
                salle = salle,
                horaires = horaires,
                etat = etatOuverture(horaires, jour, minutes),
                jourActuel = jour,
            )
        }
    }

    fun basculerSuivi() {
        val salle = _selection.value?.salle ?: return
        viewModelScope.launch {
            salleRepository.setSuivie(salle.id, !salle.suivie)
        }
    }

    fun fermerSelection() {
        chargementSelection?.cancel()
        _selection.value = null
    }

    companion object {
        fun factory(salleRepository: SalleRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { CarteViewModel(salleRepository) }
            }
    }
}
