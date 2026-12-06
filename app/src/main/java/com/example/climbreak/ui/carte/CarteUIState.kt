package com.example.climbreak.ui.carte

import com.example.climbreak.data.local.Salle

sealed interface CarteUiState {
    data object Chargement : CarteUiState
    data class Erreur(val message: String) : CarteUiState
    data object Vide : CarteUiState
    data class Succes(val salles: List<Salle>) : CarteUiState
}