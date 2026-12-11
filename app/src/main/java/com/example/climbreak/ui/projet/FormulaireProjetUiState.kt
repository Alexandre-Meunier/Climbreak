package com.example.climbreak.ui.projet

import com.example.climbreak.data.local.Salle
import com.example.climbreak.data.local.TypeBlocVoie

sealed interface FormulaireProjetUiState {
    data object Chargement : FormulaireProjetUiState
    data class Erreur(val message: String) : FormulaireProjetUiState
    data class Succes(
        val salles: List<Salle>,
        val type: TypeBlocVoie,
        val salleId: String?,
        val nom: String,
        val cotation: String,
        val modeModification: Boolean,
        val erreurs: Erreurs = Erreurs(),
        val enregistrement: Enregistrement = Enregistrement.Repos,
    ) : FormulaireProjetUiState
}

data class Erreurs(val nom: String? = null, val cotation: String? = null, val salle: String? = null)
enum class Enregistrement { Repos, EnCours, Echec }