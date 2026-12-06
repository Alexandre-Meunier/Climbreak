package com.example.climbreak.ui.detail

import com.example.climbreak.data.EtatOuverture
import com.example.climbreak.data.local.BlocVoie
import com.example.climbreak.data.local.Horaire
import com.example.climbreak.data.local.Salle

sealed interface DetailSalleUiState {
    data object Chargement : DetailSalleUiState
    data class Erreur(val message: String) : DetailSalleUiState

    data class Succes(
        val salle: Salle,
        val horaires: List<Horaire>,
        val blocsVoies: List<BlocVoie>,
        val etat: EtatOuverture,
        val jourActuel: Int,
    ) : DetailSalleUiState
}
