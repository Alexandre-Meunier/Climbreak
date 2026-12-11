package com.example.climbreak.ui.projet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.climbreak.data.local.BlocVoie
import com.example.climbreak.data.local.TypeBlocVoie
import com.example.climbreak.data.repository.BlocVoieRepository
import com.example.climbreak.data.repository.SalleRepository
import com.example.climbreak.ui.COTATIONS_BLOC
import com.example.climbreak.ui.COTATIONS_VOIE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormulaireProjetViewModel(
    private val projetId: String?,
    private val salleIdInitial: String?,
    private val blocVoieRepository: BlocVoieRepository,
    private val salleRepository: SalleRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<FormulaireProjetUiState>(FormulaireProjetUiState.Chargement)
    val uiState: StateFlow<FormulaireProjetUiState> = _uiState.asStateFlow()


    fun setNom(v: String) {
        _uiState.update { etat ->
            if (etat is FormulaireProjetUiState.Succes) {
                etat.copy(nom = v, erreurs = etat.erreurs.copy(nom = null))
            } else {
                etat
            }
        }
    }

    fun setType(t: TypeBlocVoie){
        _uiState.update { etat ->
            if (etat is FormulaireProjetUiState.Succes && !etat.modeModification) {
                etat.copy(
                    type = t,
                    cotation = "",
                    erreurs = etat.erreurs.copy(cotation = null),
                )
            } else {
                etat
            }
        }
    }

    fun setSalle(id: String)    {
        _uiState.update { etat ->
            if (etat is FormulaireProjetUiState.Succes) {
                etat.copy(salleId = id)
            } else {
                etat
            }
        }
    }

    fun setCotation(c: String)  {
        _uiState.update { etat ->
            if (etat is FormulaireProjetUiState.Succes) {
                etat.copy(cotation = c, erreurs = etat.erreurs.copy(cotation = null))
            } else {
                etat
            }
        }
    }

    fun enregistrer() {
        // Récupération de l'état courant si c'est un Succes
        val etat = _uiState.value as? FormulaireProjetUiState.Succes ?: return

        val nom = etat.nom.trim()

        // Déclaration des potentiels erreurs avec le nom, la cotation et la salle
        val cotationsPossibles =
            if (etat.type == TypeBlocVoie.BLOC) COTATIONS_BLOC else COTATIONS_VOIE

        val erreurs = Erreurs(
            nom = when {
                nom.isEmpty() -> "Le nom est obligatoire."
                nom.length > 40 -> "40 caractères maximum."
                else -> null
            },
            cotation = when {
                etat.cotation.isBlank() -> "Choisissez une cotation."
                etat.cotation !in cotationsPossibles -> "Cotation invalide pour ce type."
                else -> null
            },
            salle = if (etat.salleId == null) "Choisissez une salle." else null,
        )

        // Si un champ a une erreur, on ajoute les erreurs dans l'état
        // et on ne fait pas d'enregistrement
        if (erreurs.nom != null || erreurs.cotation != null || erreurs.salle != null) {
            _uiState.value = etat.copy(erreurs = erreurs)
            return
        }

        // Si aucune erreur, on enregistre le projet à partir du state vérifié
        viewModelScope.launch {
            // En modification, on repart du projet existant pour conserver
            // son id, sa date de création et ses notes ; en création, un projet neuf
            val existant = projetId?.let { blocVoieRepository.getBlocVoie(it) }
            val projet = if (existant != null) {
                existant.copy(salleId = etat.salleId!!, name = nom, cotation = etat.cotation)
            } else {
                BlocVoie(salleId = etat.salleId!!, type = etat.type, name = nom, cotation = etat.cotation)
            }
            blocVoieRepository.enregistrer(projet)
        }
    }

    fun charger() {
        viewModelScope.launch {
            try {
                val salles = salleRepository.observeSalles().first()
                val projet = projetId?.let { blocVoieRepository.getBlocVoie(it) }
                _uiState.value = FormulaireProjetUiState.Succes(
                    salles = salles,
                    type = projet?.type ?: TypeBlocVoie.BLOC,
                    salleId = projet?.salleId ?: salleIdInitial,
                    nom = projet?.name ?: "",
                    cotation = projet?.cotation ?: "",
                    modeModification = projetId != null,
                )
            } catch (e: Exception) {
                _uiState.value = FormulaireProjetUiState.Erreur("Impossible de charger le formulaire.")
            }
        }
    }

    init { charger() }


    companion object {
        fun factory(
            projetId: String?,
            salleIdInitial: String?,
            blocVoieRepository: BlocVoieRepository,
            salleRepository: SalleRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { FormulaireProjetViewModel(projetId, salleIdInitial, blocVoieRepository, salleRepository) }
        }
    }
}