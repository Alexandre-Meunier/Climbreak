package com.example.climbreak.ui.messalles

import com.example.climbreak.data.local.Salle

sealed interface MesSallesUiState {
    data object Chargement : MesSallesUiState
    data class Erreur(val message: String) : MesSallesUiState
    data object Vide : MesSallesUiState
    data class Succes(val salles: List<Salle>) : MesSallesUiState
}
