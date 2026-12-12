package com.example.climbreak.ui.projet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.climbreak.ClimbreakApplication
import com.example.climbreak.R
import com.example.climbreak.data.local.TypeBlocVoie
import com.example.climbreak.ui.COTATIONS_BLOC
import com.example.climbreak.ui.COTATIONS_VOIE

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulaireProjet(
    modifier: Modifier = Modifier,
    projetId: String? = null,
    salleIdInitial: String? = null,
    onClose: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as ClimbreakApplication).container
    val viewModel: FormulaireProjetViewModel = viewModel(
        key = projetId,
        factory = FormulaireProjetViewModel.factory(projetId, salleIdInitial, container.blocVoieRepository, container.salleRepository)
    )

    val etat by viewModel.uiState.collectAsState()

    val succes = etat as? FormulaireProjetUiState.Succes ?: return

    val salles = succes.salles

    var menuSallesOuvert by remember { mutableStateOf(false) }
    var menuCotationsOuvert by remember { mutableStateOf(false) }

    val modeModification = projetId != null
    val salleModifiable = !modeModification && salleIdInitial == null

    val valide = succes.nom.isNotBlank() &&
            succes.cotation.isNotBlank() &&
            succes.salleId != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (modeModification) stringResource(R.string.form_titre_modifier)
            else stringResource(R.string.form_titre_nouveau),
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = succes.nom,
            onValueChange = viewModel::setNom,
            supportingText = { succes.erreurs.nom?.let { Text(it) } },
            label = { Text(stringResource(R.string.form_nom)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = menuSallesOuvert,
            onExpandedChange = { if (salleModifiable) menuSallesOuvert = it }
        ) {
            OutlinedTextField(
                value = salles.firstOrNull { it.id == succes.salleId }?.name ?: "",
                onValueChange = {},
                readOnly = true,
                enabled = salleModifiable,
                label = { Text(stringResource(R.string.form_salle)) },
                placeholder = { Text(stringResource(R.string.form_choisir_salle)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menuSallesOuvert) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = menuSallesOuvert,
                onDismissRequest = { menuSallesOuvert = false }
            ) {
                salles.forEach { salle ->
                    DropdownMenuItem(
                        text = { Text("${salle.name} - ${salle.city}") },
                        onClick = {
                            menuSallesOuvert = false
                            viewModel.setSalle(salle.id)
                        }
                    )
                }
            }
        }

        if (salles.isEmpty()) {
            Text(
                text = stringResource(R.string.form_aucune_salle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            TypeBlocVoie.entries.forEachIndexed { index, t ->
                SegmentedButton(
                    selected = succes.type == t,
                    enabled = !modeModification,
                    onClick = {
                        if (succes.type != t) {
                            viewModel.setType(t)
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index, TypeBlocVoie.entries.size)
                ) {
                    Text(if (t == TypeBlocVoie.BLOC) stringResource(R.string.form_bloc) else stringResource(R.string.form_voie))
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = menuCotationsOuvert,
            onExpandedChange = { menuCotationsOuvert = it }
        ) {
            OutlinedTextField(
                value = succes.cotation,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.form_cotation)) },
                placeholder = {
                    Text(stringResource(R.string.form_choisir_cotation))
                },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menuCotationsOuvert) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = menuCotationsOuvert,
                onDismissRequest = { menuCotationsOuvert = false }
            ) {
                val choix = if (succes.type == TypeBlocVoie.BLOC) COTATIONS_BLOC else COTATIONS_VOIE
                choix.forEach { c ->
                    DropdownMenuItem(
                        text = { Text(c) },
                        onClick = {
                            viewModel.setCotation(c)
                            menuCotationsOuvert = false
                        }
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onClose) {
                Text(stringResource(R.string.cancel))
            }
            Button(
                enabled = valide,
                onClick = {
                    viewModel.enregistrer()
                    onClose()
                }
            ) {
                Text(
                    if (modeModification) stringResource(R.string.form_enregistrer)
                    else stringResource(R.string.form_creer)
                )
            }
        }
    }
}
