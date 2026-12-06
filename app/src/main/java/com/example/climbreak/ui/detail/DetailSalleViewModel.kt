package com.example.climbreak.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.climbreak.data.etatOuverture
import com.example.climbreak.data.maintenant
import com.example.climbreak.data.repository.BlocVoieRepository
import com.example.climbreak.data.repository.SalleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class DetailSalleViewModel(
    private val salleId: String,
    private val salleRepository: SalleRepository,
    private val blocVoieRepository: BlocVoieRepository,
    private val horloge: () -> Pair<Int, Int> = ::maintenant,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailSalleUiState>(DetailSalleUiState.Chargement)
    val uiState: StateFlow<DetailSalleUiState> = _uiState.asStateFlow()

    private var chargement: Job? = null

    init {
        charger()
    }

    fun charger() {
        chargement?.cancel()
        _uiState.value = DetailSalleUiState.Chargement
        chargement = viewModelScope.launch {
            combine(
                salleRepository.observeSalle(salleId),
                salleRepository.observeHoraires(salleId),
                blocVoieRepository.observeBlocsVoies(salleId),
            ) { salle, horaires, blocsVoies ->
                if (salle == null) {
                    DetailSalleUiState.Erreur("Salle introuvable.")
                } else {
                    val (jour, minutes) = horloge()
                    DetailSalleUiState.Succes(
                        salle = salle,
                        horaires = horaires,
                        blocsVoies = blocsVoies,
                        etat = etatOuverture(horaires, jour, minutes),
                        jourActuel = jour,
                    )
                }
            }
                .catch { emit(DetailSalleUiState.Erreur("Impossible de lire la base.")) }
                .collect { _uiState.value = it }
        }
    }

    fun basculerSuivi() {
        val salle = (_uiState.value as? DetailSalleUiState.Succes)?.salle ?: return
        viewModelScope.launch {
            salleRepository.setSuivie(salle.id, !salle.suivie)
        }
    }

    companion object {
        fun factory(
            salleId: String,
            salleRepository: SalleRepository,
            blocVoieRepository: BlocVoieRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { DetailSalleViewModel(salleId, salleRepository, blocVoieRepository) }
        }
    }
}
