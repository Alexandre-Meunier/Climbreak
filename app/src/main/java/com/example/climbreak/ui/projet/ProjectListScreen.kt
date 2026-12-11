package com.example.climbreak.ui.projet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.climbreak.ClimbreakApplication
import com.example.climbreak.data.local.BlocVoie

@Composable
fun ProjectListScreen(modifier: Modifier, onAjouter: () -> Unit, onVoirProjet: (projetId: String) -> Unit) {
    val container = (LocalContext.current.applicationContext as ClimbreakApplication).container
    val viewModel: ListeProjetsViewModel = viewModel(
        factory = ListeProjetsViewModel.factory(container.blocVoieRepository)
    )
    val etat by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.padding(8.dp)) {
        Text("Liste des projets", style = MaterialTheme.typography.titleLarge)

        Button(
            onClick = onAjouter,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Ajouter un projet")
        }

        when (val etatCourant = etat) {
            is ListeProjetsUiState.Chargement -> Text(
                text = "Chargement des projets...",
                modifier = Modifier.padding(16.dp)
            )
            is ListeProjetsUiState.Erreur -> Column(modifier = Modifier.padding(16.dp)) {
                Text(etatCourant.message, color = MaterialTheme.colorScheme.error)
                Button(onClick = viewModel::charger) { Text("Réessayer") }
            }
            is ListeProjetsUiState.Vide -> Text(
                text = "Aucun projet pour le moment.",
                modifier = Modifier.padding(16.dp)
            )
            is ListeProjetsUiState.Succes -> {
                Text("${etatCourant.projets.count()} projets trouvés")

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(etatCourant.projets, key = { it.id }) { blocVoie ->
                        BlocVoieCard(
                            blocVoie = blocVoie,
                            onClick = { onVoirProjet(blocVoie.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BlocVoieCard(blocVoie: BlocVoie, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(blocVoie.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${blocVoie.type.name.lowercase().replaceFirstChar { it.uppercase() }} · ${blocVoie.cotation}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Voir le projet")
        }
    }
}