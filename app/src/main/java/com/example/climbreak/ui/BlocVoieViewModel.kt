package com.example.climbreak.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.climbreak.data.local.BlocVoie
import com.example.climbreak.data.local.Salle
import com.example.climbreak.data.repository.BlocVoieRepository
import com.example.climbreak.data.repository.SalleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BlocVoieViewModel(
    private val blocVoieRepository: BlocVoieRepository,
    private val salleRepository: SalleRepository
) : ViewModel() {

    /** Tous les blocs/voies, mis à jour automatiquement quand la base change. */
    val blocsVoies: StateFlow<List<BlocVoie>> = blocVoieRepository.observeAllBlocsVoies()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /** Toutes les salles, pour le choix de salle dans le formulaire. */
    val salles: StateFlow<List<Salle>> = salleRepository.observeSalles()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun enregistrer(blocVoie: BlocVoie) {
        viewModelScope.launch { blocVoieRepository.enregistrer(blocVoie) }
    }

    fun supprimer(blocVoie: BlocVoie) {
        viewModelScope.launch { blocVoieRepository.supprimer(blocVoie) }
    }

    companion object {
        fun factory(
            blocVoieRepository: BlocVoieRepository,
            salleRepository: SalleRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { BlocVoieViewModel(blocVoieRepository, salleRepository) }
        }
    }
}
