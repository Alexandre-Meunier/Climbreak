package com.example.climbreak.ui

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.climbreak.ClimbreakApplication
import com.example.climbreak.data.local.BlocVoie
import com.example.climbreak.data.local.Salle
import com.example.climbreak.data.local.TypeBlocVoie

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulaireProjet(
    modifier: Modifier = Modifier,
    projetId: String? = null,
    salleIdInitial: String? = null,
    onClose: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as ClimbreakApplication).container
    val viewModel: BlocVoieViewModel = viewModel(
        factory = BlocVoieViewModel.factory(container.blocVoieRepository, container.salleRepository)
    )
    val salles by viewModel.salles.collectAsState()

    var type by rememberSaveable { mutableStateOf(TypeBlocVoie.BLOC) }
    var salleId by rememberSaveable { mutableStateOf(salleIdInitial) }
    var nom by rememberSaveable { mutableStateOf("") }
    var cotation by rememberSaveable { mutableStateOf("") }
    var menuSallesOuvert by remember { mutableStateOf(false) }
    var menuCotationsOuvert by remember { mutableStateOf(false) }
    var existant by remember { mutableStateOf<BlocVoie?>(null) }
    var champsRemplis by rememberSaveable { mutableStateOf(false) }

    val modeModification = projetId != null
    val salleModifiable = !modeModification && salleIdInitial == null

    LaunchedEffect(projetId) {
        if (projetId != null) {
            val projet = viewModel.projet(projetId) ?: return@LaunchedEffect
            existant = projet
            if (!champsRemplis) {
                type = projet.type
                salleId = projet.salleId
                nom = projet.name
                cotation = projet.cotation
                champsRemplis = true
            }
        }
    }

    val valide = nom.isNotBlank() && cotation.isNotBlank() && salleId != null &&
        (!modeModification || existant != null)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (modeModification) "Modifier le projet" else "Nouveau projet",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = nom,
            onValueChange = { nom = it },
            label = { Text("Nom") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = menuSallesOuvert,
            onExpandedChange = { if (salleModifiable) menuSallesOuvert = it }
        ) {
            OutlinedTextField(
                value = salles.firstOrNull { it.id == salleId }?.name ?: "",
                onValueChange = {},
                readOnly = true,
                enabled = salleModifiable,
                label = { Text("Salle") },
                placeholder = { Text("Choisir une salle") },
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
                            salleId = salle.id
                            menuSallesOuvert = false
                        }
                    )
                }
            }
        }

        if (salles.isEmpty()) {
            Text(
                text = "Aucune salle disponible.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            TypeBlocVoie.entries.forEachIndexed { index, t ->
                SegmentedButton(
                    selected = type == t,
                    enabled = !modeModification,
                    onClick = {
                        if (type != t) {
                            type = t
                            cotation = ""
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index, TypeBlocVoie.entries.size)
                ) {
                    Text(if (t == TypeBlocVoie.BLOC) "Bloc" else "Voie")
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = menuCotationsOuvert,
            onExpandedChange = { menuCotationsOuvert = it }
        ) {
            OutlinedTextField(
                value = cotation,
                onValueChange = {},
                readOnly = true,
                label = { Text(if (type == TypeBlocVoie.BLOC) "Couleur" else "Cotation") },
                placeholder = {
                    Text(if (type == TypeBlocVoie.BLOC) "Choisir une couleur" else "Choisir une cotation")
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
                val choix = if (type == TypeBlocVoie.BLOC) COTATIONS_BLOC else COTATIONS_VOIE
                choix.forEach { c ->
                    DropdownMenuItem(
                        text = { Text(c) },
                        onClick = {
                            cotation = c
                            menuCotationsOuvert = false
                        }
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onClose) {
                Text("Annuler")
            }
            Button(
                enabled = valide,
                onClick = {
                    val projet = existant
                    if (projet != null) {
                        viewModel.enregistrer(projet.copy(name = nom.trim(), cotation = cotation.trim()))
                    } else {
                        viewModel.enregistrer(
                            BlocVoie(
                                salleId = salleId!!,
                                type = type,
                                name = nom.trim(),
                                cotation = cotation.trim()
                            )
                        )
                    }
                    onClose()
                }
            ) {
                Text(if (modeModification) "Enregistrer" else "Créer")
            }
        }
    }
}
