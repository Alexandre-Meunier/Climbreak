package com.example.climbreak.ui.projet

import com.example.climbreak.data.local.BlocVoie

sealed interface ListeProjetsUiState {
    data object Chargement : ListeProjetsUiState
    data class Erreur(val message: String) : ListeProjetsUiState
    data object Vide : ListeProjetsUiState
    data class Succes(val projets: List<BlocVoie>) : ListeProjetsUiState
}
