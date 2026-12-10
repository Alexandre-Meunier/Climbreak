package com.example.climbreak.ui.projet

import com.example.climbreak.data.local.BlocVoie
import com.example.climbreak.data.local.Salle

sealed interface DetailProjetUiState {
    data object Chargement : DetailProjetUiState
    data class Erreur(val message: String) : DetailProjetUiState
    data class Succes(val projet: BlocVoie, val salle: Salle) : DetailProjetUiState
    data object Supprime : DetailProjetUiState
}
