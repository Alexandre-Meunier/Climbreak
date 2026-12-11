package com.example.climbreak.ui.projet

import android.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.climbreak.data.local.BlocVoie
import com.example.climbreak.data.local.TypeBlocVoie
import com.example.climbreak.data.repository.BlocVoieRepository
import com.example.climbreak.data.repository.SalleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormulaireProjetViewModel(
    private val blocVoieRepository: BlocVoieRepository,
    salleRepository: SalleRepository,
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

        // Déclaration des potentiels erreurs avec le nom et la cotation
        val erreurs = Erreurs(
            nom = when {
                nom.isEmpty() -> "Le nom est obligatoire."
                nom.length > 42 -> "40 caractères maximum."
                else -> null
            },
            cotation = if (etat.cotation.isBlank()) "Choisissez une cotation." else null
        )

        // Si le nom ou la cotation a une erreur, on ajoute les erreurs dans l'état
        // et on ne fait pas d'enregistrement
        if (erreurs.nom != null || erreurs.cotation != null) {
            _uiState.value = etat.copy(erreurs = erreurs)
            return
        }

        // Si aucune erreur, on enregistre le projet à partir du state vérifié
        viewModelScope.launch {
            blocVoieRepository.enregistrer(
                BlocVoie(salleId = etat.salleId!!, type = etat.type, name = nom, cotation = etat.cotation)
            )
        }
    }

    // charger(projetId, salleIdInitial) : pré-remplit si modification
    fun charger(projetId: Int, salleInitial: SalleRepository){

    }

    init {
        // TEMPORAIRE : sera remplacé par charger(projetId, salleIdInitial)
        _uiState.value = FormulaireProjetUiState.Succes(
            salles = emptyList(),
            type = TypeBlocVoie.BLOC,
            salleId = null,
            nom = "",
            cotation = "",
            modeModification = false,
        )
    }

    companion object {
        fun factory(
            blocVoieRepository: BlocVoieRepository,
            salleRepository: SalleRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { FormulaireProjetViewModel(blocVoieRepository, salleRepository) }
        }
    }
}